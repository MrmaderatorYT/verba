// SPDX-License-Identifier: GPL-3.0-only
package com.ccs.verba.game;

/** What came of a word the player has sent: a scored guess or a reason to refuse it. */
public final class Submission {

    /** Why a word was not accepted. Such a word does not cost an attempt. */
    public enum Refusal { TOO_SHORT, UNKNOWN_WORD, ALREADY_PLAYED }

    private final Guess guess;
    private final Refusal refusal;

    private Submission(Guess guess, Refusal refusal) {
        this.guess = guess;
        this.refusal = refusal;
    }

    static Submission accept(Guess guess) {
        return new Submission(guess, null);
    }

    static Submission refuse(Refusal refusal) {
        return new Submission(null, refusal);
    }

    public boolean isAccepted() {
        return guess != null;
    }

    public Guess getGuess() {
        return guess;
    }

    public Refusal getRefusal() {
        return refusal;
    }
}
