package com.termux.terminal;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import java.lang.ref.WeakReference;
import java.util.ArrayDeque;
import java.util.Iterator;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.Semaphore;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

/** Placement is synchronous. Only one background worker can decode at a time. */
public final class InlineImage {
    private static final int MAX_BITMAP_BYTES = 24 * 1024 * 1024;
    private static final ArrayDeque<WeakReference<InlineImage>> recent = new ArrayDeque<>();
    // Include decoded results waiting in the Android main queue in the limit.
    private static final Semaphore outstanding = new Semaphore(3);
    private static final ThreadPoolExecutor worker = new ThreadPoolExecutor(
        1, 1, 10, TimeUnit.SECONDS, new ArrayBlockingQueue<Runnable>(2),
        runnable -> new Thread(runnable, "OPS-InlineImage"));
    static { worker.allowCoreThreadTimeOut(true); }

    private final ImageHeader info;
    private final int width, height, cellWidth, cellHeight;
    private final boolean preserve;
    public final int columns, rows;
    private Bitmap bitmap;

    InlineImage(ImageHeader source, int w, int h, int cw, int ch, boolean preserve) {
        this.info = source;
        width = w; height = h; cellWidth = cw; cellHeight = ch;
        this.preserve = preserve;
        columns = (w + cw - 1) / cw;
        rows = (h + ch - 1) / ch;
    }

    /** A row slice follows the existing terminal row into scrollback. */
    public static final class Slice {
        public final InlineImage image;
        public final int column, row;
        Slice next;
        public Slice next() { return next; }
        Slice(InlineImage image, int column, int row, Slice next) {
            this.image = image;
            this.column = column;
            this.row = row;
            this.next = next;
        }
    }

    public Bitmap bitmap() { return bitmap; }

    public float drawWidth(float cw, int ch) {
        float sx = cw / cellWidth, sy = (float)ch / cellHeight;
        return width * (preserve ? Math.min(sx, sy) : sx);
    }

    public float drawHeight(float cw, int ch) {
        float sx = cw / cellWidth, sy = (float)ch / cellHeight;
        return height * (preserve ? Math.min(sx, sy) : sy);
    }

    // Slots are tracked by weak references. Erasing a row cannot cause a
    // decoder finishing late to write anything into its new contents.
    private void publish(Bitmap result) {
        int remaining = MAX_BITMAP_BYTES - result.getAllocationByteCount();
        int count = 1;
        Iterator<WeakReference<InlineImage>> it = recent.descendingIterator();
        while (it.hasNext()) {
            InlineImage item = it.next().get();
            if (item == null || item.bitmap == null) { it.remove(); continue; }
            int bytes = item.bitmap.getAllocationByteCount();
            if (bytes > remaining || count >= 24) {
                item.bitmap = null;
                it.remove();
            } else {
                remaining -= bytes;
                count++;
            }
        }
        bitmap = result;
        recent.addLast(new WeakReference<>(this));
    }

    boolean submit(InlineImageInput input, TerminalOutput output) {
        if (!(output instanceof TerminalSession)) {
            // A non-Android terminal (including unit tests) can check placement.
            input.release();
            return true;
        }
        final TerminalSession session = (TerminalSession)output;
        if (!outstanding.tryAcquire()) { input.release(); return false; }
        try {
            worker.execute(() -> {
                boolean posted = false;
                try {
                    final Bitmap decoded = decode(input);
                    if (decoded != null) posted = session.mMainThreadHandler.post(() -> {
                        try {
                            if (session.isRunning()) {
                                publish(decoded);
                                session.notifyScreenUpdate();
                            }
                        } finally {
                            outstanding.release();
                        }
                    });
                } catch (RuntimeException | OutOfMemoryError ignored) {
                    // Do not log the user's data or fail the terminal session.
                } finally {
                    input.release();
                    if (!posted) outstanding.release();
                }
            });
            return true;
        } catch (RejectedExecutionException | OutOfMemoryError busy) {
            outstanding.release();
            input.release();
            return false;
        }
    }

    Bitmap decode(InlineImageInput input) {
        int w = info.width, h = info.height;
        byte[] data = input.bytes();
        if (info.type == ImageHeader.SIXEL || info.type == ImageHeader.CHAFA_RGBA) {
            if ((long)w * h > ImageHeader.MAX_DECODED) return null;
            int[] pixels = new int[w*h];
            if (info.type == ImageHeader.SIXEL) {
                SixelDecoder painter = new SixelDecoder(pixels, w, h);
                for (int i = 0; i < input.size(); ++i) if (!painter.accept(data[i] & 255)) return null;
                if (!painter.finish() || painter.width != w || painter.height != h) return null;
            } else {
                for (int i = 0, p = 8; i < pixels.length; ++i, p += 4)
                    pixels[i] = ((data[p+3] & 255) << 24) | ((data[p] & 255) << 16) |
                                ((data[p+1] & 255) << 8) | (data[p+2] & 255);
            }
            return Bitmap.createBitmap(pixels, w, h, Bitmap.Config.ARGB_8888);
        }
        BitmapFactory.Options opts = new BitmapFactory.Options();
        opts.inJustDecodeBounds = true;
        BitmapFactory.decodeByteArray(data, 0, input.size(), opts);
        if (opts.outWidth != w || opts.outHeight != h) return null;
        int sample = 1;
        while ((long)((w + sample - 1) / sample) * ((h + sample - 1) / sample) > ImageHeader.MAX_DECODED ||
            (w + sample - 1) / sample > 4096 || (h + sample - 1) / sample > 4096 ||
            (w / (sample*2) >= width && h / (sample*2) >= height)) sample *= 2;
        opts.inJustDecodeBounds = false;
        opts.inSampleSize = sample;
        opts.inScaled = false;
        opts.inPreferredConfig = Bitmap.Config.ARGB_8888;
        Bitmap result = BitmapFactory.decodeByteArray(data, 0, input.size(), opts);
        if (result == null || result.getAllocationByteCount() > ImageHeader.MAX_DECODED * 4 ||
            result.getWidth() > 4096 || result.getHeight() > 4096) return null;
        return result;
    }
}
