// SPDX-License-Identifier: GPL-3.0-only
package com.ccs.verba.ui.sheet;

import android.view.View;

import com.ccs.verba.Services;
import com.ccs.verba.game.HintType;

import java.util.EnumMap;
import java.util.Map;

/** Opens the sheets of the app and remembers which one is open. */
public final class Sheets {

    /** What the player can do on the sheets. */
    public interface Listener {
        void onNextWord();

        void onHint(HintType type);

        void onLanguage(String language);
    }

    private final SheetView view;
    private final Map<SheetKind, Sheet> sheets = new EnumMap<>(SheetKind.class);
    private SheetKind current;

    public Sheets(SheetView view, Services services, Listener listener) {
        this.view = view;
        sheets.put(SheetKind.RESULT, new ResultSheet(services.getGame(), services.getSettings(), listener));
        sheets.put(SheetKind.HINTS, new HintsSheet(services.getGame(), listener));
        sheets.put(SheetKind.STATS, new StatsSheet(services.getGame(), services.getStats()));
        sheets.put(SheetKind.HELP, new HelpSheet(services.getDictionary(), services.getSettings(), listener));
    }

    public void open(SheetKind kind, boolean animated) {
        current = kind;
        View content = sheets.get(kind).createView(view.getSlot());
        view.open(content, animated);
    }

    public void close() {
        view.close();
    }

    public boolean isOpen() {
        return view.isOpen();
    }

    /** The open sheet, or {@code null}. */
    public SheetKind getOpenKind() {
        return isOpen() ? current : null;
    }
}
