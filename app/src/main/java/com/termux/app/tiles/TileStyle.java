package com.termux.app.tiles;

import java.util.Locale;

/** Only bounded numeric fields can be imported. */
final class TileStyle {
    static final int AURORA = 6;
    static final TileStyle[] PRESETS = {
        new TileStyle(0xff4958, 0xf1edf0, 0x100c10, 7, 10, 62, 78),
        new TileStyle(0xffbd48, 0xffe8b4, 0x120f08, 5, 4, 76, 88),
        new TileStyle(0xfa70d6, 0x91f4ff, 0x170d28, 8, 14, 65, 83),
        new TileStyle(0x53ef8e, 0xa2f9b6, 0x031108, 4, 2, 76, 84),
        new TileStyle(0xf0f0f0, 0xffffff, 0x000000, 2, 0, 100, 100),
        new TileStyle(0x63dbff, 0xd4efff, 0x061520, 8, 12, 66, 83),
        new TileStyle(0x58f5d5, 0xebf6ff, 0x080e1d, 9, 13, 56, 70)
    };
    final int accent, ink, surface, gap, radius, activeOpacity, otherOpacity;

    TileStyle(int accent, int ink, int surface, int gap, int radius, int active, int other) {
        this.accent = accent | 0xff000000;
        this.ink = ink | 0xff000000;
        this.surface = surface | 0xff000000;
        this.gap = range(gap, 20);
        this.radius = range(radius, 24);
        activeOpacity = range(active, 100);
        otherOpacity = range(other, 100);
    }

    boolean aurora() { return accent == PRESETS[AURORA].accent && surface == PRESETS[AURORA].surface; }

    int edge() {
        switch (accent & 0xffffff) {
            case 0x58f5d5: return 0xff9b8aff;
            case 0xff4958: return 0xffff995e;
            case 0xffbd48: return 0xffff7851;
            case 0x53ef8e: return 0xff27cacc;
            case 0x63dbff: return 0xff9d96ff;
            default: return ink;
        }
    }

    private static int range(int value, int max) {
        if (value < 0 || value > max) throw new IllegalArgumentException();
        return value;
    }

    String encode() {
        return String.format(Locale.ROOT, "OPS1:%06X:%06X:%06X:%d:%d:%d:%d",
            accent & 0xffffff, ink & 0xffffff, surface & 0xffffff, gap, radius, activeOpacity, otherOpacity);
    }

    static TileStyle parse(String s) {
        if (s == null || s.length() > 64 ||
            !s.matches("OPS1(:[0-9A-Fa-f]{6}){3}(:[0-9]{1,3}){4}")) throw new IllegalArgumentException();
        String[] v = s.split(":");
        return new TileStyle(Integer.parseInt(v[1], 16), Integer.parseInt(v[2], 16),
            Integer.parseInt(v[3], 16), Integer.parseInt(v[4]), Integer.parseInt(v[5]),
            Integer.parseInt(v[6]), Integer.parseInt(v[7]));
    }
}
