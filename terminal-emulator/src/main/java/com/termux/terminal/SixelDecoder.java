package com.termux.terminal;

import java.util.Arrays;

/**
 * Bounded DEC SIXEL subset. The first pass only measures. The second paints
 * into the exact same extent on a worker. Undefined pixels are transparent.
 */
final class SixelDecoder {
    private final int[] out, palette;
    private final int stride, rows;
    private final int[] args = new int[5];
    private int op, index, digits, x, y, color, repeat = 1, work;
    private int rasterWidth, rasterHeight;
    int width, height;

    SixelDecoder(int[] output, int stride, int rows) {
        out = output;
        this.stride = stride;
        this.rows = rows;
        palette = output == null ? null : new int[256];
        if (palette != null) {
            Arrays.fill(palette, 0xffffffff);
            int[] defaults = {0x000000,0x3333cc,0xcc3333,0x33cc33,0xcc33cc,0x33cccc,0xcccc33,0x888888,
                              0x444444,0x5555ff,0xff5555,0x55ff55,0xff55ff,0x55ffff,0xffff55,0xffffff};
            for (int i = 0; i < defaults.length; ++i) palette[i] = 0xff000000 | defaults[i];
        }
    }

    boolean accept(int c) {
        if (op != 0) {
            if (c >= '0' && c <= '9') {
                if (++digits > 5) return false;
                args[index] = args[index] * 10 + c - '0';
                return true;
            }
            if (c == ';') {
                if (digits == 0 || ++index == args.length) return false;
                args[index] = digits = 0;
                return true;
            }
            if (!endCommand()) return false;
        }
        if (c >= '?' && c <= '~') {
            int count = repeat;
            repeat = 1;
            // Cap expansion separately from dimensions to bound overpainting.
            if (count > 4096 - x || (work += count) > 12_000_000 || y >= 4096) return false;
            int nextW = Math.max(width, x + count), nextH = Math.max(height, y + 6);
            if (rasterHeight > 0) {
                if (y >= rasterHeight) return false;
                nextH = Math.min(nextH, rasterHeight);
            }
            if ((rasterWidth > 0 && nextW > rasterWidth) || nextH > 4096 ||
                (long)nextW * nextH > ImageHeader.MAX_DECODED) return false;
            width = nextW;
            height = nextH;
            if (out != null) {
                if (x + count > stride || y >= rows) return false;
                int mask = c - '?';
                for (int i = 0; i < 6 && y+i < rows; ++i) {
                    if ((mask & (1 << i)) != 0) {
                        int p = (y + i) * stride + x;
                        Arrays.fill(out, p, p + count, palette[color]);
                    }
                }
            }
            x += count;
            return true;
        }
        if (repeat != 1) return false;
        switch (c) {
            case '$': x = 0; return true;
            case '-': x = 0; y += 6; return y <= 4101;
            case '"': case '#': case '!':
                op = c;
                args[0] = digits = index = 0;
                return true;
            default: return false;
        }
    }

    private boolean endCommand() {
        int c = op;
        op = 0;
        if (digits == 0) return false;
        if (c == '!') {
            if (index != 0 || args[0] == 0 || args[0] > 4096) return false;
            repeat = args[0];
        } else if (c == '"') {
            if (index != 3 || work != 0 || rasterWidth != 0 || args[2] < 1 || args[2] > 4096 ||
                args[3] < 1 || args[3] > 4096 || (long)args[2] * args[3] > ImageHeader.MAX_DECODED)
                return false;
            rasterWidth = args[2];
            rasterHeight = args[3];
        } else {
            if (args[0] > 255) return false;
            color = args[0];
            if (index == 0) return true;
            if (index != 4 || args[1] != 2 || args[2] > 100 || args[3] > 100 || args[4] > 100)
                return false;
            if (out != null)
                palette[color] = 0xff000000 | (rgb(args[2]) << 16) | (rgb(args[3]) << 8) | rgb(args[4]);
        }
        return true;
    }

    private static int rgb(int v) { return (v * 255 + 50) / 100; }

    boolean finish() {
        if (op != 0 || work == 0 || repeat != 1) return false;
        width = Math.max(width, rasterWidth);
        height = Math.max(height, rasterHeight);
        return width > 0 && height > 0 && (long)width * height <= ImageHeader.MAX_DECODED;
    }
}
