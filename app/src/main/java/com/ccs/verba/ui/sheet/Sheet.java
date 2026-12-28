// SPDX-License-Identifier: GPL-3.0-only
package com.ccs.verba.ui.sheet;

import android.view.View;
import android.view.ViewGroup;

/** Something that can be shown on the sliding sheet. */
interface Sheet {

    /** Creates a view for the sheet with up-to-date content. */
    View createView(ViewGroup parent);
}
