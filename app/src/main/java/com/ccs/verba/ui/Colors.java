// SPDX-License-Identifier: GPL-3.0-only
package com.ccs.verba.ui;

import android.content.Context;
import android.os.Build;

/** Color resources on every supported Android version. */
public final class Colors {

    private Colors() {
    }

    @SuppressWarnings("deprecation") // The new method needs Android 6.
    public static int get(Context context, int colorId) {
        return Build.VERSION.SDK_INT >= Build.VERSION_CODES.M
                ? context.getColor(colorId)
                : context.getResources().getColor(colorId);
    }
}
