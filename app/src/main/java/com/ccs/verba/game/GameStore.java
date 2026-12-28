// SPDX-License-Identifier: GPL-3.0-only
package com.ccs.verba.game;

import com.ccs.verba.storage.Store;

/** Keeps one unfinished round for every word length. */
public final class GameStore {
    private final Store store;

    public GameStore(Store store) {
        this.store = store;
    }

    void save(Game game) {
        store.put(keyFor(game.getLength()), GameCodec.encode(game));
    }

    /** The saved round, or {@code null}. */
    Game load(int length) {
        String saved = store.get(keyFor(length));
        return saved == null ? null : GameCodec.decode(saved);
    }

    private static String keyFor(int length) {
        return "game." + length;
    }
}
