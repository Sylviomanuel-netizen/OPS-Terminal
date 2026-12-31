package com.termux.app.tiles;

import org.junit.Test;
import static org.junit.Assert.*;

public class WallpaperPaletteTest {
    @Test public void samplesDominantChromaticColors() {
        int[] red=WallpaperPalette.fromPixels(new int[]{0xffcc1010,0xffdd1717,0xff101010});
        int[] blue=WallpaperPalette.fromPixels(new int[]{0xff1030dd,0xff1533cc,0xff000000});
        assertTrue(((red[0]>>16)&255)>(red[0]&255));
        assertTrue((blue[0]&255)>((blue[0]>>16)&255));
        assertNotEquals(red[0],blue[0]);
    }
    @Test public void neutralAndTransparentImagesHaveSafeFallback() {
        assertArrayEquals(WallpaperPalette.fromPixels(null),
            WallpaperPalette.fromPixels(new int[]{0xff000000,0xffeeeeee,0x00ff0000}));
    }
    @Test public void darkSaturatedColorsRemainLegible() {
        for (int color : new int[]{0xff0808ca,0xffaf0808,0xff117522}) {
            int[] p=WallpaperPalette.fromPixels(new int[]{color});
            int c=p[0], b=p[1];
            double fg=WallpaperPalette.luminance((c>>>16)&255,(c>>>8)&255,c&255);
            double bg=WallpaperPalette.luminance((b>>>16)&255,(b>>>8)&255,b&255);
            assertTrue((fg+0.05)/(bg+0.05)>=4.5);
        }
    }
    @Test public void surfaceRemainsDarkAndOutputIsOpaque() {
        int[] p=WallpaperPalette.fromPixels(new int[]{0xff21e1b0});
        assertEquals(255,p[0]>>>24);
        assertEquals(255,p[1]>>>24);
        assertTrue(((p[1]>>>16)&255)<=21);
        assertTrue(((p[1]>>>8)&255)<=21);
        assertTrue((p[1]&255)<=21);
    }
}
