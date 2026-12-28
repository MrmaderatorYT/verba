// SPDX-License-Identifier: GPL-3.0-only
package com.ccs.verba.game;

import com.ccs.verba.words.Alphabet;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/** Decides which hints are left and what each of them shows. */
public final class HintService {
    static final int LETTERS_TO_REMOVE = 5;

    private final Random random;

    public HintService(Random random) {
        this.random = random;
    }

    /** How many more times the hint can be taken and still tell something new. */
    public int countLeft(Game game, HintType type) {
        if (game.isOver()) return 0;
        int left = type.getLimit(game.getLength()) - game.getHints().count(type);
        return switch (type) {
            case MEANING -> left;
            case LETTER -> Math.min(left, findHiddenPositions(game).size());
            case REMOVE -> findExtraLetters(game).isEmpty() ? 0 : left;
        };
    }

    void take(Game game, HintType type) {
        if (countLeft(game, type) <= 0) throw new IllegalStateException("No hint left: " + type);
        HintsTaken hints = game.getHints();
        switch (type) {
            case MEANING -> hints.showMeaning();
            case LETTER -> {
                List<Integer> positions = findHiddenPositions(game);
                hints.open(positions.get(random.nextInt(positions.size())));
            }
            case REMOVE -> {
                List<Character> letters = findExtraLetters(game);
                Collections.shuffle(letters, random);
                hints.remove(letters.subList(0, Math.min(LETTERS_TO_REMOVE, letters.size())));
            }
        }
    }

    /** Positions whose letter the player does not know yet. */
    private static List<Integer> findHiddenPositions(Game game) {
        Knowledge knowledge = new Knowledge(game);
        List<Integer> positions = new ArrayList<>();
        for (int i = 0; i < game.getLength(); i++) {
            if (!knowledge.isSolved(i)) positions.add(i);
        }
        return positions;
    }

    /** Letters that are not in the answer while the player does not know that yet. */
    private static List<Character> findExtraLetters(Game game) {
        Knowledge knowledge = new Knowledge(game);
        List<Character> letters = new ArrayList<>();
        for (int i = 0; i < Alphabet.SIZE; i++) {
            char letter = Alphabet.letterAt(i);
            boolean unknown = knowledge.getMark(letter) == null;
            if (unknown && game.getAnswer().indexOf(letter) < 0) letters.add(letter);
        }
        return letters;
    }
}
