package org.example.producerconsumer;

import java.util.Objects;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.ReentrantLock;

public final class SingleSlotBuffer<T> {
    private final ReentrantLock lock = new ReentrantLock(true);
    private final Condition notFull = lock.newCondition();
    private final Condition notEmpty = lock.newCondition();

    private T slot;
    private boolean empty = true;
    private long producedCount;
    private long consumedCount;
    private long producerWaitCount;
    private long consumerWaitCount;
    private int occupancy;
    private int maxObservedOccupancy;

    public void put(T value) throws InterruptedException {
        Objects.requireNonNull(value, "SingleSlotBuffer does not accept null values");

        lock.lockInterruptibly();
        try {
            while (!empty) {
                producerWaitCount++;
                notFull.await();
            }

            slot = value;
            empty = false;
            occupancy = 1;
            producedCount++;
            maxObservedOccupancy = Math.max(maxObservedOccupancy, occupancy);
            notEmpty.signal();
        } finally {
            lock.unlock();
        }
    }

    public T take() throws InterruptedException {
        lock.lockInterruptibly();
        try {
            while (empty) {
                consumerWaitCount++;
                notEmpty.await();
            }

            T value = slot;
            slot = null;
            empty = true;
            occupancy = 0;
            consumedCount++;
            notFull.signal();
            return value;
        } finally {
            lock.unlock();
        }
    }

    public boolean isEmpty() {
        lock.lock();
        try {
            return empty;
        } finally {
            lock.unlock();
        }
    }

    public boolean isFull() {
        lock.lock();
        try {
            return !empty;
        } finally {
            lock.unlock();
        }
    }

    public BufferSnapshot snapshot() {
        lock.lock();
        try {
            return new BufferSnapshot(
                    empty,
                    !empty,
                    producedCount,
                    consumedCount,
                    producerWaitCount,
                    consumerWaitCount,
                    occupancy,
                    maxObservedOccupancy
            );
        } finally {
            lock.unlock();
        }
    }
}
