// SPDX-License-Identifier: GPL-3.0-only
package com.ccs.verba.motion;

/** Pace of a motion: maps the passed share of time, 0 to 1, to the share of the way. */
public interface Easing {

    float at(float time);

    /** Even speed. */
    Easing LINEAR = time -> time;

    /** Fast at first, then slows down. */
    Easing OUT = time -> {
        float rest = 1 - time;
        return 1 - rest * rest * rest;
    };

    /** Slow, fast, slow. */
    Easing IN_OUT = time -> time * time * (3 - 2 * time);

    /** Flies a little past the target and comes back. */
    Easing OVERSHOOT = time -> {
        float strength = 1.7f;
        float rest = time - 1;
        return 1 + rest * rest * ((strength + 1) * rest + strength);
    };
}
