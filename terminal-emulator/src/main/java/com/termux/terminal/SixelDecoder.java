package com.termux.terminal;

import java.util.Arrays;

/**
 * Bounded streaming decoder for the Sixel DCS payload (VT330/VT340).
 * Integrated following the Termux bitmap/Sixel implementation in 3b270134.
 * No Android dependency: the protocol and raster can be tested on the JVM.
 */
final class SixelDecoder {
    static final int MAX_DIMENSION = 4096;
    static final int MAX_PIXELS = 4 * 1024 * 1024;
    private static final int MAX_INPUT = 16 * 1024 * 1024;
    private static final long MAX_WORK = 48L * 1024 * 1024;
    private static final int[] INITIAL_COLORS = {
        0xFF000000, 0xFF3333CC, 0xFFCC2323, 0xFF33CC33,
        0xFFCC33CC, 0xFF33CCCC, 0xFFCCCC33, 0xFF777777,
        0xFF444444, 0xFF565699, 0xFF994444, 0xFF569956,
        0xFF995699, 0xFF569999, 0xFF999956, 0xFFCCCCCC
    };
    static final class Image {
        final int width, height, stride;
        final int[] pixels;
        Image(int width, int height, int stride, int[] pixels) {
            this.width = width; this.height = height; this.stride = stride; this.pixels = pixels;
        }
    }
    private final int[] colors = new int[256];
    private final int[] args = new int[5];
    private final int background;
    private int[] pixels;
    private int stride, capacityHeight, x, y, width, height, declaredWidth, declaredHeight;
    private int command, argIndex, number, count, color;
    private boolean digits, invalid;
    private long work;

    SixelDecoder(int background) {
        this.background = background;
        System.arraycopy(INITIAL_COLORS, 0, colors, 0, INITIAL_COLORS.length);
        Arrays.fill(colors, INITIAL_COLORS.length, colors.length, 0xff000000);
        color = colors[0];
    }

    boolean isInvalid() { return invalid; }
    void abort() { invalid = true; pixels = null; }

    /** Consume exactly one payload character, even after rejection, until DCS terminates. */
    void accept(int c) {
        if (invalid) return;
        try {
            if (++count > MAX_INPUT) { abort(); return; }
            if (c == ' ' || c == '\t' || c == '\r' || c == '\n' || c == '\f') return;
            if (command != 0) {
                if (c >= '0' && c <= '9') {
                    digits = true;
                    number = number * 10 + c - '0';
                    if (number > 8192) abort();
                    return;
                }
                if (c == ';' && command != '!') {
                    if (argIndex >= args.length - 1) { abort(); return; }
                    args[argIndex++] = number;
                    number = 0; digits = false;
                    return;
                }
                int pending = command;
                int n = number;
                if (!completeCommand()) return;
                if (pending == '!') {
                    if (c < '?' || c > '~') { abort(); return; }
                    paint(c, n);
                    return;
                }
            }
            if (c == '#' || c == '"' || c == '!') {
                command = c; argIndex = number = 0; digits = false;
                Arrays.fill(args, 0);
            } else if (c == '$') {
                x = 0;
            } else if (c == '-') {
                x = 0; y += 6;
                if (y > MAX_DIMENSION) abort();
            } else if (c >= '?' && c <= '~') {
                paint(c, 1);
            } else {
                abort();
            }
        } catch (OutOfMemoryError | IllegalArgumentException e) {
            abort();
        }
    }

    private boolean completeCommand() {
        if (command == 0) return true;
        int pending = command;
        command = 0;
        if (!digits) { abort(); return false; }
        args[argIndex] = number;
        int size = argIndex + 1;
        if (pending == '!') {
            if (size != 1 || number < 1 || number > MAX_DIMENSION) abort();
        } else if (pending == '#') {
            int index = args[0];
            if (index > 255 || (size != 1 && size != 5)) {
                abort(); return false;
            }
            if (size == 5) {
                if (args[1] == 2 && args[2] <= 100 && args[3] <= 100 && args[4] <= 100) {
                    colors[index] = rgb(args[2], args[3], args[4]);
                } else if (args[1] == 1 && args[2] <= 360 && args[3] <= 100 && args[4] <= 100) {
                    // DEC HLS hue uses blue at 0, red at 120, green at 240.
                    colors[index] = hls(args[2], args[3], args[4]);
                } else { abort(); return false; }
            }
            color = colors[index];
        } else if (pending == '"') {
            if (size != 2 && size != 4) { abort(); return false; }
            if (size == 4) {
                declaredWidth = args[2]; declaredHeight = args[3];
                if (declaredWidth > 0 && declaredHeight > 0 && !ensure(declaredWidth, declaredHeight)) return false;
            }
        }
        return !invalid;
    }

    private static int rgb(int r, int g, int b) {
        return 0xff000000 | ((r * 255 / 100) << 16) | ((g * 255 / 100) << 8) | (b * 255 / 100);
    }

    private static int hls(int h, int l, int s) {
        double hue = ((h + 240) % 360) / 60.0, light = l / 100.0, sat = s / 100.0;
        double c = (1 - Math.abs(2 * light - 1)) * sat, v = c * (1 - Math.abs(hue % 2 - 1)), m = light - c / 2;
        double r = 0, g = 0, b = 0;
        switch ((int) hue) {
            case 0: r = c; g = v; break;
            case 1: r = v; g = c; break;
            case 2: g = c; b = v; break;
            case 3: g = v; b = c; break;
            case 4: b = c; r = v; break;
            default: r = c; b = v; break;
        }
        return 0xff000000 | ((int)Math.round((r+m)*255) << 16) |
            ((int)Math.round((g+m)*255) << 8) | (int)Math.round((b+m)*255);
    }

    private boolean ensure(int w, int h) {
        if (w <= 0 || h <= 0 || w > MAX_DIMENSION || h > MAX_DIMENSION || (long)w * h > MAX_PIXELS) {
            abort(); return false;
        }
        if (w <= stride && h <= capacityHeight) return true;
        int newW = Math.min(MAX_DIMENSION, Math.max(w, Math.max(64, stride * 2)));
        int newH = Math.min(MAX_DIMENSION, Math.max(h, Math.max(64, capacityHeight * 2)));
        if ((long)newW * newH > MAX_PIXELS) {
            newW = Math.max(w, stride); newH = Math.max(h, capacityHeight);
        }
        if ((long)newW * newH > MAX_PIXELS) { abort(); return false; }
        work += (long)newW * newH;
        if (work > MAX_WORK) { abort(); return false; }
        int[] expanded = new int[newW * newH];
        if (background != 0) Arrays.fill(expanded, background);
        if (pixels != null) {
            for (int row = 0; row < capacityHeight; row++)
                System.arraycopy(pixels, row * stride, expanded, row * newW, stride);
        }
        pixels = expanded; stride = newW; capacityHeight = newH;
        return true;
    }

    private void paint(int c, int repeat) {
        long end = (long)x + repeat;
        int mask = c - '?';
        work += 1L + (long)repeat * Integer.bitCount(mask);
        if (repeat <= 0 || end > MAX_DIMENSION || y + 6 > MAX_DIMENSION || work > MAX_WORK ||
            !ensure((int)end, y+6)) { abort(); return; }
        for (int bit = 0; bit < 6; bit++) {
            if ((mask & (1 << bit)) != 0)
                Arrays.fill(pixels, (y+bit)*stride+x, (y+bit)*stride+(int)end, color);
        }
        x = (int)end;
        width = Math.max(width, x); height = Math.max(height, y+6);
    }

    /** Finish the sequence. Incomplete repeat commands and rejected rasters render nothing. */
    Image finish() {
        if (invalid || command == '!' || !completeCommand() || pixels == null || width == 0 || height == 0) {
            abort(); return null;
        }
        // Raster attributes may omit dimensions; declared height trims partial sixel bands.
        int w = declaredWidth > 0 ? declaredWidth : width;
        int h = declaredHeight > 0 ? declaredHeight : height;
        if (w > stride || h > capacityHeight) { abort(); return null; }
        return new Image(w, h, stride, pixels);
    }
}
