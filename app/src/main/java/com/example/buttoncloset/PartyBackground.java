package com.example.buttoncloset;

import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.Random;

/** Cream page with pastel vertical stripes and confetti dots (the body background). */
public class PartyBackground extends Drawable {
    private static final int BASE = 0xFFFDF1E2;
    // {start, end, color}
    private static final Object[][] STRIPES = {
            {0f, .06f, 0xFFC9EBF7}, {.12f, .16f, 0xFFF8C9DE}, {.25f, .31f, 0xFFE7F2C5},
            {.40f, .49f, 0xFFBDEFF7}, {.58f, .63f, 0xFFF4A3C4}, {.72f, .80f, 0xFFE0CDF6},
            {.92f, .96f, 0xFFF8C9DE}};
    private static final int[] DOT_COLORS = {0xFFFFD23F, 0xFFA58BE8, 0xFF4FC2B0, 0xFFFF7A9A, 0xFFFF9F43};

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final float density;
    private final float[] dx = new float[46], dy = new float[46], dr = new float[46];
    private final int[] dc = new int[46];

    public PartyBackground(float density) {
        this.density = density;
        Random r = new Random(3);
        for (int i = 0; i < dx.length; i++) {
            dx[i] = r.nextFloat();
            dy[i] = r.nextFloat();
            dr[i] = 4f + r.nextFloat() * 2f;
            dc[i] = DOT_COLORS[r.nextInt(DOT_COLORS.length)];
        }
    }

    @Override
    public void draw(@NonNull Canvas canvas) {
        Rect b = getBounds();
        float w = b.width(), h = b.height();
        canvas.drawColor(BASE);
        for (Object[] s : STRIPES) {
            paint.setColor((Integer) s[2]);
            canvas.drawRect(b.left + w * (Float) s[0], b.top, b.left + w * (Float) s[1], b.bottom, paint);
        }
        for (int i = 0; i < dx.length; i++) {
            paint.setColor(dc[i]);
            canvas.drawCircle(b.left + dx[i] * w, b.top + dy[i] * h, dr[i] * density, paint);
        }
    }

    @Override public void setAlpha(int alpha) { }
    @Override public void setColorFilter(@Nullable ColorFilter colorFilter) { }
    @Override public int getOpacity() { return PixelFormat.OPAQUE; }
}
