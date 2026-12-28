// SPDX-License-Identifier: GPL-3.0-only
package com.ccs.verba.ui;

import android.content.Context;
import android.text.Layout;
import android.util.AttributeSet;
import android.util.TypedValue;

/** Text that always stays on one line: when there is not enough room, it gets smaller. */
public final class OneLineLabel extends Label {
    private final float fullSize;

    public OneLineLabel(Context context, AttributeSet attributes) {
        super(context, attributes);
        fullSize = getTextSize();
        setSingleLine();
    }

    @Override
    protected void onMeasure(int widthSpec, int heightSpec) {
        if (MeasureSpec.getMode(widthSpec) != MeasureSpec.UNSPECIFIED) {
            fitInto(MeasureSpec.getSize(widthSpec) - getPaddingLeft() - getPaddingRight());
        }
        super.onMeasure(widthSpec, heightSpec);
    }

    private void fitInto(int room) {
        float widthAtFullSize = Layout.getDesiredWidth(getText(), getPaint()) * fullSize / getTextSize();
        float size = widthAtFullSize > room ? fullSize * room / widthAtFullSize : fullSize;
        // A new size asks for one more layout, so rounding errors must not change it again and again.
        if (Math.abs(size - getTextSize()) > 0.5f) setTextSize(TypedValue.COMPLEX_UNIT_PX, size);
    }
}
