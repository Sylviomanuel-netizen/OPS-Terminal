package com.termux.app.style;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Movie;
import android.media.MediaMetadataRetriever;
import android.os.Build;
import java.io.*;
import java.util.concurrent.Callable;

/** Local import only. Store sampled images without audio, paths, or source metadata. */
@SuppressWarnings("deprecation")
final class MotionClip {
    private static final int MAGIC = 0x4f505331;
    private final byte[][] frames;
    final Bitmap first;
    final int count;
    final int duration;
    private MotionClip(byte[][] frames, int duration, Bitmap first) {
        this.first = first;
        this.count = frames.length;
        this.frames = frames;
        this.duration = duration;
    }

    private static void require(boolean ok) throws IOException {
        if (!ok) throw new IOException("Unsupported clip");
    }

    private static int number(MediaMetadataRetriever r, int key) {
        return Integer.parseInt(r.extractMetadata(key));
    }

    interface Progress { void onFrame(int done, int total); }

    static MotionClip create(File src, File dst, Callable<Boolean> current) throws Exception {
        return create(src, dst, current, null);
    }

    static MotionClip create(File src, File dst, Callable<Boolean> current, Progress progress) throws Exception {
        require(src.length() >= 12 && src.length() <= LoopPlan.LIMIT);
        boolean gif;
        try (RandomAccessFile f = new RandomAccessFile(src,"r")) {
            int type = f.readInt();
            gif = type == 0x47494638;
            if (gif) {
                GifBounds.check(f);
            } else require(f.readInt() == 0x66747970);
        }
        MediaMetadataRetriever reader = gif ? null : new MediaMetadataRetriever();
        long heap = Runtime.getRuntime().maxMemory();
        try (FileInputStream input = new FileInputStream(src);
             FileOutputStream file = new FileOutputStream(dst);
             DataOutputStream out = new DataOutputStream(new BufferedOutputStream(file))) {
            Movie movie = null;
            LoopPlan plan;
            if (gif) {
                movie = Movie.decodeStream(input);
                require(movie != null);
                plan = new LoopPlan(movie.width(),movie.height(),movie.duration(),heap);
            } else {
                reader.setDataSource(input.getFD());
                int w = number(reader,MediaMetadataRetriever.METADATA_KEY_VIDEO_WIDTH);
                int h = number(reader,MediaMetadataRetriever.METADATA_KEY_VIDEO_HEIGHT);
                String rotation = reader.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_ROTATION);
                boolean swap = "90".equals(rotation) || "270".equals(rotation);
                plan = new LoopPlan(swap?h:w,swap?w:h,
                    number(reader,MediaMetadataRetriever.METADATA_KEY_DURATION),heap);
            }
            out.writeInt(MAGIC);
            out.writeInt(plan.duration);
            out.writeInt(plan.width);
            out.writeInt(plan.height);
            Bitmap surface = Bitmap.createBitmap(plan.width,plan.height,Bitmap.Config.ARGB_8888);
            Canvas canvas = new Canvas(surface);
            ByteArrayOutputStream jpeg = new ByteArrayOutputStream();
            android.graphics.Paint paint = new android.graphics.Paint(android.graphics.Paint.FILTER_BITMAP_FLAG);
            android.graphics.Rect rect = new android.graphics.Rect(0,0,plan.width,plan.height);
            for (int i=0;i<plan.count;i++) {
                require(current.call());
                int ms = plan.time(i);
                canvas.drawColor(0xff000000);
                if (movie != null) {
                    movie.setTime(ms);
                    int save = canvas.save();
                    canvas.scale((float)plan.width/movie.width(),(float)plan.height/movie.height());
                    movie.draw(canvas,0,0,paint);
                    canvas.restoreToCount(save);
                } else {
                    long us = ms * 1000L;
                    Bitmap b = Build.VERSION.SDK_INT >= 27
                        ? reader.getScaledFrameAtTime(us, MediaMetadataRetriever.OPTION_CLOSEST,plan.width,plan.height)
                        : reader.getFrameAtTime(us, MediaMetadataRetriever.OPTION_CLOSEST);
                    require(b != null);
                    canvas.drawBitmap(b,null,rect,paint);
                    b.recycle();
                }
                // Limit each frame so a detailed scene cannot exhaust the cache.
                int share = (plan.budget - out.size()) / (plan.count - i) - 4;
                for (int quality=89; quality>=29; quality-=12) {
                    jpeg.reset();
                    require(surface.compress(Bitmap.CompressFormat.JPEG,quality,jpeg));
                    if (jpeg.size()<=share) break;
                }
                require(jpeg.size()<=share);
                out.writeInt(jpeg.size());
                jpeg.writeTo(out);
                require(out.size()<=plan.budget);
                if (progress != null && ((i+1)*20/plan.count != i*20/plan.count || i+1==plan.count))
                    progress.onFrame(i+1,plan.count);
            }
            surface.recycle();
            out.flush();
            file.getFD().sync();
        } finally {
            if (reader != null) reader.release();
        }
        return load(dst);
    }

    static MotionClip load(File file) throws IOException {
        require(file.length()<=LoopPlan.LIMIT);
        try (DataInputStream in = new DataInputStream(new BufferedInputStream(new FileInputStream(file)))) {
            require(in.readInt()==MAGIC);
            int duration=in.readInt(), w=in.readInt(), h=in.readInt();
            LoopPlan plan=new LoopPlan(w,h,duration,Runtime.getRuntime().maxMemory());
            require(w<=1920 && h<=1920 && (long)w*h<=2073600 && file.length()<=plan.budget);
            byte[][] frames = new byte[plan.count][];
            for(int i=0;i<frames.length;i++) {
                int n=in.readInt();
                require(n>2 && n<=2*1024*1024);
                byte[] bytes=frames[i]=new byte[n];
                in.readFully(bytes);
                BitmapFactory.Options o=new BitmapFactory.Options();
                o.inJustDecodeBounds=true;
                BitmapFactory.decodeByteArray(bytes,0,n,o);
                require(o.outWidth==w && o.outHeight==h && "image/jpeg".equals(o.outMimeType));
            }
            require(in.read()==-1);
            Bitmap first=decode(frames[0]);
            require(first!=null);
            return new MotionClip(frames,duration,first);
        }
    }

    private static Bitmap decode(byte[] data) {
        BitmapFactory.Options o=new BitmapFactory.Options();
        o.inPreferredConfig=Bitmap.Config.RGB_565;
        return BitmapFactory.decodeByteArray(data,0,data.length,o);
    }

    Bitmap frameAt(int index) {
        return index==0 ? first : decode(frames[index]);
    }
}
