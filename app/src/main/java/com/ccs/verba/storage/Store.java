// SPDX-License-Identifier: GPL-3.0-only
package com.ccs.verba.storage;

/** Small key-value storage. Services depend on it, not on Android, and so can be tested alone. */
public interface Store {

    /** The saved value, or {@code null}. */
    String get(String key);

    void put(String key, String value);
}
