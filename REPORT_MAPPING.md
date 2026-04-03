# Report Mapping

Map the Java tests to the thesis terminology as follows:

## mutual_exclusion

- `safety_mutualExclusionInvariant`
- Meaning: sampled runtime states always satisfy the one-slot invariant `producedCount - consumedCount = occupancy`, with `occupancy` only in `{0, 1}` and `empty/full` remaining complementary.

## producer_no_overwrite

- `safety_noOverwrite_singleSlotIntegrity`
- Meaning: producer cannot overwrite an item already occupying the only slot; the producer blocks while full and the maximum observed occupancy stays at `1`.

## no_data_loss

- `safety_noDataLoss`
- Meaning: every produced item is consumed exactly once, in order, with produced and consumed sequences identical.

## non_starvation / progress

- `liveness_progress_eventuallyConsumed`
- Meaning: with one producer and one consumer, each produced item is eventually taken by the consumer and the run always makes forward progress.

## deadlock_free / graceful_termination

- `liveness_gracefulTermination`
- Meaning: both worker threads finish after the finite workload is handed off, so the implementation terminates without hanging.

## integration empty-after-completion

- `integration_bufferEmptyAfterCompletion`
- Meaning: after the scenario completes, the buffer returns to the `empty` state and no pending item remains in the slot.
