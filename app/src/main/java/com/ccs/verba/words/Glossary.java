// SPDX-License-Identifier: GPL-3.0-only
package com.ccs.verba.words;

/** The words the game can ask, each with a simple explanation. */
public final class Glossary {
    private static final String COLUMN_BREAK = "\t";

    private final WordFiles files;

    public Glossary(WordIndex.Loader loader) {
        files = new WordFiles(loader, "glossary/%d.tsv");
    }

    public int size(int length) {
        return files.ofLength(length).size();
    }

    public WordEntry get(int length, int index) {
        String[] columns = files.ofLength(length).line(index).split(COLUMN_BREAK, -1);
        return new WordEntry(columns[0], columns[1], columns[2], columns[3]);
    }

    /** The explanation of a word, or {@code null} when the game never asks this word. */
    public WordEntry find(String word) {
        int index = files.ofLength(word.length()).find(word);
        return index < 0 ? null : get(word.length(), index);
    }

    /** How many words could still be the answer. */
    public int count(WordPattern pattern) {
        return files.ofLength(pattern.getLength()).count(pattern);
    }
}
