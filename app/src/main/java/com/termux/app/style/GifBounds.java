package com.termux.app.style;

import java.io.IOException;
import java.io.RandomAccessFile;

/** Reject unbounded or truncated GIFs before native decoding. Skip compressed payloads. */
final class GifBounds {
    private static int word(RandomAccessFile f) throws IOException {
        return f.readUnsignedByte() | (f.readUnsignedByte()<<8);
    }
    private static void skip(RandomAccessFile f, int n) throws IOException {
        if (f.skipBytes(n)!=n) throw new IOException("Truncated GIF");
    }
    private static void palette(RandomAccessFile f, int flags) throws IOException {
        if ((flags&128)!=0) skip(f,6<<(flags&7));
    }
    static void check(RandomAccessFile f) throws IOException {
        f.seek(4);
        int version=f.readUnsignedShort();
        if (version!=0x3761 && version!=0x3961) throw new IOException("GIF version");
        int w=word(f),h=word(f),flags=f.readUnsignedByte();
        if (w<2 || h<2 || w>1920 || h>1920 || (long)w*h>2073600) throw new IOException("GIF size");
        skip(f,2);
        palette(f,flags);
        int frames=0, blocks=0;
        while (true) {
            int tag=f.readUnsignedByte();
            if (tag==0x3b && frames>=2) return;
            if (tag==0x21) f.readUnsignedByte();
            else if (tag==0x2c) {
                int x=word(f),y=word(f),a=word(f),b=word(f);
                if (++frames>450 || a==0 || b==0 || x+a>w || y+b>h)
                    throw new IOException("GIF frame");
                palette(f,f.readUnsignedByte());
                f.readUnsignedByte();
            } else throw new IOException("GIF block");
            int length;
            do {
                if (++blocks>300000) throw new IOException("GIF complexity");
                length=f.readUnsignedByte();
                skip(f,length);
            } while (length!=0);
        }
    }
}
