// SPDX-License-Identifier: GPL-3.0-only
package com.ccs.verba.ui.widget;

import android.annotation.SuppressLint;
import android.content.Context;
import android.util.AttributeSet;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.TextView;

import com.ccs.verba.motion.Easing;
import com.ccs.verba.motion.Motion;
import com.ccs.verba.motion.MotionSet;
import com.ccs.verba.ui.Fonts;

/** A short message that comes and goes by itself. */
@SuppressLint("AppCompatCustomView") // The app does without AppCompat.
public final class NoticeView extends TextView {
    private static final int SHOW_MILLIS = 200;
    private static final int STAY_MILLIS = 1500;
    private static final int HIDE_MILLIS = 260;

    private final MotionSet motions;
    private final Runnable hideLater = this::hide;

    public NoticeView(Context context, AttributeSet attributes) {
        super(context, attributes);
        motions = new MotionSet(context);
        setTypeface(Fonts.LABEL.get(context));
        setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
        setVisibility(INVISIBLE);
    }

    /** Shows the message at the top of the parent or, if {@code low}, at its bottom. */
    public void show(CharSequence message, boolean low) {
        motions.cancel();
        removeCallbacks(hideLater);
        setText(message);
        setVisibility(VISIBLE);
        FrameLayout.LayoutParams place = (FrameLayout.LayoutParams) getLayoutParams();
        place.gravity = Gravity.CENTER_HORIZONTAL | (low ? Gravity.BOTTOM : Gravity.TOP);
        setLayoutParams(place);

        float side = low ? 0.5f : -0.5f;
        motions.play(new Motion(SHOW_MILLIS, value -> {
            setAlpha(Math.min(1, value));
            setTranslationY((1 - value) * side * getHeight());
        }).ease(Easing.OVERSHOOT));
        // Time to read is not an animation, so the system animation speed must not change it.
        postDelayed(hideLater, STAY_MILLIS);
    }

    private void hide() {
        motions.play(new Motion(HIDE_MILLIS, value -> setAlpha(1 - value))
                .then(() -> setVisibility(INVISIBLE)));
    }

    @Override
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        removeCallbacks(hideLater);
        motions.cancel();
    }
}
