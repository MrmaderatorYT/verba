// SPDX-License-Identifier: GPL-3.0-only
package com.ccs.verba.words;

/** Every word the game accepts as a guess: more than 100 000 of them. */
public final class Dictionary {
    private final WordFiles files;

    public Dictionary(WordIndex.Loader loader) {
        files = new WordFiles(loader, "words/%d.txt");
    }

    public boolean contains(String word) {
        return files.ofLength(word.length()).find(word) >= 0;
    }

    /** The number of words of all lengths. */
    public int size() {
        int size = 0;
        for (int length = WordLengths.MIN; length <= WordLengths.MAX; length++) {
            size += files.ofLength(length).size();
        }
        return size;
    }
}
