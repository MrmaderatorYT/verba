// SPDX-License-Identifier: GPL-3.0-only
package com.ccs.verba.ui.box;

import android.content.Context;
import android.graphics.Color;

import com.ccs.verba.R;
import com.ccs.verba.game.Mark;
import com.ccs.verba.ui.Colors;

/** All looks a letter box can have. */
public final class BoxStyles {
    private final BoxStyle empty;
    private final BoxStyle typed;
    private final BoxStyle hinted;
    private final BoxStyle key;
    private final BoxStyle absent;
    private final BoxStyle present;
    private final BoxStyle exact;

    public BoxStyles(Context context) {
        int line = Colors.get(context, R.color.line);
        int ink = Colors.get(context, R.color.ink);
        int markInk = Colors.get(context, R.color.mark_ink);
        int exactFill = Colors.get(context, R.color.mark_exact);

        empty = new BoxStyle(Color.TRANSPARENT, line, Color.TRANSPARENT, 0, 0);
        typed = new BoxStyle(Color.TRANSPARENT, Colors.get(context, R.color.ink_dim), ink, 0, 0);
        hinted = new BoxStyle(Color.TRANSPARENT, exactFill, exactFill, 1, 1);
        key = new BoxStyle(Colors.get(context, R.color.key), Color.TRANSPARENT, ink, 0, 0);
        absent = new BoxStyle(Colors.get(context, R.color.mark_absent), Color.TRANSPARENT,
                Colors.get(context, R.color.mark_absent_ink), 0, 0);
        present = new BoxStyle(Colors.get(context, R.color.mark_present), Color.TRANSPARENT, markInk, 1, 0);
        exact = new BoxStyle(exactFill, Color.TRANSPARENT, markInk, 1, 1);
    }

    public BoxStyle getEmpty() {
        return empty;
    }

    /** A letter the player has typed but not sent yet. */
    public BoxStyle getTyped() {
        return typed;
    }

    /** A letter opened by a hint. */
    public BoxStyle getHinted() {
        return hinted;
    }

    /** A key whose letter has not been tried yet. */
    public BoxStyle getKey() {
        return key;
    }

    public BoxStyle get(Mark mark) {
        return switch (mark) {
            case ABSENT -> absent;
            case PRESENT -> present;
            case EXACT -> exact;
        };
    }
}
