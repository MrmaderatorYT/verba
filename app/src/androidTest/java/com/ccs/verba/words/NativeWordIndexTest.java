// SPDX-License-Identifier: GPL-3.0-only
package com.ccs.verba.words;

import static org.junit.Assert.assertEquals;

import android.content.res.AssetManager;
import android.os.SystemClock;

import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import org.junit.Test;
import org.junit.runner.RunWith;

import java.io.IOException;
import java.util.Random;

/** The C++ engine must answer exactly like the simple Java index, on every processor type. */
@RunWith(AndroidJUnit4.class)
public final class NativeWordIndexTest {
    private static final int PATTERNS = 25;

    private final AssetManager assets =
            InstrumentationRegistry.getInstrumentation().getTargetContext().getAssets();
    private final Random random = new Random(5);

    @Test
    public void agreesWithTheSimpleIndex() throws IOException {
        for (int length = WordLengths.MIN; length <= WordLengths.MAX; length++) {
            compare("words/" + length + ".txt", length);
            compare("glossary/" + length + ".tsv", length);
        }
    }

    /** The engine reads mapped memory. If nothing held it, it would vanish and crash the app. */
    @Test
    public void wordsSurviveGarbageCollection() {
        WordIndex engine = new AssetWordIndexLoader(assets).load("words/8.txt");
        for (int i = 0; i < 5; i++) {
            Runtime.getRuntime().gc();
            System.runFinalization();
            SystemClock.sleep(100);
        }
        for (int i = 0; i < engine.size(); i++) {
            assertEquals(i, engine.find(engine.line(i)));
        }
    }

    private void compare(String path, int length) throws IOException {
        WordIndex engine = new AssetWordIndexLoader(assets).load(path);
        MemoryWordIndex simple = MemoryWordIndex.read(assets.open(path));

        assertEquals(path, simple.size(), engine.size());
        for (int i = 0; i < simple.size(); i++) {
            String word = simple.wordAt(i);
            assertEquals(simple.line(i), engine.line(i));
            assertEquals(word, i, engine.find(word));
            assertEquals(word, -1, engine.find(word.substring(1)));
            assertEquals(word, -1, engine.find(word + "a"));
        }
        for (int i = 0; i < PATTERNS; i++) {
            WordPattern pattern = createPattern(length, simple.wordAt(random.nextInt(simple.size())));
            assertEquals(path, simple.count(pattern), engine.count(pattern));
        }
    }

    /** A pattern that agrees with the given word and maybe with some others. */
    private WordPattern createPattern(int length, String word) {
        WordPattern pattern = new WordPattern(length);
        int position = random.nextInt(length);
        pattern.require(position, word.charAt(position));
        for (int i = 0; i < length; i++) {
            char letter = Alphabet.letterAt(random.nextInt(Alphabet.SIZE));
            if (word.charAt(i) != letter) pattern.forbid(i, letter);
            if (word.indexOf(letter) < 0) pattern.requireAtMost(letter, 0);
        }
        pattern.requireAtLeast(word.charAt(random.nextInt(length)), 1);
        return pattern;
    }
}
