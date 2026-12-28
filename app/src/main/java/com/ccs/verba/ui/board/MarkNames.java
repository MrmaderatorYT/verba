// SPDX-License-Identifier: GPL-3.0-only
package com.ccs.verba.ui.board;

import android.content.Context;

import com.ccs.verba.R;
import com.ccs.verba.game.Guess;
import com.ccs.verba.game.Mark;

/** Says marks in words for people who use a screen reader. */
final class MarkNames {
    private final Context context;

    MarkNames(Context context) {
        this.context = context;
    }

    /** "A, right place". */
    String describe(Guess guess, int position) {
        return context.getString(R.string.letter_with_mark,
                String.valueOf(guess.getLetter(position)), context.getString(getName(guess.getMark(position))));
    }

    /** The whole guess, letter by letter. */
    String describe(Guess guess) {
        StringBuilder text = new StringBuilder(guess.getWord()).append(": ");
        for (int i = 0; i < guess.getLength(); i++) {
            if (i > 0) text.append("; ");
            text.append(describe(guess, i));
        }
        return text.toString();
    }

    private static int getName(Mark mark) {
        return switch (mark) {
            case ABSENT -> R.string.mark_absent;
            case PRESENT -> R.string.mark_present;
            case EXACT -> R.string.mark_exact;
        };
    }
}
