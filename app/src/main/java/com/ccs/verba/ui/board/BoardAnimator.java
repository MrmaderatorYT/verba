// SPDX-License-Identifier: GPL-3.0-only
package com.ccs.verba.ui.board;

import android.content.Context;

import com.ccs.verba.R;
import com.ccs.verba.motion.Easing;
import com.ccs.verba.motion.Motion;
import com.ccs.verba.motion.MotionSet;
import com.ccs.verba.ui.box.BoxStyle;

/** Scenes that tiles can play. */
final class BoardAnimator {
    private static final int POP_MILLIS = 140;
    private static final int FLIP_MILLIS = 460;
    /** A whole word opens in about the same time whatever its length is. */
    private static final int FLIP_SPREAD_MILLIS = 850;
    private static final int SHAKE_MILLIS = 420;
    private static final int SHAKE_SWINGS = 3;
    private static final int JUMP_MILLIS = 420;
    private static final int JUMP_SPREAD_MILLIS = 380;
    private static final int SWEEP_MILLIS = 260;
    private static final int SWEEP_STEP_MILLIS = 22;

    private final MotionSet motions;
    /** Motions that replace the whole grid. */
    private final MotionSet changes;
    private final float shakeDistance;

    BoardAnimator(Context context) {
        motions = new MotionSet(context);
        changes = new MotionSet(context);
        shakeDistance = context.getResources().getDimension(R.dimen.shake_distance);
    }

    void cancel() {
        motions.cancel();
        changes.cancel();
    }

    /** Completes the change of the grid at once, so that a fast player does not have to wait. */
    void finishChange() {
        changes.finish();
    }

    /** A typed letter lands on its tile. */
    void pop(TileView tile) {
        motions.play(new Motion(POP_MILLIS, value -> tile.setScale(1.12f - 0.12f * value)));
    }

    /** Tiles turn over one by one, and then their corners grow into the shape of the mark. */
    void flip(TileView[] row, BoxStyle[] targets, Runnable afterEnd) {
        for (int i = 0; i < row.length; i++) {
            TileView tile = row[i];
            BoxStyle front = tile.getStyle();
            BoxStyle back = targets[i];
            Motion turn = new Motion(FLIP_MILLIS, value -> {
                boolean frontIsUp = value < 0.5f;
                tile.setRotationX(frontIsUp ? -180 * value : 180 * (1 - value));
                float grown = Easing.OVERSHOOT.at(Math.max(0, 2 * value - 1));
                tile.setStyle(frontIsUp ? front : back.toSquare().mix(back, grown));
            });
            turn.ease(Easing.IN_OUT).delay((long) FLIP_SPREAD_MILLIS * i / row.length);
            if (i == row.length - 1) turn.then(afterEnd);
            motions.play(turn);
        }
    }

    /** The word is not accepted. */
    void shake(TileView[] row) {
        for (TileView tile : row) {
            motions.play(new Motion(SHAKE_MILLIS, value -> {
                double swing = Math.sin(value * SHAKE_SWINGS * 2 * Math.PI);
                tile.setTranslationX((float) swing * (1 - value) * shakeDistance);
            }).ease(Easing.LINEAR));
        }
    }

    /** The guessed word jumps for joy like a wave. */
    void jump(TileView[] row, Runnable afterEnd) {
        for (int i = 0; i < row.length; i++) {
            TileView tile = row[i];
            Motion jump = new Motion(JUMP_MILLIS, value -> {
                float height = (float) Math.sin(value * Math.PI);
                tile.setTranslationY(-0.4f * tile.getHeight() * height);
                tile.setScale(1 + 0.06f * height);
            });
            jump.ease(Easing.IN_OUT).delay((long) JUMP_SPREAD_MILLIS * i / row.length);
            if (i == row.length - 1) jump.then(afterEnd);
            motions.play(jump);
        }
    }

    /** Old letters fade away in a wave that starts in the corner. */
    void sweep(TileView[][] tiles, BoxStyle empty) {
        for (int row = 0; row < tiles.length; row++) {
            for (int column = 0; column < tiles[row].length; column++) {
                TileView tile = tiles[row][column];
                BoxStyle old = tile.getStyle();
                if (old == empty) continue;
                changes.play(new Motion(SWEEP_MILLIS, value -> tile.setStyle(old.mix(empty, value)))
                        .delay((long) SWEEP_STEP_MILLIS * (row + column))
                        .then(() -> tile.show("", empty)));
            }
        }
    }

    /** A new grid of tiles comes in. */
    void appear(TileView[][] tiles) {
        for (int row = 0; row < tiles.length; row++) {
            for (int column = 0; column < tiles[row].length; column++) {
                TileView tile = tiles[row][column];
                tile.setAlpha(0);
                changes.play(new Motion(SWEEP_MILLIS, value -> {
                    tile.setAlpha(value);
                    tile.setScale(0.8f + 0.2f * value);
                }).delay((long) SWEEP_STEP_MILLIS * (row + column)));
            }
        }
    }
}
