// SPDX-License-Identifier: GPL-3.0-only
package com.ccs.verba.game;

import com.ccs.verba.stats.StatsService;
import com.ccs.verba.words.Dictionary;
import com.ccs.verba.words.Glossary;
import com.ccs.verba.words.WordDeck;
import com.ccs.verba.words.WordEntry;

/** Runs the rounds: deals words, accepts guesses and hints, and saves every step. */
public final class GameService {
    private final Dictionary dictionary;
    private final Glossary glossary;
    private final WordDeck deck;
    private final GameStore games;
    private final HintService hints;
    private final StatsService stats;
    private Game game;

    public GameService(Dictionary dictionary, Glossary glossary, WordDeck deck, GameStore games,
                       HintService hints, StatsService stats) {
        this.dictionary = dictionary;
        this.glossary = glossary;
        this.deck = deck;
        this.games = games;
        this.hints = hints;
        this.stats = stats;
    }

    /** Continues the saved round with this word length or starts a new one. */
    public Game open(int length) {
        game = games.load(length);
        // An update of the app may drop a word from the glossary.
        if (game == null || glossary.find(game.getAnswer()) == null) startNew(length);
        return game;
    }

    /** Starts the next round with the same word length. */
    public Game startNext() {
        return startNew(game.getLength());
    }

    public Game getGame() {
        return game;
    }

    public Submission submit(String word) {
        if (word.length() < game.getLength()) {
            return Submission.refuse(Submission.Refusal.TOO_SHORT);
        }
        if (game.hasPlayed(word)) {
            return Submission.refuse(Submission.Refusal.ALREADY_PLAYED);
        }
        if (!dictionary.contains(word)) {
            return Submission.refuse(Submission.Refusal.UNKNOWN_WORD);
        }
        Guess guess = game.play(word);
        games.save(game);
        if (game.isOver()) countResult();
        return Submission.accept(guess);
    }

    public int countHintsLeft(HintType type) {
        return hints.countLeft(game, type);
    }

    public void takeHint(HintType type) {
        hints.take(game, type);
        games.save(game);
    }

    /** How many words agree with everything the player knows. */
    public int countPossibleAnswers() {
        return glossary.count(new Knowledge(game).getPattern());
    }

    /** The meaning of the secret word. */
    public WordEntry explain() {
        return glossary.find(game.getAnswer());
    }

    private void countResult() {
        if (game.isWon()) {
            stats.recordWin(game.getLength(), game.getGuesses().size());
        } else {
            stats.recordLoss(game.getLength());
        }
    }

    private Game startNew(int length) {
        game = new Game(deck.next(length));
        games.save(game);
        return game;
    }
}
