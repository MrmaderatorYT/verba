// SPDX-License-Identifier: GPL-3.0-only
package com.ccs.verba.words;

/** A word with its explanation. */
public final class WordEntry {
    private final String word;
    private final String partOfSpeech;
    private final String definition;
    private final String translation;

    public WordEntry(String word, String partOfSpeech, String definition, String translation) {
        this.word = word;
        this.partOfSpeech = partOfSpeech;
        this.definition = definition;
        this.translation = translation;
    }

    public String getWord() {
        return word;
    }

    /** Short code: n, v, adj, adv, prep, conj, pron, det, num or int. */
    public String getPartOfSpeech() {
        return partOfSpeech;
    }

    /** What the word means, in simple English. */
    public String getDefinition() {
        return definition;
    }

    /** The same meaning in Ukrainian. */
    public String getTranslation() {
        return translation;
    }
}
