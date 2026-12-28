// SPDX-License-Identifier: GPL-3.0-only
package com.ccs.verba.game;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.List;

public final class GameCodecTest {

    @Test
    public void restoresAFreshRound() {
        Game game = GameCodec.decode(GameCodec.encode(new Game("vista")));
        assertEquals("vista", game.getAnswer());
        assertTrue(game.getGuesses().isEmpty());
        assertEquals(0, game.getHints().count());
    }

    @Test
    public void restoresGuessesAndHints() {
        Game game = new Game("vista");
        game.play("crane");
        game.play("altar");
        game.getHints().showMeaning();
        game.getHints().open(0);
        game.getHints().open(4);
        game.getHints().remove(List.of('q', 'z'));

        Game restored = GameCodec.decode(GameCodec.encode(game));
        assertEquals("altar", restored.getGuesses().get(1).getWord());
        assertEquals(Mark.PRESENT, restored.getGuesses().get(1).getMark(0));
        assertEquals(game.getHints().getOpenPositions(), restored.getHints().getOpenPositions());
        assertEquals(game.getHints().getRemovedLetters(), restored.getHints().getRemovedLetters());
        assertTrue(restored.getHints().isMeaningShown());
        assertFalse(restored.isOver());
    }
}
