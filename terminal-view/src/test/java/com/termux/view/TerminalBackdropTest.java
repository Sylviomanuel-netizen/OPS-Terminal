package com.termux.view;

import org.junit.Test;
import static org.junit.Assert.*;

public class TerminalBackdropTest {
    @Test public void tileIsStableAndNeutral() {
        int[] pixels = TerminalBackdrop.noise(128);
        assertEquals(128 * 128, pixels.length);
        assertArrayEquals(pixels, TerminalBackdrop.noise(128));
        int total = 0;
        for (int pixel : pixels) {
            int value = pixel & 255;
            assertEquals(0xff000000 | value * 0x010101, pixel);
            total += value;
        }
        assertEquals(127.5, (double) total / pixels.length, 2.0);
    }
}
