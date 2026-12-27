package com.termux.view;

import android.graphics.Bitmap;
import android.graphics.BitmapShader;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.Shader;
import android.graphics.drawable.Drawable;

import java.util.Random;

/** Drawn behind terminal cells. A single instance can span the toolbar as well. */
public final class TerminalBackdrop extends Drawable {
    private final Paint imagePaint = new Paint(Paint.FILTER_BITMAP_FLAG);
    private final Paint grainPaint = new Paint();
    private final Rect source = new Rect();
    private Bitmap wallpaper;
    private int visibility = 60;
    private int grain;
    private int alpha = 255;

    void setImage(Bitmap bitmap) {
        wallpaper = bitmap;
        invalidateSelf();
    }

    void setVisibilityPercent(int percent) {
        visibility = Math.max(0, Math.min(100, percent));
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
        if (wallpaper != null && visibility > 0) {
            int bw = wallpaper.getWidth(), bh = wallpaper.getHeight();
            float scale = Math.max(dst.width() / (float) bw, dst.height() / (float) bh);
            int w = Math.min(bw, Math.max(1, (int) (dst.width() / scale)));
            int h = Math.min(bh, Math.max(1, (int) (dst.height() / scale)));
            source.set((bw - w) / 2, (bh - h) / 2, (bw + w) / 2, (bh + h) / 2);
            imagePaint.setAlpha(alpha);
            canvas.drawBitmap(wallpaper, source, dst, imagePaint);
            imagePaint.setColor(Math.round(alpha * (100 - visibility) / 100f) << 24);
            canvas.drawRect(dst, imagePaint);
        }
        if (grain > 0) {
            grainPaint.setAlpha(Math.round(alpha * grain / 500f));
            canvas.drawRect(dst, grainPaint);
        }
    }

    @Override public void setAlpha(int value) {
        alpha = Math.max(0, Math.min(255, value));
        invalidateSelf();
    }

    @Override public int getAlpha() { return alpha; }

    @Override public void setColorFilter(ColorFilter filter) {
        imagePaint.setColorFilter(filter);
        grainPaint.setColorFilter(filter);
        invalidateSelf();
    }

    @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
}
