// SPDX-License-Identifier: GPL-3.0-only
package com.ccs.verba.words;

import java.util.Arrays;

/** What a word must look like to agree with everything the player knows so far. */
public final class WordPattern {
    private static final int ANY_LETTER = (1 << Alphabet.SIZE) - 1;

    private final int[] allowed;
    private final int[] atLeast = new int[Alphabet.SIZE];
    private final int[] atMost = new int[Alphabet.SIZE];

    /** Starts with a pattern that suits every word of this length. */
    public WordPattern(int length) {
        allowed = new int[length];
        Arrays.fill(allowed, ANY_LETTER);
        Arrays.fill(atMost, length);
    }

    public int getLength() {
        return allowed.length;
    }

    public void require(int position, char letter) {
        allowed[position] &= maskOf(letter);
    }

    public void forbid(int position, char letter) {
        allowed[position] &= ~maskOf(letter);
    }

    public void requireAtLeast(char letter, int times) {
        int index = Alphabet.indexOf(letter);
        atLeast[index] = Math.max(atLeast[index], times);
    }

    public void requireAtMost(char letter, int times) {
        int index = Alphabet.indexOf(letter);
        atMost[index] = Math.min(atMost[index], times);
    }

    /** For every position, a bit mask of the letters that may stand there. */
    int[] getAllowed() {
        return allowed;
    }

    /** For every letter, how many times it must occur. */
    int[] getAtLeast() {
        return atLeast;
    }

    /** For every letter, how many times it may occur. */
    int[] getAtMost() {
        return atMost;
    }

    private static int maskOf(char letter) {
        return 1 << Alphabet.indexOf(letter);
    }
}
