// SPDX-License-Identifier: GPL-3.0-only
package com.ccs.verba.ui.box;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Rect;
import android.graphics.RectF;

import com.ccs.verba.R;
import com.ccs.verba.ui.Fonts;

/** Draws a letter box: the shape and the text in its center. */
public final class BoxPainter {
    /** Radius of a corner that is not round, as a share of the box size. */
    private static final float SQUARE_CORNER = 0.16f;
    private static final float ROUND_CORNER = 0.5f;

    private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint strokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path shape = new Path();
    private final RectF box = new RectF();
    private final float[] radii = new float[8];
    private float capitalHeight;

    public BoxPainter(Context context, Fonts font) {
        strokePaint.setStyle(Paint.Style.STROKE);
        strokePaint.setStrokeWidth(context.getResources().getDimension(R.dimen.box_stroke));
        textPaint.setTypeface(font.get(context));
        textPaint.setTextAlign(Paint.Align.CENTER);
    }

    public void setTextSize(float size) {
        Rect bounds = new Rect();
        textPaint.setTextSize(size);
        textPaint.getTextBounds("H", 0, 1, bounds);
        capitalHeight = bounds.height();
    }

    public void draw(Canvas canvas, BoxStyle style, String text, int width, int height, float inset) {
        float edge = inset + strokePaint.getStrokeWidth() / 2;
        box.set(edge, edge, width - edge, height - edge);
        buildShape(style);

        fillPaint.setColor(style.getFill());
        canvas.drawPath(shape, fillPaint);
        strokePaint.setColor(style.getStroke());
        canvas.drawPath(shape, strokePaint);

        textPaint.setColor(style.getInk());
        canvas.drawText(text, box.centerX(), box.centerY() + capitalHeight / 2, textPaint);
    }

    private void buildShape(BoxStyle style) {
        float size = Math.min(box.width(), box.height());
        float leafRadius = size * getCornerShare(style.getLeafCorners());
        float otherRadius = size * getCornerShare(style.getOtherCorners());
        // Two numbers per corner: top left, top right, bottom right, bottom left.
        for (int i = 0; i < radii.length; i++) {
            radii[i] = i / 2 % 2 == 0 ? leafRadius : otherRadius;
        }
        shape.rewind();
        shape.addRoundRect(box, radii, Path.Direction.CW);
    }

    private static float getCornerShare(float roundness) {
        float share = SQUARE_CORNER + (ROUND_CORNER - SQUARE_CORNER) * roundness;
        return Math.max(0, Math.min(ROUND_CORNER, share));
    }
}
