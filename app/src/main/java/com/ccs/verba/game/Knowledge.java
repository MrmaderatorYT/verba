// SPDX-License-Identifier: GPL-3.0-only
package com.ccs.verba.game;

import com.ccs.verba.words.Alphabet;
import com.ccs.verba.words.WordPattern;

/** Everything the player has learned about the answer from the guesses and the hints. */
public final class Knowledge {
    private final Mark[] letters = new Mark[Alphabet.SIZE];
    private final boolean[] solved;
    private final WordPattern pattern;

    public Knowledge(Game game) {
        solved = new boolean[game.getLength()];
        pattern = new WordPattern(game.getLength());

        for (Guess guess : game.getGuesses()) {
            learnFrom(guess);
        }
        for (int position : game.getHints().getOpenPositions()) {
            learnExact(position, game.getAnswer().charAt(position));
        }
        for (char letter : game.getHints().getRemovedLetters()) {
            improve(letter, Mark.ABSENT);
            pattern.requireAtMost(letter, 0);
        }
    }

    /** The best mark known for the letter, or {@code null} when nothing is known yet. */
    public Mark getMark(char letter) {
        return letters[Alphabet.indexOf(letter)];
    }

    /** Whether the letter in this position is known. */
    public boolean isSolved(int position) {
        return solved[position];
    }

    /** The same knowledge as a pattern that possible answers match. */
    public WordPattern getPattern() {
        return pattern;
    }

    private void learnFrom(Guess guess) {
        int[] found = new int[Alphabet.SIZE];
        for (int i = 0; i < guess.getLength(); i++) {
            char letter = guess.getLetter(i);
            Mark mark = guess.getMark(i);
            if (mark == Mark.EXACT) {
                learnExact(i, letter);
            } else {
                improve(letter, mark);
                pattern.forbid(i, letter);
            }
            if (mark != Mark.ABSENT) found[Alphabet.indexOf(letter)]++;
        }
        for (int i = 0; i < guess.getLength(); i++) {
            char letter = guess.getLetter(i);
            int times = found[Alphabet.indexOf(letter)];
            pattern.requireAtLeast(letter, times);
            // An absent mark next to found ones means there are no more of this letter.
            if (guess.getMark(i) == Mark.ABSENT) pattern.requireAtMost(letter, times);
        }
    }

    private void learnExact(int position, char letter) {
        improve(letter, Mark.EXACT);
        solved[position] = true;
        pattern.require(position, letter);
    }

    private void improve(char letter, Mark mark) {
        int index = Alphabet.indexOf(letter);
        if (letters[index] == null || letters[index].compareTo(mark) < 0) {
            letters[index] = mark;
        }
    }
}
