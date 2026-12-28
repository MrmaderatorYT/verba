// SPDX-License-Identifier: GPL-3.0-only
package com.ccs.verba.stats;

/** Results of all finished rounds with one word length. */
public final class Stats {
    private final int played;
    private final int streak;
    private final int bestStreak;
    /** How many rounds were won at the first attempt, at the second and so on. */
    private final int[] winsByAttempt;

    Stats(int played, int streak, int bestStreak, int[] winsByAttempt) {
        this.played = played;
        this.streak = streak;
        this.bestStreak = bestStreak;
        this.winsByAttempt = winsByAttempt;
    }

    public int getPlayed() {
        return played;
    }

    public int getStreak() {
        return streak;
    }

    public int getBestStreak() {
        return bestStreak;
    }

    public int[] getWinsByAttempt() {
        return winsByAttempt.clone();
    }

    public int getWinPercent() {
        return played == 0 ? 0 : Math.round(100f * countWins() / played);
    }

    /** The same statistics with one more won round. */
    Stats withWin(int attempts) {
        int[] wins = winsByAttempt.clone();
        wins[attempts - 1]++;
        return new Stats(played + 1, streak + 1, Math.max(bestStreak, streak + 1), wins);
    }

    /** The same statistics with one more lost round. */
    Stats withLoss() {
        return new Stats(played + 1, 0, bestStreak, winsByAttempt);
    }

    private int countWins() {
        int wins = 0;
        for (int count : winsByAttempt) {
            wins += count;
        }
        return wins;
    }
}
