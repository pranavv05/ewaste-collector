package com.ewaste.collector;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import com.ewaste.collector.util.StatusFlow;

import org.junit.Test;

public class StatusFlowTest {

    @Test
    public void ut13_nextFollowsLifecycle() {
        assertEquals(StatusFlow.SCHEDULED, StatusFlow.next(StatusFlow.PENDING));
        assertEquals(StatusFlow.OUT_FOR_PICKUP, StatusFlow.next(StatusFlow.SCHEDULED));
        assertEquals(StatusFlow.COLLECTED, StatusFlow.next(StatusFlow.OUT_FOR_PICKUP));
    }

    @Test
    public void ut14_noNextAfterCollectedCancelledOrUnknown() {
        assertNull(StatusFlow.next(StatusFlow.COLLECTED));
        assertNull(StatusFlow.next(StatusFlow.CANCELLED));
        assertNull(StatusFlow.next("Bogus"));
        assertNull(StatusFlow.next(null));
    }

    @Test
    public void ut15_cancelOnlyWhilePendingOrScheduled() {
        assertTrue(StatusFlow.canCancel(StatusFlow.PENDING));
        assertTrue(StatusFlow.canCancel(StatusFlow.SCHEDULED));
        assertFalse(StatusFlow.canCancel(StatusFlow.OUT_FOR_PICKUP));
        assertFalse(StatusFlow.canCancel(StatusFlow.COLLECTED));
        assertFalse(StatusFlow.canCancel(StatusFlow.CANCELLED));
    }

    @Test
    public void ut16_stageIndexAndFinished() {
        assertEquals(0, StatusFlow.stageIndex(StatusFlow.PENDING));
        assertEquals(3, StatusFlow.stageIndex(StatusFlow.COLLECTED));
        assertEquals(-1, StatusFlow.stageIndex(StatusFlow.CANCELLED));
        assertTrue(StatusFlow.isFinished(StatusFlow.COLLECTED));
        assertTrue(StatusFlow.isFinished(StatusFlow.CANCELLED));
        assertFalse(StatusFlow.isFinished(StatusFlow.PENDING));
    }
}
