// SPDX-License-Identifier: GPL-3.0-only
package com.ccs.verba.stats;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;

import com.ccs.verba.storage.MemoryStore;

import org.junit.Test;

public final class StatsServiceTest {
    private final StatsService service = new StatsService(new MemoryStore(), 6);

    @Test
    public void startsFromZero() {
        assertEquals(0, service.load(5).getPlayed());
        assertEquals(0, service.load(5).getWinPercent());
    }

    @Test
    public void lossEndsTheStreakButNotTheBestOne() {
        service.recordWin(5, 3);
        service.recordWin(5, 6);
        service.recordLoss(5);
        service.recordWin(5, 3);

        Stats stats = service.load(5);
        assertEquals(4, stats.getPlayed());
        assertEquals(75, stats.getWinPercent());
        assertEquals(1, stats.getStreak());
        assertEquals(2, stats.getBestStreak());
        assertArrayEquals(new int[]{0, 0, 2, 0, 0, 1}, stats.getWinsByAttempt());
    }

    @Test
    public void lengthsAreCountedSeparately() {
        service.recordWin(6, 1);
        assertEquals(1, service.load(6).getPlayed());
        assertEquals(0, service.load(5).getPlayed());
    }
}
