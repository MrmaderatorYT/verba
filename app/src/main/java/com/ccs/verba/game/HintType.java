// SPDX-License-Identifier: GPL-3.0-only
package com.ccs.verba.game;

/** Kinds of help a player can ask for. */
public enum HintType {
    /** Explains the word without naming it. */
    MEANING,
    /** Opens one letter in its place. */
    LETTER,
    /** Takes away a few letters that are not in the word. */
    REMOVE;

    /** How many times the hint can be taken in one round. */
    int getLimit(int wordLength) {
        return this == LETTER ? wordLength / 2 : 1;
    }
}
