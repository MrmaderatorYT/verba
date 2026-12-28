// SPDX-License-Identifier: GPL-3.0-only
package com.ccs.verba.words;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Checks the word files themselves: a broken line would break the game for a player. */
public final class WordFilesTest {
    private static final List<String> PARTS_OF_SPEECH =
            Arrays.asList("n", "v", "adj", "adv", "prep", "conj", "pron", "det", "num", "int");

    @Test
    public void dictionaryHasMoreThanHundredThousandWords() {
        assertTrue(new Dictionary(new ProjectFiles()).size() > 100_000);
    }

    @Test
    public void wordsAreSortedAndHaveTheRightLength() {
        for (int length = WordLengths.MIN; length <= WordLengths.MAX; length++) {
            checkWords(ProjectFiles.read("words/" + length + ".txt"), length);
            checkWords(ProjectFiles.read("glossary/" + length + ".tsv"), length);
        }
    }

    @Test
    public void everySecretWordCanBeTyped() {
        for (int length = WordLengths.MIN; length <= WordLengths.MAX; length++) {
            MemoryWordIndex words = ProjectFiles.read("words/" + length + ".txt");
            Set<String> accepted = new HashSet<>();
            for (int i = 0; i < words.size(); i++) {
                accepted.add(words.wordAt(i));
            }
            MemoryWordIndex glossary = ProjectFiles.read("glossary/" + length + ".tsv");
            for (int i = 0; i < glossary.size(); i++) {
                assertTrue(glossary.wordAt(i), accepted.contains(glossary.wordAt(i)));
            }
        }
    }

    @Test
    public void everySecretWordIsExplained() {
        Glossary glossary = new Glossary(new ProjectFiles());
        for (int length = WordLengths.MIN; length <= WordLengths.MAX; length++) {
            for (int i = 0; i < glossary.size(length); i++) {
                WordEntry entry = glossary.get(length, i);
                String word = entry.getWord();
                assertTrue(word, PARTS_OF_SPEECH.contains(entry.getPartOfSpeech()));
                assertTrue(word, entry.getDefinition().length() > 5);
                assertTrue(word, entry.getTranslation().matches("[А-ЩЬЮЯЄІЇҐа-щьюяєіїґ’ ,;()./—-]+"));
                // The meaning is also a hint, so it must not name the word.
                assertFalse(word, entry.getDefinition().toLowerCase().matches(".*\\b" + word + "\\b.*"));
            }
        }
    }

    private static void checkWords(MemoryWordIndex index, int length) {
        String previous = "";
        for (int i = 0; i < index.size(); i++) {
            String word = index.wordAt(i);
            assertEquals(word, length, word.length());
            assertTrue(word, word.matches("[a-z]+"));
            assertTrue(word, previous.compareTo(word) < 0);
            previous = word;
        }
    }
}
