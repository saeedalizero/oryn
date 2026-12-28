package com.saeedalizero.oryn;

import org.junit.Test;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class ClockGestureHelperTest {
    private static final float MIN_DISTANCE = 96f;
    private static final float MIN_VELOCITY = 150f;

    @Test
    public void acceptsAValidLeftSwipe() {
        assertTrue(ClockGestureHelper.isHorizontalFling(
                -180f, 12f, -420f, MIN_DISTANCE, MIN_VELOCITY));
    }

    @Test
    public void acceptsAValidRightSwipe() {
        assertTrue(ClockGestureHelper.isHorizontalFling(
                180f, -12f, 420f, MIN_DISTANCE, MIN_VELOCITY));
    }

    @Test
    public void rejectsMostlyVerticalGestures() {
        assertFalse(ClockGestureHelper.isHorizontalFling(
                100f, 180f, 420f, MIN_DISTANCE, MIN_VELOCITY));
    }

    @Test
    public void rejectsShortGesturesEvenWhenFast() {
        assertFalse(ClockGestureHelper.isHorizontalFling(
                40f, 2f, 900f, MIN_DISTANCE, MIN_VELOCITY));
    }

    @Test
    public void rejectsSlowGesturesEvenWhenLong() {
        assertFalse(ClockGestureHelper.isHorizontalFling(
                180f, 2f, 70f, MIN_DISTANCE, MIN_VELOCITY));
    }

    @Test
    public void rejectsAnExactVerticalTie() {
        assertFalse(ClockGestureHelper.isHorizontalFling(
                180f, -180f, 420f, MIN_DISTANCE, MIN_VELOCITY));
    }
}
