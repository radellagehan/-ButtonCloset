package com.example.buttoncloset;

import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.Canvas;
import android.graphics.DashPathEffect;
import android.graphics.Paint;
import android.graphics.RadialGradient;
import android.graphics.RectF;
import android.graphics.Shader;
import android.util.AttributeSet;
import android.widget.FrameLayout;

/**
 * The stitched "garment tag" panel: gingham border, linen centre, dashed stitching and a button on top.
 * Put ONE child inside it (usually a vertical LinearLayout).
 */
public class TagLayout extends FrameLayout {
    private final float d;
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint stitch = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF outer = new RectF(), inner = new RectF(), st = new RectF();
    private Shader gingham;
    private int tagColor = 0xFFF6A2C4;

    public TagLayout(Context c) { this(c, null); }

    public TagLayout(Context c, AttributeSet attrs) {
        super(c, attrs);
        d = getResources().getDisplayMetrics().density;
        if (attrs != null) {
            TypedArray a = c.obtainStyledAttributes(attrs, R.styleable.TagLayout);
            tagColor = a.getColor(R.styleable.TagLayout_tagColor, tagColor);
            a.recycle();
        }
        gingham = Gfx.gingham(Math.round(18 * d), tagColor, 0xFFFFFFFF, .5f);
        stitch.setStyle(Paint.Style.STROKE);
        stitch.setStrokeWidth(2 * d);
        stitch.setColor(0xFFC9A27E);
        stitch.setPathEffect(new DashPathEffect(new float[]{6 * d, 4 * d}, 0));
        setWillNotDraw(false);
        // room for: button dot / shadow (10) + border (14) + inner padding (18 side, 22 top/bottom)
        setPadding(Math.round(32 * d), Math.round(46 * d), Math.round(32 * d), Math.round(46 * d));
    }

    public void setTagColor(int color) {
        tagColor = color;
        gingham = Gfx.gingham(Math.round(18 * d), tagColor, 0xFFFFFFFF, .5f);
        invalidate();
    }

    @Override
    protected void onDraw(Canvas c) {
        float w = getWidth(), h = getHeight();
        outer.set(0, 10 * d, w, h - 10 * d);

        paint.setShader(null);
        paint.setColor(0x1F783C64); // soft drop shadow
        c.drawRoundRect(outer.left, outer.top + 10 * d, outer.right, outer.bottom + 10 * d, 30 * d, 30 * d, paint);

        paint.setShader(gingham);
        c.drawRoundRect(outer, 30 * d, 30 * d, paint);

        paint.setShader(null);
        paint.setColor(0xFFF6EDDA); // linen
        inner.set(outer.left + 14 * d, outer.top + 14 * d, outer.right - 14 * d, outer.bottom - 14 * d);
        c.drawRoundRect(inner, 20 * d, 20 * d, paint);

        st.set(inner.left + 9 * d, inner.top + 9 * d, inner.right - 9 * d, inner.bottom - 9 * d);
        c.drawRoundRect(st, 11 * d, 11 * d, stitch);

        // sewn-on button at the top centre
        float cx = w / 2f, top = 0f, r = 17 * d;
        paint.setColor(0xFFFFFFFF);
        c.drawCircle(cx, top + r + 3 * d, r + 3 * d, paint);
        paint.setShader(new RadialGradient(cx - 5 * d, top + 10 * d, 26 * d, 0xFFFFC4DC, 0xFFF48FB1, Shader.TileMode.CLAMP));
        c.drawCircle(cx, top + r + 3 * d, r, paint);
        paint.setShader(null);
        paint.setColor(0xFF8F3A5F);
        c.drawCircle(cx - 5.5f * d, top + 3 * d + 15.5f * d, 2.5f * d, paint);
        c.drawCircle(cx + 5.5f * d, top + 3 * d + 15.5f * d, 2.5f * d, paint);
    }
}
