// SPDX-License-Identifier: GPL-3.0-only
package com.ccs.verba.ui;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.res.TypedArray;
import android.util.AttributeSet;
import android.widget.Button;
import android.widget.TextView;

import com.ccs.verba.R;

/** Text in the app typeface. When clickable, it is a button for screen readers too. */
@SuppressLint("AppCompatCustomView") // The app does without AppCompat.
public class Label extends TextView {

    public Label(Context context, AttributeSet attributes) {
        super(context, attributes);
        TypedArray values = context.obtainStyledAttributes(attributes, R.styleable.Label);
        int font = values.getInt(R.styleable.Label_font, Fonts.TEXT.ordinal());
        values.recycle();
        setTypeface(Fonts.values()[font].get(context));
    }

    @Override
    public CharSequence getAccessibilityClassName() {
        return isClickable() ? Button.class.getName() : TextView.class.getName();
    }
}
