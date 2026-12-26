package com.termux.terminal;

import android.graphics.Bitmap;
import android.graphics.Rect;

/**
 * Inline bitmap cell storage adapted from Termux's upstream graphics commit 3b270134
 * (Matan Ziv-Av and agnostic-apollo). Only Sixel is enabled in this port.
 */
public final class TerminalBitmap {
    final Bitmap bitmap;
    final int cellWidth, cellHeight;
    final int columns, rows;

    TerminalBitmap(Bitmap bitmap, int cellWidth, int cellHeight) {
        this.bitmap = bitmap;
        this.cellWidth = cellWidth;
        this.cellHeight = cellHeight;
        columns = (bitmap.getWidth() + cellWidth - 1) / cellWidth;
        rows = (bitmap.getHeight() + cellHeight - 1) / cellHeight;
    }

    public Bitmap getBitmap() { return bitmap; }

    /** The outer cells can contain fewer pixels than a full cell. */
    public Rect getCellRect(int x, int y) {
        if (x < 0 || y < 0 || x >= columns || y >= rows) return null;
        return new Rect(x*cellWidth, y*cellHeight,
            Math.min((x+1)*cellWidth, bitmap.getWidth()),
            Math.min((y+1)*cellHeight, bitmap.getHeight()));
    }

    public int getCellWidth() { return cellWidth; }
    public int getCellHeight() { return cellHeight; }
}
