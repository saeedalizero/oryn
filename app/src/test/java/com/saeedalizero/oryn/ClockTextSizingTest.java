package com.saeedalizero.oryn;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class ClockTextSizingTest {
    private static final float DELTA = 0.001f;

    @Test
    public void keepsPreferredSizeWhenTextFits() {
        assertEquals(40f,
                ClockTextSizing.fittedTextSize(40f, 180f, 200f, 12f), DELTA);
    }

    @Test
    public void scalesTextProportionallyWhenItOverflows() {
        assertEquals(30f,
                ClockTextSizing.fittedTextSize(40f, 200f, 150f, 12f), DELTA);
    }

    @Test
    public void preservesMinimumReadableSizeWhenTextIsVeryLong() {
        assertEquals(12f,
                ClockTextSizing.fittedTextSize(40f, 400f, 50f, 12f), DELTA);
    }

    @Test
    public void minimumSizeCannotIncreasePreferredSize() {
        assertEquals(20f,
                ClockTextSizing.fittedTextSize(20f, 300f, 100f, 30f), DELTA);
    }

    @Test
    public void zeroAvailableWidthKeepsPreferredSizeForSafeFallback() {
        assertEquals(24f,
                ClockTextSizing.fittedTextSize(24f, 120f, 0f, 10f), DELTA);
    }

    @Test
    public void invalidMeasurementDoesNotCreateNegativeTextSize() {
        assertEquals(0f,
                ClockTextSizing.fittedTextSize(-12f, 80f, 100f, 10f), DELTA);
    }
}
