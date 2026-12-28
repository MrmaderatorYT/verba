// SPDX-License-Identifier: GPL-3.0-only
package com.ccs.verba.words;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** The simplest word index there can be. It is slow but easy to trust, so tests rely on it. */
public final class MemoryWordIndex implements WordIndex {
    private final List<String> lines;

    private MemoryWordIndex(List<String> lines) {
        this.lines = lines;
    }

    public static MemoryWordIndex of(String... lines) {
        return new MemoryWordIndex(Arrays.asList(lines));
    }

    public static MemoryWordIndex read(InputStream file) throws IOException {
        List<String> lines = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(file, StandardCharsets.UTF_8))) {
            for (String line = reader.readLine(); line != null; line = reader.readLine()) {
                lines.add(line);
            }
        }
        return new MemoryWordIndex(lines);
    }

    @Override
    public int size() {
        return lines.size();
    }

    @Override
    public int find(String word) {
        for (int i = 0; i < lines.size(); i++) {
            if (wordAt(i).equals(word)) return i;
        }
        return -1;
    }

    @Override
    public String line(int index) {
        return lines.get(index);
    }

    @Override
    public int count(WordPattern pattern) {
        int count = 0;
        for (int i = 0; i < lines.size(); i++) {
            if (matches(wordAt(i), pattern)) count++;
        }
        return count;
    }

    public String wordAt(int index) {
        return lines.get(index).split("\t")[0];
    }

    private static boolean matches(String word, WordPattern pattern) {
        int[] times = new int[Alphabet.SIZE];
        for (int i = 0; i < word.length(); i++) {
            int letter = Alphabet.indexOf(word.charAt(i));
            if ((pattern.getAllowed()[i] & 1 << letter) == 0) return false;
            times[letter]++;
        }
        for (int letter = 0; letter < Alphabet.SIZE; letter++) {
            if (times[letter] < pattern.getAtLeast()[letter]) return false;
            if (times[letter] > pattern.getAtMost()[letter]) return false;
        }
        return true;
    }
}
