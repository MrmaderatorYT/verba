// SPDX-License-Identifier: GPL-3.0-only
package com.ccs.verba.motion;

import android.view.Choreographer;

/**
 * One animation. On every screen frame it turns the passed time into a value from 0 to 1 and gives
 * it to a {@link Step}. {@link MotionSet} starts and stops motions.
 */
public final class Motion implements Choreographer.FrameCallback {

    /** Draws the animation at a given moment. */
    public interface Step {
        void at(float value);
    }

    private static final float NANOS_PER_MILLI = 1_000_000f;
    private static final long NOT_STARTED = -1;

    private final long durationMillis;
    private final Step step;
    private Easing easing = Easing.OUT;
    private long delayMillis;
    private Runnable afterEnd = () -> { };

    private Runnable whenDone = () -> { };
    private float timeScale = 1;
    private long firstFrameNanos = NOT_STARTED;

    public Motion(long durationMillis, Step step) {
        this.durationMillis = durationMillis;
        this.step = step;
    }

    public Motion delay(long millis) {
        delayMillis = millis;
        return this;
    }

    public Motion ease(Easing easing) {
        this.easing = easing;
        return this;
    }

    /** Runs once when the motion has reached its end. A cancelled motion never gets there. */
    public Motion then(Runnable action) {
        afterEnd = action;
        return this;
    }

    void start(float timeScale, Runnable whenDone) {
        this.timeScale = timeScale;
        this.whenDone = whenDone;
        Choreographer.getInstance().postFrameCallback(this);
    }

    void cancel() {
        Choreographer.getInstance().removeFrameCallback(this);
    }

    /** Jumps to the end. */
    void finish() {
        cancel();
        step.at(easing.at(1));
        whenDone.run();
        afterEnd.run();
    }

    @Override
    public void doFrame(long frameTimeNanos) {
        if (firstFrameNanos == NOT_STARTED) firstFrameNanos = frameTimeNanos;
        float passed = (frameTimeNanos - firstFrameNanos) / NANOS_PER_MILLI / timeScale - delayMillis;
        if (passed >= durationMillis) {
            finish();
            return;
        }
        if (passed >= 0) step.at(easing.at(passed / durationMillis));
        Choreographer.getInstance().postFrameCallback(this);
    }
}
