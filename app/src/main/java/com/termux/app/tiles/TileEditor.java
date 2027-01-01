package com.termux.app.tiles;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.text.InputFilter;
import android.text.InputType;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;
import com.termux.R;

/** Changes stay in a draft until Save. Never modifies the shell profile or terminal color files. */
final class TileEditor {
    interface Save {
        void apply(boolean enabled, int mode, TileStyle style, int split, int size, boolean motion, boolean autoWallpaper, boolean themedKeys);
    }

    private final Activity context;
    private final LinearLayout body;
    private final TextView sample;
    private final Button preset;
    private final String[] names;
    private final SeekBar gap, radius, active, other;
    private TileStyle theme;
    private AlertDialog child;

    static AlertDialog build(Activity context, boolean enabled, int mode, TileStyle style,
                             int split, int size, boolean animate, boolean autoWallpaper, boolean themedKeys, Save onSave) {
        return new TileEditor(context, style).dialog(enabled, mode, split, size, animate, autoWallpaper, themedKeys, onSave);
    }

    private TileEditor(Activity host, TileStyle initial) {
        context = host;
        theme = initial;
        names = host.getResources().getStringArray(R.array.ops_presets);
        body = new LinearLayout(host);
        body.setOrientation(LinearLayout.VERTICAL);
        body.setPadding(dp(20), dp(8), dp(20), dp(12));
        sample = new TextView(host);
        sample.setTypeface(Typeface.MONOSPACE);
        sample.setText(R.string.ops_tile_preview);
        sample.setPadding(dp(14), dp(10), dp(14), dp(10));
        body.addView(sample);
        preset = new Button(host);
        preset.setAllCaps(false);
        preset.setOnClickListener(v -> {
            child = new AlertDialog.Builder(context).setTitle(R.string.ops_theme)
                .setItems(names, (d, which) -> setTheme(TileStyle.PRESETS[which])).show();
        });
        body.addView(preset);
        gap = slider(R.string.ops_gap, 0, 20, initial.gap, true);
        radius = slider(R.string.ops_radius, 0, 24, initial.radius, true);
        active = slider(R.string.ops_active, 0, 100, initial.activeOpacity, false);
        other = slider(R.string.ops_inactive, 0, 100, initial.otherOpacity, false);
        preview();
    }

    private AlertDialog dialog(boolean on, int mode, int split, int scale, boolean motion, boolean autoWallpaper, boolean themedKeys, Save save) {
        CheckBox enabled = check(R.string.ops_enable, on);
        body.addView(enabled, 0);
        Spinner layout = new Spinner(context);
        layout.setAdapter(new ArrayAdapter<>(context, android.R.layout.simple_spinner_dropdown_item,
            context.getResources().getStringArray(R.array.ops_layouts)));
        layout.setSelection(mode);
        layout.setMinimumHeight(dp(48));
        layout.setContentDescription(context.getString(R.string.ops_layout));
        body.addView(layout, 1);
        SeekBar ratio = slider(R.string.ops_split, 25, 75, split, false);
        SeekBar size = slider(R.string.ops_float, 35, 85, scale, false);
        CheckBox automatic = check(R.string.ops_wallpaper_theme, autoWallpaper);
        body.addView(automatic);
        CheckBox coloredKeys = check(R.string.ops_themed_extra_keys, themedKeys);
        body.addView(coloredKeys);
        CheckBox animate = check(R.string.ops_motion, motion);
        body.addView(animate);
        Button code = new Button(context);
        code.setText(R.string.ops_transfer);
        code.setOnClickListener(v -> transfer());
        body.addView(code);
        TextView help = new TextView(context);
        help.setText(R.string.ops_tile_help);
        body.addView(help);
        ScrollView scroll = new ScrollView(context);
        scroll.addView(body);
        AlertDialog dialog = new AlertDialog.Builder(context)
            .setTitle(R.string.ops_tiles)
            .setView(scroll)
            .setPositiveButton(R.string.ops_save, (d, which) -> save.apply(enabled.isChecked(),
                Math.max(0,layout.getSelectedItemPosition()), draft(), ratio.getProgress()+25, size.getProgress()+35, animate.isChecked(), automatic.isChecked(), coloredKeys.isChecked()))
            .setNegativeButton(android.R.string.cancel, null).create();
        body.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
            @Override public void onViewAttachedToWindow(View v) {}
            @Override public void onViewDetachedFromWindow(View v) {
                if (child != null && child.isShowing()) child.dismiss();
                body.removeOnAttachStateChangeListener(this);
            }
        });
        return dialog;
    }

    private CheckBox check(int name, boolean state) {
        CheckBox box = new CheckBox(context);
        box.setText(name);
        box.setChecked(state);
        box.setMinimumHeight(dp(48));
        return box;
    }

    private int dp(int n) { return Math.round(context.getResources().getDisplayMetrics().density * n); }

    private SeekBar slider(int title, int min, int max, int value, boolean distance) {
        TextView label = new TextView(context);
        SeekBar bar = new SeekBar(context);
        int format = distance ? R.string.ops_dp : R.string.ops_percent;
        String name = context.getString(title);
        label.setText(context.getString(format, name, value));
        bar.setContentDescription(name);
        bar.setMax(max-min);
        bar.setProgress(value-min);
        bar.setMinimumHeight(dp(44));
        body.addView(label);
        body.addView(bar);
        bar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar b, int v, boolean user) {
                label.setText(context.getString(format, name, v+min));
                if (user) preview();
            }
            @Override public void onStartTrackingTouch(SeekBar b) {}
            @Override public void onStopTrackingTouch(SeekBar b) {}
        });
        return bar;
    }

    private TileStyle draft() {
        return new TileStyle(theme.accent, theme.ink, theme.surface, gap.getProgress(), radius.getProgress(),
            active.getProgress(), other.getProgress());
    }

    private void setTheme(TileStyle selected) {
        theme = selected;
        gap.setProgress(theme.gap);
        radius.setProgress(theme.radius);
        active.setProgress(theme.activeOpacity);
        other.setProgress(theme.otherOpacity);
        preview();
    }

    private void preview() {
        TileStyle t = draft();
        String title = context.getString(R.string.ops_theme);
        for (int i=0; i<names.length; ++i) {
            TileStyle p = TileStyle.PRESETS[i];
            if (p.accent == t.accent && p.ink == t.ink && p.surface == t.surface) title = names[i];
        }
        preset.setText(title);
        sample.setTextColor(t.ink);
        GradientDrawable frame = new GradientDrawable();
        frame.setCornerRadius(dp(t.radius));
        frame.setColor(t.surface);
        frame.setStroke(dp(2), t.accent);
        sample.setBackground(frame);
        LinearLayout.LayoutParams params = (LinearLayout.LayoutParams) sample.getLayoutParams();
        params.setMargins(dp(t.gap), dp(t.gap), dp(t.gap), dp(t.gap));
        sample.setLayoutParams(params);
    }

    private void transfer() {
        EditText code = new EditText(context);
        code.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        code.setFilters(new InputFilter[]{new InputFilter.LengthFilter(128)});
        code.setText(draft().encode());
        code.setSelectAllOnFocus(true);
        AlertDialog prompt = new AlertDialog.Builder(context).setTitle(R.string.ops_transfer)
            .setMessage(R.string.ops_transfer_hint).setView(code)
            .setNeutralButton(R.string.ops_copy, (d,i) -> {
                ClipboardManager clipboard = (ClipboardManager)context.getSystemService(Context.CLIPBOARD_SERVICE);
                if (clipboard != null) clipboard.setPrimaryClip(ClipData.newPlainText("OPS theme", draft().encode()));
            })
            .setPositiveButton(R.string.ops_use, null)
            .setNegativeButton(android.R.string.cancel, null).create();
        child = prompt;
        prompt.show();
        prompt.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            try {
                setTheme(TileStyle.parse(code.getText().toString().trim()));
                prompt.dismiss();
            } catch (IllegalArgumentException error) {
                code.setError(context.getString(R.string.ops_bad_code));
            }
        });
    }
}
