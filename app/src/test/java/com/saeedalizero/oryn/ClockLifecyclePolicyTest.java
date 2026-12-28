package com.saeedalizero.oryn;

import org.junit.Test;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class ClockLifecyclePolicyTest {
    @Test
    public void schedulesTickerWhenAttachedAndVisible() {
        assertTrue(ClockLifecyclePolicy.shouldScheduleMinuteTicker(true, true));
    }

    @Test
    public void stopsTickerWhenViewIsDetached() {
        assertFalse(ClockLifecyclePolicy.shouldScheduleMinuteTicker(false, true));
    }

    @Test
    public void stopsTickerWhenWindowIsHidden() {
        assertFalse(ClockLifecyclePolicy.shouldScheduleMinuteTicker(true, false));
    }

    @Test
    public void stopsTickerWhenDetachedAndHidden() {
        assertFalse(ClockLifecyclePolicy.shouldScheduleMinuteTicker(false, false));
    }
}
