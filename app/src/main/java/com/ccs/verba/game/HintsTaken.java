// SPDX-License-Identifier: GPL-3.0-only
package com.ccs.verba.game;

import java.util.Collection;
import java.util.Collections;
import java.util.SortedSet;
import java.util.TreeSet;

/** What the hints of one round have shown so far. */
public final class HintsTaken {
    private final SortedSet<Integer> openPositions = new TreeSet<>();
    private final SortedSet<Character> removedLetters = new TreeSet<>();
    private boolean meaningShown;

    public boolean isMeaningShown() {
        return meaningShown;
    }

    void showMeaning() {
        meaningShown = true;
    }

    public SortedSet<Integer> getOpenPositions() {
        return Collections.unmodifiableSortedSet(openPositions);
    }

    void open(int position) {
        openPositions.add(position);
    }

    public SortedSet<Character> getRemovedLetters() {
        return Collections.unmodifiableSortedSet(removedLetters);
    }

    void remove(Collection<Character> letters) {
        removedLetters.addAll(letters);
    }

    /** How many times this hint has been taken. */
    int count(HintType type) {
        return switch (type) {
            case MEANING -> meaningShown ? 1 : 0;
            case LETTER -> openPositions.size();
            case REMOVE -> removedLetters.isEmpty() ? 0 : 1;
        };
    }

    /** How many hints of all kinds have been taken. */
    public int count() {
        int count = 0;
        for (HintType type : HintType.values()) {
            count += count(type);
        }
        return count;
    }
}
