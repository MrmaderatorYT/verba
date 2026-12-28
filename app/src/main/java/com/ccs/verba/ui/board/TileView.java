// SPDX-License-Identifier: GPL-3.0-only
package com.ccs.verba.ui.board;

import android.content.Context;
import android.graphics.Canvas;
import android.util.AttributeSet;
import android.view.View;

import com.ccs.verba.ui.Fonts;
import com.ccs.verba.ui.box.BoxPainter;
import com.ccs.verba.ui.box.BoxStyle;
import com.ccs.verba.ui.box.BoxStyles;

/** One letter of the board. */
public final class TileView extends View {
    private static final float TEXT_SHARE = 0.5f;
    /** Far enough for a flipping tile not to look stretched. */
    private static final float CAMERA_DISTANCE_DP = 8000;

    private final BoxPainter painter;
    private BoxStyle style;
    private String letter = "";

    public TileView(Context context, AttributeSet attributes) {
        this(context, attributes, new BoxStyles(context).getEmpty());
    }

    TileView(Context context, BoxStyle style) {
        this(context, null, style);
    }

    private TileView(Context context, AttributeSet attributes, BoxStyle style) {
        super(context, attributes);
        this.style = style;
        painter = new BoxPainter(context, Fonts.DISPLAY);
        setCameraDistance(CAMERA_DISTANCE_DP * getResources().getDisplayMetrics().density);
    }

    /** Shows the letter in the given look at once. */
    public void show(String letter, BoxStyle style) {
        this.letter = letter;
        setStyle(style);
    }

    BoxStyle getStyle() {
        return style;
    }

    void setStyle(BoxStyle style) {
        this.style = style;
        invalidate();
    }

    /** Undoes everything a motion may have changed. */
    void resetPose() {
        setRotationX(0);
        setTranslationX(0);
        setTranslationY(0);
        setScaleX(1);
        setScaleY(1);
        setAlpha(1);
    }

    void setScale(float scale) {
        setScaleX(scale);
        setScaleY(scale);
    }

    @Override
    protected void onSizeChanged(int width, int height, int oldWidth, int oldHeight) {
        painter.setTextSize(height * TEXT_SHARE);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        painter.draw(canvas, style, letter, getWidth(), getHeight(), 0);
    }
}
