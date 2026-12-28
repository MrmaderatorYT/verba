// SPDX-License-Identifier: GPL-3.0-only
package com.ccs.verba.ui.sheet;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import com.ccs.verba.R;
import com.ccs.verba.game.GameService;
import com.ccs.verba.stats.Stats;
import com.ccs.verba.stats.StatsService;
import com.ccs.verba.ui.widget.WinsChart;

/** Results for the current word length. */
final class StatsSheet implements Sheet {
    private final GameService service;
    private final StatsService statsService;

    StatsSheet(GameService service, StatsService statsService) {
        this.service = service;
        this.statsService = statsService;
    }

    @Override
    public View createView(ViewGroup parent) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.sheet_stats, parent, false);
        int length = service.getGame().getLength();
        Stats stats = statsService.load(length);

        TextView subtitle = view.findViewById(R.id.stats_subtitle);
        subtitle.setText(view.getResources().getQuantityString(R.plurals.letters, length, length));

        fill(view.findViewById(R.id.stats_played), String.valueOf(stats.getPlayed()), R.string.stats_played);
        fill(view.findViewById(R.id.stats_wins),
                view.getContext().getString(R.string.percent, stats.getWinPercent()), R.string.stats_wins);
        fill(view.findViewById(R.id.stats_streak), String.valueOf(stats.getStreak()), R.string.stats_streak);
        fill(view.findViewById(R.id.stats_best), String.valueOf(stats.getBestStreak()), R.string.stats_best);

        WinsChart chart = view.findViewById(R.id.stats_chart);
        chart.show(stats.getWinsByAttempt());
        return view;
    }

    private static void fill(View item, String value, int nameId) {
        ((TextView) item.findViewById(R.id.stat_value)).setText(value);
        ((TextView) item.findViewById(R.id.stat_name)).setText(nameId);
    }
}
