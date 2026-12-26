package com.termux.terminal;

import junit.framework.TestCase;

public class SixelDecoderTest extends TestCase {
    private SixelDecoder.Image decode(String data, int bg) {
        SixelDecoder decoder = new SixelDecoder(bg);
        for (int i = 0; i < data.length(); ++i) decoder.accept(data.charAt(i));
        return decoder.finish();
    }

    public void testRgbRepeatAndPartialRaster() {
        SixelDecoder.Image image = decode("\"1;1;4;2#1;2;100;0;0!3@", 0);
        assertNotNull(image);
        assertEquals(4, image.width);
        assertEquals(2, image.height);
        assertEquals(0xffff0000, image.pixels[0]);
        assertEquals(0xffff0000, image.pixels[2]);
        assertEquals(0, image.pixels[3]);
        assertEquals(0, image.pixels[image.stride]);
    }

    public void testBandsAndColorOverlay() {
        SixelDecoder.Image image = decode("#1;2;100;0;0!2@$#2;2;0;100;0A-#1@", 0xff112233);
        assertNotNull(image);
        assertEquals(2, image.width);
        assertEquals(12, image.height);
        assertEquals(0xffff0000, image.pixels[1]);
        assertEquals(0xff00ff00, image.pixels[image.stride]);
        assertEquals(0xff112233, image.pixels[2 * image.stride]);
        assertEquals(0xffff0000, image.pixels[6 * image.stride]);
    }

    public void testHls() {
        SixelDecoder.Image image = decode("#1;1;120;50;100@", 0);
        assertNotNull(image);
        assertEquals(0xffff0000, image.pixels[0]);
    }

    public void testPayloadBeyondLegacyDcsLimit() {
        StringBuilder payload = new StringBuilder("\"1;1;120;600#1;2;100;100;0");
        for (int band = 0; band < 100; band++) {
            for (int col = 0; col < 120; col++) payload.append('~');
            if (band < 99) payload.append('-');
        }
        assertTrue(payload.length() > 8192);
        SixelDecoder.Image image = decode(payload.toString(), 0);
        assertNotNull(image);
        assertEquals(120, image.width);
        assertEquals(600, image.height);
        assertEquals(0xffffff00, image.pixels[599 * image.stride + 119]);
    }

    public void testRejectMalformedAndOversized() {
        assertNull(decode("!999999999~", 0));
        assertNull(decode("\"1;1;4096;4096~", 0));
        assertNull(decode("#256~", 0));
        assertNull(decode("!12", 0));
        assertNull(decode("~#1;2;200;0;0~", 0));
    }

    public void testCancelledRaster() {
        SixelDecoder decoder = new SixelDecoder(0);
        decoder.accept('~');
        decoder.abort();
        decoder.accept('~');
        assertNull(decoder.finish());
    }

    public void testBitmapStyleDoesNotCollideWithText() {
        long style = TextStyle.encodeTerminalBitmap(32767, 4095, 123);
        assertTrue(TextStyle.isTerminalBitmap(style));
        assertEquals(32767, TextStyle.getTerminalBitmapNum(style));
        assertEquals(4095, TextStyle.getTerminalBitmapX(style));
        assertEquals(123, TextStyle.getTerminalBitmapY(style));
        assertFalse(TextStyle.isTerminalBitmap(TextStyle.NORMAL));
    }
}
