// SPDX-License-Identifier: GPL-3.0-only
package com.ccs.verba.game;

/** How close a guessed letter is to the answer, from worst to best. */
public enum Mark {
    /** There is no such letter in the answer. */
    ABSENT,
    /** The letter is in the answer but in another place. */
    PRESENT,
    /** The letter is in its place. */
    EXACT
}
