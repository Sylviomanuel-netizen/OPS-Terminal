package com.termux.app.style;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.CheckBox;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.TextView;

import com.termux.R;
import com.termux.app.TermuxActivity;
import com.termux.view.TerminalView;

/** Edits a draft. Only Save writes to the app's private preferences. */
final class TerminalAppearance {
    private final TermuxActivity activity;
    private final TerminalView terminal;
    private final WallpaperPreview wallpaper;
    private final View keys, sessions;
    private final SharedPreferences prefs;
    private AlertDialog dialog;

    TerminalAppearance(TermuxActivity activity, TerminalView terminal) {
        this.activity = activity;
        this.terminal = terminal;
        wallpaper = new WallpaperPreview(terminal);
        // Keep the image outside the layout that resizes for the soft keyboard.
        terminal.getTerminalBackdrop().attachToWindow(activity.getWindow());
        keys = activity.findViewById(R.id.terminal_toolbar_view_pager);
        float density = activity.getResources().getDisplayMetrics().density;
        android.graphics.drawable.GradientDrawable glass = new android.graphics.drawable.GradientDrawable();
        glass.setColor(0xff080e19);
        glass.setCornerRadius(16 * density);
        glass.setStroke(Math.max(1, Math.round(density)), 0x508eacc9);
        keys.setBackground(glass);
        keys.setClipToOutline(true);
        sessions = activity.findViewById(R.id.left_drawer);
        prefs = activity.getSharedPreferences("terminal_wallpaper_settings", Activity.MODE_PRIVATE);
        apply(read());
    }

    private AppearanceSettings read() {
        AppearanceSettings settings = new AppearanceSettings();
        for (int i = 0; i < AppearanceSettings.NAMES.length; i++)
            settings.set(i, prefs.getInt(AppearanceSettings.NAMES[i], settings.get(i)));
        return settings;
    }

    private void save(AppearanceSettings settings) {
        SharedPreferences.Editor editor = prefs.edit();
        for (int i = 0; i < AppearanceSettings.NAMES.length; i++)
            editor.putInt(AppearanceSettings.NAMES[i], settings.get(i));
        editor.apply();
    }

    void setLoop(MotionClip clip) {
        wallpaper.setLoop(clip);
        if (activity.getWorkspace() != null) activity.getWorkspace().onWallpaperChanged(clip == null ? null : clip.first);
    }
    void onVisible(boolean value) { wallpaper.onVisible(value); }
    boolean paused() { return prefs.getBoolean("loop_paused",false); }
    void togglePause() {
        boolean pause = !paused();
        prefs.edit().putBoolean("loop_paused",pause).apply();
        apply(read());
    }

    void setWallpaper(Bitmap image) {
        wallpaper.setImage(image);
        if (activity.getWorkspace() != null) activity.getWorkspace().onWallpaperChanged(image);
    }

    private void apply(AppearanceSettings settings) {
        terminal.setTerminalWallpaperVisibility(settings.get(AppearanceSettings.WALLPAPER));
        terminal.setTerminalWallpaperOpacity(settings.get(AppearanceSettings.OPACITY));
        wallpaper.configure(settings.get(AppearanceSettings.BLUR), !paused() &&
            settings.get(AppearanceSettings.WALLPAPER)>0 && settings.get(AppearanceSettings.OPACITY)>0);
        terminal.setTerminalGrain(settings.get(AppearanceSettings.GRAIN));
        // Leave the text, press feedback, and input targets at full opacity.
        keys.getBackground().mutate().setAlpha(settings.backgroundAlpha(AppearanceSettings.KEYS));
        sessions.getBackground().mutate().setAlpha(settings.backgroundAlpha(AppearanceSettings.SESSIONS));
    }

    void show() {
        if (dialog != null || activity.isFinishing() || activity.isDestroyed()) return;
        AppearanceSettings draft = read();
        int[] titles = {R.string.ops_visibility, R.string.ops_wallpaper_opacity,
            R.string.ops_wallpaper_blur, R.string.ops_grain, R.string.ops_keys, R.string.ops_sessions};
        SeekBar[] bars = new SeekBar[titles.length];
        ScrollView scroll = new ScrollView(activity);
        LinearLayout content = new LinearLayout(activity);
        content.setOrientation(LinearLayout.VERTICAL);
        int pad = Math.round(20 * activity.getResources().getDisplayMetrics().density);
        content.setPadding(pad, pad / 2, pad, 0);
        scroll.addView(content);
        for (int i = 0; i < titles.length; i++) {
            final int index = i;
            String name = activity.getString(titles[i]);
            TextView label = new TextView(activity);
            SeekBar bar = bars[i] = new SeekBar(activity);
            bar.setMax(100);
            bar.setProgress(draft.get(i));
            bar.setMinimumHeight(Math.round(48 * activity.getResources().getDisplayMetrics().density));
            bar.setContentDescription(name);
            label.setText(activity.getString(R.string.ops_percent, name, bar.getProgress()));
            content.addView(label);
            content.addView(bar);
            bar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
                @Override public void onProgressChanged(SeekBar view, int progress, boolean user) {
                    draft.set(index, progress);
                    label.setText(activity.getString(R.string.ops_percent, name, progress));
                    apply(draft);
                }
                @Override public void onStartTrackingTouch(SeekBar view) { previewing(true); }
                @Override public void onStopTrackingTouch(SeekBar view) { previewing(false); }
            });
        }
        boolean wasOpen = activity.getDrawer().isDrawerOpen(sessions);
        CheckBox preview = new CheckBox(activity);
        preview.setText(R.string.ops_preview_sessions);
        preview.setChecked(wasOpen);
        preview.setOnCheckedChangeListener((button, open) -> setDrawerOpen(open));
        content.addView(preview);

        dialog = new AlertDialog.Builder(activity)
            .setTitle(R.string.ops_appearance)
            .setView(scroll)
            .setPositiveButton(R.string.ops_save, (d, which) -> save(draft))
            .setNegativeButton(android.R.string.cancel, null)
            .setNeutralButton(R.string.ops_reset, null)
            .create();
        dialog.setOnDismissListener(d -> {
            dialog = null;
            if (!activity.isDestroyed() && !activity.isFinishing()) {
                apply(read());
                if (preview.isChecked() != wasOpen) setDrawerOpen(wasOpen);
            }
        });
        dialog.show();
        if (dialog.getWindow() != null) dialog.getWindow().setDimAmount(0.12f);
        dialog.getButton(AlertDialog.BUTTON_NEUTRAL).setOnClickListener(v -> {
            AppearanceSettings defaults = new AppearanceSettings();
            for (int i = 0; i < bars.length; i++) bars[i].setProgress(defaults.get(i));
        });
    }

    // Show the actual terminal behind the editor while dragging a slider.
    private void previewing(boolean active) {
        Window window = dialog == null ? null : dialog.getWindow();
        if (window == null) return;
        WindowManager.LayoutParams params = window.getAttributes();
        params.alpha = active ? 0.28f : 1f;
        params.dimAmount = active ? 0f : 0.12f;
        window.setAttributes(params);
    }

    private void setDrawerOpen(boolean open) {
        if (open) activity.getDrawer().openDrawer(sessions);
        else activity.getDrawer().closeDrawer(sessions);
    }

    void destroy() {
        wallpaper.destroy();
        if (dialog != null) {
            dialog.setOnDismissListener(null);
            dialog.dismiss();
            dialog = null;
        }
    }
}
