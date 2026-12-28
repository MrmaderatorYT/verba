// SPDX-License-Identifier: GPL-3.0-only
package com.ccs.verba.words;

import java.util.Locale;

/** Files of one kind, one per word length. Each is opened when it is needed for the first time. */
final class WordFiles {
    private final WordIndex.Loader loader;
    private final String pathPattern;
    private final WordIndex[] opened = new WordIndex[WordLengths.COUNT];

    /** @param pathPattern path with {@code %d} in place of the word length */
    WordFiles(WordIndex.Loader loader, String pathPattern) {
        this.loader = loader;
        this.pathPattern = pathPattern;
    }

    WordIndex ofLength(int length) {
        int slot = length - WordLengths.MIN;
        if (opened[slot] == null) {
            opened[slot] = loader.load(String.format(Locale.ROOT, pathPattern, length));
        }
        return opened[slot];
    }
}
