// SPDX-License-Identifier: GPL-3.0-only
package com.ccs.verba.ui;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;

import android.app.Activity;
import android.app.Instrumentation;
import android.content.Context;
import android.content.Intent;
import android.os.SystemClock;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;
import androidx.test.runner.lifecycle.ActivityLifecycleMonitorRegistry;
import androidx.test.runner.lifecycle.Stage;

import com.ccs.verba.R;
import com.ccs.verba.Services;
import com.ccs.verba.VerbaApp;
import com.ccs.verba.game.GameService;
import com.ccs.verba.words.WordLengths;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

/** Plays the real game with a keyboard. */
@RunWith(AndroidJUnit4.class)
public final class GameActivityTest {

    private interface Condition {
        boolean holds();
    }

    private static final long TIMEOUT_MILLIS = 20_000;
    private static final long POLL_MILLIS = 50;

    private final Instrumentation instrumentation = InstrumentationRegistry.getInstrumentation();
    private Services services;
    private Activity activity;

    @Before
    public void openGame() {
        Context context = instrumentation.getTargetContext();
        services = VerbaApp.getServices(context);
        services.getSettings().setHelpSeen();
        services.getSettings().setWordLength(WordLengths.MIN);
        activity = instrumentation.startActivitySync(new Intent(context, GameActivity.class)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
    }

    @After
    public void closeGame() {
        instrumentation.runOnMainSync(activity::finish);
    }

    /** This is what the game is for. */
    @Test
    public void explainsEveryWordAfterTheRound() {
        View lengths = activity.findViewById(R.id.lengths);
        for (int length = WordLengths.MIN; length <= WordLengths.MAX; length++) {
            click(((ViewGroup) lengths).getChildAt(length - WordLengths.MIN));
            GameService game = services.getGame();
            assertEquals(length, game.getGame().getLength());

            instrumentation.sendStringSync(game.getGame().getAnswer());
            press(KeyEvent.KEYCODE_ENTER);
            await("explanation", () -> isShown(R.id.result_definition));

            assertEquals(game.getGame().getAnswer(), textOf(R.id.result_word));
            assertEquals(game.explain().getDefinition(), textOf(R.id.result_definition));
            click(activity.findViewById(R.id.result_next));
            await("next word", () -> !isShown(R.id.result_definition));
        }
    }

    @Test
    public void backClosesTheSheetAndNotTheGame() {
        click(activity.findViewById(R.id.stats));
        await("statistics", () -> isShown(R.id.stats_chart));
        press(KeyEvent.KEYCODE_BACK);
        await("no statistics", () -> !isShown(R.id.stats_chart));
        assertFalse(activity.isFinishing());
        assertTrue(activity.hasWindowFocus());
    }

    /** The activity is opened anew for that. The help must stay open, and typed letters must stay typed. */
    @Test
    public void changesTheLanguageInTheMiddleOfAWord() {
        String answer = services.getGame().getGame().getAnswer();
        instrumentation.sendStringSync(answer.substring(0, 2));
        click(activity.findViewById(R.id.help));
        await("help", () -> isShown(R.id.help_language));
        String title = activity.getString(R.string.help);

        changeLanguage();
        assertNotEquals(title, activity.getString(R.string.help));
        changeLanguage();
        assertEquals(title, activity.getString(R.string.help));

        press(KeyEvent.KEYCODE_BACK);
        await("no help", () -> !isShown(R.id.help_language));
        instrumentation.sendStringSync(answer.substring(2));
        press(KeyEvent.KEYCODE_ENTER);
        await("explanation", () -> isShown(R.id.result_definition));
        assertEquals(answer, textOf(R.id.result_word));
    }

    private void changeLanguage() {
        Activity previous = activity;
        click(activity.findViewById(R.id.help_language));
        await("new language", () -> {
            for (Activity resumed : ActivityLifecycleMonitorRegistry.getInstance()
                    .getActivitiesInStage(Stage.RESUMED)) {
                activity = resumed;
            }
            return activity != previous && activity.hasWindowFocus() && isShown(R.id.help_language);
        });
    }

    private void click(View view) {
        instrumentation.runOnMainSync(view::performClick);
        instrumentation.waitForIdleSync();
    }

    private void press(int keyCode) {
        instrumentation.sendKeyDownUpSync(keyCode);
    }

    private boolean isShown(int id) {
        View view = activity.findViewById(id);
        return view != null && view.isShown();
    }

    private String textOf(int id) {
        return ((TextView) activity.findViewById(id)).getText().toString();
    }

    private void await(String what, Condition condition) {
        long end = SystemClock.uptimeMillis() + TIMEOUT_MILLIS;
        while (!check(condition)) {
            assertTrue("Timed out: " + what, SystemClock.uptimeMillis() < end);
            SystemClock.sleep(POLL_MILLIS);
        }
    }

    private boolean check(Condition condition) {
        boolean[] result = new boolean[1];
        instrumentation.runOnMainSync(() -> result[0] = condition.holds());
        return result[0];
    }
}
