package com.example.buttoncloset;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.util.AttributeSet;
import android.view.View;

import androidx.core.graphics.PathParser;

/** The pink ribbon at the top of the page (SVG viewBox 400x46, stretched to fit). */
public class SwirlView extends View {
    private final Paint p1 = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint p2 = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path a = PathParser.createPathFromPathData(
            "M0 14C30 -6 50 34 80 16S130 -2 150 20 200 40 220 14 270 -6 300 18 350 38 400 10");
    private final Path b = PathParser.createPathFromPathData(
            "M0 30C30 14 50 44 80 30S130 20 150 36 200 46 220 28 270 16 300 32 350 44 400 26");

    public SwirlView(Context c) { this(c, null); }

    public SwirlView(Context c, AttributeSet attrs) {
        super(c, attrs);
        p1.setStyle(Paint.Style.STROKE);
        p1.setStrokeCap(Paint.Cap.ROUND);
        p1.setStrokeWidth(9f);
        p1.setColor(0xFFF48FB1);
        p2.setStyle(Paint.Style.STROKE);
        p2.setStrokeCap(Paint.Cap.ROUND);
        p2.setStrokeWidth(5f);
        p2.setColor(0xFFF9C5DB);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        canvas.scale(getWidth() / 400f, getHeight() / 46f);
        canvas.drawPath(a, p1);
        canvas.drawPath(b, p2);
    }
}
