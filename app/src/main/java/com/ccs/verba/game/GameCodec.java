// SPDX-License-Identifier: GPL-3.0-only
package com.ccs.verba.game;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/**
 * Turns a round into one line of text and back:
 * {@code answer|guess,guess|meaning shown|open positions|removed letters}.
 */
final class GameCodec {
    private static final String FIELD = "|";
    private static final String ITEM = ",";
    private static final String YES = "1";
    private static final String NO = "0";

    private GameCodec() {
    }

    static String encode(Game game) {
        StringBuilder words = new StringBuilder();
        for (Guess guess : game.getGuesses()) {
            if (words.length() > 0) words.append(ITEM);
            words.append(guess.getWord());
        }
        HintsTaken hints = game.getHints();
        StringBuilder positions = new StringBuilder();
        for (int position : hints.getOpenPositions()) {
            positions.append(position);
        }
        StringBuilder letters = new StringBuilder();
        for (char letter : hints.getRemovedLetters()) {
            letters.append(letter);
        }
        return game.getAnswer() + FIELD + words + FIELD + (hints.isMeaningShown() ? YES : NO)
                + FIELD + positions + FIELD + letters;
    }

    static Game decode(String text) {
        String[] fields = text.split(Pattern.quote(FIELD), -1);
        Game game = new Game(fields[0]);
        for (String word : fields[1].split(ITEM)) {
            if (!word.isEmpty()) game.play(word);
        }
        HintsTaken hints = game.getHints();
        if (fields[2].equals(YES)) hints.showMeaning();
        for (char position : fields[3].toCharArray()) {
            hints.open(Character.digit(position, 10));
        }
        List<Character> letters = new ArrayList<>();
        for (char letter : fields[4].toCharArray()) {
            letters.add(letter);
        }
        hints.remove(letters);
        return game;
    }
}
