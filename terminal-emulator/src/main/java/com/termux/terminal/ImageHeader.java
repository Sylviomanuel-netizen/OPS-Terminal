package com.termux.terminal;

/** Inspect dimensions without invoking a platform codec on the terminal thread. */
final class ImageHeader {
    static final int SIXEL = 0, PNG = 1, JPEG = 2, WEBP = 3, CHAFA_RGBA = 4;
    static final int MAX_DECODED = 3 * 1024 * 1024;
    final int type, width, height;
    ImageHeader(int type, int width, int height) {
        this.type = type;
        this.width = width;
        this.height = height;
    }

    private static int le(byte[] b, int i, int n) {
        int value = 0;
        for (int k = n - 1; k >= 0; --k) value = (value << 8) | (b[i+k] & 255);
        return value;
    }

    private static int be(byte[] b, int i, int n) {
        int value = 0;
        for (int k = 0; k < n; ++k) value = (value << 8) | (b[i+k] & 255);
        return value;
    }

    private static ImageHeader checked(int type, int w, int h) {
        if (w <= 0 || h <= 0 || w > 16384 || h > 16384 || (long)w * h > 48_000_000) return null;
        return new ImageHeader(type, w, h);
    }

    static ImageHeader read(byte[] b, int length) {
        if (b == null || length < 24 || length > b.length) return null;
        if (be(b, 0, 4) == 0x89504e47 && be(b, 4, 4) == 0x0d0a1a0a &&
            be(b, 8, 4) == 13 && be(b, 12, 4) == 0x49484452)
            return checked(PNG, be(b, 16, 4), be(b, 20, 4));
        if (be(b, 0, 2) == 0xffd8) {
            int p = 2;
            for (int marker = 0; marker < 256 && p + 4 <= length && p < 262144; ++marker) {
                if ((b[p++] & 255) != 255) return null;
                while (p < length && (b[p] & 255) == 255 && p < 262144) ++p;
                if (p + 3 > length) return null;
                int code = b[p++] & 255, n = be(b, p, 2);
                if (n < 2 || p + n > length || code == 0xda || code == 0xd9) return null;
                if (code == 0xc0 || code == 0xc1 || code == 0xc2)
                    return n < 8 ? null : checked(JPEG, be(b, p + 5, 2), be(b, p + 3, 2));
                p += n;
            }
        }
        if (length >= 30 && be(b, 0, 4) == 0x52494646 && be(b, 8, 4) == 0x57454250 &&
            le(b, 4, 4) == length - 8) {
            int codec = be(b, 12, 4);
            if (codec == 0x56503820 && be(b, 23, 3) == 0x9d012a)
                return checked(WEBP, le(b, 26, 2) & 16383, le(b, 28, 2) & 16383);
            if (codec == 0x5650384c && b[20] == 0x2f) {
                int packed = le(b, 21, 4);
                return checked(WEBP, (packed & 16383) + 1, ((packed >>> 14) & 16383) + 1);
            }
            if (codec == 0x56503858 && (b[20] & 2) == 0)
                return checked(WEBP, le(b, 24, 3) + 1, le(b, 27, 3) + 1);
        }
        // Chafa 1.14 emits a single uncompressed RGBA strip. Only accept its
        // exact layout, never follow arbitrary TIFF offsets or linked tables.
        if (length >= 158 && be(b, 0, 4) == 0x49492a00) {
            int p = length - 146;
            if (le(b, 4, 4) != p || le(b, p, 2) != 11 || le(b, p+134, 4) != 0) return null;
            int w = le(b, p+10, 4), h = le(b, p+22, 4);
            if (w < 1 || h < 1 || w > 4096 || h > 4096 || 4L*w*h != p-8) return null;
            int[] tags = {256,257,258,262,273,274,277,278,279,284,338};
            int[] types = {4,4,3,3,4,3,3,4,4,3,3};
            int[] values = {w,h,p+138,2,8,1,4,h,p-8,1,2};
            for (int i = 0; i < 11; ++i) {
                int t = p+2+12*i;
                if (le(b,t,2) != tags[i] || le(b,t+2,2) != types[i] ||
                    le(b,t+4,4) != (i == 2 ? 4 : 1) || le(b,t+8,4) != values[i]) return null;
            }
            for (int i = 0; i < 4; i++) if (le(b,p+138+i*2,2) != 8) return null;
            return checked(CHAFA_RGBA, w, h);
        }
        return null;
    }
}
