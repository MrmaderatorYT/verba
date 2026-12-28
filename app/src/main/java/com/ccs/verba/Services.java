// SPDX-License-Identifier: GPL-3.0-only
package com.ccs.verba;

import android.content.Context;

import com.ccs.verba.game.Game;
import com.ccs.verba.game.GameService;
import com.ccs.verba.game.GameStore;
import com.ccs.verba.game.HintService;
import com.ccs.verba.settings.Settings;
import com.ccs.verba.stats.StatsService;
import com.ccs.verba.storage.PreferencesStore;
import com.ccs.verba.storage.Store;
import com.ccs.verba.words.AssetWordIndexLoader;
import com.ccs.verba.words.Dictionary;
import com.ccs.verba.words.Glossary;
import com.ccs.verba.words.WordDeck;
import com.ccs.verba.words.WordIndex;

import java.util.Random;

/**
 * Creates the services and connects them. Every service does one job and knows nothing about the
 * others except what it gets here.
 */
public final class Services {
    private final Settings settings;
    private final StatsService stats;
    private final Dictionary dictionary;
    private final GameService game;

    Services(Context context) {
        Store store = new PreferencesStore(context);
        WordIndex.Loader wordFiles = new AssetWordIndexLoader(context.getAssets());
        Random random = new Random();
        Glossary glossary = new Glossary(wordFiles);

        settings = new Settings(store);
        stats = new StatsService(store, Game.ATTEMPTS);
        dictionary = new Dictionary(wordFiles);
        game = new GameService(dictionary, glossary, new WordDeck(glossary, store, random),
                new GameStore(store), new HintService(random), stats);
    }

    public Settings getSettings() {
        return settings;
    }

    public StatsService getStats() {
        return stats;
    }

    public Dictionary getDictionary() {
        return dictionary;
    }

    public GameService getGame() {
        return game;
    }
}
