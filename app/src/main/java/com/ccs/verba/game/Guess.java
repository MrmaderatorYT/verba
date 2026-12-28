// SPDX-License-Identifier: GPL-3.0-only
package com.ccs.verba.game;

/** A played word with a mark for each of its letters. */
public final class Guess {
    private final String word;
    private final Mark[] marks;

    Guess(String word, Mark[] marks) {
        this.word = word;
        this.marks = marks;
    }

    public String getWord() {
        return word;
    }

    public int getLength() {
        return marks.length;
    }

    public char getLetter(int position) {
        return word.charAt(position);
    }

    public Mark getMark(int position) {
        return marks[position];
    }

    public boolean isCorrect() {
        for (Mark mark : marks) {
            if (mark != Mark.EXACT) return false;
        }
        return true;
    }
}
