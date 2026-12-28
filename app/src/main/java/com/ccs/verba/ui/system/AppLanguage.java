// SPDX-License-Identifier: GPL-3.0-only
package com.ccs.verba.ui.system;

import android.app.Activity;
import android.app.LocaleManager;
import android.content.res.Configuration;
import android.os.Build;
import android.os.LocaleList;

import com.ccs.verba.settings.Settings;

import java.util.Locale;

/**
 * Lets the app speak another language than the phone. Android 13 and newer remember the choice
 * themselves and show it in their settings too; on older versions the app does it.
 */
public final class AppLanguage {

    private AppLanguage() {
    }

    /** Call it before the activity uses its resources for the first time. */
    public static void apply(Activity activity, Settings settings) {
        String language = settings.getLanguage();
        if (language == null || Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) return;
        Configuration change = new Configuration();
        // Old Android versions put the usual font size here, and it would replace the player's own.
        change.fontScale = 0;
        change.setLocale(Locale.forLanguageTag(language));
        activity.applyOverrideConfiguration(change);
    }

    /** Opens the activity anew in the given language, such as "en". */
    public static void change(Activity activity, Settings settings, String language) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            activity.getSystemService(LocaleManager.class)
                    .setApplicationLocales(LocaleList.forLanguageTags(language));
        } else {
            settings.setLanguage(language);
            activity.recreate();
        }
    }
}
