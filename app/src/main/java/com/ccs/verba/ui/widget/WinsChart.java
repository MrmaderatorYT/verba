// SPDX-License-Identifier: GPL-3.0-only
package com.ccs.verba.ui.widget;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.util.AttributeSet;
import android.view.View;

import com.ccs.verba.R;
import com.ccs.verba.motion.Motion;
import com.ccs.verba.motion.MotionSet;
import com.ccs.verba.ui.Colors;
import com.ccs.verba.ui.Fonts;

/** Bars that show how often a word was guessed at the first attempt, at the second and so on. */
public final class WinsChart extends View {
    private static final int GROW_MILLIS = 700;
    /** Part of a line taken by the bar; the rest is a gap. */
    private static final float BAR_SHARE = 0.72f;
    /** Empty space on each side of a number, as a part of the bar height. */
    private static final float PADDING_SHARE = 0.25f;

    private final MotionSet motions;
    private final Paint barPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final int lineHeight;
    private final int barColor;
    private final int emptyColor;
    private final int numberColor;
    private final int countColor;
    private int[] counts = new int[0];
    private float growth;

    public WinsChart(Context context, AttributeSet attributes) {
        super(context, attributes);
        motions = new MotionSet(context);
        lineHeight = getResources().getDimensionPixelSize(R.dimen.chart_line_height);
        barColor = Colors.get(context, R.color.mark_exact);
        emptyColor = Colors.get(context, R.color.raised);
        numberColor = Colors.get(context, R.color.ink_dim);
        countColor = Colors.get(context, R.color.mark_ink);
        textPaint.setTypeface(Fonts.LABEL.get(context));
        textPaint.setTextSize(getResources().getDimension(R.dimen.text_caption));
    }

    public void show(int[] winsByAttempt) {
        counts = winsByAttempt;
        setContentDescription(describe());
        requestLayout();
        motions.play(new Motion(GROW_MILLIS, value -> {
            growth = value;
            invalidate();
        }));
    }

    @Override
    protected void onMeasure(int widthSpec, int heightSpec) {
        setMeasuredDimension(MeasureSpec.getSize(widthSpec), lineHeight * counts.length);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        int max = 1;
        for (int count : counts) {
            max = Math.max(max, count);
        }
        float barHeight = lineHeight * BAR_SHARE;
        float barLeft = lineHeight * 0.8f;
        for (int i = 0; i < counts.length; i++) {
            float top = i * lineHeight + (lineHeight - barHeight) / 2;
            float textY = top + barHeight / 2 - (textPaint.ascent() + textPaint.descent()) / 2;

            textPaint.setColor(numberColor);
            textPaint.setTextAlign(Paint.Align.LEFT);
            canvas.drawText(String.valueOf(i + 1), 0, textY, textPaint);

            // The end of a bar holds the number. An empty bar is only that end, the longest one takes the line.
            String count = String.valueOf(counts[i]);
            float end = Math.max(barHeight, textPaint.measureText(count) + 2 * PADDING_SHARE * barHeight);
            float free = getWidth() - barLeft - end;
            float right = barLeft + end + free * counts[i] / max * growth;
            barPaint.setColor(counts[i] == 0 ? emptyColor : barColor);
            canvas.drawRoundRect(barLeft, top, right, top + barHeight, barHeight / 2, barHeight / 2, barPaint);

            textPaint.setColor(counts[i] == 0 ? numberColor : countColor);
            textPaint.setTextAlign(Paint.Align.CENTER);
            canvas.drawText(count, right - end / 2, textY, textPaint);
        }
    }

    /** The same numbers for a screen reader: "1: 0; 2: 3; ". */
    private String describe() {
        StringBuilder text = new StringBuilder();
        for (int i = 0; i < counts.length; i++) {
            text.append(i + 1).append(": ").append(counts[i]).append("; ");
        }
        return text.toString();
    }

    @Override
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        motions.cancel();
    }
}
