package com.example.buttoncloset;

import android.graphics.Bitmap;
import android.graphics.BitmapShader;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Shader;

/** Small drawing helpers shared by the custom views. */
final class Gfx {
    private Gfx() {}

    /** Gingham tile: fill with base, then draw two half-tile stripes (horizontal + vertical). */
    static BitmapShader gingham(int px, int base, int stripe, float stripeAlpha) {
        Bitmap b = Bitmap.createBitmap(px, px, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(b);
        c.drawColor(base);
        Paint p = new Paint();
        p.setColor(stripe);
        p.setAlpha(Math.round(stripeAlpha * 255f));
        c.drawRect(0, 0, px, px / 2f, p);
        c.drawRect(0, 0, px / 2f, px, p);
        return new BitmapShader(b, Shader.TileMode.REPEAT, Shader.TileMode.REPEAT);
    }

    /** Polka-dot tile. */
    static BitmapShader dots(int px, int bg, int dot, float radius) {
        Bitmap b = Bitmap.createBitmap(px, px, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(b);
        c.drawColor(bg);
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setColor(dot);
        c.drawCircle(px / 2f, px / 2f, radius, p);
        return new BitmapShader(b, Shader.TileMode.REPEAT, Shader.TileMode.REPEAT);
    }

    /** 5-point star in a 0..1 box (same polygon as the CSS clip-path). */
    static Path star() {
        float[][] pts = {{.5f, 0}, {.61f, .35f}, {.98f, .35f}, {.68f, .57f}, {.79f, .91f},
                {.5f, .7f}, {.21f, .91f}, {.32f, .57f}, {.02f, .35f}, {.39f, .35f}};
        Path p = new Path();
        p.moveTo(pts[0][0], pts[0][1]);
        for (int i = 1; i < pts.length; i++) p.lineTo(pts[i][0], pts[i][1]);
        p.close();
        return p;
    }
}
