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
    private MotionClip clip;
    private boolean visible, allowed;
    private long epoch;
    private int frame;

    void onVisible(boolean value) {
        visible = value;
        schedule();
    }

    void setLoop(MotionClip value) {
        if (destroyed) return;
        clip = value;
        frame = 0;
        original = clip.first;
        refresh(true);
        schedule();
    }

    private boolean playing() {
        return visible && allowed && !destroyed && clip != null && amount==0;
    }

    private int playback;
    private boolean decoding;
    private final Runnable tick = new Runnable() {
        @Override public void run() {
            if (!playing()) return;
            long elapsed = android.os.SystemClock.uptimeMillis() - epoch;
            final MotionClip source=clip;
            final int target=LoopPlan.index(elapsed,source.duration,source.count);
            final int token=playback;
            ui.postDelayed(this,Math.max(1,Math.round((float)source.duration/source.count)));
            if (decoding || target==frame) return;
            decoding=true;
            worker.execute(() -> {
                Bitmap result;
                try { result=source.frameAt(target); }
                catch (RuntimeException | OutOfMemoryError unavailable) { result=null; }
                final Bitmap image=result;
                ui.post(() -> {
                    decoding=false;
                    if (token!=playback || clip!=source || !playing()) return;
                    if (image==null) { ui.removeCallbacks(tick); return; }
                    frame=target;
                    original=image;
                    terminal.setTerminalWallpaper(image);
                });
            });
        }
    };

    private void schedule() {
        playback++;
        ui.removeCallbacks(tick);
        if (playing()) {
            epoch = android.os.SystemClock.uptimeMillis() -
                ((long)frame * clip.duration + clip.count - 1) / clip.count;
            ui.post(tick);
        }
    }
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
        clip = null;
        schedule();
        original = image;
        refresh(true);
    }

    void configure(int percent, boolean animate) {
        if (destroyed || (amount == percent && allowed == animate)) return;
        allowed = animate;
        if (amount != percent) {
            amount = percent;
            refresh(false);
        }
        schedule();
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
            try {
                int[] pixels = new int[w * h];
                scaled.getPixels(pixels, 0, w, 0, 0, w, h);
                if (!WallpaperBlur.apply(pixels, w, h, strength)) return null;
                return Bitmap.createBitmap(pixels, w, h, Bitmap.Config.ARGB_8888);
            } finally {
                // createScaledBitmap can return the original when dimensions match.
                if (scaled != image) scaled.recycle();
            }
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
        clip = null;
    }
}
