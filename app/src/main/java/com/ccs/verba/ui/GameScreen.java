// SPDX-License-Identifier: GPL-3.0-only
package com.ccs.verba.ui;

import android.view.View;
import android.widget.TextView;

import com.ccs.verba.R;
import com.ccs.verba.Services;
import com.ccs.verba.game.Game;
import com.ccs.verba.game.GameService;
import com.ccs.verba.game.Guess;
import com.ccs.verba.game.HintType;
import com.ccs.verba.game.Knowledge;
import com.ccs.verba.game.Submission;
import com.ccs.verba.settings.Settings;
import com.ccs.verba.ui.board.BoardView;
import com.ccs.verba.ui.keyboard.KeyboardView;
import com.ccs.verba.ui.sheet.SheetKind;
import com.ccs.verba.ui.sheet.SheetView;
import com.ccs.verba.ui.sheet.Sheets;
import com.ccs.verba.ui.widget.LeafFallView;
import com.ccs.verba.ui.widget.LengthPicker;
import com.ccs.verba.ui.widget.NoticeView;

/** Connects the views with the game: keys become moves and moves become animations. */
public final class GameScreen implements KeyboardView.Listener, Sheets.Listener {

    /** What the game cannot do without the activity. */
    public interface Host {
        void changeLanguage(String language);
    }

    private final Host host;
    private final GameService service;
    private final Settings settings;
    private final BoardView board;
    private final KeyboardView keyboard;
    private final LengthPicker lengths;
    private final NoticeView notice;
    private final LeafFallView leaves;
    private final TextView action;
    private final Sheets sheets;
    private final StringBuilder typed = new StringBuilder();
    /** The last guess is still turning over, so its result is a secret for now. */
    private boolean revealing;

    public GameScreen(View root, Services services, Host host) {
        this.host = host;
        service = services.getGame();
        settings = services.getSettings();
        board = root.findViewById(R.id.board);
        keyboard = root.findViewById(R.id.keyboard);
        lengths = root.findViewById(R.id.lengths);
        notice = root.findViewById(R.id.notice);
        leaves = root.findViewById(R.id.leaves);
        action = root.findViewById(R.id.action);
        sheets = new Sheets((SheetView) root.findViewById(R.id.sheet), services, this);

        keyboard.setListener(this);
        lengths.setListener(this::changeLength);
        action.setOnClickListener(view -> openActionSheet());
        root.findViewById(R.id.help).setOnClickListener(view -> sheets.open(SheetKind.HELP, true));
        root.findViewById(R.id.stats).setOnClickListener(view -> sheets.open(SheetKind.STATS, true));
    }

    /** Opens the app anew. A round finished last time gives way to the next word. */
    public void start() {
        Game game = service.open(settings.getWordLength());
        if (game.isOver()) game = service.startNext();
        showAtOnce(game);
        if (!settings.isHelpSeen()) {
            settings.setHelpSeen();
            sheets.open(SheetKind.HELP, true);
        }
    }

    /** Opens the app as the player left it, for example after the screen has been turned. */
    public void restore(String typedLetters, SheetKind openSheet) {
        Game game = service.open(settings.getWordLength());
        typed.append(typedLetters);
        showAtOnce(game);
        if (openSheet != null) sheets.open(openSheet, false);
    }

    public String getTyped() {
        return typed.toString();
    }

    /** The open sheet, or {@code null}. */
    public SheetKind getOpenSheet() {
        return sheets.getOpenKind();
    }

    public void closeSheet() {
        sheets.close();
    }

    @Override
    public void onLetter(char letter) {
        Game game = service.getGame();
        if (!canType() || typed.length() == game.getLength()) return;
        typed.append(letter);
        board.showTyped(game, getTyped());
        board.pop(game.getGuesses().size(), typed.length() - 1);
    }

    @Override
    public void onBackspace() {
        if (!canType() || typed.length() == 0) return;
        typed.setLength(typed.length() - 1);
        board.showTyped(service.getGame(), getTyped());
    }

    @Override
    public void onEnter() {
        if (service.getGame().isOver()) {
            openActionSheet();
        } else if (canType()) {
            submit();
        }
    }

    @Override
    public void onNextWord() {
        sheets.close();
        changeGame(service.startNext());
    }

    @Override
    public void onHint(HintType type) {
        service.takeHint(type);
        Game game = service.getGame();
        if (type == HintType.MEANING) {
            sheets.open(SheetKind.HINTS, true);
            return;
        }
        sheets.close();
        board.showTyped(game, getTyped());
        keyboard.show(new Knowledge(game), true);
    }

    @Override
    public void onLanguage(String language) {
        host.changeLanguage(language);
    }

    private boolean canType() {
        return !sheets.isOpen() && !service.getGame().isOver();
    }

    private void submit() {
        Submission submission = service.submit(getTyped());
        Game game = service.getGame();
        if (!submission.isAccepted()) {
            int row = game.getGuesses().size();
            tell(notice.getResources().getString(getMessage(submission.getRefusal())), row);
            board.shake(row);
            return;
        }
        typed.setLength(0);
        revealing = true;
        int row = game.getGuesses().size() - 1;
        board.reveal(row, submission.getGuess(), () -> finishReveal(row, submission.getGuess()));
        if (!game.isOver()) board.showTyped(game, getTyped());
    }

    private void finishReveal(int row, Guess guess) {
        Game game = service.getGame();
        // A fast player has already sent the next guess, and it is still turning over.
        if (row < game.getGuesses().size() - 1) return;
        revealing = false;
        keyboard.show(new Knowledge(game), true);
        updateAction(game);
        if (guess.isCorrect()) {
            tell(notice.getResources().getStringArray(R.array.praise)[row], row);
            leaves.play();
            board.celebrate(row, this::openResult);
        } else if (game.isOver()) {
            openResult();
        }
    }

    /** Shows a message over the half of the board that the player is not looking at. */
    private void tell(String message, int row) {
        notice.show(message, row < Game.ATTEMPTS / 2);
    }

    private void openResult() {
        if (!sheets.isOpen()) sheets.open(SheetKind.RESULT, true);
    }

    /** Hints during a round, the meaning of the word after it. */
    private void openActionSheet() {
        if (!service.getGame().isOver()) {
            sheets.open(SheetKind.HINTS, true);
        } else if (!revealing) {
            sheets.open(SheetKind.RESULT, true);
        }
    }

    private void changeLength(int length) {
        if (length == service.getGame().getLength()) return;
        settings.setWordLength(length);
        lengths.select(length, true);
        Game game = service.open(length);
        changeGame(game.isOver() ? service.startNext() : game);
    }

    private void changeGame(Game game) {
        typed.setLength(0);
        revealing = false;
        leaves.stop();
        board.change(game);
        keyboard.show(new Knowledge(game), true);
        updateAction(game);
    }

    private void showAtOnce(Game game) {
        lengths.select(game.getLength(), false);
        board.show(game, getTyped());
        keyboard.show(new Knowledge(game), false);
        updateAction(game);
    }

    private void updateAction(Game game) {
        action.setText(game.isOver() ? R.string.action_meaning : R.string.action_hint);
    }

    private static int getMessage(Submission.Refusal refusal) {
        return switch (refusal) {
            case TOO_SHORT -> R.string.notice_too_short;
            case UNKNOWN_WORD -> R.string.notice_unknown_word;
            case ALREADY_PLAYED -> R.string.notice_already_played;
        };
    }
}
