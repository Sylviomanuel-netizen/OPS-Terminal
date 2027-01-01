package com.termux.app.style;

import android.graphics.Bitmap;
import java.lang.reflect.Method;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import static org.junit.Assert.*;

@RunWith(RobolectricTestRunner.class)
public class WallpaperPreviewMemoryTest {
    @Test public void renderDoesNotRecycleTheOriginalImage() throws Exception {
        Method render=WallpaperPreview.class.getDeclaredMethod("render",Bitmap.class,int.class);
        render.setAccessible(true);
        for (int size : new int[]{80, 800}) {
            Bitmap original=Bitmap.createBitmap(size,size,Bitmap.Config.ARGB_8888);
            Bitmap output=(Bitmap)render.invoke(null,original,10);
            assertNotNull(output);
            assertFalse(original.isRecycled());
            assertFalse(output.isRecycled());
        }
    }
}
