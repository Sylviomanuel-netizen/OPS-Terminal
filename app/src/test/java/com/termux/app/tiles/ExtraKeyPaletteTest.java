package com.termux.app.tiles;

import org.junit.Test;
import static org.junit.Assert.*;

public class ExtraKeyPaletteTest {
    @Test public void readableColorsForDarkAndBrightAccents() {
        for (int color : new int[]{0xff000000,0xff000080,0xffa00000,0xff339900,0xff58f5d5,0xffffffff}) {
            int c=ExtraKeyPalette.readableAccent(color);
            assertEquals(255,c>>>24);
            assertTrue(WallpaperPalette.luminance((c>>>16)&255,(c>>>8)&255,c&255)>=0.50);
        }
    }
    @Test public void alreadyBrightColorIsUnchanged() {
        assertEquals(0xff58f5d5, ExtraKeyPalette.readableAccent(0xff58f5d5));
    }
}
