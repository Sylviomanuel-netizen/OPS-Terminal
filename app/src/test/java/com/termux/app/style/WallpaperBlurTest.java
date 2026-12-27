package com.termux.app.style;

import org.junit.Test;
import java.util.Arrays;
import static org.junit.Assert.*;

public class WallpaperBlurTest {
    @Test public void zeroLeavesAllPixelsUnchanged() {
        int[] original = {0xff000000, 0x80ff0000, 0x00123456, 0xffffffff};
        int[] copy = original.clone();
        assertTrue(WallpaperBlur.apply(copy, 2, 2, 0));
        assertArrayEquals(original, copy);
    }

    @Test public void solidColourSurvivesEvenAtEdges() {
        for (int w : new int[]{1, 5, 21}) {
            int[] pixels = new int[w * 3];
            Arrays.fill(pixels, 0x80774513);
            assertTrue(WallpaperBlur.apply(pixels, w, 3, 100));
            for (int pixel : pixels) assertEquals(0x80774513, pixel);
        }
    }

    @Test public void impulseSpreadsSymmetricallyOnBothAxes() {
        int[] pixels = new int[11 * 7];
        Arrays.fill(pixels, 0xff000000);
        int middle = 3 * 11 + 5;
        pixels[middle] = 0xffffffff;
        assertTrue(WallpaperBlur.apply(pixels, 11, 7, 100));
        assertEquals(28, pixels[middle] & 255);
        assertEquals(19, pixels[middle + 1] & 255);
        assertEquals(pixels[middle + 1], pixels[middle - 11]);
        assertEquals(pixels[middle - 1], pixels[middle + 11]);
        assertEquals(0xff000000, pixels[middle + 3]);
    }

    @Test public void transparentRedDoesNotTintOpaqueBlue() {
        int[] pixels = {0x00ff0000, 0xff0000ff, 0x00ff0000};
        assertTrue(WallpaperBlur.apply(pixels, 3, 1, 50));
        for (int p : pixels) assertEquals(0x000000ff, p & 0x00ffffff);
    }

    @Test public void previewStaysBounded() {
        assertEquals(1, WallpaperBlur.scaledEdge(1, 2048));
        assertEquals(768, WallpaperBlur.scaledEdge(2048, 2048));
        assertEquals(432, WallpaperBlur.scaledEdge(1080, 1920));
        assertEquals(32, WallpaperBlur.radius(100, 768));
        assertEquals(0, WallpaperBlur.radius(0, 768));
    }

    @Test public void interruptedPreviewCanBeDropped() {
        Thread.currentThread().interrupt();
        try {
            assertFalse(WallpaperBlur.apply(new int[16], 4, 4, 80));
        } finally {
            Thread.interrupted();
        }
    }
}
