package org.example.producerconsumer;

import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SingleSlotBufferTest {

    @Test
    @Timeout(value = 5, unit = TimeUnit.SECONDS)
    void safety_noDataLoss() throws Exception {
        RunResult<Integer> result = runScenario(List.of(1, 2, 3, 4, 5, 6), 0, 15);

        assertEquals(result.producedItems(), result.consumedItems(), "Every produced item must be consumed exactly once");
        assertEquals(6, result.snapshot().producedCount(), "Produced count must match workload");
        assertEquals(6, result.snapshot().consumedCount(), "Consumed count must match workload");
    }

    @Test
    @Timeout(value = 5, unit = TimeUnit.SECONDS)
    void safety_noOverwrite_singleSlotIntegrity() throws Exception {
        RunResult<Integer> result = runScenario(List.of(10, 20, 30, 40, 50, 60, 70, 80), 0, 30);

        assertEquals(result.producedItems(), result.consumedItems(), "Single-slot handoff must preserve order without overwrite");
        assertEquals(1, result.snapshot().maxObservedOccupancy(), "Single-slot buffer must never hold more than one item");
        assertTrue(result.snapshot().producerWaitCount() > 0, "Producer should block when the slot is full");
        assertTrue(result.samples().stream().allMatch(sample -> sample.pendingItems() <= 1), "Produced minus consumed must stay within one-slot capacity");
    }

    @Test
    @Timeout(value = 5, unit = TimeUnit.SECONDS)
    void safety_mutualExclusionInvariant() throws Exception {
        RunResult<Integer> result = runScenario(List.of(100, 200, 300, 400, 500), 10, 20);

        assertFalse(result.samples().isEmpty(), "Snapshot monitor should capture runtime states");
        assertTrue(result.samples().stream().allMatch(BufferSnapshot::respectsSingleSlotInvariant), "All sampled states must satisfy the single-slot invariant");
        assertTrue(result.samples().stream().anyMatch(BufferSnapshot::full), "At least one full state should be observed");
        assertTrue(result.samples().stream().anyMatch(BufferSnapshot::empty), "At least one empty state should be observed");
    }

    @RepeatedTest(3)
    @Timeout(value = 5, unit = TimeUnit.SECONDS)
    void liveness_progress_eventuallyConsumed() throws Exception {
        RunResult<Integer> result = runScenario(List.of(7, 8, 9, 10, 11, 12), 5, 10);

        assertEquals(6, result.consumedItems().size(), "Consumer should eventually consume every item");
        assertTrue(result.snapshot().consumedCount() > 0, "System should make observable progress");
        assertEquals(0, result.snapshot().pendingItems(), "No item should remain pending after completion");
    }

    @Test
    @Timeout(value = 5, unit = TimeUnit.SECONDS)
    void liveness_gracefulTermination() throws Exception {
        SingleSlotBuffer<Integer> buffer = new SingleSlotBuffer<>();
        List<Integer> consumedItems = Collections.synchronizedList(new ArrayList<>());
        List<Integer> workload = List.of(1, 2, 3, 4);

        CountDownLatch started = new CountDownLatch(2);
        Thread producerThread = new Thread(wrapWithStartSignal(started, new Producer<>(buffer, workload, 0)), "producer");
        Thread consumerThread = new Thread(wrapWithStartSignal(started, new Consumer<>(buffer, workload.size(), consumedItems, 25)), "consumer");

        producerThread.start();
        consumerThread.start();

        assertTrue(started.await(1, TimeUnit.SECONDS), "Both threads should start");
        producerThread.join(2000);
        consumerThread.join(2000);

        assertFalse(producerThread.isAlive(), "Producer thread should terminate cleanly");
        assertFalse(consumerThread.isAlive(), "Consumer thread should terminate cleanly");
        assertEquals(workload, consumedItems, "Termination must happen after full handoff");
    }

    @Test
    @Timeout(value = 5, unit = TimeUnit.SECONDS)
    void integration_bufferEmptyAfterCompletion() throws Exception {
        RunResult<Integer> result = runScenario(List.of(21, 22, 23, 24, 25), 0, 10);

        assertTrue(result.snapshot().empty(), "Buffer should be empty after producer and consumer finish");
        assertEquals(0, result.snapshot().pendingItems(), "No pending item should remain in the single slot");
        assertNotEquals(0, result.snapshot().consumerWaitCount() + result.snapshot().producerWaitCount(), "At least one blocking interaction should be observed");
    }

    private RunResult<Integer> runScenario(List<Integer> items, long producerPauseMillis, long consumerPauseMillis) throws Exception {
        SingleSlotBuffer<Integer> buffer = new SingleSlotBuffer<>();
        List<Integer> consumedItems = Collections.synchronizedList(new ArrayList<>());
        List<BufferSnapshot> snapshots = Collections.synchronizedList(new ArrayList<>());

        Producer<Integer> producer = new Producer<>(buffer, items, producerPauseMillis);
        Consumer<Integer> consumer = new Consumer<>(buffer, items.size(), consumedItems, consumerPauseMillis);

        ExecutorService executor = Executors.newFixedThreadPool(3);
        AtomicBoolean monitorRunning = new AtomicBoolean(true);

        try {
            Future<?> monitorFuture = executor.submit(() -> {
                while (monitorRunning.get()) {
                    snapshots.add(buffer.snapshot());
                    try {
                        Thread.sleep(2);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        return;
                    }
                }
            });
            Future<?> producerFuture = executor.submit(producer);
            Future<?> consumerFuture = executor.submit(consumer);

            producerFuture.get(2, TimeUnit.SECONDS);
            consumerFuture.get(2, TimeUnit.SECONDS);
            monitorRunning.set(false);
            monitorFuture.get(1, TimeUnit.SECONDS);
            snapshots.add(buffer.snapshot());

            return new RunResult<>(List.copyOf(items), List.copyOf(consumedItems), List.copyOf(snapshots), buffer.snapshot());
        } finally {
            monitorRunning.set(false);
            executor.shutdownNow();
            executor.awaitTermination(1, TimeUnit.SECONDS);
        }
    }

    private Runnable wrapWithStartSignal(CountDownLatch started, Runnable delegate) {
        return () -> {
            started.countDown();
            delegate.run();
        };
    }

    private record RunResult<T>(
            List<T> producedItems,
            List<T> consumedItems,
            List<BufferSnapshot> samples,
            BufferSnapshot snapshot
    ) {
    }
}
