package com.termux.app.style;

/** Percent values only. Preserve the original wallpaper preference and defaults. */
final class AppearanceSettings {
    static final int WALLPAPER = 0, OPACITY = 1, BLUR = 2, GRAIN = 3, KEYS = 4, SESSIONS = 5;
    static final String[] NAMES = {
        "visibility_percent", "wallpaper_opacity", "wallpaper_blur",
        "grain_percent", "keys_transparency", "sessions_transparency"
    };
    private final int[] values = {60, 100, 0, 0, 0, 0};

    int get(int index) { return values[index]; }

    void set(int index, int value) {
        values[index] = Math.max(0, Math.min(100, value));
    }

    int backgroundAlpha(int index) {
        return Math.round(255f * (100 - get(index)) / 100f);
    }
}
