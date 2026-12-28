// SPDX-License-Identifier: GPL-3.0-only
package com.ccs.verba.storage;

import android.content.Context;
import android.content.SharedPreferences;

/** Keeps values in the app's private preferences file. */
public final class PreferencesStore implements Store {
    private final SharedPreferences preferences;

    public PreferencesStore(Context context) {
        preferences = context.getSharedPreferences("verba", Context.MODE_PRIVATE);
    }

    @Override
    public String get(String key) {
        return preferences.getString(key, null);
    }

    @Override
    public void put(String key, String value) {
        preferences.edit().putString(key, value).apply();
    }
}
