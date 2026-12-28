// SPDX-License-Identifier: GPL-3.0-only
package com.ccs.verba.game;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import com.ccs.verba.words.Glossary;
import com.ccs.verba.words.ProjectFiles;

import org.junit.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public final class KnowledgeTest {

    @Test
    public void keepsTheBestMarkOfALetter() {
        Game game = new Game("speed");
        game.play("erase");
        assertEquals(Mark.PRESENT, new Knowledge(game).getMark('e'));
        game.play("abbey");
        assertEquals(Mark.EXACT, new Knowledge(game).getMark('e'));
        game.play("eject");
        assertEquals(Mark.EXACT, new Knowledge(game).getMark('e'));
        assertEquals(Mark.ABSENT, new Knowledge(game).getMark('a'));
        assertNull(new Knowledge(game).getMark('z'));
    }

    @Test
    public void learnsFromHints() {
        Game game = new Game("vista");
        game.getHints().open(2);
        game.getHints().remove(List.of('q', 'x'));
        Knowledge knowledge = new Knowledge(game);
        assertEquals(Mark.EXACT, knowledge.getMark('s'));
        assertEquals(Mark.ABSENT, knowledge.getMark('q'));
        assertTrue(knowledge.isSolved(2));
    }

    /** The pattern must leave exactly the words that would have got the same marks. */
    @Test
    public void patternAgreesWithTheRules() {
        Random random = new Random(7);
        Glossary glossary = new Glossary(new ProjectFiles());
        for (int length = 5; length <= 8; length++) {
            List<String> words = new ArrayList<>();
            for (int i = 0; i < glossary.size(length); i++) {
                words.add(glossary.get(length, i).getWord());
            }
            for (int round = 0; round < 60; round++) {
                Game game = new Game(words.get(random.nextInt(words.size())));
                while (!game.isOver() && game.getGuesses().size() < 3) {
                    game.play(words.get(random.nextInt(words.size())));
                }
                assertEquals(game.getAnswer(), countByRules(words, game),
                        glossary.count(new Knowledge(game).getPattern()));
            }
        }
    }

    private static int countByRules(List<String> words, Game game) {
        int count = 0;
        for (String word : words) {
            boolean possible = true;
            for (Guess guess : game.getGuesses()) {
                possible &= hasSameMarks(guess, GuessScorer.score(guess.getWord(), word));
            }
            if (possible) count++;
        }
        return count;
    }

    private static boolean hasSameMarks(Guess one, Guess other) {
        for (int i = 0; i < one.getLength(); i++) {
            if (one.getMark(i) != other.getMark(i)) return false;
        }
        return true;
    }
}
