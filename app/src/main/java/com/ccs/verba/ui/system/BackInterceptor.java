// SPDX-License-Identifier: GPL-3.0-only
package com.ccs.verba.ui.system;

import android.annotation.SuppressLint;
import android.annotation.TargetApi;
import android.app.Activity;
import android.os.Build;
import android.window.OnBackInvokedCallback;
import android.window.OnBackInvokedDispatcher;

/**
 * Takes the Back gesture over for a while. Android 13 and newer want to know beforehand whether an
 * app handles Back; on older versions the activity itself asks {@link #handleBack}.
 */
public final class BackInterceptor {
    private final Runnable action;
    private final ModernBack modernBack;
    private boolean enabled;

    public BackInterceptor(Activity activity, Runnable action) {
        this.action = action;
        modernBack = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                ? new ModernBack(activity, action)
                : null;
    }

    public void setEnabled(boolean enabled) {
        if (this.enabled == enabled) return;
        this.enabled = enabled;
        if (modernBack != null) modernBack.setEnabled(enabled);
    }

    /** @return whether Back has been handled */
    public boolean handleBack() {
        if (!enabled) return false;
        action.run();
        return true;
    }

    @SuppressLint("UseRequiresApi") // @RequiresApi is a part of AndroidX, and the app does without it.
    @TargetApi(Build.VERSION_CODES.TIRAMISU)
    private static final class ModernBack {
        private final OnBackInvokedDispatcher dispatcher;
        private final OnBackInvokedCallback callback;

        ModernBack(Activity activity, Runnable action) {
            dispatcher = activity.getOnBackInvokedDispatcher();
            callback = action::run;
        }

        void setEnabled(boolean enabled) {
            if (enabled) {
                dispatcher.registerOnBackInvokedCallback(OnBackInvokedDispatcher.PRIORITY_DEFAULT, callback);
            } else {
                dispatcher.unregisterOnBackInvokedCallback(callback);
            }
        }
    }
}
