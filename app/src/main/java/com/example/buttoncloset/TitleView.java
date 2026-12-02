package com.example.buttoncloset;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.util.AttributeSet;
import android.view.View;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;

/** "Button Closet" in gingham / polka-dot letters with little buttons sewn on. */
public class TitleView extends View {
    private static final String TEXT = "Button Closet";
    private static final String[] CLS = {"g1", "d2", "g3", "d1", "g2", "d3", "g4", "d4", "g1", "d2", "g3"};

    private final float d;
    private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint outline = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint misc = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Map<String, android.graphics.Shader> shaders = new HashMap<>();
    private final float[] rot = new float[TEXT.length()];
    private final float[] ty = new float[TEXT.length()];
    private float size = 60f;

    public TitleView(Context c) { this(c, null); }

    public TitleView(Context c, AttributeSet attrs) {
        super(c, attrs);
        d = getResources().getDisplayMetrics().density;
        setLayerType(LAYER_TYPE_SOFTWARE, null); // lets the text shadow work on every API level
        setContentDescription("Button Closet");

        // "casual" is a system font. For the real look, add Chewy (Google Fonts) to res/font
        // and use ResourcesCompat.getFont(...) here instead.
        Typeface tf = Typeface.create("casual", Typeface.NORMAL);
        fill.setTypeface(tf);
        outline.setTypeface(tf);
        outline.setStyle(Paint.Style.STROKE);
        outline.setColor(0xFFFFFFFF);
        outline.setStrokeJoin(Paint.Join.ROUND);

        int g = Math.round(14 * d), dt = Math.round(12 * d);
        shaders.put("g1", Gfx.gingham(g, 0xFFF7A8C8, 0xFFFFFFFF, .55f));
        shaders.put("g2", Gfx.gingham(g, 0xFF6FA8E0, 0xFFFFFFFF, .5f));
        shaders.put("g3", Gfx.gingham(g, 0xFF9CCC3C, 0xFFFFFFFF, .5f));
        shaders.put("g4", Gfx.gingham(g, 0xFFFF8A3D, 0xFFFFFFFF, .5f));
        shaders.put("d1", Gfx.dots(dt, 0xFFFFCF33, 0xFFFFFFFF, 2f * d));
        shaders.put("d2", Gfx.dots(dt, 0xFFB98AE0, 0xFFFFFFFF, 2f * d));
        shaders.put("d3", Gfx.dots(dt, 0xFFF48FB1, 0xFFFFFFFF, 2f * d));
        shaders.put("d4", Gfx.dots(dt, 0xFFB7D94A, 0xFFFFFFFF, 2f * d));

        Random r = new Random(11);
        for (int i = 0; i < TEXT.length(); i++) {
            rot[i] = r.nextFloat() * 10f - 5f;
            ty[i] = (r.nextFloat() * 8f - 4f) * d;
        }
    }

    private float advance(char ch, float s) {
        if (ch == ' ') return .4f * s;
        fill.setTextSize(s);
        return fill.measureText(String.valueOf(ch)) + 2f * d;
    }

    @Override
    protected void onMeasure(int wSpec, int hSpec) {
        int w = MeasureSpec.getSize(wSpec);
        float total100 = 0;
        for (int i = 0; i < TEXT.length(); i++) total100 += advance(TEXT.charAt(i), 100f);
        size = Math.min(88f * d, (w * .92f) / (total100 / 100f));
        int h = Math.round(size * 1.3f + 8f * d);
        setMeasuredDimension(resolveSize(w, wSpec), resolveSize(h, hSpec));
    }

    @Override
    protected void onDraw(Canvas canvas) {
        float total = 0;
        for (int i = 0; i < TEXT.length(); i++) total += advance(TEXT.charAt(i), size);
        float x = (getWidth() - total) / 2f;
        float baseline = size * .95f + 4f * d;

        fill.setTextSize(size);
        outline.setTextSize(size);
        outline.setStrokeWidth(size * .075f);
        outline.setShadowLayer(size * .05f, 0, size * .05f, 0x40502850);

        int ci = 0;
        for (int i = 0; i < TEXT.length(); i++) {
            char ch = TEXT.charAt(i);
            float adv = advance(ch, size);
            if (ch == ' ') { x += adv; continue; }
            float gw = adv - 2f * d;

            canvas.save();
            canvas.translate(x + adv / 2f, baseline + ty[i]);
            canvas.rotate(rot[i]);
            String s = String.valueOf(ch);
            fill.setShader(shaders.get(CLS[ci % CLS.length]));
            canvas.drawText(s, -gw / 2f, 0, outline);
            canvas.drawText(s, -gw / 2f, 0, fill);

            if (ci % 3 == 0) { // sewn-on button
                int col = (ci % 2 == 1) ? 0xFFB7D94A : (ci % 4 != 0 ? 0xFF8EC5F0 : 0xFFF48FB1);
                float cx = gw / 2f - .09f * size, cy = -.6f * size, r = .13f * size;
                misc.setColor(0xFFFFFFFF);
                canvas.drawCircle(cx, cy, r + .03f * size, misc);
                misc.setColor(col);
                canvas.drawCircle(cx, cy, r, misc);
                misc.setColor(0xFF7A3354);
                canvas.drawCircle(cx - .035f * size, cy + .02f * size, .022f * size, misc);
                canvas.drawCircle(cx + .035f * size, cy + .02f * size, .022f * size, misc);
            }
            canvas.restore();
            x += adv;
            ci++;
        }
    }
}
