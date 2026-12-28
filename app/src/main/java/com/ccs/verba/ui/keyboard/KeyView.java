// SPDX-License-Identifier: GPL-3.0-only
package com.ccs.verba.ui.keyboard;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.drawable.Drawable;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Button;

import com.ccs.verba.R;
import com.ccs.verba.motion.Easing;
import com.ccs.verba.motion.Motion;
import com.ccs.verba.motion.MotionSet;
import com.ccs.verba.ui.Fonts;
import com.ccs.verba.ui.box.BoxPainter;
import com.ccs.verba.ui.box.BoxStyle;

import java.util.Locale;

/**
 * One key with a letter or an icon. It reacts to touching, not to releasing, so fast typing feels
 * instant. The gap between keys belongs to the keys, so there are no dead places.
 */
@SuppressLint("ViewConstructor") // Created only by KeyboardView.
final class KeyView extends View {
    private static final float TEXT_SHARE = 0.36f;
    private static final float ICON_SHARE = 0.42f;
    private static final float PRESSED_SCALE = 0.88f;
    private static final int PRESS_MILLIS = 60;
    private static final int RELEASE_MILLIS = 220;
    private static final int RECOLOR_MILLIS = 320;
    private static final int REPEAT_DELAY_MILLIS = 420;
    private static final int REPEAT_STEP_MILLIS = 70;

    private final BoxPainter painter;
    private final MotionSet presses;
    private final MotionSet recolors;
    private final float gap;
    private final String text;
    private final Drawable icon;
    private final Runnable repeat = this::pressAgain;
    private boolean repeating;
    private BoxStyle style;

    static KeyView withLetter(Context context, char letter, BoxStyle style) {
        String text = String.valueOf(letter).toUpperCase(Locale.ROOT);
        KeyView key = new KeyView(context, text, null, style);
        key.setContentDescription(text);
        return key;
    }

    static KeyView withIcon(Context context, int iconId, int nameId, BoxStyle style) {
        KeyView key = new KeyView(context, "", context.getDrawable(iconId), style);
        key.setContentDescription(context.getString(nameId));
        return key;
    }

    private KeyView(Context context, String text, Drawable icon, BoxStyle style) {
        super(context);
        this.text = text;
        this.icon = icon;
        this.style = style;
        painter = new BoxPainter(context, Fonts.LABEL);
        presses = new MotionSet(context);
        recolors = new MotionSet(context);
        gap = getResources().getDimension(R.dimen.key_gap);
        setClickable(true);
        setFocusable(true);
    }

    /** Makes the key press itself again and again while it is held. */
    void setRepeating(boolean repeating) {
        this.repeating = repeating;
    }

    void setStyle(BoxStyle target, boolean animated) {
        recolors.cancel();
        BoxStyle old = style;
        if (old == target) return;
        if (animated) {
            recolors.play(new Motion(RECOLOR_MILLIS, value -> draw(old.mix(target, value)))
                    .ease(Easing.OVERSHOOT)
                    .then(() -> draw(target)));
        } else {
            draw(target);
        }
    }

    @Override
    public CharSequence getAccessibilityClassName() {
        return Button.class.getName();
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        switch (event.getActionMasked()) {
            case MotionEvent.ACTION_DOWN -> {
                scaleTo(PRESSED_SCALE, PRESS_MILLIS, Easing.OUT);
                performClick();
                if (repeating) postDelayed(repeat, REPEAT_DELAY_MILLIS);
            }
            case MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                removeCallbacks(repeat);
                scaleTo(1, RELEASE_MILLIS, Easing.OVERSHOOT);
            }
            default -> { }
        }
        return true;
    }

    @Override
    public boolean performClick() {
        performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
        return super.performClick();
    }

    @Override
    protected void onSizeChanged(int width, int height, int oldWidth, int oldHeight) {
        painter.setTextSize(height * TEXT_SHARE);
        if (icon != null) {
            int size = Math.round(Math.min(width, height) * ICON_SHARE);
            int left = (width - size) / 2;
            int top = (height - size) / 2;
            icon.setBounds(left, top, left + size, top + size);
        }
    }

    @Override
    protected void onDraw(Canvas canvas) {
        painter.draw(canvas, style, text, getWidth(), getHeight(), gap / 2);
        if (icon != null) icon.draw(canvas);
    }

    @Override
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        removeCallbacks(repeat);
        presses.cancel();
        recolors.cancel();
    }

    private void draw(BoxStyle style) {
        this.style = style;
        invalidate();
    }

    private void pressAgain() {
        performClick();
        postDelayed(repeat, REPEAT_STEP_MILLIS);
    }

    private void scaleTo(float target, int millis, Easing easing) {
        float from = getScaleX();
        presses.cancel();
        presses.play(new Motion(millis, value -> {
            float scale = from + (target - from) * value;
            setScaleX(scale);
            setScaleY(scale);
        }).ease(easing));
    }
}
