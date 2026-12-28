package com.saeedalizero.oryn;

import org.junit.Test;

import java.util.HashSet;
import java.util.Set;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;

public class WatchFaceCatalogTest {
    @Test
    public void catalogContainsAtLeastOneHundredFaces() {
        assertTrue(WatchFaceCatalog.FACE_COUNT >= 100);
    }

    @Test
    public void everyFaceHasAUniqueName() {
        Set<String> names = new HashSet<String>();
        for (int i = 0; i < WatchFaceCatalog.FACE_COUNT; i++) {
            names.add(WatchFaceCatalog.getFaceName(i));
        }
        assertEquals(WatchFaceCatalog.FACE_COUNT, names.size());
    }

    @Test
    public void everyLayoutAndPaletteCombinationIsCovered() {
        Set<String> combinations = new HashSet<String>();
        for (int i = 0; i < WatchFaceCatalog.FACE_COUNT; i++) {
            int layout = WatchFaceCatalog.getLayoutIndex(i);
            int palette = WatchFaceCatalog.getPaletteIndex(i);
            assertTrue(layout >= 0 && layout < WatchFaceCatalog.LAYOUT_COUNT);
            assertTrue(palette >= 0 && palette < WatchFaceCatalog.PALETTE_COUNT);
            combinations.add(layout + ":" + palette);
        }
        assertEquals(100, combinations.size());
    }

    @Test
    public void paletteAccentColorsAreNotAllTheSame() {
        Set<Integer> colors = new HashSet<Integer>();
        for (int i = 0; i < WatchFaceCatalog.PALETTE_COUNT; i++) {
            colors.add(WatchFaceCatalog.getAccentColor(i));
        }
        assertEquals(WatchFaceCatalog.PALETTE_COUNT, colors.size());
    }

    @Test
    public void originalFirstFourFacesKeepTheirLayoutOrder() {
        assertEquals(0, WatchFaceCatalog.getLayoutIndex(0));
        assertEquals(1, WatchFaceCatalog.getLayoutIndex(1));
        assertEquals(2, WatchFaceCatalog.getLayoutIndex(2));
        assertEquals(3, WatchFaceCatalog.getLayoutIndex(3));
        assertEquals(0, WatchFaceCatalog.getPaletteIndex(0));
        assertEquals(0, WatchFaceCatalog.getPaletteIndex(3));
        assertEquals(1, WatchFaceCatalog.getPaletteIndex(4));
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void rejectsNegativeFaceIndex() {
        WatchFaceCatalog.getFaceName(-1);
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void rejectsFaceIndexAfterCatalog() {
        WatchFaceCatalog.getFaceName(WatchFaceCatalog.FACE_COUNT);
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void rejectsInvalidPaletteIndex() {
        WatchFaceCatalog.getAccentColor(WatchFaceCatalog.PALETTE_COUNT);
    }
}
