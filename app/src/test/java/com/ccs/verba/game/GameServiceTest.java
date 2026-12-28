// SPDX-License-Identifier: GPL-3.0-only
package com.ccs.verba.game;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;

import com.ccs.verba.stats.StatsService;
import com.ccs.verba.storage.MemoryStore;
import com.ccs.verba.words.Dictionary;
import com.ccs.verba.words.Glossary;
import com.ccs.verba.words.ProjectFiles;
import com.ccs.verba.words.WordDeck;

import org.junit.Test;

import java.util.Random;

public final class GameServiceTest {
    private static final String[] WRONG_WORDS = {"about", "crane", "light", "music", "enjoy", "world", "fjord"};

    private final MemoryStore store = new MemoryStore();
    private final StatsService stats = new StatsService(store, Game.ATTEMPTS);
    private final GameService service = createService();

    @Test
    public void refusedWordDoesNotCostAnAttempt() {
        service.open(5);
        String word = wrongWord(0);
        service.submit(word);
        assertEquals(Submission.Refusal.TOO_SHORT, service.submit("cat").getRefusal());
        assertEquals(Submission.Refusal.UNKNOWN_WORD, service.submit("zzzzz").getRefusal());
        assertEquals(Submission.Refusal.ALREADY_PLAYED, service.submit(word).getRefusal());
        assertEquals(1, service.getGame().getGuesses().size());
    }

    @Test
    public void winIsCountedOnce() {
        Game game = service.open(6);
        assertTrue(service.submit(game.getAnswer()).getGuess().isCorrect());
        assertTrue(game.isWon());
        createService().open(6);
        assertEquals(1, stats.load(6).getPlayed());
        assertEquals(1, stats.load(6).getWinsByAttempt()[0]);
        assertEquals(0, stats.load(5).getPlayed());
    }

    @Test
    public void sixWrongWordsLoseTheRound() {
        service.open(5);
        for (int i = 0; i < Game.ATTEMPTS; i++) {
            assertFalse(service.getGame().isOver());
            assertTrue(service.submit(wrongWord(i)).isAccepted());
        }
        assertTrue(service.getGame().isOver());
        assertFalse(service.getGame().isWon());
        assertEquals(1, stats.load(5).getPlayed());
        assertEquals(0, stats.load(5).getStreak());
    }

    @Test
    public void unfinishedRoundOutlivesTheApp() {
        String answer = service.open(7).getAnswer();
        service.takeHint(HintType.MEANING);
        Game restored = createService().open(7);
        assertEquals(answer, restored.getAnswer());
        assertTrue(restored.getHints().isMeaningShown());
    }

    @Test
    public void everyLengthHasItsOwnRound() {
        String five = service.open(5).getAnswer();
        assertEquals(8, service.open(8).getLength());
        assertEquals(five, service.open(5).getAnswer());
        assertNotEquals(five, service.startNext().getAnswer());
    }

    @Test
    public void wordThatIsNoLongerAskedGivesWayToAnother() {
        store.put("game.5", GameCodec.encode(new Game("zzzzz")));
        assertNotEquals("zzzzz", service.open(5).getAnswer());
        assertEquals(service.getGame().getAnswer(), service.explain().getWord());
    }

    @Test
    public void possibleAnswersBecomeFewer() {
        Game game = service.open(5);
        int before = service.countPossibleAnswers();
        service.submit(wrongWord(0));
        int after = service.countPossibleAnswers();
        assertTrue(after >= 1 && after < before);
        service.submit(game.getAnswer());
        assertEquals(1, service.countPossibleAnswers());
    }

    /** A word that is certainly not the answer. */
    private String wrongWord(int number) {
        String answer = service.getGame().getAnswer();
        for (String word : WRONG_WORDS) {
            if (!word.equals(answer) && number-- == 0) return word;
        }
        throw new AssertionError("Add more words");
    }

    private GameService createService() {
        Random random = new Random(11);
        ProjectFiles files = new ProjectFiles();
        Glossary glossary = new Glossary(files);
        return new GameService(new Dictionary(files), glossary, new WordDeck(glossary, store, random),
                new GameStore(store), new HintService(random), stats);
    }
}
