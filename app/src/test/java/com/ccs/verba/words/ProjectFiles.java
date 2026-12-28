// SPDX-License-Identifier: GPL-3.0-only
package com.ccs.verba.words;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Paths;

/** The real word files of the app, read from the project folder. */
public final class ProjectFiles implements WordIndex.Loader {

    @Override
    public WordIndex load(String path) {
        return read(path);
    }

    static MemoryWordIndex read(String path) {
        try {
            return MemoryWordIndex.read(Files.newInputStream(Paths.get("src/main/assets", path)));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
