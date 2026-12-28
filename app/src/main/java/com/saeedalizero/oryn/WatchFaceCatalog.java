package com.saeedalizero.oryn;

/**
 * Stable, deterministic catalog of 100 built-in clock faces.
 *
 * The first four palettes preserve ORYN's original themes. Additional palettes
 * expand the visual collection while the four proven layout families remain
 * available on legacy Android devices.
 */
public final class WatchFaceCatalog {
    public static final int LAYOUT_COUNT = 4;
    public static final int PALETTE_COUNT = 25;
    public static final int FACE_COUNT = LAYOUT_COUNT * PALETTE_COUNT;

    private static final String[] LAYOUT_NAMES = {
            "Classic Digital", "Stacked Digital", "Analog", "Split Digital"
    };

    private static final String[] PALETTE_NAMES = {
            "Midnight", "Warm Paper", "Amethyst", "Monochrome",
            "Ocean", "Glacier", "Sapphire", "Twilight", "Lavender",
            "Rose", "Coral", "Ember", "Copper", "Amber", "Golden Hour",
            "Lime", "Meadow", "Emerald", "Mint", "Aqua",
            "Arctic", "Steel", "Graphite", "Berry", "Aurora"
    };

    // Accent colors for the 25 curated palettes. The first four match the
    // original ORYN themes; remaining entries add distinct, high-contrast hues.
    private static final int[] ACCENTS = {
            0xFFAFC8FF, 0xFFAD563D, 0xFFD3B7FF, 0xFF9CE7D4,
            0xFF68C7E8, 0xFF8BD8F2, 0xFF789CFF, 0xFF8D8CFF,
            0xFFC4A1FF, 0xFFFF91B5, 0xFFFF8A76, 0xFFFF765E,
            0xFFD58B62, 0xFFFFB84D, 0xFFFFD166, 0xFFB7D66B,
            0xFF91C978, 0xFF56C99A, 0xFF83DCC0, 0xFF5FD6D0,
            0xFF9ED7E8, 0xFFA8B9C8, 0xFFB8BEC8, 0xFFE58AB8,
            0xFF86E0C2
    };

    private WatchFaceCatalog() {
        // Utility class.
    }

    public static int getLayoutIndex(int faceIndex) {
        checkIndex(faceIndex);
        return faceIndex % LAYOUT_COUNT;
    }

    public static int getPaletteIndex(int faceIndex) {
        checkIndex(faceIndex);
        return faceIndex / LAYOUT_COUNT;
    }

    public static String getFaceName(int faceIndex) {
        checkIndex(faceIndex);
        return LAYOUT_NAMES[getLayoutIndex(faceIndex)] + " · "
                + PALETTE_NAMES[getPaletteIndex(faceIndex)];
    }

    public static int getAccentColor(int paletteIndex) {
        if (paletteIndex < 0 || paletteIndex >= PALETTE_COUNT) {
            throw new IndexOutOfBoundsException("Invalid palette index: " + paletteIndex);
        }
        return ACCENTS[paletteIndex];
    }

    private static void checkIndex(int faceIndex) {
        if (faceIndex < 0 || faceIndex >= FACE_COUNT) {
            throw new IndexOutOfBoundsException("Invalid watch face index: " + faceIndex);
        }
    }
}
