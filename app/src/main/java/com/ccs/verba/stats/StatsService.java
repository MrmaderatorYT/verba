// SPDX-License-Identifier: GPL-3.0-only
package com.ccs.verba.stats;

import com.ccs.verba.storage.Store;

/** Counts finished rounds, separately for every word length. */
public final class StatsService {
    private static final String SEPARATOR = ",";
    private static final int FIXED_FIELDS = 3;

    private final Store store;
    private final int attempts;

    /** @param attempts how many attempts a round has */
    public StatsService(Store store, int attempts) {
        this.store = store;
        this.attempts = attempts;
    }

    public Stats load(int wordLength) {
        int[] winsByAttempt = new int[attempts];
        String saved = store.get(keyFor(wordLength));
        if (saved == null) return new Stats(0, 0, 0, winsByAttempt);

        String[] fields = saved.split(SEPARATOR);
        for (int i = 0; i < attempts; i++) {
            winsByAttempt[i] = Integer.parseInt(fields[FIXED_FIELDS + i]);
        }
        return new Stats(Integer.parseInt(fields[0]), Integer.parseInt(fields[1]),
                Integer.parseInt(fields[2]), winsByAttempt);
    }

    public void recordWin(int wordLength, int attemptsUsed) {
        save(wordLength, load(wordLength).withWin(attemptsUsed));
    }

    public void recordLoss(int wordLength) {
        save(wordLength, load(wordLength).withLoss());
    }

    private void save(int wordLength, Stats stats) {
        StringBuilder text = new StringBuilder()
                .append(stats.getPlayed()).append(SEPARATOR)
                .append(stats.getStreak()).append(SEPARATOR)
                .append(stats.getBestStreak());
        for (int wins : stats.getWinsByAttempt()) {
            text.append(SEPARATOR).append(wins);
        }
        store.put(keyFor(wordLength), text.toString());
    }

    private static String keyFor(int wordLength) {
        return "stats." + wordLength;
    }
}
