package com.example.buttoncloset;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.DashPathEffect;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Shader;
import android.os.SystemClock;
import android.util.AttributeSet;
import android.view.View;
import android.widget.FrameLayout;

import androidx.core.graphics.PathParser;

import java.util.Random;

/**
 * The stage box: gradient background, scalloped floor, floating stickers, twinkling stars
 * and the little tail of the speech bubble. Put GirlView and the bubble TextView inside it.
 */
public class ArenaView extends FrameLayout {
    private static final int N = 44;
    private static final int[] COLORS = {0xFFFFD23F, 0xFFF48FB1, 0xFF6FD0C4, 0xFFFFFFFF, 0xFFB98AE0};

    private final float d;
    private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path star = Gfx.star();
    private final Path clip = new Path();
    private final RectF rect = new RectF();
    private final Path tail = new Path();

    // stickers (SVG paths from the original <symbol> definitions)
    private final Path starP = PathParser.createPathFromPathData("M25 3l6 14 15 1-11 10 4 15-14-8-14 8 4-15L4 18l15-1z");
    private final Path bflyA = PathParser.createPathFromPathData(
            "M30 25C20 2 4 6 8 22c2 8 14 6 22 3zM30 25C40 2 56 6 52 22c-2 8-14 6-22 3z");
    private final Path bflyB = PathParser.createPathFromPathData(
            "M30 26C18 30 12 44 22 46c8 1 8-12 8-20zM30 26c12 4 18 18 8 20-8 1-8-12-8-20z");
    private final Path bflyBody = PathParser.createPathFromPathData("M30 14v26");
    private final Path discoGrid = PathParser.createPathFromPathData(
            "M6 24h48M5 36h50M14 12h32M14 48h32M20 6v48M30 4v52M40 6v48");
    private final Path heartP = PathParser.createPathFromPathData("M25 43C-8 22 6-2 25 10 44-2 58 22 25 43z");
    private final Path heartShine = PathParser.createPathFromPathData("M25 38C2 22 12 6 25 14");

    private final float[] sx = new float[N], sy = new float[N], ssize = new float[N], sdur = new float[N], sdelay = new float[N];
    private final int[] scol = new int[N];
    private int twinkles = 0;
    private View bubble;

    public ArenaView(Context c) { this(c, null); }

    public ArenaView(Context c, AttributeSet attrs) {
        super(c, attrs);
        d = getResources().getDisplayMetrics().density;
        setWillNotDraw(false);
        Random r = new Random(5);
        for (int i = 0; i < N; i++) {
            sx[i] = .02f + r.nextFloat() * .90f;
            sy[i] = .02f + r.nextFloat() * .84f;
            ssize[i] = 8f + r.nextFloat() * 8f;
            sdur[i] = (1.4f + r.nextFloat() * 2f) * 1000f;
            sdelay[i] = r.nextFloat() * 3000f;
            scol[i] = COLORS[r.nextInt(COLORS.length)];
        }
    }

    public void setBubble(View v) { bubble = v; }

    public void setTwinkles(int n) { twinkles = Math.max(0, Math.min(N, n)); invalidate(); }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        postInvalidateOnAnimation();
    }

    // ---------------------------------------------------------------- background + stickers
    @Override
    protected void onDraw(Canvas c) {
        float w = getWidth(), h = getHeight();
        rect.set(d, d, w - d, h - d);

        c.save();
        clip.reset();
        clip.addRoundRect(rect, 18 * d, 18 * d, Path.Direction.CW);
        c.clipPath(clip);
        p.setStyle(Paint.Style.FILL);
        p.setShader(new LinearGradient(0, 0, 0, h, 0xFFFFF7E6, 0xFFFFE9F3, Shader.TileMode.CLAMP));
        c.drawRect(0, 0, w, h, p);
        p.setShader(null);
        boolean alt = false;
        for (float x = 0; x < w; x += 28 * d) {
            p.setColor(alt ? 0xFFFDEAF2 : 0xFFF7C9DC);
            c.drawRect(x, h - 44 * d, x + 28 * d, h, p);
            alt = !alt;
        }
        c.restore();

        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(2 * d);
        p.setColor(0xFFE3B9A2);
        p.setPathEffect(new DashPathEffect(new float[]{6 * d, 4 * d}, 0));
        c.drawRoundRect(rect, 18 * d, 18 * d, p);
        p.setPathEffect(null);
        p.setStyle(Paint.Style.FILL);

        long t = SystemClock.uptimeMillis();
        // disco ball (top right), butterfly (left), green heart (bottom right), teal star (bottom left)
        sticker(c, 0, w - 14 * d - 66 * d, 16 * d, 66 * d, t, 0f);
        sticker(c, 1, 8 * d, 130 * d, 54 * d, t, 1000f);
        sticker(c, 2, w - 8 * d - 60 * d, h - 60 * d - 60 * d * 46f / 50f, 60 * d, t, 500f);
        sticker(c, 3, 10 * d, h - 64 * d - 48 * d, 48 * d, t, 1600f);
    }

    private void sticker(Canvas c, int type, float left, float top, float width, long t, float delay) {
        float vbW = type == 1 ? 60f : (type == 0 ? 60f : 50f);
        float vbH = type == 1 ? 50f : (type == 0 ? 60f : (type == 2 ? 46f : 50f));
        float ph = ((t - delay) % 4000L) / 4000f;
        if (t < delay) ph = 0f;
        float f = (float) (1 - Math.cos(2 * Math.PI * ph)) / 2f; // float up 7dp and tilt 5deg
        float sc = width / vbW;
        c.save();
        c.translate(left, top - 7f * d * f);
        c.rotate(5f * f, width / 2f, vbH * sc / 2f);
        c.scale(sc, sc);
        switch (type) {
            case 0: // disco ball
                fillStroke(c, null, 0xFFF2A6CF, 0xFFD9578F, 2f, 30f, 30f, 26f);
                strokeOnly(c, discoGrid, 0xBFFFFFFF, 1.4f, false);
                p.setStyle(Paint.Style.FILL);
                p.setColor(0xB3FFFFFF);
                c.drawCircle(22, 20, 5, p);
                break;
            case 1: // butterfly
                fillPath(c, bflyA, 0xFFFF8FC0, 0xFFD9578F, 2.5f);
                fillPath(c, bflyB, 0xFFFFB3D6, 0xFFD9578F, 2.5f);
                strokeOnly(c, bflyBody, 0xFF7A3354, 3f, true);
                break;
            case 2: // green heart
                p.setStyle(Paint.Style.FILL);
                p.setColor(0xFFB7D94A);
                c.drawPath(heartP, p);
                p.setStyle(Paint.Style.STROKE);
                p.setStrokeWidth(2.5f);
                p.setColor(0xFF7EA02A);
                p.setPathEffect(new DashPathEffect(new float[]{4f, 3f}, 0));
                c.drawPath(heartP, p);
                p.setPathEffect(null);
                strokeOnly(c, heartShine, 0x99FFFFFF, 3f, false);
                break;
            default: // teal star
                fillPath(c, starP, 0xFF2FB8B0, 0xFFFFFFFF, 2.5f);
        }
        c.restore();
        p.setStyle(Paint.Style.FILL);
    }

    private void fillPath(Canvas c, Path path, int fill, int stroke, float sw) {
        p.setStyle(Paint.Style.FILL);
        p.setColor(fill);
        c.drawPath(path, p);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(sw);
        p.setStrokeJoin(Paint.Join.ROUND);
        p.setColor(stroke);
        c.drawPath(path, p);
        p.setStrokeJoin(Paint.Join.MITER);
    }

    private void fillStroke(Canvas c, Path unused, int fill, int stroke, float sw, float cx, float cy, float r) {
        p.setStyle(Paint.Style.FILL);
        p.setColor(fill);
        c.drawCircle(cx, cy, r, p);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(sw);
        p.setColor(stroke);
        c.drawCircle(cx, cy, r, p);
    }

    private void strokeOnly(Canvas c, Path path, int color, float sw, boolean round) {
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(sw);
        p.setStrokeCap(round ? Paint.Cap.ROUND : Paint.Cap.BUTT);
        p.setColor(color);
        c.drawPath(path, p);
        p.setStrokeCap(Paint.Cap.BUTT);
    }

    // ---------------------------------------------------------------- twinkles + bubble tail (on top of children)
    @Override
    protected void dispatchDraw(Canvas c) {
        super.dispatchDraw(c);
        float w = getWidth(), h = getHeight();
        long t = SystemClock.uptimeMillis();

        p.setStyle(Paint.Style.FILL);
        p.setShader(null);
        for (int i = 0; i < twinkles; i++) {
            float ph = (((t + sdelay[i]) % (long) sdur[i])) / sdur[i];
            float f = (float) (1 - Math.cos(2 * Math.PI * ph)) / 2f;
            float scale = .6f + .65f * f;
            float size = ssize[i] * d * scale;
            c.save();
            c.translate(sx[i] * w, sy[i] * h);
            c.rotate(25f * f);
            c.scale(size, size);
            c.translate(-.5f, -.5f);
            p.setColor(scol[i]);
            p.setAlpha(Math.round(255 * (.2f + .8f * f)));
            c.drawPath(star, p);
            c.restore();
        }

        if (bubble != null && bubble.getVisibility() == VISIBLE && bubble.getHeight() > 0) {
            float bx = bubble.getLeft(), bb = bubble.getBottom();
            tail.reset();
            tail.moveTo(bx + 30 * d, bb - 2 * d);
            tail.lineTo(bx + 41 * d, bb + 10 * d);
            tail.lineTo(bx + 52 * d, bb - 2 * d);
            p.setStyle(Paint.Style.FILL);
            p.setColor(0xFFFFFFFF);
            c.drawPath(tail, p);
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeWidth(2 * d);
            p.setColor(0xFFF7A8C8);
            p.setPathEffect(new DashPathEffect(new float[]{6 * d, 4 * d}, 0));
            c.drawPath(tail, p);
            p.setPathEffect(null);
            p.setColor(0xFFFFFFFF);
            p.setStrokeWidth(3 * d);
            c.drawLine(bx + 31.5f * d, bb - 1 * d, bx + 50.5f * d, bb - 1 * d, p);
            p.setStyle(Paint.Style.FILL);
        }
        postInvalidateOnAnimation(); // keeps stickers floating and stars twinkling
    }
}
