package com.example.buttoncloset;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.os.SystemClock;
import android.util.AttributeSet;
import android.view.View;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

/** Transparent full-screen overlay that shows little star bursts where you tap. */
public class SparkleView extends View {
    private static final int[] COLORS = {0xFFFFD23F, 0xFFF48FB1, 0xFF6FD0C4, 0xFFFFFFFF, 0xFFB98AE0};
    private static final long LIFE = 1000L;

    private static final class Particle {
        float x, y, dx, dy;
        long t0;
        int color;
    }

    private final List<Particle> particles = new ArrayList<>();
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path star = Gfx.star();
    private final Random rnd = new Random();
    private final float d;

    public SparkleView(Context c) { this(c, null); }

    public SparkleView(Context c, AttributeSet attrs) {
        super(c, attrs);
        d = getResources().getDisplayMetrics().density;
    }

    /** Burst at a point in this view's own coordinates. */
    public void burst(float x, float y, int n, boolean big) {
        long now = SystemClock.uptimeMillis();
        for (int k = 0; k < n; k++) {
            Particle p = new Particle();
            double ang = rnd.nextDouble() * Math.PI * 2;
            float dist = (20f + rnd.nextFloat() * (big ? 90f : 30f)) * d;
            p.x = x;
            p.y = y;
            p.dx = (float) Math.cos(ang) * dist;
            p.dy = (float) Math.sin(ang) * dist + 16f * d; // a little gravity
            p.color = COLORS[rnd.nextInt(COLORS.length)];
            p.t0 = now;
            particles.add(p);
        }
        postInvalidateOnAnimation();
    }

    /** Burst at a point given in screen coordinates (e.g. MotionEvent.getRawX/Y). */
    public void burstRaw(float rawX, float rawY, int n, boolean big) {
        int[] loc = new int[2];
        getLocationOnScreen(loc);
        burst(rawX - loc[0], rawY - loc[1], n, big);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        long now = SystemClock.uptimeMillis();
        Iterator<Particle> it = particles.iterator();
        while (it.hasNext()) {
            Particle p = it.next();
            float f = (now - p.t0) / (float) LIFE;
            if (f >= 1f) { it.remove(); continue; }
            float e = 1f - (1f - f) * (1f - f); // ease-out
            float size = 14f * d * (1f - .8f * e);
            canvas.save();
            canvas.translate(p.x + p.dx * e, p.y + p.dy * e);
            canvas.rotate(140f * e);
            canvas.scale(size, size);
            canvas.translate(-.5f, -.5f);
            paint.setColor(p.color);
            paint.setAlpha(Math.round(255 * (1f - e)));
            canvas.drawPath(star, paint);
            canvas.restore();
        }
        if (!particles.isEmpty()) postInvalidateOnAnimation();
    }
}
