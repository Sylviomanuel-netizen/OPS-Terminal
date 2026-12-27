package com.termux.app.style;

import org.junit.Test;
import static org.junit.Assert.*;

public class AppearanceSettingsTest {
    @Test public void existingVisibilityAndOpaqueDefaults() {
        AppearanceSettings s = new AppearanceSettings();
        assertEquals("visibility_percent", AppearanceSettings.NAMES[AppearanceSettings.WALLPAPER]);
        assertEquals(60, s.get(AppearanceSettings.WALLPAPER));
        assertEquals(100, s.get(AppearanceSettings.OPACITY));
        assertEquals(0, s.get(AppearanceSettings.BLUR));
        assertEquals(0, s.get(AppearanceSettings.GRAIN));
        assertEquals(255, s.backgroundAlpha(AppearanceSettings.KEYS));
        assertEquals(255, s.backgroundAlpha(AppearanceSettings.SESSIONS));
    }

    @Test public void wallpaperControlsAreIndependentOfPanelsAndBrightness() {
        AppearanceSettings s = new AppearanceSettings();
        s.set(AppearanceSettings.WALLPAPER, 71);
        s.set(AppearanceSettings.KEYS, 39);
        s.set(AppearanceSettings.SESSIONS, 41);
        s.set(AppearanceSettings.OPACITY, 0);
        s.set(AppearanceSettings.BLUR, 65);
        assertEquals(71, s.get(AppearanceSettings.WALLPAPER));
        assertEquals(39, s.get(AppearanceSettings.KEYS));
        assertEquals(41, s.get(AppearanceSettings.SESSIONS));
        assertEquals(0, s.get(AppearanceSettings.OPACITY));
        assertEquals(65, s.get(AppearanceSettings.BLUR));
    }

    @Test public void separateValuesAndDraftReset() {
        AppearanceSettings s = new AppearanceSettings();
        s.set(AppearanceSettings.KEYS, 50);
        s.set(AppearanceSettings.SESSIONS, 100);
        assertEquals(128, s.backgroundAlpha(AppearanceSettings.KEYS));
        assertEquals(0, s.backgroundAlpha(AppearanceSettings.SESSIONS));
        assertEquals(60, s.get(AppearanceSettings.WALLPAPER));
        assertEquals(0, new AppearanceSettings().get(AppearanceSettings.KEYS));
    }

    @Test public void boundSavedValuesAndFadeMonotonically() {
        AppearanceSettings s = new AppearanceSettings();
        for (int i = 0; i < AppearanceSettings.NAMES.length; i++) {
            s.set(i, Integer.MIN_VALUE);
            assertEquals(0, s.get(i));
            int previous = 255;
            for (int p = 1; p <= 100; p++) {
                s.set(i, p);
                assertTrue(s.backgroundAlpha(i) < previous);
                previous = s.backgroundAlpha(i);
            }
            s.set(i, Integer.MAX_VALUE);
            assertEquals(100, s.get(i));
        }
    }
}
