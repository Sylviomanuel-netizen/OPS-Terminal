package com.termux.app.tiles;

/** Deterministic bounded sampling of a wallpaper into readable dark workspace colors. */
final class WallpaperPalette {
    private WallpaperPalette() {}

    private static double channel(int value) {
        double s = value / 255.0;
        return s <= 0.04045 ? s / 12.92 : Math.pow((s + 0.055) / 1.055, 2.4);
    }

    static double luminance(int r, int g, int b) {
        return 0.2126 * channel(r) + 0.7152 * channel(g) + 0.0722 * channel(b);
    }

    static int[] fromPixels(int[] pixels) {
        if (pixels == null || pixels.length == 0) return new int[]{0xffdedede, 0xff111111};
        long[] weight = new long[512], rs = new long[512], gs = new long[512], bs = new long[512];
        for (int color : pixels) {
            if ((color >>> 24) < 128) continue;
            int r = (color >>> 16) & 255, g = (color >>> 8) & 255, b = color & 255;
            int max = Math.max(r, Math.max(g,b)), min = Math.min(r, Math.min(g,b));
            int saturation = max - min;
            if (max < 40 || saturation < 24) continue;
            int bucket = ((r >> 5) << 6) | ((g >> 5) << 3) | (b >> 5);
            int w = saturation;
            weight[bucket] += w;
            rs[bucket] += (long)r * w;
            gs[bucket] += (long)g * w;
            bs[bucket] += (long)b * w;
        }
        int best = 0;
        for (int i=1; i<weight.length; i++) if (weight[i]>weight[best]) best=i;
        if (weight[best]==0) return new int[]{0xffdedede, 0xff111111};
        int r=(int)(rs[best]/weight[best]), g=(int)(gs[best]/weight[best]), b=(int)(bs[best]/weight[best]);
        int max=Math.max(r, Math.max(g,b));
        // Lifting all channels retains the sampled hue and leaves controls visible.
        int boost=Math.max(0, 200-max);
        r=Math.min(255,r+boost); g=Math.min(255,g+boost); b=Math.min(255,b+boost);
        // Lift dark saturated colors, including blue, for legibility on the dark surface.
        for (int i=0; i<24 && luminance(r,g,b)<0.28; i++) {
            r += Math.max(1, (255-r)/10);
            g += Math.max(1, (255-g)/10);
            b += Math.max(1, (255-b)/10);
            r=Math.min(255,r); g=Math.min(255,g); b=Math.min(255,b);
        }
        int accent=0xff000000 | (r<<16) | (g<<8) | b;
        int surface=0xff000000 | ((r/12)<<16) | ((g/12)<<8) | (b/12);
        return new int[]{accent,surface};
    }
}
