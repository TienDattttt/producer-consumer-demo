package org.example.producerconsumer;

import java.util.List;

public final class Producer<T> implements Runnable {
    private final SingleSlotBuffer<T> buffer;
    private final List<T> itemsToProduce;
    private final long pauseMillis;

    public Producer(SingleSlotBuffer<T> buffer, List<T> itemsToProduce, long pauseMillis) {
        this.buffer = buffer;
        this.itemsToProduce = List.copyOf(itemsToProduce);
        this.pauseMillis = pauseMillis;
    }

    @Override
    public void run() {
        try {
            for (T item : itemsToProduce) {
                buffer.put(item);
                sleepIfNeeded();
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Producer interrupted before completion", e);
        }
    }

    private void sleepIfNeeded() throws InterruptedException {
        if (pauseMillis > 0) {
            Thread.sleep(pauseMillis);
        }
    }
}
