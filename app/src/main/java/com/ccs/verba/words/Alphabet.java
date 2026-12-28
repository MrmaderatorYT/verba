// SPDX-License-Identifier: GPL-3.0-only
package com.ccs.verba.words;

/** The English alphabet as numbers: 'a' is 0 and 'z' is 25. */
public final class Alphabet {
    public static final int SIZE = 26;

    private Alphabet() {
    }

    public static int indexOf(char letter) {
        return letter - 'a';
    }

    public static char letterAt(int index) {
        return (char) ('a' + index);
    }
}
