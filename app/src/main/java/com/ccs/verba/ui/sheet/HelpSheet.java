// SPDX-License-Identifier: GPL-3.0-only
package com.ccs.verba.ui.sheet;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Switch;
import android.widget.TextView;

import com.ccs.verba.BuildConfig;
import com.ccs.verba.R;
import com.ccs.verba.game.Mark;
import com.ccs.verba.settings.Settings;
import com.ccs.verba.ui.Fonts;
import com.ccs.verba.ui.board.TileView;
import com.ccs.verba.ui.box.BoxStyles;
import com.ccs.verba.words.Dictionary;

/** Rules, the choice of languages and facts about the app. */
final class HelpSheet implements Sheet {
    private final Dictionary dictionary;
    private final Settings settings;
    private final Sheets.Listener listener;

    HelpSheet(Dictionary dictionary, Settings settings, Sheets.Listener listener) {
        this.dictionary = dictionary;
        this.settings = settings;
        this.listener = listener;
    }

    @Override
    public View createView(ViewGroup parent) {
        Context context = parent.getContext();
        View view = LayoutInflater.from(context).inflate(R.layout.sheet_help, parent, false);

        view.findViewById(R.id.help_language).setOnClickListener(button ->
                listener.onLanguage(context.getString(R.string.other_language_tag)));

        BoxStyles styles = new BoxStyles(context);
        explain(view.findViewById(R.id.help_exact), "V", styles, Mark.EXACT, R.string.help_exact);
        explain(view.findViewById(R.id.help_present), "E", styles, Mark.PRESENT, R.string.help_present);
        explain(view.findViewById(R.id.help_absent), "R", styles, Mark.ABSENT, R.string.help_absent);

        Switch translation = view.findViewById(R.id.help_translation);
        translation.setTypeface(Fonts.LABEL.get(context));
        translation.setChecked(settings.isTranslationShown());
        translation.setOnCheckedChangeListener((button, checked) -> settings.setTranslationShown(checked));

        TextView about = view.findViewById(R.id.help_about);
        about.setText(context.getString(R.string.help_about, dictionary.size(), BuildConfig.VERSION_NAME));
        return view;
    }

    private static void explain(View item, String letter, BoxStyles styles, Mark mark, int textId) {
        TileView tile = item.findViewById(R.id.help_tile);
        tile.show(letter, styles.get(mark));
        TextView text = item.findViewById(R.id.help_text);
        text.setText(textId);
    }
}
