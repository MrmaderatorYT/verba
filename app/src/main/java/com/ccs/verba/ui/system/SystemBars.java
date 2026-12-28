// SPDX-License-Identifier: GPL-3.0-only
package com.ccs.verba.ui.system;

import android.graphics.Insets;
import android.graphics.Rect;
import android.os.Build;
import android.view.View;
import android.view.Window;
import android.view.WindowInsets;

/** Draws the app under the system bars and tells how much space they take, on any Android version. */
public final class SystemBars {

    /** Gets the space taken by the system bars and the camera cut-out on each side. */
    public interface Listener {
        void onSafeAreaChanged(Rect bars);
    }

    private SystemBars() {
    }

    @SuppressWarnings("deprecation") // The new methods need Android 11.
    public static void drawUnder(Window window) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            window.setDecorFitsSystemWindows(false);
        } else {
            window.getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                    | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                    | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION);
        }
    }

    public static void listen(View root, Listener listener) {
        root.setOnApplyWindowInsetsListener((view, insets) -> {
            listener.onSafeAreaChanged(measure(insets));
            return insets;
        });
        root.requestApplyInsets();
    }

    @SuppressWarnings("deprecation") // The new methods need Android 11.
    private static Rect measure(WindowInsets insets) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            Insets bars = insets.getInsets(WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout());
            return new Rect(bars.left, bars.top, bars.right, bars.bottom);
        }
        return new Rect(insets.getSystemWindowInsetLeft(), insets.getSystemWindowInsetTop(),
                insets.getSystemWindowInsetRight(), insets.getSystemWindowInsetBottom());
    }
}
