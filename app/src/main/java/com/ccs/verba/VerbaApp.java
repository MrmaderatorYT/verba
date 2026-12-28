// SPDX-License-Identifier: GPL-3.0-only
package com.ccs.verba;

import android.app.Application;
import android.content.Context;

/** Keeps the services alive while the app is running, whatever happens to its screen. */
public final class VerbaApp extends Application {
    private Services services;

    @Override
    public void onCreate() {
        super.onCreate();
        services = new Services(this);
    }

    public static Services getServices(Context context) {
        return ((VerbaApp) context.getApplicationContext()).services;
    }
}
