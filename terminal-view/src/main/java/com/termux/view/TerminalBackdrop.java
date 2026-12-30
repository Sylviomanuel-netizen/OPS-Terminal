package com.termux.view;

import android.graphics.Bitmap;
import android.graphics.BitmapShader;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.ColorMatrix;
import android.graphics.ColorMatrixColorFilter;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.Shader;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.LayerDrawable;
import android.view.Window;

import java.util.Random;

/** One wallpaper per terminal window. Standalone views can still draw it locally. */
public final class TerminalBackdrop extends Drawable {
    private final Paint imagePaint = new Paint(Paint.FILTER_BITMAP_FLAG);
    private final Paint grainPaint = new Paint();
    private final Rect source = new Rect();
    private final ColorDrawable sessionColor = new ColorDrawable(0xff000000);
    private Drawable workspaceWallpaper;
    private Bitmap wallpaper;
    private int visibility = 60;
    private int opacity = 100;
    private int grain;
    private int alpha = 255;
    private ColorFilter externalFilter;

    public TerminalBackdrop() {
        updateBrightness();
    }

    /**
     * Attach once per activity. The framework supplies window bounds and owns
     * the drawable callback. Only the controls participate in adjustResize.
     * Changing the active shell's color must not replace this drawable.
     */
    public void attachToWindow(Window window) {
        window.setBackgroundDrawable(new LayerDrawable(new Drawable[] { sessionColor, this }));
    }

    public void setSessionColor(int color) {
        if (sessionColor.getColor() != color) sessionColor.setColor(color);
    }

    public void setWorkspaceWallpaper(Drawable image) {
        if (workspaceWallpaper == image) return;
        workspaceWallpaper = image;
        invalidateSelf();
    }

    public boolean hasWallpaper() { return wallpaper != null; }

    void setImage(Bitmap bitmap) {
        wallpaper = bitmap;
        invalidateSelf();
    }

    void setVisibilityPercent(int percent) {
        int value = Math.max(0, Math.min(100, percent));
        if (visibility == value) return;
        visibility = value;
        updateBrightness();
        invalidateSelf();
    }

    private void updateBrightness() {
        if (externalFilter != null || visibility == 100) {
            imagePaint.setColorFilter(externalFilter);
            return;
        }
        float gain = visibility / 100f;
        ColorMatrix matrix = new ColorMatrix();
        matrix.setScale(gain, gain, gain, 1f);
        imagePaint.setColorFilter(new ColorMatrixColorFilter(matrix));
    }

    void setOpacityPercent(int percent) {
        opacity = Math.max(0, Math.min(100, percent));
        invalidateSelf();
    }

    void setGrainPercent(int percent) {
        grain = Math.max(0, Math.min(100, percent));
        if (grain != 0 && grainPaint.getShader() == null) {
            // One small, stable tile. No new bitmap or animation on a terminal refresh.
            final int side = 128;
            Bitmap tile = Bitmap.createBitmap(noise(side), side, side, Bitmap.Config.ARGB_8888);
            grainPaint.setShader(new BitmapShader(tile, Shader.TileMode.REPEAT, Shader.TileMode.REPEAT));
        }
        invalidateSelf();
    }

    static int[] noise(int side) {
        Random rng = new Random(0x4f5053L);
        int[] pixels = new int[side * side];
        for (int i = 0; i < pixels.length; i++) {
            int shade = rng.nextInt(256);
            pixels[i] = 0xff000000 | shade * 0x010101;
        }
        return pixels;
    }

    @Override public void draw(Canvas canvas) {
        Rect dst = getBounds();
        if (dst.isEmpty() || alpha == 0) return;
        // Aurora is a static fallback only. A hidden custom photo stays hidden.
        if (wallpaper == null && workspaceWallpaper != null) {
            int w = dst.width(), h = dst.height();
            int iw = Math.max(1, workspaceWallpaper.getIntrinsicWidth());
            int ih = Math.max(1, workspaceWallpaper.getIntrinsicHeight());
            float scale = Math.max(w / (float) iw, h / (float) ih);
            int dx = Math.round((w - iw * scale) / 2f);
            int dy = Math.round((h - ih * scale) / 2f);
            int save = canvas.save();
            canvas.clipRect(dst);
            workspaceWallpaper.setBounds(dst.left + dx, dst.top + dy, dst.right - dx, dst.bottom - dy);
            workspaceWallpaper.setAlpha(alpha);
            workspaceWallpaper.draw(canvas);
            canvas.restoreToCount(save);
        } else if (wallpaper != null && opacity > 0 && visibility > 0) {
            int bw = wallpaper.getWidth(), bh = wallpaper.getHeight();
            float scale = Math.max(dst.width() / (float) bw, dst.height() / (float) bh);
            int w = Math.min(bw, Math.max(1, (int) (dst.width() / scale)));
            int h = Math.min(bh, Math.max(1, (int) (dst.height() / scale)));
            source.set((bw - w) / 2, (bh - h) / 2, (bw + w) / 2, (bh + h) / 2);
            imagePaint.setAlpha(wallpaperAlpha(alpha, opacity));
            canvas.drawBitmap(wallpaper, source, dst, imagePaint);
        }
        if (grain > 0) {
            grainPaint.setAlpha(Math.round(alpha * grain / 500f));
            canvas.drawRect(dst, grainPaint);
        }
    }

    static int wallpaperAlpha(int drawableAlpha, int percent) {
        return Math.round(drawableAlpha * percent / 100f);
    }

    @Override public void setAlpha(int value) {
        alpha = Math.max(0, Math.min(255, value));
        invalidateSelf();
    }

    @Override public int getAlpha() { return alpha; }

    @Override public void setColorFilter(ColorFilter filter) {
        externalFilter = filter;
        updateBrightness();
        grainPaint.setColorFilter(filter);
        invalidateSelf();
    }

    @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
}
