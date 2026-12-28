// SPDX-License-Identifier: GPL-3.0-only
package com.ccs.verba.words;

/** Word lengths the game can be played with. There is a word file for each of them. */
public final class WordLengths {
    public static final int MIN = 5;
    public static final int MAX = 8;
    public static final int COUNT = MAX - MIN + 1;

    private WordLengths() {
    }
}
