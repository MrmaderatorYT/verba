// SPDX-License-Identifier: GPL-3.0-only
package com.ccs.verba.game;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public final class GuessScorerTest {

    @Test
    public void marksEveryLetter() {
        assertEquals("=====", score("vista", "vista"));
        assertEquals(".....", score("vista", "pound"));
        assertEquals("~~~~~", score("later", "alert"));
        assertEquals("===..", score("crane", "crash"));
    }

    @Test
    public void repeatedLetterIsMarkedAsManyTimesAsItOccurs() {
        assertEquals("..~.~", score("speed", "abide"));
        assertEquals("~.~~.", score("speed", "erase"));
        assertEquals("=.=..", score("speed", "steal"));
        assertEquals(".~=~.", score("speed", "crepe"));
    }

    @Test
    public void rightPlaceIsCountedFirst() {
        assertEquals("....=", score("eerie", "ample"));
        assertEquals("~.~.=", score("eerie", "there"));
    }

    private static String score(String word, String answer) {
        Guess guess = GuessScorer.score(word, answer);
        StringBuilder marks = new StringBuilder();
        for (int i = 0; i < guess.getLength(); i++) {
            marks.append(switch (guess.getMark(i)) {
                case EXACT -> '=';
                case PRESENT -> '~';
                case ABSENT -> '.';
            });
        }
        return marks.toString();
    }
}
