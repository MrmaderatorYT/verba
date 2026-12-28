// SPDX-License-Identifier: GPL-3.0-only
package com.ccs.verba.ui;

import android.content.Context;
import android.graphics.Typeface;

/** The app typeface, Fixel. Loaded from assets because XML fonts need Android 8. */
public enum Fonts {
    /** For reading. */
    TEXT("fonts/text.ttf"),
    /** For buttons and captions. */
    LABEL("fonts/label.ttf"),
    /** For letters on tiles and headlines. */
    DISPLAY("fonts/display.ttf");

    private final String path;
    private Typeface typeface;

    Fonts(String path) {
        this.path = path;
    }

    public Typeface get(Context context) {
        if (typeface == null) typeface = Typeface.createFromAsset(context.getAssets(), path);
        return typeface;
    }
}
