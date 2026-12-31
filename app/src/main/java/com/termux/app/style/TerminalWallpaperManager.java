package com.termux.app.style;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.system.Os;
import android.system.ErrnoException;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.RejectedExecutionException;
import android.widget.Toast;
import com.termux.app.TermuxActivity;
import com.termux.view.TerminalView;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

/**
 * Terminal appearance and wallpaper import. No root, shell execution, network server, or system wallpaper access.
 * Images are selected by the user through Android's picker, sampled to <= 2048 pixels per edge,
 * and stored in app-private storage. Worker threads handle image IO and decode.
 */
public final class TerminalWallpaperManager {
    public static final int REQUEST_PICK_WALLPAPER = 49371;
    public static final int PICK_MOTION = 49372;
    private static final String LOOP = "terminal-wallpaper.opsloop";
    private static final int MAX_SOURCE_BYTES = 16 * 1024 * 1024;
    private static final int MAX_IMAGE_EDGE = 2048;
    private static final String FILE_NAME = "terminal-wallpaper.jpg";
    private final TerminalAppearance appearance;

    private final TermuxActivity activity;
    // The dialog is owned and updated only by the Activity UI thread.
    private android.app.ProgressDialog motionProgress;
    private long motionProgressGeneration = -1;
    // Guarded by FILE_LOCK so cancellation cannot race a completed commit.
    private long committedMotionGeneration = -1;
    // Guarded by FILE_LOCK. Reuse only the active, verified clip during this Activity.
    private byte[] lastMotionSourceHash;
    private byte[] lastMotionLoopHash;
    private MotionClip lastMotionClip;

    private volatile boolean hostDestroyed;
    private static final Object FILE_LOCK = new Object();
    private static final AtomicLong generation = new AtomicLong();
    // Access only while holding FILE_LOCK.
    private static long activeOwnerId;
    private final long ownerId;

    // One active image task, one pending task.
    // Discard obsolete queued work under sustained input.
    private static final ThreadPoolExecutor IMAGE_WORKERS =
        new ThreadPoolExecutor(
            1, 1, 0L, TimeUnit.MILLISECONDS,
            new ArrayBlockingQueue<>(1),
            task -> new Thread(task, "termux-wallpaper-io"),
            new ThreadPoolExecutor.AbortPolicy()
        );

    // Caller must hold FILE_LOCK.
    private void scheduleImageWorkLocked(Runnable work) {
        IMAGE_WORKERS.getQueue().clear();
        try {
            IMAGE_WORKERS.execute(work);
        } catch (RejectedExecutionException error) {
            showMessage("Wallpaper processing unavailable");
        }
    }

    public TerminalWallpaperManager(TermuxActivity activity, TerminalView terminalView) {
        this.activity = activity;
        appearance = new TerminalAppearance(activity, terminalView);
        synchronized (FILE_LOCK) {
            ownerId = ++activeOwnerId;
            generation.incrementAndGet();
        }
    }


    /**
     * Invalidates this Activity's wallpaper callbacks.
     * Does not invalidate operations from newer Activities.
     */
    private void clearMotionCache() {
        lastMotionSourceHash = null;
        lastMotionLoopHash = null;
        lastMotionClip = null;
    }

    private static byte[] hashFile(File file) throws Exception {
        java.security.MessageDigest md = java.security.MessageDigest.getInstance("SHA-256");
        try (InputStream in = new FileInputStream(file)) {
            byte[] buffer = new byte[65536];
            int n;
            while ((n = in.read(buffer)) != -1) md.update(buffer, 0, n);
        }
        return md.digest();
    }

    public void onHostDestroyed() {
        appearance.destroy();
        dismissMotionProgress(-1);
        synchronized (FILE_LOCK) {
            hostDestroyed = true;
            clearMotionCache();
            if (ownerId == activeOwnerId) {
                generation.incrementAndGet();
                IMAGE_WORKERS.getQueue().clear();
            }
        }
    }

    private boolean isCurrentOwner() {
        synchronized (FILE_LOCK) {
            return !hostDestroyed && ownerId == activeOwnerId;
        }
    }

    public void showAppearanceDialog() {
        if (isCurrentOwner()) appearance.show();
    }

    public void pickWallpaper() {
        if (!isCurrentOwner()) return;
        Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("image/*");
        try {
            activity.startActivityForResult(
                Intent.createChooser(intent, "Select terminal wallpaper"), REQUEST_PICK_WALLPAPER);
        } catch (RuntimeException e) {
            showMessage("No compatible image picker available");
        }
    }

    public boolean hasLoop() {
        return activity.getFileStreamPath(LOOP).isFile();
    }

    public void onVisible(boolean visible) { appearance.onVisible(visible); }
    public boolean paused() { return appearance.paused(); }
    public void togglePause() { appearance.togglePause(); }

    public void pickMotion() {
        if (!isCurrentOwner()) return;
        Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("*/*");
        intent.putExtra(Intent.EXTRA_MIME_TYPES, new String[]{"image/gif","video/mp4"});
        intent.putExtra(Intent.EXTRA_LOCAL_ONLY, true);
        try {
            activity.startActivityForResult(Intent.createChooser(intent, "GIF or MP4 · up to 15 s / 64 MiB"), PICK_MOTION);
        } catch (RuntimeException e) { showMessage("No compatible picker available"); }
    }

    public void restoreStill() {
        synchronized (FILE_LOCK) {
            if (!isCurrentOwner()) return;
            clearMotionCache();
            File file = activity.getFileStreamPath(LOOP);
            if (file.exists() && !file.delete()) {
                showMessage("Could not remove the animation");
                return;
            }
            generation.incrementAndGet();
            appearance.setWallpaper(null);
            loadSavedWallpaper();
        }
    }

    private void applyLoop(MotionClip loop, long request, boolean notify) {
        activity.runOnUiThread(() -> {
            if (!isCurrentOwner() || generation.get()!=request ||
                activity.isFinishing() || activity.isDestroyed()) return;
            appearance.setLoop(loop);
            if (notify) showMessage("Silent loop saved · Set blur to 0% for motion");
        });
    }

    public void loadSavedWallpaper() {
        synchronized (FILE_LOCK) {
            if (hostDestroyed || ownerId != activeOwnerId) return;
            final long requestedGeneration = generation.get();
            scheduleImageWorkLocked(() -> {
                if (hostDestroyed ||
                    generation.get() != requestedGeneration) return;
                File loop = activity.getFileStreamPath(LOOP);
                if (loop.isFile()) {
                    try {
                        applyLoop(MotionClip.load(loop), requestedGeneration, false);
                        return;
                    } catch (IOException | RuntimeException | OutOfMemoryError e) {
                        showMessage("Animation unavailable. Showing still wallpaper.");
                    }
                }
                File file = activity.getFileStreamPath(FILE_NAME);
                if (!file.isFile()) return;
                Bitmap bitmap = decodeBounded(file);
                if (bitmap != null) applyIfCurrent(bitmap, requestedGeneration, false);
            });
        }
    }

    @SuppressWarnings("deprecation")
    private void showMotionProgress(long request) {
        activity.runOnUiThread(() -> {
            if (!isCurrentOwner() || generation.get()!=request ||
                activity.isFinishing() || activity.isDestroyed()) return;
            if (motionProgress != null) motionProgress.dismiss();
            android.app.ProgressDialog dialog = new android.app.ProgressDialog(activity, android.R.style.Theme_Material_Dialog_Alert);
            dialog.setTitle("Preparing motion wallpaper");
            dialog.setMessage("Copying and preparing your clip…");
            dialog.setProgressStyle(android.app.ProgressDialog.STYLE_HORIZONTAL);
            dialog.setMax(100);
            dialog.setIndeterminate(true);
            // The previous wallpaper stays on screen while this import runs.
            dialog.setCancelable(true);
            dialog.setCanceledOnTouchOutside(false);
            dialog.setOnCancelListener(ignored -> cancelMotionImport(request));
            dialog.setButton(android.content.DialogInterface.BUTTON_NEGATIVE, "Cancel",
                (ignored, which) -> cancelMotionImport(request));
            motionProgress = dialog;
            motionProgressGeneration = request;
            dialog.show();
            android.view.Window window = dialog.getWindow();
            if (window != null) {
                float density = activity.getResources().getDisplayMetrics().density;
                android.graphics.drawable.GradientDrawable background = new android.graphics.drawable.GradientDrawable();
                background.setColor(0xff09121b);
                background.setCornerRadius(20 * density);
                background.setStroke(Math.max(1, Math.round(density)), 0xff46dccc);
                window.setBackgroundDrawable(background);
            }
            android.widget.Button cancel = dialog.getButton(android.content.DialogInterface.BUTTON_NEGATIVE);
            if (cancel != null) cancel.setTextColor(0xff5be8d5);
            android.widget.ProgressBar progress = dialog.findViewById(android.R.id.progress);
            if (progress != null) {
                android.content.res.ColorStateList tint = android.content.res.ColorStateList.valueOf(0xff5be8d5);
                progress.setProgressTintList(tint);
                progress.setIndeterminateTintList(tint);
            }
        });
    }

    private void cancelMotionImport(long request) {
        boolean cancelled = false;
        synchronized (FILE_LOCK) {
            if (isCurrentOwner() && generation.get()==request && committedMotionGeneration!=request) {
                generation.incrementAndGet();
                IMAGE_WORKERS.getQueue().clear();
                cancelled = true;
            }
        }
        if (cancelled) showMessage("Motion wallpaper import canceled");
    }

    private void updateMotionProgress(long request, int done, int total) {
        final int percent = Math.min(95, Math.max(0, done * 95 / Math.max(1,total)));
        activity.runOnUiThread(() -> {
            if (motionProgress == null || motionProgressGeneration != request ||
                generation.get()!=request || !isCurrentOwner()) return;
            motionProgress.setIndeterminate(false);
            motionProgress.setMessage("Preparing frames…");
            motionProgress.setProgress(percent);
        });
    }

    private void dismissMotionProgress(long request) {
        activity.runOnUiThread(() -> {
            if (motionProgress == null || (request != -1 && motionProgressGeneration != request)) return;
            motionProgress.dismiss();
            motionProgress = null;
            motionProgressGeneration = -1;
        });
    }

    public void onImageSelected(Uri uri, boolean motion) {
        if (uri != null && !"content".equals(uri.getScheme())) {
            showMessage("Select a local file through the Android picker");
            return;
        }
        if (uri == null) return;
        if (!motion && hasLoop()) { showMessage("Restore the still wallpaper first"); return; }
        dismissMotionProgress(-1);
        final long requestedGeneration;
        synchronized (FILE_LOCK) {
            if (hostDestroyed || ownerId != activeOwnerId) return;
            requestedGeneration = generation.incrementAndGet();
            committedMotionGeneration = -1;
            scheduleImageWorkLocked(() -> {
                if (motion) showMotionProgress(requestedGeneration);
                File staging = null;
                File encoded = null;
                final long startedAt = android.os.SystemClock.elapsedRealtime();
                try {
                    if (hostDestroyed ||
                        generation.get() != requestedGeneration) return;

                    java.security.MessageDigest sourceDigest = motion ? java.security.MessageDigest.getInstance("SHA-256") : null;
                    staging = File.createTempFile("wallpaper-import-", ".img", activity.getCacheDir());
                    try (InputStream input = activity.getContentResolver().openInputStream(uri);
                         OutputStream output = new FileOutputStream(staging)) {
                        if (input == null) throw new IOException("Cannot read selected image");
                        byte[] buffer = new byte[8192];
                        int count;
                        int total = 0;
                        while ((count = input.read(buffer)) != -1) {
                            if (hostDestroyed ||
                                generation.get() != requestedGeneration) return;
                            total += count;
                            if (total > (motion ? LoopPlan.LIMIT : MAX_SOURCE_BYTES))
                                throw new IOException("File exceeds import limit");
                            output.write(buffer, 0, count);
                            if (sourceDigest != null) sourceDigest.update(buffer, 0, count);
                        }
                    }
                    if (hostDestroyed ||
                        generation.get() != requestedGeneration) return;

                    if (motion) {
                        final long copiedAt = android.os.SystemClock.elapsedRealtime();
                        final byte[] sourceHash = sourceDigest.digest();
                        MotionClip cached = null;
                        synchronized (FILE_LOCK) {
                            File currentLoop = activity.getFileStreamPath(LOOP);
                            if (isCurrentOwner() && generation.get()==requestedGeneration &&
                                lastMotionClip != null && currentLoop.isFile() &&
                                MotionIdentity.sameDigest(sourceHash, lastMotionSourceHash)) {
                                try {
                                    if (MotionIdentity.sameDigest(hashFile(currentLoop), lastMotionLoopHash))
                                        cached = lastMotionClip;
                                } catch (Exception ignored) {
                                    // A read error falls back to rebuilding the clip.
                                }
                            }
                        }
                        if (cached != null) {
                            android.util.Log.i("OPS-Motion", "Import completed: copy="
                                + (copiedAt - startedAt) + "ms processing="
                                + (android.os.SystemClock.elapsedRealtime() - copiedAt) + "ms cache=hit");
                            applyLoop(cached, requestedGeneration, true);
                            return;
                        }
                        encoded = File.createTempFile("motion-", ".tmp", activity.getFilesDir());
                        MotionClip clip = MotionClip.create(staging, encoded,
                            () -> !hostDestroyed && generation.get()==requestedGeneration,
                            (done, total) -> updateMotionProgress(requestedGeneration, done, total));
                        byte[] loopHash = hashFile(encoded);
                        synchronized (FILE_LOCK) {
                            if (!isCurrentOwner() || generation.get()!=requestedGeneration ||
                                activity.isFinishing() || activity.isDestroyed()) return;
                            Os.rename(encoded.getAbsolutePath(), activity.getFileStreamPath(LOOP).getAbsolutePath());
                            committedMotionGeneration = requestedGeneration;
                            lastMotionSourceHash = sourceHash;
                            lastMotionLoopHash = loopHash;
                            lastMotionClip = clip;
                        }
                        final long finishedAt = android.os.SystemClock.elapsedRealtime();
                        android.util.Log.i("OPS-Motion", "Import completed: copy="
                            + (copiedAt - startedAt) + "ms processing="
                            + (finishedAt - copiedAt) + "ms");
                        applyLoop(clip,requestedGeneration,true);
                        return;
                    }
                    Bitmap bitmap = decodeBounded(staging);
                    if (bitmap == null) throw new IOException("Cannot decode selected image");
                    if (hostDestroyed ||
                        generation.get() != requestedGeneration) return;

                    encoded = File.createTempFile(
                        "terminal-wallpaper-", ".tmp", activity.getFilesDir());

                    try (FileOutputStream output = new FileOutputStream(encoded)) {
                        if (!bitmap.compress(Bitmap.CompressFormat.JPEG, 90, output))
                            throw new IOException("Could not encode wallpaper");
                        output.getFD().sync();
                    }

                    synchronized (FILE_LOCK) {
                        if (hostDestroyed ||
                            generation.get() != requestedGeneration ||
                            activity.isFinishing() || activity.isDestroyed()) return;

                        File destination = activity.getFileStreamPath(FILE_NAME);

                        try {
                            Os.rename(
                                encoded.getAbsolutePath(),
                                destination.getAbsolutePath());
                        } catch (ErrnoException e) {
                            throw new IOException("Could not commit wallpaper", e);
                        }
                    }

                    applyIfCurrent(bitmap, requestedGeneration, true);
                } catch (Exception | OutOfMemoryError e) {
                    if (generation.get()==requestedGeneration)
                        showMessage(motion ? "Could not import. Try a smaller GIF or MP4 (15 s, 64 MiB max)."
                            : "Could not import image (16 MiB max).");
                } finally {
                    if (motion) dismissMotionProgress(requestedGeneration);
                    if (staging != null && staging.exists()) staging.delete();
                    if (encoded != null && encoded.exists()) encoded.delete();
                }
            });
        }
    }

    public void removeWallpaper() {
        synchronized (FILE_LOCK) {
            if (hostDestroyed || ownerId != activeOwnerId) return;
            clearMotionCache();
            generation.incrementAndGet();
            IMAGE_WORKERS.getQueue().clear();

            File file = activity.getFileStreamPath(FILE_NAME);
            if (file.exists() && !file.delete()) {
                showMessage("Could not delete saved wallpaper");
                return;
            }
        }

        appearance.setWallpaper(null);
        showMessage("Terminal wallpaper removed");
    }

    private Bitmap decodeBounded(File file) {
        try {
            BitmapFactory.Options bounds = new BitmapFactory.Options();
            bounds.inJustDecodeBounds = true;
            BitmapFactory.decodeFile(file.getAbsolutePath(), bounds);
            if (bounds.outWidth <= 0 || bounds.outHeight <= 0 ||
                bounds.outWidth > 32768 || bounds.outHeight > 32768) return null;

            int sample = 1;
            while (bounds.outWidth / sample > MAX_IMAGE_EDGE ||
                   bounds.outHeight / sample > MAX_IMAGE_EDGE) {
                sample *= 2;
            }
            BitmapFactory.Options options = new BitmapFactory.Options();
            options.inSampleSize = sample;
            options.inPreferredConfig = Bitmap.Config.ARGB_8888;
            return BitmapFactory.decodeFile(file.getAbsolutePath(), options);
        } catch (RuntimeException | OutOfMemoryError error) {
            return null;
        }
    }

    private void applyIfCurrent(Bitmap bitmap, long requestedGeneration, boolean notify) {
        activity.runOnUiThread(() -> {
            if (!isCurrentOwner() ||
                generation.get() != requestedGeneration ||
                activity.isFinishing() || activity.isDestroyed()) return;
            appearance.setWallpaper(bitmap);
            if (notify) showMessage("Terminal wallpaper applied");
        });
    }

    private void showMessage(String message) {
        activity.runOnUiThread(() -> {
            if (isCurrentOwner() &&
                !activity.isFinishing() && !activity.isDestroyed())
                Toast.makeText(activity, message, Toast.LENGTH_SHORT).show();
        });
    }
}
