// SPDX-License-Identifier: GPL-3.0-only
package com.ccs.verba.ui.widget;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.ccs.verba.R;
import com.ccs.verba.motion.Easing;
import com.ccs.verba.motion.Motion;
import com.ccs.verba.motion.MotionSet;
import com.ccs.verba.ui.Colors;
import com.ccs.verba.words.WordLengths;

/** Switch between word lengths. A mark slides to the chosen one. */
public final class LengthPicker extends LinearLayout {

    public interface Listener {
        void onLengthPicked(int length);
    }

    private static final int SLIDE_MILLIS = 280;

    private final MotionSet motions;
    private final Paint markPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private Listener listener;
    /** Where the mark is, counted in options. A fraction means it is on its way. */
    private float markPosition;

    public LengthPicker(Context context, AttributeSet attributes) {
        super(context, attributes);
        motions = new MotionSet(context);
        markPaint.setColor(Colors.get(context, R.color.raised));
        for (int length = WordLengths.MIN; length <= WordLengths.MAX; length++) {
            addView(createOption(length));
        }
        setWillNotDraw(false);
    }

    public void setListener(Listener listener) {
        this.listener = listener;
    }

    public void select(int length, boolean animated) {
        int target = length - WordLengths.MIN;
        for (int i = 0; i < getChildCount(); i++) {
            getChildAt(i).setSelected(i == target);
        }
        motions.cancel();
        if (animated) {
            float start = markPosition;
            motions.play(new Motion(SLIDE_MILLIS, value -> moveMark(start + (target - start) * value))
                    .ease(Easing.OVERSHOOT));
        } else {
            moveMark(target);
        }
    }

    /** Options share the width, so on a narrow screen they come closer to each other. */
    @Override
    protected void onMeasure(int widthSpec, int heightSpec) {
        int width = Math.min(MeasureSpec.getSize(widthSpec),
                getResources().getDimensionPixelSize(R.dimen.lengths_max_width));
        super.onMeasure(MeasureSpec.makeMeasureSpec(width, MeasureSpec.EXACTLY), heightSpec);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        View option = getChildAt(0);
        float left = option.getLeft() + markPosition * option.getWidth();
        float height = option.getHeight() * 0.8f;
        float top = option.getTop() + (option.getHeight() - height) / 2;
        canvas.drawRoundRect(left, top, left + option.getWidth(), top + height,
                height / 2, height / 2, markPaint);
    }

    @Override
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        motions.cancel();
    }

    private View createOption(int length) {
        TextView option = (TextView) LayoutInflater.from(getContext())
                .inflate(R.layout.item_length, this, false);
        option.setText(String.valueOf(length));
        option.setContentDescription(getResources().getQuantityString(R.plurals.letters, length, length));
        option.setOnClickListener(view -> listener.onLengthPicked(length));
        return option;
    }

    private void moveMark(float position) {
        markPosition = position;
        invalidate();
    }
}
