// SPDX-License-Identifier: GPL-3.0-only
package com.ccs.verba.game;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** One round: the secret word, the guesses and the hints taken. */
public final class Game {
    public static final int ATTEMPTS = 6;

    private final String answer;
    private final List<Guess> guesses = new ArrayList<>(ATTEMPTS);
    private final HintsTaken hints = new HintsTaken();

    public Game(String answer) {
        this.answer = answer;
    }

    public String getAnswer() {
        return answer;
    }

    public int getLength() {
        return answer.length();
    }

    public List<Guess> getGuesses() {
        return Collections.unmodifiableList(guesses);
    }

    public HintsTaken getHints() {
        return hints;
    }

    public boolean isWon() {
        return !guesses.isEmpty() && guesses.get(guesses.size() - 1).isCorrect();
    }

    public boolean isOver() {
        return isWon() || guesses.size() == ATTEMPTS;
    }

    boolean hasPlayed(String word) {
        for (Guess guess : guesses) {
            if (guess.getWord().equals(word)) return true;
        }
        return false;
    }

    Guess play(String word) {
        if (isOver()) throw new IllegalStateException("The round is over");
        Guess guess = GuessScorer.score(word, answer);
        guesses.add(guess);
        return guess;
    }
}
