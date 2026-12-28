// SPDX-License-Identifier: GPL-3.0-only
package com.ccs.verba.ui.box;

import android.graphics.Color;

/**
 * Look of a letter box. The shape repeats what the color says, so the game can be played without
 * telling colors apart: a square means "no such letter", a leaf "another place" and a circle
 * "right place".
 *
 * <p>Two looks can be mixed. This is how boxes are animated.
 */
public final class BoxStyle {
    private final int fill;
    private final int stroke;
    private final int ink;
    private final float leafCorners;
    private final float otherCorners;

    /**
     * @param leafCorners  how round the top left and the bottom right corners are, 0 to 1
     * @param otherCorners how round the other two corners are, 0 to 1
     */
    BoxStyle(int fill, int stroke, int ink, float leafCorners, float otherCorners) {
        this.fill = fill;
        this.stroke = stroke;
        this.ink = ink;
        this.leafCorners = leafCorners;
        this.otherCorners = otherCorners;
    }

    int getFill() {
        return fill;
    }

    int getStroke() {
        return stroke;
    }

    int getInk() {
        return ink;
    }

    float getLeafCorners() {
        return leafCorners;
    }

    float getOtherCorners() {
        return otherCorners;
    }

    /** The same colors in a plain square. */
    public BoxStyle toSquare() {
        return new BoxStyle(fill, stroke, ink, 0, 0);
    }

    /** A look between this one and the other: 0 is this one, 1 is the other. */
    public BoxStyle mix(BoxStyle other, float amount) {
        return new BoxStyle(
                mixColors(fill, other.fill, amount),
                mixColors(stroke, other.stroke, amount),
                mixColors(ink, other.ink, amount),
                mixNumbers(leafCorners, other.leafCorners, amount),
                mixNumbers(otherCorners, other.otherCorners, amount));
    }

    private static float mixNumbers(float from, float to, float amount) {
        return from + (to - from) * amount;
    }

    private static int mixColors(int from, int to, float amount) {
        // Motions may overshoot, colors must not.
        float share = Math.max(0, Math.min(1, amount));
        return Color.argb(
                Math.round(mixNumbers(Color.alpha(from), Color.alpha(to), share)),
                Math.round(mixNumbers(Color.red(from), Color.red(to), share)),
                Math.round(mixNumbers(Color.green(from), Color.green(to), share)),
                Math.round(mixNumbers(Color.blue(from), Color.blue(to), share)));
    }
}
