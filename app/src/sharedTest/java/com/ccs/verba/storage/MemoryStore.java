// SPDX-License-Identifier: GPL-3.0-only
package com.ccs.verba.storage;

import java.util.HashMap;
import java.util.Map;

/** Storage that lasts as long as the test. */
public final class MemoryStore implements Store {
    private final Map<String, String> values = new HashMap<>();

    @Override
    public String get(String key) {
        return values.get(key);
    }

    @Override
    public void put(String key, String value) {
        values.put(key, value);
    }
}
