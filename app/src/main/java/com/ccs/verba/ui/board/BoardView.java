// SPDX-License-Identifier: GPL-3.0-only
package com.ccs.verba.ui.board;

import android.content.Context;
import android.util.AttributeSet;
import android.view.ViewGroup;

import com.ccs.verba.R;
import com.ccs.verba.game.Game;
import com.ccs.verba.game.Guess;
import com.ccs.verba.ui.box.BoxStyle;
import com.ccs.verba.ui.box.BoxStyles;

import java.util.List;
import java.util.Locale;
import java.util.SortedSet;

/**
 * The grid of letters. Takes the largest tiles that fit into the given place, so it suits a phone,
 * a tablet and a split screen alike.
 */
public final class BoardView extends ViewGroup {
    private static final float GAP_SHARE = 0.12f;

    private final BoxStyles styles;
    private final BoardAnimator animator;
    private final MarkNames markNames;
    private final int maxTileSize;
    private TileView[][] tiles = new TileView[0][0];
    private int tileSize;

    public BoardView(Context context, AttributeSet attributes) {
        super(context, attributes);
        styles = new BoxStyles(context);
        animator = new BoardAnimator(context);
        markNames = new MarkNames(context);
        maxTileSize = getResources().getDimensionPixelSize(R.dimen.tile_max_size);
        // Letters of a turning row may stick out of the board a little.
        setClipChildren(false);
    }

    /** Draws the round as it is, without animations. */
    public void show(Game game, String typed) {
        animator.cancel();
        if (tiles.length == 0 || tiles[0].length != game.getLength()) createTiles(game.getLength());

        List<Guess> guesses = game.getGuesses();
        for (int row = 0; row < tiles.length; row++) {
            for (int column = 0; column < tiles[row].length; column++) {
                TileView tile = tiles[row][column];
                tile.resetPose();
                if (row < guesses.size()) {
                    Guess guess = guesses.get(row);
                    tile.show(toTile(guess.getLetter(column)), styles.get(guess.getMark(column)));
                    describe(tile, guess, column);
                } else {
                    tile.show("", styles.getEmpty());
                    tile.setContentDescription(null);
                }
            }
        }
        if (!game.isOver()) showTyped(game, typed);
    }

    /** Draws a fresh round. The old letters fade away, or a grid of another width comes in. */
    public void change(Game game) {
        boolean sameGrid = tiles.length > 0 && tiles[0].length == game.getLength();
        if (sameGrid && game.getGuesses().isEmpty()) {
            animator.cancel();
            for (TileView[] row : tiles) {
                for (TileView tile : row) {
                    tile.resetPose();
                    tile.setContentDescription(null);
                }
            }
            animator.sweep(tiles, styles.getEmpty());
        } else {
            show(game, "");
            animator.appear(tiles);
        }
    }

    /** Draws the letters being typed and the letters opened by hints in the current row. */
    public void showTyped(Game game, String typed) {
        animator.finishChange();
        TileView[] row = tiles[game.getGuesses().size()];
        SortedSet<Integer> open = game.getHints().getOpenPositions();
        for (int i = 0; i < row.length; i++) {
            if (i < typed.length()) {
                row[i].show(toTile(typed.charAt(i)), styles.getTyped());
            } else if (open.contains(i)) {
                row[i].show(toTile(game.getAnswer().charAt(i)), styles.getHinted());
            } else {
                row[i].show("", styles.getEmpty());
            }
        }
    }

    public void pop(int row, int column) {
        animator.pop(tiles[row][column]);
    }

    /** Opens the marks of a guess. */
    public void reveal(int row, Guess guess, Runnable afterEnd) {
        BoxStyle[] targets = new BoxStyle[guess.getLength()];
        for (int i = 0; i < targets.length; i++) {
            targets[i] = styles.get(guess.getMark(i));
            describe(tiles[row][i], guess, i);
        }
        setContentDescription(markNames.describe(guess));
        animator.flip(tiles[row], targets, afterEnd);
    }

    public void shake(int row) {
        animator.shake(tiles[row]);
    }

    public void celebrate(int row, Runnable afterEnd) {
        animator.jump(tiles[row], afterEnd);
    }

    @Override
    protected void onMeasure(int widthSpec, int heightSpec) {
        int width = MeasureSpec.getSize(widthSpec);
        int height = MeasureSpec.getSize(heightSpec);
        if (tiles.length > 0) {
            float byWidth = width / countTilesWithGaps(tiles[0].length);
            float byHeight = height / countTilesWithGaps(tiles.length);
            tileSize = (int) Math.min(maxTileSize, Math.min(byWidth, byHeight));
            int tileSpec = MeasureSpec.makeMeasureSpec(tileSize, MeasureSpec.EXACTLY);
            for (int i = 0; i < getChildCount(); i++) {
                getChildAt(i).measure(tileSpec, tileSpec);
            }
        }
        setMeasuredDimension(width, height);
    }

    @Override
    protected void onLayout(boolean changed, int left, int top, int right, int bottom) {
        float step = tileSize * (1 + GAP_SHARE);
        for (int row = 0; row < tiles.length; row++) {
            int columns = tiles[row].length;
            float startX = (getWidth() - tileSize * countTilesWithGaps(columns)) / 2;
            float startY = (getHeight() - tileSize * countTilesWithGaps(tiles.length)) / 2;
            for (int column = 0; column < columns; column++) {
                int x = Math.round(startX + column * step);
                int y = Math.round(startY + row * step);
                tiles[row][column].layout(x, y, x + tileSize, y + tileSize);
            }
        }
    }

    @Override
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        animator.cancel();
    }

    private void createTiles(int columns) {
        removeAllViews();
        tiles = new TileView[Game.ATTEMPTS][columns];
        for (TileView[] row : tiles) {
            for (int i = 0; i < columns; i++) {
                row[i] = new TileView(getContext(), styles.getEmpty());
                addView(row[i]);
            }
        }
    }

    private void describe(TileView tile, Guess guess, int position) {
        tile.setContentDescription(markNames.describe(guess, position));
    }

    /** Length of a line of tiles together with the gaps, measured in tiles. */
    private static float countTilesWithGaps(int count) {
        return count + (count - 1) * GAP_SHARE;
    }

    private static String toTile(char letter) {
        return String.valueOf(letter).toUpperCase(Locale.ROOT);
    }
}
