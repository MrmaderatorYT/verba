// SPDX-License-Identifier: GPL-3.0-only
package com.ccs.verba.ui.keyboard;

import android.content.Context;
import android.util.AttributeSet;
import android.view.ViewGroup;

import com.ccs.verba.R;
import com.ccs.verba.game.Knowledge;
import com.ccs.verba.game.Mark;
import com.ccs.verba.ui.box.BoxStyles;

import java.util.Map;
import java.util.TreeMap;

/** The on-screen keyboard. Keys show what is known about their letters. */
public final class KeyboardView extends ViewGroup {

    /** Gets everything typed on the keyboard. */
    public interface Listener {
        void onLetter(char letter);

        void onEnter();

        void onBackspace();
    }

    private static final String[] ROWS = {"qwertyuiop", "asdfghjkl", "zxcvbnm"};
    /** The longest row decides how wide a key is. */
    private static final int KEYS_IN_ROW = ROWS[0].length();
    private static final int LAST_ROW = ROWS.length - 1;
    /** Width of Enter and Backspace, measured in letter keys. */
    private static final float WIDE_KEY = (KEYS_IN_ROW - ROWS[LAST_ROW].length()) / 2f;

    private final BoxStyles styles;
    private final Map<Character, KeyView> letters = new TreeMap<>();
    private final KeyView enter;
    private final KeyView backspace;
    private Listener listener;

    public KeyboardView(Context context, AttributeSet attributes) {
        super(context, attributes);
        styles = new BoxStyles(context);
        for (String row : ROWS) {
            for (char letter : row.toCharArray()) {
                KeyView key = KeyView.withLetter(context, letter, styles.getKey());
                key.setOnClickListener(view -> listener.onLetter(letter));
                letters.put(letter, key);
                addView(key);
            }
        }
        enter = KeyView.withIcon(context, R.drawable.ic_enter, R.string.key_enter, styles.getKey());
        enter.setOnClickListener(view -> listener.onEnter());
        addView(enter);
        backspace = KeyView.withIcon(context, R.drawable.ic_backspace, R.string.key_backspace, styles.getKey());
        backspace.setOnClickListener(view -> listener.onBackspace());
        backspace.setRepeating(true);
        addView(backspace);
        setClipChildren(false);
    }

    public void setListener(Listener listener) {
        this.listener = listener;
    }

    /** Recolors the keys. */
    public void show(Knowledge knowledge, boolean animated) {
        for (Map.Entry<Character, KeyView> entry : letters.entrySet()) {
            Mark mark = knowledge.getMark(entry.getKey());
            entry.getValue().setStyle(mark == null ? styles.getKey() : styles.get(mark), animated);
        }
    }

    @Override
    protected void onMeasure(int widthSpec, int heightSpec) {
        int width = Math.min(MeasureSpec.getSize(widthSpec),
                getResources().getDimensionPixelSize(R.dimen.keyboard_max_width));
        int height = getResources().getDimensionPixelSize(R.dimen.key_height) * ROWS.length;
        if (MeasureSpec.getMode(heightSpec) != MeasureSpec.UNSPECIFIED) {
            // On a low screen the keyboard gives way to the board.
            int available = MeasureSpec.getSize(heightSpec);
            height = Math.min(height, (int) getResources().getFraction(
                    R.fraction.keyboard_max_height, available, available));
        }
        setMeasuredDimension(width, height);
    }

    @Override
    protected void onLayout(boolean changed, int left, int top, int right, int bottom) {
        for (int row = 0; row < ROWS.length; row++) {
            float column = (KEYS_IN_ROW - ROWS[row].length()) / 2f;
            for (char letter : ROWS[row].toCharArray()) {
                place(letters.get(letter), row, column, 1);
                column++;
            }
        }
        place(enter, LAST_ROW, 0, WIDE_KEY);
        place(backspace, LAST_ROW, KEYS_IN_ROW - WIDE_KEY, WIDE_KEY);
    }

    private void place(KeyView key, int row, float column, float width) {
        float keyWidth = (float) getWidth() / KEYS_IN_ROW;
        int left = Math.round(column * keyWidth);
        int right = Math.round((column + width) * keyWidth);
        int top = getHeight() * row / ROWS.length;
        int bottom = getHeight() * (row + 1) / ROWS.length;
        key.measure(MeasureSpec.makeMeasureSpec(right - left, MeasureSpec.EXACTLY),
                MeasureSpec.makeMeasureSpec(bottom - top, MeasureSpec.EXACTLY));
        key.layout(left, top, right, bottom);
    }
}
