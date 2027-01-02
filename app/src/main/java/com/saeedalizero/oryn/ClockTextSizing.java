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
     *
     * Non-finite values are treated as invalid measurements so NaN or infinity never reaches
     * a Canvas or TextView text-size API.
     */
    public static float fittedTextSize(float preferredSize, float measuredWidth,
                                       float availableWidth, float minimumSize) {
        if (!isFinite(preferredSize)) {
            return 0f;
        }

        float safePreferredSize = Math.max(0f, preferredSize);
        if (safePreferredSize <= 0f) {
            return safePreferredSize;
        }

        if (!isFinite(measuredWidth) || !isFinite(availableWidth)
                || measuredWidth <= 0f || availableWidth <= 0f) {
            return safePreferredSize;
        }
        if (measuredWidth <= availableWidth) {
            return safePreferredSize;
        }

        float safeMinimum = isFinite(minimumSize)
                ? Math.min(safePreferredSize, Math.max(0f, minimumSize))
                : 0f;
        // Divide first: measuredWidth is greater than availableWidth here, so the ratio is
        // bounded by 1 and cannot overflow an otherwise valid preferred text size.
        float scaledSize = safePreferredSize * (availableWidth / measuredWidth);
        return Math.max(safeMinimum, Math.min(safePreferredSize, scaledSize));
    }

    private static boolean isFinite(float value) {
        return !Float.isNaN(value) && !Float.isInfinite(value);
    }
}
