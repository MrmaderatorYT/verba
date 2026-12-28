// SPDX-License-Identifier: GPL-3.0-only
package com.ccs.verba.game;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.Random;

public final class HintServiceTest {
    private final HintService hints = new HintService(new Random(3));

    @Test
    public void opensOnlyLettersThatAreNotKnownYet() {
        Game game = new Game("vista");
        game.play("vista".replace('a', 'o'));
        assertEquals(1, hints.countLeft(game, HintType.LETTER));
        hints.take(game, HintType.LETTER);
        assertTrue(game.getHints().getOpenPositions().contains(4));
        assertEquals(0, hints.countLeft(game, HintType.LETTER));
    }

    @Test
    public void longerWordsHaveMoreLettersToOpen() {
        assertEquals(2, hints.countLeft(new Game("vista"), HintType.LETTER));
        assertEquals(4, hints.countLeft(new Game("mountain"), HintType.LETTER));
    }

    @Test
    public void removesOnlyLettersThatAreNotInTheWord() {
        for (int i = 0; i < 50; i++) {
            Game game = new Game("vista");
            game.play("crane");
            hints.take(game, HintType.REMOVE);
            assertEquals(HintService.LETTERS_TO_REMOVE, game.getHints().getRemovedLetters().size());
            for (char letter : game.getHints().getRemovedLetters()) {
                assertTrue(game.getAnswer().indexOf(letter) < 0);
                assertTrue("already known: " + letter, "crane".indexOf(letter) < 0);
            }
        }
    }

    @Test
    public void everyHintHasALimit() {
        Game game = new Game("vista");
        for (HintType type : HintType.values()) {
            for (int left = hints.countLeft(game, type); left > 0; left--) {
                hints.take(game, type);
            }
            assertThrows(IllegalStateException.class, () -> hints.take(game, type));
        }
        assertEquals(4, game.getHints().count());
    }

    @Test
    public void nothingIsLeftAfterTheRound() {
        Game game = new Game("vista");
        game.play("vista");
        for (HintType type : HintType.values()) {
            assertEquals(0, hints.countLeft(game, type));
        }
    }
}
