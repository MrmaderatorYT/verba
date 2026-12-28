// SPDX-License-Identifier: GPL-3.0-only
package com.ccs.verba.ui.widget;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.util.AttributeSet;
import android.view.View;

import com.ccs.verba.R;
import com.ccs.verba.motion.Easing;
import com.ccs.verba.motion.Motion;
import com.ccs.verba.motion.MotionSet;
import com.ccs.verba.ui.Colors;

import java.util.Random;

/** Leaves falling over the board after a win. They are willow leaves: "verba" is Ukrainian for willow. */
public final class LeafFallView extends View {
    private static final int LEAVES = 34;
    private static final int FALL_MILLIS = 3400;

    private final MotionSet motions;
    private final Random random = new Random();
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path shape;
    private final Leaf[] leaves = new Leaf[LEAVES];
    private final int[] colors;
    private final float leafSize;
    /** Passed share of the whole fall. */
    private float time;

    public LeafFallView(Context context, AttributeSet attributes) {
        super(context, attributes);
        motions = new MotionSet(context);
        colors = new int[]{Colors.get(context, R.color.mark_present), Colors.get(context, R.color.mark_exact)};
        leafSize = getResources().getDimension(R.dimen.leaf_size);
        shape = createShape(leafSize);
        setVisibility(GONE);
    }

    public void play() {
        for (int i = 0; i < LEAVES; i++) {
            leaves[i] = new Leaf(random, colors[i % colors.length]);
        }
        setVisibility(VISIBLE);
        motions.cancel();
        motions.play(new Motion(FALL_MILLIS, value -> {
            time = value;
            invalidate();
        }).ease(Easing.LINEAR).then(this::stop));
    }

    public void stop() {
        motions.cancel();
        setVisibility(GONE);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        for (Leaf leaf : leaves) {
            float way = (time - leaf.start) / leaf.duration;
            if (way < 0 || way > 1) continue;
            float size = leafSize * leaf.scale;
            float swing = (float) Math.sin(way * leaf.swings * 2 * Math.PI + leaf.phase);
            canvas.save();
            canvas.translate(leaf.x * getWidth() + swing * size, way * (getHeight() + 2 * size) - size);
            canvas.rotate(leaf.angle + swing * 40);
            canvas.scale(leaf.scale, leaf.scale);
            paint.setColor(leaf.color);
            canvas.drawPath(shape, paint);
            canvas.restore();
        }
    }

    @Override
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        motions.cancel();
    }

    /**
     * A narrow leaf with sharp ends. It is made in its largest size because old Android versions
     * blur a path that is scaled up.
     */
    private static Path createShape(float length) {
        float tip = length / 2;
        float side = 0.2f * length;
        Path path = new Path();
        path.moveTo(0, -tip);
        path.cubicTo(side, -0.2f * length, side, 0.15f * length, 0, tip);
        path.cubicTo(-side, 0.15f * length, -side, -0.2f * length, 0, -tip);
        path.close();
        return path;
    }

    /** How one leaf falls. Lengths are shares of the screen or of the leaf size. */
    private static final class Leaf {
        final float x;
        final float start;
        final float duration;
        final float scale;
        final float angle;
        final float phase;
        final float swings;
        final int color;

        Leaf(Random random, int color) {
            x = random.nextFloat();
            start = 0.35f * random.nextFloat();
            duration = 0.5f + 0.15f * random.nextFloat();
            scale = 0.5f + 0.5f * random.nextFloat();
            angle = 360 * random.nextFloat();
            phase = (float) (2 * Math.PI * random.nextFloat());
            swings = 1 + random.nextFloat();
            this.color = color;
        }
    }
}
