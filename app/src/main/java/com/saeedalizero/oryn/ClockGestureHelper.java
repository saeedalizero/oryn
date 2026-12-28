package com.saeedalizero.oryn;

/** Density-independent policy for deciding whether a gesture is a deliberate horizontal swipe. */
public final class ClockGestureHelper {
    private ClockGestureHelper() {
        // Utility class.
    }

    public static boolean isHorizontalFling(float distanceX, float distanceY,
                                            float velocityX, float minimumDistance,
                                            float minimumVelocity) {
        return Math.abs(distanceX) >= minimumDistance
                && Math.abs(distanceX) > Math.abs(distanceY)
                && Math.abs(velocityX) >= minimumVelocity;
    }
}
