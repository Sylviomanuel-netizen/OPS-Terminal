package com.termux.app.style;

import android.graphics.Bitmap;
import android.os.Handler;
import android.os.Looper;

import com.termux.view.TerminalView;

import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.ScheduledThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

/** Main-thread owner of the original wallpaper and a cancellable, display-only preview. */
final class WallpaperPreview {
    private final TerminalView terminal;
    private final Handler ui = new Handler(Looper.getMainLooper());
    private final ScheduledThreadPoolExecutor worker = new ScheduledThreadPoolExecutor(1,
        r -> new Thread(r, "ops-wallpaper-blur"));
    private ScheduledFuture<?> pending;
    private Bitmap original;
    private int amount;
    private int generation;
    private boolean destroyed;

    WallpaperPreview(TerminalView terminal) {
        this.terminal = terminal;
        worker.setRemoveOnCancelPolicy(true);
        worker.setKeepAliveTime(10, TimeUnit.SECONDS);
        worker.allowCoreThreadTimeOut(true);
    }

    void setImage(Bitmap image) {
        if (destroyed) return;
        original = image;
        refresh(true);
    }

    void setBlur(int percent) {
        if (destroyed || amount == percent) return;
        amount = percent;
        refresh(false);
    }

    private void refresh(boolean replacement) {
        int request = ++generation;
        if (pending != null) {
            pending.cancel(true);
            pending = null;
        }
        Bitmap image = original;
        int strength = amount;
        if (image == null || strength == 0) {
            terminal.setTerminalWallpaper(image);
            return;
        }
        // Never flash the unblurred source while loading a new wallpaper.
        if (replacement) terminal.setTerminalWallpaper(null);
        pending = worker.schedule(() -> {
            Bitmap result = render(image, strength);
            if (Thread.currentThread().isInterrupted()) return;
            ui.post(() -> {
                if (destroyed || generation != request) return;
                pending = null;
                terminal.setTerminalWallpaper(result);
            });
        }, replacement ? 0 : 75, TimeUnit.MILLISECONDS);
    }

    private static Bitmap render(Bitmap image, int strength) {
        try {
            int longest = Math.max(image.getWidth(), image.getHeight());
            int w = WallpaperBlur.scaledEdge(image.getWidth(), longest);
            int h = WallpaperBlur.scaledEdge(image.getHeight(), longest);
            Bitmap scaled = Bitmap.createScaledBitmap(image, w, h, true);
            int[] pixels = new int[w * h];
            scaled.getPixels(pixels, 0, w, 0, 0, w, h);
            if (!WallpaperBlur.apply(pixels, w, h, strength)) return null;
            return Bitmap.createBitmap(pixels, w, h, Bitmap.Config.ARGB_8888);
        } catch (RuntimeException | OutOfMemoryError unavailable) {
            // Leave the background clear instead of exposing the sharp source.
            return null;
        }
    }

    void destroy() {
        destroyed = true;
        generation++;
        if (pending != null) pending.cancel(true);
        worker.shutdownNow();
        ui.removeCallbacksAndMessages(null);
        original = null;
    }
}
