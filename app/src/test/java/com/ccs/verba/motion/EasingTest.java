// SPDX-License-Identifier: GPL-3.0-only
package com.ccs.verba.motion;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public final class EasingTest {
    private static final float DELTA = 0.0001f;

    @Test
    public void everyMotionStartsAndEndsWhereItShould() {
        for (Easing easing : new Easing[]{Easing.LINEAR, Easing.OUT, Easing.IN_OUT, Easing.OVERSHOOT}) {
            assertEquals(0, easing.at(0), DELTA);
            assertEquals(1, easing.at(1), DELTA);
        }
    }

    @Test
    public void overshootFliesPastTheTarget() {
        assertTrue(Easing.OVERSHOOT.at(0.7f) > 1);
    }
}
