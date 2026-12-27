package com.termux.app.style;

/** Two separable box passes on a bounded preview. Operates on a private pixel array. */
final class WallpaperBlur {
    static final int MAX_EDGE = 768;

    static int scaledEdge(int edge, int longest) {
        return longest <= MAX_EDGE ? edge : Math.max(1, Math.round(edge * (float) MAX_EDGE / longest));
    }

    static int radius(int percent, int longest) {
        if (percent <= 0) return 0;
        return Math.max(1, Math.round(Math.min(100, percent) * Math.min(longest, MAX_EDGE) / 2400f));
    }

    static boolean apply(int[] pixels, int width, int height, int percent) {
        if (width < 1 || height < 1 || width > MAX_EDGE || height > MAX_EDGE ||
            pixels.length != width * height) throw new IllegalArgumentException("Invalid wallpaper dimensions");
        int radius = radius(percent, Math.max(width, height));
        if (radius == 0) return true;
        int[] scratch = new int[pixels.length];
        for (int pass = 0; pass < 2; pass++) {
            if (!rows(pixels, scratch, width, height, radius) ||
                !rows(scratch, pixels, height, width, radius)) return false;
        }
        return true;
    }

    // Write transposed pixels so both axes use the same running sum. Weight colours by alpha
    // to keep hidden RGB in transparent PNGs from leaking into neighbouring pixels.
    private static boolean rows(int[] src, int[] dst, int w, int h, int radius) {
        int count = 2 * radius + 1;
        for (int y = 0; y < h; y++) {
            if (Thread.currentThread().isInterrupted()) return false;
            int base = y * w;
            int a = 0, r = 0, g = 0, b = 0;
            for (int x = -radius; x < w + radius; x++) {
                int p = src[base + Math.max(0, Math.min(w - 1, x))];
                int alpha = p >>> 24;
                a += alpha;
                r += ((p >>> 16) & 255) * alpha;
                g += ((p >>> 8) & 255) * alpha;
                b += (p & 255) * alpha;
                if (x < radius) continue;
                int half = a / 2;
                dst[(x - radius) * h + y] = a == 0 ? 0 :
                    ((a + radius) / count << 24) | ((r + half) / a << 16) |
                    ((g + half) / a << 8) | ((b + half) / a);
                p = src[base + Math.max(0, x - 2 * radius)];
                alpha = p >>> 24;
                a -= alpha;
                r -= ((p >>> 16) & 255) * alpha;
                g -= ((p >>> 8) & 255) * alpha;
                b -= (p & 255) * alpha;
            }
        }
        return true;
    }
}
