// SPDX-License-Identifier: GPL-3.0-only
package com.ccs.verba.motion;

import android.content.Context;
import android.provider.Settings;

import java.util.ArrayList;
import java.util.List;

/**
 * Motions of one view. Follows the system animation speed, so people who switch animations off get
 * the final picture at once.
 */
public final class MotionSet {
    private final List<Motion> running = new ArrayList<>();
    private final float timeScale;

    public MotionSet(Context context) {
        timeScale = Settings.Global.getFloat(context.getContentResolver(),
                Settings.Global.ANIMATOR_DURATION_SCALE, 1);
    }

    public void play(Motion motion) {
        if (timeScale == 0) {
            motion.finish();
            return;
        }
        running.add(motion);
        motion.start(timeScale, () -> running.remove(motion));
    }

    /** Stops everything where it is. */
    public void cancel() {
        for (Motion motion : running) {
            motion.cancel();
        }
        running.clear();
    }

    /** Takes everything to its end right now. */
    public void finish() {
        for (Motion motion : new ArrayList<>(running)) {
            motion.finish();
        }
    }
}
