// SPDX-License-Identifier: GPL-3.0-only
package com.ccs.verba.words;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;

/**
 * Word file searched by the C++ engine right in the mapped memory. A hundred thousand Java strings
 * would take several megabytes of heap; this takes almost nothing and opens at once.
 *
 * <p>Indexes live as long as the app process, so the native side is never released.
 */
final class NativeWordIndex implements WordIndex {

    static {
        System.loadLibrary("verba");
    }

    private final long handle;

    /** @param text a direct buffer with the whole file; the native side keeps it for good */
    NativeWordIndex(ByteBuffer text) {
        handle = open(text);
    }

    @Override
    public int size() {
        return size(handle);
    }

    @Override
    public int find(String word) {
        return find(handle, word.getBytes(StandardCharsets.US_ASCII));
    }

    @Override
    public String line(int index) {
        return new String(line(handle, index), StandardCharsets.UTF_8);
    }

    @Override
    public int count(WordPattern pattern) {
        return count(handle, pattern.getAllowed(), pattern.getAtLeast(), pattern.getAtMost());
    }

    private static native long open(ByteBuffer text);

    private static native int size(long handle);

    private static native int find(long handle, byte[] word);

    private static native byte[] line(long handle, int index);

    private static native int count(long handle, int[] allowed, int[] atLeast, int[] atMost);
}
