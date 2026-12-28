// SPDX-License-Identifier: GPL-3.0-only
package com.ccs.verba.ui.sheet;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import com.ccs.verba.R;
import com.ccs.verba.game.GameService;
import com.ccs.verba.game.HintType;
import com.ccs.verba.ui.Colors;

/** The list of hints. */
final class HintsSheet implements Sheet {
    private static final float USED_ALPHA = 0.4f;

    private final GameService service;
    private final Sheets.Listener listener;

    HintsSheet(GameService service, Sheets.Listener listener) {
        this.service = service;
        this.listener = listener;
    }

    @Override
    public View createView(ViewGroup parent) {
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        ViewGroup view = (ViewGroup) inflater.inflate(R.layout.sheet_hints, parent, false);

        int possible = service.countPossibleAnswers();
        TextView summary = view.findViewById(R.id.hints_summary);
        summary.setText(view.getResources().getQuantityString(R.plurals.words_fit, possible, possible));

        for (HintType type : HintType.values()) {
            View item = inflater.inflate(R.layout.item_hint, view, false);
            fill(item, type);
            view.addView(item);
        }
        return view;
    }

    private void fill(View item, HintType type) {
        Context context = item.getContext();
        TextView title = item.findViewById(R.id.hint_title);
        TextView description = item.findViewById(R.id.hint_description);
        TextView count = item.findViewById(R.id.hint_count);
        title.setText(getTitle(type));
        description.setText(getDescription(type));

        int left = service.countHintsLeft(type);
        count.setText(context.getString(R.string.hint_left, left));
        item.setEnabled(left > 0);
        item.setOnClickListener(clicked -> listener.onHint(type));

        if (type == HintType.MEANING && service.getGame().getHints().isMeaningShown()) {
            description.setText(service.explain().getDefinition());
            description.setTextColor(Colors.get(context, R.color.ink));
            count.setVisibility(View.GONE);
        } else if (left == 0) {
            item.setAlpha(USED_ALPHA);
        }
    }

    private static int getTitle(HintType type) {
        return switch (type) {
            case MEANING -> R.string.hint_meaning;
            case LETTER -> R.string.hint_letter;
            case REMOVE -> R.string.hint_remove;
        };
    }

    private static int getDescription(HintType type) {
        return switch (type) {
            case MEANING -> R.string.hint_meaning_description;
            case LETTER -> R.string.hint_letter_description;
            case REMOVE -> R.string.hint_remove_description;
        };
    }
}
