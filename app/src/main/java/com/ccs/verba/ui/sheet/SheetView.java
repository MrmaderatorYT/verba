// SPDX-License-Identifier: GPL-3.0-only
package com.ccs.verba.ui.sheet;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Rect;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.VelocityTracker;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.widget.FrameLayout;

import com.ccs.verba.R;
import com.ccs.verba.motion.Motion;
import com.ccs.verba.motion.MotionSet;

/** A panel that slides up over the game. A drag down or a tap outside closes it. */
public final class SheetView extends FrameLayout {

    /** Gets to know when the sheet opens and closes. */
    public interface Listener {
        void onSheetToggled(boolean open);
    }

    private static final int SLIDE_MILLIS = 360;
    private static final int OPAQUE = 255;
    /** A sheet pulled down by this share of its height closes when released. */
    private static final float CLOSING_SHARE = 0.3f;
    private static final int CLOSING_SPEED_DP = 700;

    private final MotionSet motions;
    private final View panel;
    private final ViewGroup slot;
    private final int maxPanelWidth;
    private final int touchSlop;
    private final float closingSpeed;
    private Listener listener = open -> { };
    private boolean open;
    private boolean slideWhenLaidOut;
    private boolean focusWhenLaidOut;
    /** 0 is hidden, 1 is fully open. */
    private float openness;
    private float touchStartY;
    private boolean dragged;
    private VelocityTracker velocity;

    public SheetView(Context context, AttributeSet attributes) {
        super(context, attributes);
        LayoutInflater.from(context).inflate(R.layout.view_sheet, this);
        motions = new MotionSet(context);
        panel = findViewById(R.id.sheet_panel);
        slot = findViewById(R.id.sheet_slot);
        maxPanelWidth = getResources().getDimensionPixelSize(R.dimen.sheet_max_width);
        touchSlop = ViewConfiguration.get(context).getScaledTouchSlop();
        closingSpeed = CLOSING_SPEED_DP * getResources().getDisplayMetrics().density;
        setBackgroundResource(R.color.scrim);
        getBackground().mutate();
        setOnClickListener(view -> close());
        setVisibility(GONE);
    }

    public void setListener(Listener listener) {
        this.listener = listener;
    }

    public ViewGroup getSlot() {
        return slot;
    }

    public boolean isOpen() {
        return open;
    }

    /** Shows the content. If the sheet is already open, only the content changes. */
    public void open(View content, boolean animated) {
        slot.removeAllViews();
        slot.addView(content);
        panel.scrollTo(0, 0);
        focusWhenLaidOut = true;
        if (!open) appear(animated);
    }

    public void close() {
        if (!open) return;
        open = false;
        slideTo(0, () -> {
            setVisibility(GONE);
            slot.removeAllViews();
        });
        listener.onSheetToggled(false);
    }

    /** Keeps the panel clear of the system bars; its background goes under them. */
    public void setSafeArea(Rect bars) {
        int topGap = getResources().getDimensionPixelSize(R.dimen.sheet_top_gap);
        setPadding(bars.left, bars.top + topGap, bars.right, 0);
        panel.setPadding(0, 0, 0, bars.bottom);
    }

    @Override
    protected void onMeasure(int widthSpec, int heightSpec) {
        int available = MeasureSpec.getSize(widthSpec) - getPaddingLeft() - getPaddingRight();
        panel.getLayoutParams().width = Math.min(available, maxPanelWidth);
        super.onMeasure(widthSpec, heightSpec);
    }

    @Override
    protected void onLayout(boolean changed, int left, int top, int right, int bottom) {
        super.onLayout(changed, left, top, right, bottom);
        setOpenness(openness);
        if (slideWhenLaidOut && open) {
            slideWhenLaidOut = false;
            slideTo(1, () -> { });
        }
        if (focusWhenLaidOut) {
            focusWhenLaidOut = false;
            // For those who play with a hardware keyboard: Enter presses the first button.
            panel.requestFocus();
        }
    }

    @Override
    public boolean onInterceptTouchEvent(MotionEvent event) {
        switch (event.getActionMasked()) {
            case MotionEvent.ACTION_DOWN -> {
                touchStartY = event.getY();
                dragged = false;
            }
            case MotionEvent.ACTION_MOVE -> {
                boolean pulledDown = event.getY() - touchStartY > touchSlop;
                if (pulledDown && !panel.canScrollVertically(-1)) startDrag(event);
            }
            default -> { }
        }
        return dragged;
    }

    @SuppressLint("ClickableViewAccessibility") // Taps go to super, and it calls performClick.
    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (!dragged) return super.onTouchEvent(event);
        velocity.addMovement(event);
        float pulled = Math.max(0, event.getY() - touchStartY) / Math.max(1, panel.getHeight());
        switch (event.getActionMasked()) {
            case MotionEvent.ACTION_MOVE -> setOpenness(1 - pulled);
            case MotionEvent.ACTION_UP -> {
                velocity.computeCurrentVelocity(1000);
                endDrag(pulled > CLOSING_SHARE || velocity.getYVelocity() > closingSpeed);
            }
            case MotionEvent.ACTION_CANCEL -> endDrag(false);
            default -> { }
        }
        return true;
    }

    @Override
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        motions.cancel();
    }

    private void appear(boolean animated) {
        open = true;
        motions.cancel();
        setVisibility(VISIBLE);
        // The height of the panel is not known until it is laid out.
        slideWhenLaidOut = animated;
        setOpenness(animated ? 0 : 1);
        requestLayout();
        listener.onSheetToggled(true);
    }

    private void startDrag(MotionEvent event) {
        dragged = true;
        touchStartY = event.getY();
        motions.cancel();
        velocity = VelocityTracker.obtain();
    }

    private void endDrag(boolean closing) {
        dragged = false;
        velocity.recycle();
        if (closing) {
            close();
        } else {
            slideTo(1, () -> { });
        }
    }

    private void slideTo(float target, Runnable afterEnd) {
        float start = openness;
        motions.cancel();
        motions.play(new Motion(SLIDE_MILLIS, value -> setOpenness(start + (target - start) * value))
                .then(afterEnd));
    }

    private void setOpenness(float value) {
        openness = value;
        panel.setTranslationY((1 - value) * panel.getHeight());
        getBackground().setAlpha(Math.round(OPAQUE * value));
    }
}
