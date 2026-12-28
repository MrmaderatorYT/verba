// SPDX-License-Identifier: GPL-3.0-only
package com.ccs.verba.words;

import android.content.res.AssetFileDescriptor;
import android.content.res.AssetManager;

import java.io.FileInputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;

/** Maps word files straight from the APK. They are stored there without compression. */
public final class AssetWordIndexLoader implements WordIndex.Loader {
    private final AssetManager assets;

    public AssetWordIndexLoader(AssetManager assets) {
        this.assets = assets;
    }

    @Override
    public WordIndex load(String path) {
        try (AssetFileDescriptor file = assets.openFd(path);
             FileInputStream stream = new FileInputStream(file.getFileDescriptor())) {
            ByteBuffer text = stream.getChannel()
                    .map(FileChannel.MapMode.READ_ONLY, file.getStartOffset(), file.getLength());
            return new NativeWordIndex(text);
        } catch (IOException e) {
            throw new IllegalStateException("Cannot open word file " + path, e);
        }
    }
}
