package com.termux.app.tiles;

/** Keeps themed labels legible on the dark extra-key surface. */
final class ExtraKeyPalette {
    private ExtraKeyPalette() {}

    static int readableAccent(int color) {
        int r=(color>>>16)&255, g=(color>>>8)&255, b=color&255;
        for (int i=0; i<32 && WallpaperPalette.luminance(r,g,b)<0.35; i++) {
            r=Math.min(255,r+Math.max(1,(255-r)/10));
            g=Math.min(255,g+Math.max(1,(255-g)/10));
            b=Math.min(255,b+Math.max(1,(255-b)/10));
        }
        return 0xff000000 | (r<<16) | (g<<8) | b;
    }
}
