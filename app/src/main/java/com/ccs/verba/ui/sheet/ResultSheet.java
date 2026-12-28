// SPDX-License-Identifier: GPL-3.0-only
package com.ccs.verba.ui.sheet;

import android.content.res.Resources;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import com.ccs.verba.R;
import com.ccs.verba.game.Game;
import com.ccs.verba.game.GameService;
import com.ccs.verba.settings.Settings;
import com.ccs.verba.ui.Colors;
import com.ccs.verba.words.WordEntry;

/** Tells what the secret word was and what it means. The game exists for the sake of this sheet. */
final class ResultSheet implements Sheet {
    private final GameService service;
    private final Settings settings;
    private final Sheets.Listener listener;

    ResultSheet(GameService service, Settings settings, Sheets.Listener listener) {
        this.service = service;
        this.settings = settings;
        this.listener = listener;
    }

    @Override
    public View createView(ViewGroup parent) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.sheet_result, parent, false);
        Game game = service.getGame();
        WordEntry entry = service.explain();

        TextView summary = view.findViewById(R.id.result_summary);
        summary.setText(summarize(game, view.getResources()));
        if (game.isWon()) summary.setTextColor(Colors.get(view.getContext(), R.color.mark_exact));

        setText(view, R.id.result_word, entry.getWord());
        setText(view, R.id.result_part_of_speech, view.getContext().getString(getName(entry.getPartOfSpeech())));
        setText(view, R.id.result_definition, entry.getDefinition());

        TextView translation = view.findViewById(R.id.result_translation);
        translation.setText(entry.getTranslation());
        translation.setVisibility(settings.isTranslationShown() ? View.VISIBLE : View.GONE);

        view.findViewById(R.id.result_next).setOnClickListener(button -> listener.onNextWord());
        return view;
    }

    private static String summarize(Game game, Resources resources) {
        String result = game.isWon()
                ? resources.getString(R.string.result_won, game.getGuesses().size(), Game.ATTEMPTS)
                : resources.getString(R.string.result_lost);
        int hints = game.getHints().count();
        return hints == 0
                ? result
                : resources.getString(R.string.joined, result,
                        resources.getQuantityString(R.plurals.hints_taken, hints, hints));
    }

    private static void setText(View view, int id, String text) {
        ((TextView) view.findViewById(id)).setText(text);
    }

    private static int getName(String partOfSpeech) {
        return switch (partOfSpeech) {
            case "n" -> R.string.noun;
            case "v" -> R.string.verb;
            case "adj" -> R.string.adjective;
            case "adv" -> R.string.adverb;
            case "prep" -> R.string.preposition;
            case "conj" -> R.string.conjunction;
            case "pron" -> R.string.pronoun;
            case "det" -> R.string.determiner;
            case "num" -> R.string.numeral;
            case "int" -> R.string.interjection;
            default -> throw new IllegalArgumentException("Unknown part of speech: " + partOfSpeech);
        };
    }
}
