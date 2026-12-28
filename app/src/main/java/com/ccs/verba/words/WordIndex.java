// SPDX-License-Identifier: GPL-3.0-only
package com.ccs.verba.words;

/** A sorted word file. Every line starts with a word; a tab and more text may follow. */
public interface WordIndex {

    int size();

    /** The number of the line that starts with this word, or -1. */
    int find(String word);

    String line(int index);

    /** How many words agree with the pattern. */
    int count(WordPattern pattern);

    /** Opens word files, so that services do not care where the files are. */
    interface Loader {
        WordIndex load(String path);
    }
}
