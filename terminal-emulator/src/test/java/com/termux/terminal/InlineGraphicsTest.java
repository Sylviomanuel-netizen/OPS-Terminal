package com.termux.terminal;

import java.util.Arrays;
import java.util.Base64;
import java.util.Random;

public class InlineGraphicsTest extends TerminalTestCase {
    private static final String OSC = "\033]1337;File=";
    private static final String DCS = "\033P0;1;0q";
    private static final String ST = "\033\\";
    private static final String PNG =
        "iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAQAAAC1HAwCAAAAC0lEQVR42mP8/x8AAwMCAO+lmWQAAAAASUVORK5CYII=";

    private TerminalRow row(int y) {
        TerminalBuffer b = mTerminal.getScreen();
        return b.allocateFullLineIfNecessary(b.externalToInternalRow(y));
    }

    private void image(String options) {
        enterString(OSC + options + ":" + PNG + "\007");
    }

    public void testSingleByteReadsAndEscTerminator() {
        withTerminalSized(80, 32);
        String frame = OSC + "inline=1;name=dGVzdA==;width=4;preserveAspectRatio=1:" + PNG + ST;
        for (char c : frame.toCharArray()) enterString(Character.toString(c));
        assertEquals(4, row(0).images().image.columns);
        assertEquals(4, row(0).images().image.rows);
        assertSame(row(0).images().image, row(3).images().image);
        assertEquals(3, mTerminal.getCursorRow());
        assertEquals(4, mTerminal.getCursorCol());
        assertEquals(0, mOutput.bellsRung);
        assertTrue(mOutput.clipboardPuts.isEmpty());
    }

    public void testBeyondOldOscLimitAndNoClipboardBytes() {
        withTerminalSized(60, 50);
        byte[] data = Arrays.copyOf(Base64.getDecoder().decode(PNG), 100000);
        enterString(OSC + "inline=1;size=100000;width=100%:" +
            Base64.getEncoder().encodeToString(data) + "\007\r\nok");
        assertNotNull(row(0).images());
        assertTrue(mTerminal.getScreen().getTranscriptText().trim().equals("ok"));
    }

    public void testRejectDownloadsAndInvalidOptions() {
        withTerminalSized(42, 20);
        for (String bad : new String[]{"name=Zg==", "inline=0", "inline=1;inline=0",
                "inline=1;size=4", "inline=1;width=9999999999", "inline=1;height=-6",
                "inline=1;width=120%", "inline=1;url=test", "inline=1;width=0px",
                "inline=1;preserveAspectRatio=-1", "inline=1;size=99999999"}) {
            image(bad);
            assertNull(row(0).images());
            assertEquals(0, mTerminal.getCursorCol());
        }
        enterString(OSC + "inline=1:AAAA=bad" + ST + "SAFE");
        assertTrue(mTerminal.getScreen().getTranscriptText().equals("SAFE"));
    }

    public void testOversizeDrainAndRecovery() {
        withTerminalSized(40, 12);
        enterString(OSC + "inline=1:");
        byte[] b = new byte[65536]; Arrays.fill(b, (byte)'A');
        for (int i = 0; i < 194; ++i) mTerminal.append(b, b.length);
        enterString("\007OK");
        assertNull(row(0).images());
        assertEquals("OK", mTerminal.getScreen().getTranscriptText());
    }

    public void testNestedEscapesDoNotChangeTitleOrClipboard() {
        withTerminalSized(30, 12);
        enterString(OSC + "inline=1:!\033]0;bad\007");
        enterString(OSC + "inline=1:!\033]52;c;SGVsbG8=\007");
        assertTrue(mOutput.titleChanges.isEmpty());
        assertTrue(mOutput.clipboardPuts.isEmpty());
        enterString("\033]0;normal\007");
        assertEquals("normal", mTerminal.getTitle());
    }

    public void testSixelAndScrolling() {
        withTerminalSized(20, 5);
        enterString("top\r\n" + DCS + "\"1;1;26;30#1;2;100;0;0!26~" + ST + "\r\nnext");
        assertEquals(2, row(1).images().image.columns);
        assertEquals(2, row(1).images().image.rows);
        enterString("\r\nX\r\nY\r\nZ");
        assertNotNull(row(-1).images());
        assertSame(row(-1).images().image, row(0).images().image);
        assertEquals(1, row(0).images().row);
    }

    public void testSixelRgbOverpaintAndBackslash() {
        int[] pixels = new int[3 * 6];
        SixelDecoder d = new SixelDecoder(pixels, 3, 6);
        for (char c : "#1;2;100;0;0!3~$#2;2;0;100;0@".toCharArray()) assertTrue(d.accept(c));
        assertTrue(d.finish());
        assertEquals(0xff00ff00, pixels[0]);
        assertEquals(0xffff0000, pixels[1]);
        assertEquals(0xffff0000, pixels[3]);
        withTerminalSized(20, 8);
        enterString("\033Pq\\\\" + ST);
        assertNotNull(row(0).images());
    }

    public void testSixelRejectsOversizeAndBadColors() {
        withTerminalSized(20, 8);
        for (String invalid : new String[]{"!99999~", "!0~", "!12", "#256~", "#3;2;200;0;0~",
                "\"1;1;4096;4096~", "\"1;1;10;6!11~", "\"1;1;10;6~-~", "#00123456~"}) {
            enterString(DCS + invalid + ST);
            assertNull(row(0).images());
        }
        enterString("ok");
        assertEquals("ok", mTerminal.getScreen().getTranscriptText());
    }

    public void testClearOverwriteAndAltBuffer() {
        withTerminalSized(40, 12);
        image("inline=1;width=2");
        assertNotNull(row(0).images());
        enterString("\033[?1049h");
        assertNull(row(0).images());
        enterString("\033[?1049l");
        assertNotNull(row(0).images());
        enterString("\033[1;5HZ");
        assertNotNull(row(0).images());
        enterString("\033[1;1HX");
        assertNull(row(0).images());
        assertNotNull(row(1).images());
        enterString("\033[2J");
        assertNull(row(1).images());
    }

    public void testResizingAndReset() {
        withTerminalSized(30, 10);
        image("inline=1;width=20px");
        mTerminal.resize(30, 12, 13, 15);
        assertNotNull(row(0).images());
        mTerminal.resize(20, 10, 13, 15);
        assertNull(row(0).images());
        enterString("\033[H");
        image("inline=1;width=20px");
        assertNotNull(row(0).images());
        mTerminal.reset();
        assertNull(row(0).images());
    }

    public void testCancelAndResetPartial() {
        withTerminalSized(20, 8);
        enterString(OSC+"inline=1:AAAA\030ABC");
        enterString(DCS+"#123\032D");
        enterString(OSC+"inline=1:AAA");
        mTerminal.reset();
        enterString("E");
        assertEquals("ABCDE", mTerminal.getScreen().getTranscriptText());
    }

    public void testSideBySideAndBlockCopy() {
        withTerminalSized(40, 10);
        image("inline=1;width=1");
        image("inline=1;width=1");
        assertNotNull(row(0).images().next);
        mTerminal.getScreen().blockCopy(0, 0, 40, 1, 0, 1);
        enterString("\033[1;1HZ");
        assertEquals(1, row(0).images().column);
        assertNull(row(0).images().next);
        assertNotNull(row(1).images().next);
    }

    public void testHeaderBounds() {
        byte[] b = Base64.getDecoder().decode(PNG);
        assertNotNull(ImageHeader.read(b, b.length));
        b[16] = 0x7f;
        assertNull(ImageHeader.read(b, b.length));
        assertNull(ImageHeader.read(b, Integer.MAX_VALUE));
        assertNull(ImageHeader.read(b, 9));
    }

    public void testArbitraryShortInputs() {
        Random r = new Random(1701);
        for (int i = 0; i < 5000; ++i) {
            byte[] data = new byte[r.nextInt(300)];
            r.nextBytes(data);
            if (data.length > 24 && (i & 1) == 0) {
                data[0] = (byte)255; data[1] = (byte)216; data[2] = (byte)255;
            }
            ImageHeader.read(data, data.length);
            InlineImageInput input = new InlineImageInput(i % 2 == 0);
            for (byte b : data) if (input.accept(b & 255)) break;
            input.finish(80, 25, 11, 20);
            input.release();
        }
    }
}
