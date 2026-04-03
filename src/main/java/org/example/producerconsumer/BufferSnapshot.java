package org.example.producerconsumer;

public record BufferSnapshot(
        boolean empty,
        boolean full,
        long producedCount,
        long consumedCount,
        long producerWaitCount,
        long consumerWaitCount,
        int occupancy,
        int maxObservedOccupancy
) {
    public long pendingItems() {
        return producedCount - consumedCount;
    }

    public boolean respectsSingleSlotInvariant() {
        return empty != full
                && occupancy >= 0
                && occupancy <= 1
                && producedCount >= consumedCount
                && pendingItems() == occupancy
                && (empty ? occupancy == 0 : occupancy == 1);
    }
}
