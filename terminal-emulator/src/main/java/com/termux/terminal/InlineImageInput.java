package com.termux.terminal;

import java.util.Arrays;
import java.util.WeakHashMap;

/**
 * A display-only OSC 1337 or DCS q receiver. No file names, URLs, clipboard
 * operations or shell commands are interpreted. An invalid frame is drained
 * through its terminator, even if the invalid byte arrived in an earlier read.
 */
final class InlineImageInput {
    static final int MAX_BYTES = 9 * 1024 * 1024;
    private static final int TOTAL_BYTES = 18 * 1024 * 1024;
    private static final WeakHashMap<InlineImageInput, Integer> buffers = new WeakHashMap<>();
    private static final String ALPHABET =
        "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789+/";

    final boolean sixel;
    private final StringBuilder header = new StringBuilder();
    private boolean body, escaped, rejected, padded;
    private int acc, bits, pads, declaredSize = -1;
    private String width, height;
    private boolean preserve = true;
    private byte[] data = new byte[0];
    private int length;
    private SixelDecoder raster;
    private final long started;
    private int seen;

    InlineImageInput(boolean sixel) {
        this.sixel = sixel;
        if (sixel) raster = new SixelDecoder(null, 0, 0);
        started = System.nanoTime();
    }

    static boolean sixelPrefix(CharSequence s) {
        if (s.length() > 32) return false;
        for (int i = 0; i < s.length(); i++) {
            int c = s.charAt(i);
            if (c != ';' && (c < '0' || c > '9')) return false;
        }
        return true;
    }

    /** True at BEL (OSC), ESC backslash (ST), or cancellation. */
    boolean accept(int c) {
        if (c == 24 || c == 26) { reject(); return true; }
        if (escaped) {
            escaped = false;
            if (c == '\\') return true;
            reject();
        }
        if (c == 27) { escaped = true; return false; }
        if (c == 7) { if (sixel) reject(); return true; }
        if (rejected) return false;
        if ((++seen & 4095) == 0 && System.nanoTime() - started > 30_000_000_000L) {
            reject();
            return false;
        }
        if (c < 32 || c > 126) { reject(); return false; }
        if (sixel) {
            if (!raster.accept(c)) reject();
            else put(c);
        } else if (!body) {
            if (c == ':') {
                body = true;
                if (!options()) reject();
            } else if (header.length() < 1024) {
                header.append((char)c);
            } else reject();
        } else if (c == '=') {
            padded = true;
            if (++pads > 2) reject();
        } else {
            int v = ALPHABET.indexOf(c);
            if (v < 0 || padded) { reject(); return false; }
            acc = (acc << 6) | v;
            bits += 6;
            if (bits >= 8) {
                bits -= 8;
                put(acc >>> bits);
                acc &= (1 << bits) - 1;
            }
        }
        return false;
    }

    private void put(int v) {
        if (length == data.length) {
            if (length == MAX_BYTES) { reject(); return; }
            int next = Math.min(MAX_BYTES, Math.max(4096, length * 2));
            synchronized (buffers) {
                int total = next - length;
                for (int bytes : buffers.values()) total += bytes;
                if (total > TOTAL_BYTES) { reject(); return; }
                try {
                    data = Arrays.copyOf(data, next);
                    buffers.put(this, next);
                } catch (OutOfMemoryError exhausted) { reject(); return; }
            }
        }
        data[length++] = (byte)v;
    }

    void release() {
        data = null;
        synchronized (buffers) { buffers.remove(this); }
    }

    private void reject() {
        if (!rejected) release();
        rejected = true;
    }

    private boolean options() {
        if (!header.toString().startsWith("File=")) return false;
        boolean inline = false, aspect = false;
        String[] opts = header.substring(5).split(";", -1);
        if (opts.length > 24) return false;
        for (String option : opts) {
            int eq = option.indexOf('=');
            if (eq <= 0) return false;
            String key = option.substring(0, eq), value = option.substring(eq + 1);
            switch (key) {
                case "inline":
                    if (inline || !value.equals("1")) return false;
                    inline = true;
                    break;
                case "size":
                    if (declaredSize != -1) return false;
                    declaredSize = number(value, MAX_BYTES);
                    if (declaredSize <= 0) return false;
                    break;
                case "preserveAspectRatio":
                    if (aspect || !(value.equals("1") || value.equals("0"))) return false;
                    aspect = true;
                    preserve = value.equals("1");
                    break;
                case "width": if (width != null) return false; width = value; break;
                case "height": if (height != null) return false; height = value; break;
                case "name": case "type": case "alt":
                    break; // Metadata is discarded. No path or download support.
                default: return false;
            }
        }
        return inline;
    }

    private static int number(String s, int limit) {
        if (s.isEmpty() || s.length() > 9) return -1;
        int result = 0;
        for (int i = 0; i < s.length(); ++i) {
            int v = s.charAt(i) - '0';
            if (v < 0 || v > 9 || (result = 10 * result + v) > limit) return -1;
        }
        return result;
    }

    private static int pixels(String s, int cell, int available) {
        if (s == null || "auto".equals(s)) return 0;
        boolean percent = s.endsWith("%"), px = s.endsWith("px");
        int n = number(s.substring(0, s.length() - (percent ? 1 : px ? 2 : 0)), percent ? 100 : 32768);
        if (n <= 0) return -1;
        return Math.min(available, percent ? Math.max(1, n * available / 100) : px ? n : n * cell);
    }

    InlineImage finish(int columns, int rows, int cw, int ch) {
        if (rejected || escaped || length == 0 || columns < 1 || rows < 1 ||
            cw <= 0 || ch <= 0 || cw > 1024 || ch > 1024 ||
            columns > 4096 || rows > 4096 || System.nanoTime() - started > 30_000_000_000L) return null;
        ImageHeader info;
        if (sixel) {
            if (!raster.finish()) return null;
            info = new ImageHeader(ImageHeader.SIXEL, raster.width, raster.height);
        } else {
            if (!body || bits == 6 || acc != 0 || (pads != 0 && pads != bits / 2) ||
                (declaredSize >= 0 && length != declaredSize)) return null;
            info = ImageHeader.read(data, length);
            if (info == null) return null;
        }
        int maxW = Math.min(4096, columns * cw), maxH = Math.min(4096, rows * ch);
        int w = pixels(width, cw, maxW), h = pixels(height, ch, maxH);
        if (w < 0 || h < 0) return null;
        if (preserve || w == 0 || h == 0) {
            double scale = Math.min((double)(w == 0 ? maxW : w) / info.width,
                                    (double)(h == 0 ? maxH : h) / info.height);
            if (w == 0 && h == 0) scale = Math.min(1, scale);
            w = Math.max(1, (int)Math.round(info.width * scale));
            h = Math.max(1, (int)Math.round(info.height * scale));
        }
        return new InlineImage(info, w, h, cw, ch, preserve);
    }

    byte[] bytes() { return data; }
    int size() { return length; }
}
