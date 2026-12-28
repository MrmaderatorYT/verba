// SPDX-License-Identifier: GPL-3.0-only
package com.ccs.verba.words;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import com.ccs.verba.storage.MemoryStore;

import org.junit.Test;

import java.util.HashSet;
import java.util.Random;
import java.util.Set;

public final class WordDeckTest {
    private final Glossary glossary = new Glossary(path -> MemoryWordIndex.of(
            "apple\tn\t.\t.", "bread\tn\t.\t.", "chair\tn\t.\t.", "dream\tn\t.\t.", "earth\tn\t.\t."));
    private final MemoryStore store = new MemoryStore();

    @Test
    public void nothingRepeatsUntilAllWordsAreDealt() {
        WordDeck deck = new WordDeck(glossary, store, new Random(1));
        for (int round = 0; round < 10; round++) {
            Set<String> dealt = new HashSet<>();
            for (int i = 0; i < glossary.size(5); i++) {
                assertTrue(dealt.add(deck.next(5)));
            }
        }
    }

    @Test
    public void restartOfTheAppDoesNotShuffleTheDeck() {
        Set<String> dealt = new HashSet<>();
        for (int i = 0; i < glossary.size(5); i++) {
            dealt.add(new WordDeck(glossary, store, new Random(i)).next(5));
        }
        assertEquals(glossary.size(5), dealt.size());
    }
}
