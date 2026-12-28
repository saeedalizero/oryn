package com.saeedalizero.oryn;

/** Small, platform-independent rules for the clock view's minute ticker lifecycle. */
public final class ClockLifecyclePolicy {
    private ClockLifecyclePolicy() {
        // Utility class.
    }

    /** The minute ticker may run only while the view is attached and its window is visible. */
    public static boolean shouldScheduleMinuteTicker(boolean attached, boolean windowVisible) {
        return attached && windowVisible;
    }
}
