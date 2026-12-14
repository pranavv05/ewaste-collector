package com.ewaste.collector.util;

/**
 * Life-cycle of a pickup request:
 * Pending -> Scheduled -> Out for Pickup -> Collected. A request can be
 * cancelled while it is Pending or Scheduled.
 */
public final class StatusFlow {

    public static final String PENDING = "Pending";
    public static final String SCHEDULED = "Scheduled";
    public static final String OUT_FOR_PICKUP = "Out for Pickup";
    public static final String COLLECTED = "Collected";
    public static final String CANCELLED = "Cancelled";

    /** Stages shown on the tracker, in order. */
    public static final String[] STAGES = {PENDING, SCHEDULED, OUT_FOR_PICKUP, COLLECTED};

    private StatusFlow() {
    }

    /** The next status in the flow, or null if there is none (Collected / Cancelled / unknown). */
    public static String next(String current) {
        if (current == null) {
            return null;
        }
        for (int i = 0; i < STAGES.length - 1; i++) {
            if (STAGES[i].equals(current)) {
                return STAGES[i + 1];
            }
        }
        return null;
    }

    public static boolean canCancel(String current) {
        return PENDING.equals(current) || SCHEDULED.equals(current);
    }

    /** Index of the status in {@link #STAGES}, or -1 for Cancelled / unknown. */
    public static int stageIndex(String current) {
        for (int i = 0; i < STAGES.length; i++) {
            if (STAGES[i].equals(current)) {
                return i;
            }
        }
        return -1;
    }

    public static boolean isFinished(String current) {
        return COLLECTED.equals(current) || CANCELLED.equals(current);
    }
}
