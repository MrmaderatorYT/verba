// SPDX-License-Identifier: GPL-3.0-only
package com.ccs.verba.game;

import com.ccs.verba.words.Alphabet;

/** Compares a guess with the answer. */
final class GuessScorer {

    private GuessScorer() {
    }

    static Guess score(String word, String answer) {
        int length = answer.length();
        Mark[] marks = new Mark[length];
        int[] unmatched = new int[Alphabet.SIZE];

        // Exact letters go first, otherwise a repeated letter could be counted twice.
        for (int i = 0; i < length; i++) {
            if (word.charAt(i) == answer.charAt(i)) {
                marks[i] = Mark.EXACT;
            } else {
                unmatched[Alphabet.indexOf(answer.charAt(i))]++;
            }
        }
        for (int i = 0; i < length; i++) {
            if (marks[i] == Mark.EXACT) continue;
            int letter = Alphabet.indexOf(word.charAt(i));
            if (unmatched[letter] > 0) {
                unmatched[letter]--;
                marks[i] = Mark.PRESENT;
            } else {
                marks[i] = Mark.ABSENT;
            }
        }
        return new Guess(word, marks);
    }
}
