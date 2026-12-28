// SPDX-License-Identifier: GPL-3.0-only
package com.ccs.verba.ui;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Context;
import android.os.Bundle;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;

import com.ccs.verba.R;
import com.ccs.verba.Services;
import com.ccs.verba.VerbaApp;
import com.ccs.verba.ui.sheet.SheetKind;
import com.ccs.verba.ui.sheet.SheetView;
import com.ccs.verba.ui.system.AppLanguage;
import com.ccs.verba.ui.system.BackInterceptor;
import com.ccs.verba.ui.system.SystemBars;

/** The only screen of the app. It deals with the system and leaves the game to {@link GameScreen}. */
public final class GameActivity extends Activity {
    private static final String STATE_TYPED = "typed";
    private static final String STATE_SHEET = "sheet";

    private GameScreen screen;
    private BackInterceptor back;

    @Override
    protected void attachBaseContext(Context base) {
        super.attachBaseContext(base);
        AppLanguage.apply(this, VerbaApp.getServices(base).getSettings());
    }

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        SystemBars.drawUnder(getWindow());
        setContentView(R.layout.activity_game);

        View root = findViewById(android.R.id.content);
        ViewGroup game = findViewById(R.id.game);
        SheetView sheet = findViewById(R.id.sheet);
        SystemBars.listen(root, bars -> {
            game.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            sheet.setSafeArea(bars);
        });

        Services services = VerbaApp.getServices(this);
        screen = new GameScreen(root, services,
                language -> AppLanguage.change(this, services.getSettings(), language));
        back = new BackInterceptor(this, screen::closeSheet);
        sheet.setListener(open -> {
            back.setEnabled(open);
            // Neither a screen reader nor a keyboard may wander into the game behind the sheet.
            game.setImportantForAccessibility(open
                    ? View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS
                    : View.IMPORTANT_FOR_ACCESSIBILITY_AUTO);
            game.setDescendantFocusability(open
                    ? ViewGroup.FOCUS_BLOCK_DESCENDANTS
                    : ViewGroup.FOCUS_BEFORE_DESCENDANTS);
        });

        if (state == null) {
            screen.start();
        } else {
            String openSheet = state.getString(STATE_SHEET);
            screen.restore(state.getString(STATE_TYPED), openSheet == null ? null : SheetKind.valueOf(openSheet));
        }
    }

    @Override
    protected void onSaveInstanceState(Bundle state) {
        super.onSaveInstanceState(state);
        state.putString(STATE_TYPED, screen.getTyped());
        SheetKind openSheet = screen.getOpenSheet();
        if (openSheet != null) state.putString(STATE_SHEET, openSheet.name());
    }

    /** Only older Android versions call this. The newer ones talk to {@link BackInterceptor}. */
    @SuppressLint("GestureBackNavigation")
    @SuppressWarnings("deprecation")
    @Override
    public void onBackPressed() {
        if (!back.handleBack()) super.onBackPressed();
    }

    /** A hardware keyboard works too. Its keys go to the game before any focused view. */
    @Override
    public boolean dispatchKeyEvent(KeyEvent event) {
        boolean plainPress = event.getAction() == KeyEvent.ACTION_DOWN
                && !event.isCtrlPressed() && !event.isAltPressed() && !event.isMetaPressed();
        if (plainPress && screen.getOpenSheet() == null && typeOnBoard(event.getKeyCode())) return true;
        return super.dispatchKeyEvent(event);
    }

    private boolean typeOnBoard(int keyCode) {
        if (keyCode >= KeyEvent.KEYCODE_A && keyCode <= KeyEvent.KEYCODE_Z) {
            screen.onLetter((char) ('a' + keyCode - KeyEvent.KEYCODE_A));
        } else if (keyCode == KeyEvent.KEYCODE_ENTER || keyCode == KeyEvent.KEYCODE_NUMPAD_ENTER) {
            screen.onEnter();
        } else if (keyCode == KeyEvent.KEYCODE_DEL) {
            screen.onBackspace();
        } else {
            return false;
        }
        return true;
    }
}
