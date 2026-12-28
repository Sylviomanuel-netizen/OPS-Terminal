package com.termux.app.tiles;

import java.util.List;

/** Geometry in pixels. All pages use the same capacity until the viewport changes. */
final class TilePlan {
    static final int STACK = 0, COLUMNS = 1, MASTER = 2, DWINDLE = 3, FLOAT = 4;
    static final int[] CAPACITY = {2, 2, 3, 4, 2};
    static final class Box {
        final int x, y, w, h;
        Box(int x, int y, int w, int h) {
            this.x = x; this.y = y; this.w = w; this.h = h;
        }
        int right() { return x + w; }
        int bottom() { return y + h; }
    }

    final Box[] boxes;
    final int start, page, pages, active, capacity;
    final boolean floating, columns;

    private TilePlan(Box[] boxes, int start, int focus, int count, int capacity,
                     boolean floating, boolean columns) {
        this.boxes = boxes;
        this.start = start;
        this.capacity = capacity;
        this.active = focus - start;
        this.page = focus / capacity;
        this.pages = (count + capacity - 1) / capacity;
        this.floating = floating;
        this.columns = columns;
    }

    static int clamp(int value, int lo, int hi) { return Math.max(lo, Math.min(value, hi)); }

    static <T> void sync(List<T> slots, List<T> live) {
        slots.retainAll(live);
        for (T item : live) if (!slots.contains(item)) slots.add(item);
    }

    int nextPage(int step) {
        return ((page + step + pages) % pages) * capacity;
    }

    static TilePlan make(int width, int height, int count, int focus, int mode,
                         boolean zoom, int gap, int minWidth, int minHeight,
                         int split, int floatX, int floatY, int floatSize) {
        if (focus < 0 || focus >= count || width < 1 || height < 1) throw new IllegalArgumentException();
        boolean cols = mode == COLUMNS || (mode != STACK && width >= height);
        int pad = Math.max(0, Math.min(gap, Math.min((width-minWidth)/2, (height-minHeight)/2)));
        Box area = new Box(pad, pad, width - 2 * pad, height - 2 * pad);
        for (int cap = zoom ? 1 : Math.min(CAPACITY[mode], count); cap > 1; cap--) {
            Box[] full = divide(area, cap, mode, cols, gap, split, floatX, floatY, floatSize, minWidth, minHeight);
            if (full == null) continue;
            int start = focus / cap * cap, visible = Math.min(count - start, cap);
            Box[] shown = visible == cap ? full :
                divide(area, visible, mode, cols, gap, split, floatX, floatY, floatSize, minWidth, minHeight);
            return new TilePlan(shown, start, focus, count, cap, mode == FLOAT && visible > 1, cols);
        }
        return new TilePlan(new Box[]{area}, focus, focus, count, 1, false, cols);
    }

    private static Box[] divide(Box area, int n, int mode, boolean cols, int gap, int split,
                                int fx, int fy, int size, int mw, int mh) {
        if (n == 1) return new Box[]{area};
        if (mode == FLOAT) {
            int w = Math.max(mw, area.w * size / 100);
            int h = Math.max(mh, area.h * size / 100);
            if (w > area.w * 9 / 10 || h > area.h * 9 / 10) return null;
            return new Box[]{area, new Box(area.x + (area.w - w) * fx / 100,
                area.y + (area.h - h) * fy / 100, w, h)};
        }
        Box[] result = new Box[n];
        Box rest = area;
        for (int i = 0; i < n - 1; i++) {
            boolean across = i == 0 ? cols : mode == MASTER ? !cols : (i % 2 == 0) == cols;
            int available = (across ? rest.w : rest.h) - gap;
            int min = across ? mw : mh;
            if (available < min * 2) return null;
            int span = clamp(available * (i == 0 ? split : 50) / 100, min, available - min);
            if (across) {
                result[i] = new Box(rest.x, rest.y, span, rest.h);
                rest = new Box(rest.x + span + gap, rest.y, available - span, rest.h);
            } else {
                result[i] = new Box(rest.x, rest.y, rest.w, span);
                rest = new Box(rest.x, rest.y + span + gap, rest.w, available - span);
            }
        }
        result[n - 1] = rest;
        for (Box b : result) if (b.w < mw || b.h < mh) return null;
        return result;
    }
}
