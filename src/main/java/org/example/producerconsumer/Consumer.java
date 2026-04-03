package org.example.producerconsumer;

import java.util.List;

public final class Consumer<T> implements Runnable {
    private final SingleSlotBuffer<T> buffer;
    private final int itemsToConsume;
    private final List<T> consumedSink;
    private final long pauseMillis;

    public Consumer(SingleSlotBuffer<T> buffer, int itemsToConsume, List<T> consumedSink, long pauseMillis) {
        this.buffer = buffer;
        this.itemsToConsume = itemsToConsume;
        this.consumedSink = consumedSink;
        this.pauseMillis = pauseMillis;
    }

    @Override
    public void run() {
        try {
            for (int i = 0; i < itemsToConsume; i++) {
                consumedSink.add(buffer.take());
                sleepIfNeeded();
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Consumer interrupted before completion", e);
        }
    }

    private void sleepIfNeeded() throws InterruptedException {
        if (pauseMillis > 0) {
            Thread.sleep(pauseMillis);
        }
    }
}
