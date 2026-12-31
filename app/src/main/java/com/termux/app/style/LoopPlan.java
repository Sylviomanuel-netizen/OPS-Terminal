package com.termux.app.style;

import java.io.IOException;

/** Budget for immutable, sampled frames. Compressed frames stay in memory. Decode on a worker. */
final class LoopPlan {
    static final int LIMIT = 64 * 1024 * 1024;
    static final int MAX_MS = 15000;
    final int width, height, count, duration, budget;

    LoopPlan(int w, int h, int ms, long heap) throws IOException {
        if (w < 2 || h < 2 || w > 2048 || h > 2048 || (long)w*h > 2100000 ||
            ms < 200 || ms > MAX_MS) throw new IOException("Invalid size or duration");
        duration = ms;
        count = Math.max(2, ms / 100);
        budget = (int)Math.min(36L << 20, heap / 5);
        double scale = Math.min(1d, Math.min(1920d / Math.max(w,h),
            Math.sqrt(Math.min(2073600d,heap/48d) / ((double)w*h))));
        width = ((int)(w*scale)) & ~1;
        height = ((int)(h*scale)) & ~1;
        if (width < 2 || height < 2) throw new IOException("Invalid aspect ratio");
    }

    int time(int i) { return i * duration / count; }
    static int index(long elapsed, int duration, int count) {
        return (int)((elapsed % duration) * count / duration);
    }
}
