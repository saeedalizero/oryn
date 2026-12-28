package com.saeedalizero.oryn;

/** Pure sizing policy for keeping clock labels inside their available layout bounds. */
public final class ClockTextSizing {
    private ClockTextSizing() {
        // Utility class.
    }

    /**
     * Returns a reduced text size when measured text is wider than its available width.
     * The minimum size is a readability floor; callers may still need to handle extremely
     * narrow layouts where that floor cannot fit.
     */
    public static float fittedTextSize(float preferredSize, float measuredWidth,
                                       float availableWidth, float minimumSize) {
        if (preferredSize <= 0f || measuredWidth <= 0f || availableWidth <= 0f) {
            return Math.max(0f, preferredSize);
        }
        if (measuredWidth <= availableWidth) {
            return preferredSize;
        }

        float safeMinimum = Math.min(preferredSize, Math.max(0f, minimumSize));
        float scaledSize = preferredSize * availableWidth / measuredWidth;
        return Math.max(safeMinimum, Math.min(preferredSize, scaledSize));
    }
}
