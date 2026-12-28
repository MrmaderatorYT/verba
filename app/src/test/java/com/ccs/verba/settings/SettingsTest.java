// SPDX-License-Identifier: GPL-3.0-only
package com.ccs.verba.settings;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import com.ccs.verba.storage.MemoryStore;

import org.junit.Test;

public final class SettingsTest {
    private final MemoryStore store = new MemoryStore();
    private final Settings settings = new Settings(store);

    @Test
    public void newPlayerGetsFiveLettersHelpAndTranslation() {
        assertEquals(5, settings.getWordLength());
        assertTrue(settings.isTranslationShown());
        assertFalse(settings.isHelpSeen());
    }

    @Test
    public void languageIsThatOfThePhoneUntilChosen() {
        assertNull(settings.getLanguage());
    }

    @Test
    public void choicesAreRemembered() {
        settings.setWordLength(8);
        settings.setTranslationShown(false);
        settings.setHelpSeen();
        settings.setLanguage("en");

        Settings reopened = new Settings(store);
        assertEquals(8, reopened.getWordLength());
        assertFalse(reopened.isTranslationShown());
        assertTrue(reopened.isHelpSeen());
        assertEquals("en", reopened.getLanguage());
    }
}
