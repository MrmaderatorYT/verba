// SPDX-License-Identifier: GPL-3.0-only
package com.ccs.verba.settings;

import com.ccs.verba.storage.Store;
import com.ccs.verba.words.WordLengths;

/** The player's choices that outlive a round. */
public final class Settings {
    private static final String WORD_LENGTH = "settings.length";
    private static final String TRANSLATION = "settings.translation";
    private static final String HELP_SEEN = "settings.help_seen";
    private static final String LANGUAGE = "settings.language";

    private final Store store;

    public Settings(Store store) {
        this.store = store;
    }

    public int getWordLength() {
        String saved = store.get(WORD_LENGTH);
        return saved == null ? WordLengths.MIN : Integer.parseInt(saved);
    }

    public void setWordLength(int length) {
        store.put(WORD_LENGTH, Integer.toString(length));
    }

    /** Whether the Ukrainian translation is shown next to the explanation. On until switched off. */
    public boolean isTranslationShown() {
        return !Boolean.FALSE.toString().equals(store.get(TRANSLATION));
    }

    public void setTranslationShown(boolean shown) {
        store.put(TRANSLATION, Boolean.toString(shown));
    }

    public boolean isHelpSeen() {
        return Boolean.parseBoolean(store.get(HELP_SEEN));
    }

    public void setHelpSeen() {
        store.put(HELP_SEEN, Boolean.TRUE.toString());
    }

    /** The language chosen for the app, such as "en", or {@code null} for that of the phone. */
    public String getLanguage() {
        return store.get(LANGUAGE);
    }

    public void setLanguage(String language) {
        store.put(LANGUAGE, language);
    }
}
