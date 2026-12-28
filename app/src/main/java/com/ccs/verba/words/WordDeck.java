// SPDX-License-Identifier: GPL-3.0-only
package com.ccs.verba.words;

import com.ccs.verba.storage.Store;

import java.util.Random;

/** Deals secret words like cards: nothing repeats until the whole shuffled deck has been played. */
public final class WordDeck {
    private static final String SEPARATOR = ":";

    private final Glossary glossary;
    private final Store store;
    private final Random random;

    public WordDeck(Glossary glossary, Store store, Random random) {
        this.glossary = glossary;
        this.store = store;
        this.random = random;
    }

    public String next(int length) {
        int size = glossary.size(length);
        String key = "deck." + length;

        // The seed stands for the whole shuffled order, so there is no need to store the order.
        long seed = random.nextLong();
        int position = 0;
        String saved = store.get(key);
        if (saved != null) {
            String[] parts = saved.split(SEPARATOR);
            int savedPosition = Integer.parseInt(parts[1]);
            if (savedPosition < size) {
                seed = Long.parseLong(parts[0]);
                position = savedPosition;
            }
        }
        store.put(key, seed + SEPARATOR + (position + 1));
        return glossary.get(length, shuffle(size, new Random(seed))[position]).getWord();
    }

    private static int[] shuffle(int size, Random random) {
        int[] order = new int[size];
        for (int i = 0; i < size; i++) {
            int other = random.nextInt(i + 1);
            order[i] = order[other];
            order[other] = i;
        }
        return order;
    }
}
