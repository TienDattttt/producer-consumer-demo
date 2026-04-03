package org.example.producerconsumer;

import java.util.ArrayList;
import java.util.List;

public final class ProducerConsumerDemo {
    private ProducerConsumerDemo() {
    }

    public static void main(String[] args) throws InterruptedException {
        SingleSlotBuffer<String> buffer = new SingleSlotBuffer<>();
        List<String> plannedItems = List.of("item-1", "item-2", "item-3", "item-4", "item-5");
        List<String> consumedItems = new ArrayList<>();

        Thread producerThread = new Thread(new Producer<>(buffer, plannedItems, 25), "producer-thread");
        Thread consumerThread = new Thread(new Consumer<>(buffer, plannedItems.size(), consumedItems, 40), "consumer-thread");

        System.out.println("=== Producer Consumer Demo (single-slot) ===");
        System.out.println("Planned items: " + plannedItems);

        producerThread.start();
        consumerThread.start();

        producerThread.join();
        consumerThread.join();

        BufferSnapshot snapshot = buffer.snapshot();

        System.out.println("Consumed items: " + consumedItems);
        System.out.println("Buffer empty: " + snapshot.empty());
        System.out.println("Produced count: " + snapshot.producedCount());
        System.out.println("Consumed count: " + snapshot.consumedCount());
        System.out.println("Producer waits: " + snapshot.producerWaitCount());
        System.out.println("Consumer waits: " + snapshot.consumerWaitCount());
        System.out.println("Invariant holds: " + snapshot.respectsSingleSlotInvariant());
    }
}
