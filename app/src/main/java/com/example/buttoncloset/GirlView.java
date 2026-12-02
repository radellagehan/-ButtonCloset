package com.example.buttoncloset;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapShader;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.DashPathEffect;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RadialGradient;
import android.graphics.RectF;
import android.graphics.Shader;
import android.util.AttributeSet;
import android.view.View;
import android.view.animation.LinearInterpolator;

import androidx.core.graphics.PathParser;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * The dress-up girl. This is the SVG from the web page redrawn with Canvas.
 * Everything is drawn in a 240 x 380 "virtual" space and scaled to the view size.
 * Most shapes still use the original SVG path strings (parsed with PathParser).
 */
public class GirlView extends View {
    public static final float VW = 240f, VH = 380f;
    private static final float K = 4f;                 // pattern tile resolution
    private static final int SK = c("#ffe1cf");        // skin
    private static final int WHITE = Color.WHITE;

    private static int c(String hex) { return Color.parseColor(hex); }
    private static int a(int color, float alpha) { return (color & 0x00FFFFFF) | (Math.round(alpha * 255f) << 24); }

    // ------------------------------------------------------------------ hair colours: main, dark, highlight
    private static final Map<String, int[]> HCM = new HashMap<>();
    static {
        HCM.put("brown", new int[]{c("#7b4a36"), c("#5e3527"), c("#a86d52")});
        HCM.put("black", new int[]{c("#2a2230"), c("#15101a"), c("#6a5a78")});
        HCM.put("blonde", new int[]{c("#e8bf6a"), c("#c99a42"), c("#f8e2a4")});
        HCM.put("pink", new int[]{c("#f48fb1"), c("#d9578f"), c("#ffc4dc")});
        HCM.put("lilac", new int[]{c("#a98be8"), c("#7e5fc4"), c("#d3c1f7")});
        HCM.put("mint", new int[]{c("#5fd0c0"), c("#37a595"), c("#b4f0e6")});
    }

    // ------------------------------------------------------------------ outfits
    private static final class Outfit {
        final String kind;
        final Integer top, bow;
        final Object fab;      // Integer colour or String pattern key
        final int shoe;
        final String shoeType;
        final Object sock;     // Integer colour or String pattern key
        final int sockTop;
        final boolean wings;

        Outfit(String kind, Integer top, Object fab, Integer bow, int shoe, String shoeType,
               Object sock, int sockTop, boolean wings) {
            this.kind = kind; this.top = top; this.fab = fab; this.bow = bow; this.shoe = shoe;
            this.shoeType = shoeType; this.sock = sock; this.sockTop = sockTop; this.wings = wings;
        }
    }

    private static final Map<String, Outfit> OUTFITS = new HashMap<>();
    static {
        OUTFITS.put("picnic", new Outfit("dress", null, "gP", c("#f06a9f"), c("#f06a9f"), "mj", WHITE, 320, false));
        OUTFITS.put("disco", new Outfit("two", c("#ff9ccf"), "dL", null, c("#ffd23f"), "plat", WHITE, 320, false));
        OUTFITS.put("berry", new Outfit("berry", c("#ff7f9f"), "gG", null, c("#9a6240"), "mj", WHITE, 320, false));
        OUTFITS.put("fairy", new Outfit("dress", null, "gB", c("#ffd23f"), c("#ffd23f"), "mj", WHITE, 320, true));
        OUTFITS.put("emo", new Outfit("emo", c("#201b2b"), "pl", null, c("#2a2433"), "boots", "stp", 296, false));
        OUTFITS.put("sailor", new Outfit("sailor", WHITE, c("#3d63b5"), c("#e8334f"), c("#e8334f"), "mj", WHITE, 320, false));
        OUTFITS.put("hoodie", new Outfit("hoodie", c("#c9b2f2"), c("#7aa7e0"), null, c("#ff9ccf"), "sneaker", WHITE, 320, false));
    }

    // ------------------------------------------------------------------ state
    private boolean dressed = false, emo = false;
    private String theme = "", hair = "buns", shoe = "auto";
    private Set<String> acc = new HashSet<>();
    private float level = .4f;
    private int HC, HD, HH;

    // ------------------------------------------------------------------ drawing helpers
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint glowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF rect = new RectF();
    private final Map<String, Shader> shaders = new HashMap<>();
    private final Map<String, Path> pathCache = new HashMap<>();
    private Canvas cv;
    private Shader glow;
    private float wing = 0f;
    private ValueAnimator wingAnim;

    public GirlView(Context ctx) { this(ctx, null); }

    public GirlView(Context ctx, AttributeSet attrs) {
        super(ctx, attrs);
        setCameraDistance(getResources().getDisplayMetrics().density * 8000f); // nicer 3D twirl
        buildShaders();
        setState(false, "", "buns", "brown", "auto", new HashSet<String>(), .4f);
    }

    private void reg(String key, Shader s) {
        Matrix m = new Matrix();
        m.setScale(1f / K, 1f / K);
        s.setLocalMatrix(m);
        shaders.put(key, s);
    }

    private void buildShaders() {
        reg("gP", Gfx.gingham((int) (16 * K), WHITE, c("#ff8fb8"), .62f));
        reg("gB", Gfx.gingham((int) (16 * K), WHITE, c("#6fa8e0"), .62f));
        reg("gG", Gfx.gingham((int) (16 * K), WHITE, c("#8cc63f"), .62f));
        reg("dL", Gfx.dots((int) (14 * K), c("#c9a8f0"), WHITE, 2.6f * K));
        reg("dY", Gfx.dots((int) (14 * K), c("#ffd23f"), WHITE, 2.6f * K));

        int px = (int) (18 * K);
        Bitmap b = Bitmap.createBitmap(px, px, Bitmap.Config.ARGB_8888);
        Canvas cc = new Canvas(b);
        cc.scale(K, K);
        Paint q = new Paint();
        q.setColor(c("#1f1a28"));
        cc.drawRect(0, 0, 18, 18, q);
        q.setColor(a(c("#e8334f"), .7f));
        cc.drawRect(0, 3, 18, 7, q);
        cc.drawRect(3, 0, 7, 18, q);
        q.setColor(a(WHITE, .35f));
        cc.drawRect(0, 12, 18, 13.5f, q);
        cc.drawRect(12, 0, 13.5f, 18, q);
        reg("pl", new BitmapShader(b, Shader.TileMode.REPEAT, Shader.TileMode.REPEAT));

        int sp = (int) (12 * K);
        Bitmap b2 = Bitmap.createBitmap(sp, sp, Bitmap.Config.ARGB_8888);
        Canvas c2 = new Canvas(b2);
        c2.scale(K, K);
        q.setColor(c("#1f1a28"));
        c2.drawRect(0, 0, 12, 12, q);
        q.setColor(c("#ff7fb7"));
        c2.drawRect(0, 6, 12, 11, q);
        reg("stp", new BitmapShader(b2, Shader.TileMode.REPEAT, Shader.TileMode.REPEAT));
    }

    // ------------------------------------------------------------------ public API
    public void setState(boolean dressed, String theme, String hair, String hairColor,
                         String shoe, Set<String> acc, float level) {
        this.dressed = dressed && OUTFITS.containsKey(theme);
        this.emo = this.dressed && "emo".equals(theme);
        this.theme = theme;
        this.hair = hair;
        this.shoe = shoe;
        this.acc = acc;
        this.level = level;
        int[] cc = HCM.get(hairColor);
        if (cc == null) cc = HCM.get("brown");
        HC = cc[0]; HD = cc[1]; HH = cc[2];
        rebuildGlow();
        invalidate();
    }

    private boolean wingsOn() {
        Outfit o = dressed ? OUTFITS.get(theme) : null;
        return o != null && o.wings;
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        wingAnim = ValueAnimator.ofFloat(0f, 1f);
        wingAnim.setDuration(600);
        wingAnim.setRepeatCount(ValueAnimator.INFINITE);
        wingAnim.setRepeatMode(ValueAnimator.REVERSE);
        wingAnim.setInterpolator(new LinearInterpolator());
        wingAnim.addUpdateListener(an -> {
            wing = (float) an.getAnimatedValue();
            if (wingsOn()) invalidate();
        });
        wingAnim.start();
    }

    @Override
    protected void onDetachedFromWindow() {
        if (wingAnim != null) wingAnim.cancel();
        super.onDetachedFromWindow();
    }

    @Override
    protected void onMeasure(int wSpec, int hSpec) {
        int w = MeasureSpec.getSize(wSpec);
        if (MeasureSpec.getMode(wSpec) == MeasureSpec.UNSPECIFIED || w == 0)
            w = Math.round(240 * getResources().getDisplayMetrics().density);
        setMeasuredDimension(w, Math.round(w * VH / VW));
    }

    @Override
    protected void onSizeChanged(int w, int h, int ow, int oh) {
        super.onSizeChanged(w, h, ow, oh);
        rebuildGlow();
    }

    /** Soft pink halo behind her that grows with the sparkle level (stand-in for the CSS drop-shadow glow). */
    private void rebuildGlow() {
        int w = getWidth();
        if (w == 0 || !dressed || level <= 0f) { glow = null; return; }
        float s = w / VW;
        float r = (50f + level * 140f) * s;
        glow = new RadialGradient(120 * s, 190 * s, r, a(c("#ffd6f6"), level * .85f),
                a(c("#ffd6f6"), 0f), Shader.TileMode.CLAMP);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        cv = canvas;
        float s = getWidth() / VW;
        if (glow != null) {
            glowPaint.setShader(glow);
            canvas.drawRect(-getWidth(), -getHeight(), getWidth() * 2f, getHeight() * 2f, glowPaint);
        }
        canvas.save();
        canvas.scale(s, s);
        drawGirl();
        canvas.restore();
    }

    // ------------------------------------------------------------------ primitives
    private Path path(String d) {
        Path p = pathCache.get(d);
        if (p == null) {
            p = PathParser.createPathFromPathData(d);
            pathCache.put(d, p);
        }
        return p;
    }

    private void paintSet(Object f, Paint.Style st, float sw, boolean cap, boolean join) {
        paint.reset();
        paint.setAntiAlias(true);
        paint.setStyle(st);
        paint.setStrokeWidth(sw);
        paint.setStrokeCap(cap ? Paint.Cap.ROUND : Paint.Cap.BUTT);
        paint.setStrokeJoin(join ? Paint.Join.ROUND : Paint.Join.MITER);
        if (f instanceof String) {
            paint.setShader(shaders.get(f));
            paint.setFilterBitmap(true);
        } else {
            paint.setColor((Integer) f);
        }
    }

    private void shape(Path sh, Object fill, Object stroke, float sw, boolean cap, boolean join) {
        if (fill != null) {
            paintSet(fill, Paint.Style.FILL, 0, false, false);
            cv.drawPath(sh, paint);
        }
        if (stroke != null) {
            paintSet(stroke, Paint.Style.STROKE, sw, cap, join);
            cv.drawPath(sh, paint);
        }
    }

    /** fill + stroke */
    private void P(String d, Object fill, Object stroke, float sw) { shape(path(d), fill, stroke, sw, false, false); }
    /** fill + stroke with round joins */
    private void PJ(String d, Object fill, Object stroke, float sw) { shape(path(d), fill, stroke, sw, false, true); }
    /** fill only */
    private void F(String d, Object fill) { shape(path(d), fill, null, 0, false, false); }
    /** stroke only, round caps */
    private void SR(String d, Object stroke, float sw) { shape(path(d), null, stroke, sw, true, false); }
    /** stroke only, round caps + joins */
    private void SRJ(String d, Object stroke, float sw) { shape(path(d), null, stroke, sw, true, true); }
    /** stroke only, flat caps */
    private void SB(String d, Object stroke, float sw) { shape(path(d), null, stroke, sw, false, false); }

    private void E(float cx, float cy, float rx, float ry, Object fill, Object stroke, float sw) {
        rect.set(cx - rx, cy - ry, cx + rx, cy + ry);
        if (fill != null) {
            paintSet(fill, Paint.Style.FILL, 0, false, false);
            cv.drawOval(rect, paint);
        }
        if (stroke != null) {
            paintSet(stroke, Paint.Style.STROKE, sw, false, false);
            cv.drawOval(rect, paint);
        }
    }

    private void rotE(float cx, float cy, float rx, float ry, float deg, Object fill, Object stroke, float sw) {
        cv.save();
        cv.rotate(deg, cx, cy);
        E(cx, cy, rx, ry, fill, stroke, sw);
        cv.restore();
    }

    private void RR(float x, float y, float w, float h, float r, Object fill, Object stroke, float sw) {
        rect.set(x, y, x + w, y + h);
        if (fill != null) {
            paintSet(fill, Paint.Style.FILL, 0, false, false);
            cv.drawRoundRect(rect, r, r, paint);
        }
        if (stroke != null) {
            paintSet(stroke, Paint.Style.STROKE, sw, false, false);
            cv.drawRoundRect(rect, r, r, paint);
        }
    }

    private void bow(float x, float y, float s, int col) {
        Path b = new Path();
        b.moveTo(x, y); b.lineTo(x - s, y - s * .6f); b.lineTo(x - s, y + s * .6f); b.close();
        b.moveTo(x, y); b.lineTo(x + s, y - s * .6f); b.lineTo(x + s, y + s * .6f); b.close();
        shape(b, col, WHITE, 1.5f, false, false);
        E(x, y, s * .28f, s * .28f, col, WHITE, 1.5f);
    }

    // ------------------------------------------------------------------ hair
    private void bangs() {
        F("M62 112Q62 58 120 54Q178 58 178 112Q166 86 146 92Q132 78 120 96Q108 78 94 92Q74 86 62 112Z", HC);
        SR("M84 70Q110 56 140 66", a(HH, .7f), 4);
    }

    private void hairBack() {
        if (!dressed) { // bed hair
            F("M56 112Q34 70 64 44Q120 14 176 44Q206 70 184 112Q172 150 150 140L90 140Q68 150 56 112Z", HC);
            return;
        }
        switch (hair) {
            case "buns":
                E(120, 104, 60, 56, HC, null, 0);
                E(72, 54, 23, 23, HC, null, 0);
                E(168, 54, 23, 23, HC, null, 0);
                rotE(82, 70, 15, 7, 30, "gP", c("#f06a9f"), 1);
                rotE(158, 70, 15, 7, -30, "gP", c("#f06a9f"), 1);
                break;
            case "pigtails":
                E(120, 104, 60, 56, HC, null, 0);
                F("M66 98Q22 140 44 226Q72 190 78 130Z", HC);
                F("M174 98Q218 140 196 226Q168 190 162 130Z", HC);
                break;
            case "bow":
                F("M58 100Q42 190 64 238L176 238Q198 190 182 100Z", HC);
                E(120, 100, 60, 54, HC, null, 0);
                break;
            case "emo":
                F("M56 100Q42 200 62 252L178 252Q198 200 184 100Z", HC);
                E(120, 100, 60, 54, HC, null, 0);
                SR("M70 130Q60 190 72 240", c("#f48fb1"), 6);
                break;
            default: // long & wavy
                F("M58 100Q38 160 62 190Q44 216 70 242Q96 226 120 242Q144 226 170 242Q196 216 178 190Q202 160 182 100Z", HC);
                E(120, 100, 60, 54, HC, null, 0);
        }
    }

    private void hairFront() {
        if (!dressed) {
            F("M64 106Q66 58 120 54Q176 58 176 106Q160 76 138 92Q124 70 108 90Q84 74 64 106Z", HC);
            F("M98 56Q90 28 106 20Q108 40 116 54Z", HC);
            F("M138 54Q154 26 166 34Q156 44 150 58Z", HC);
            F("M60 120Q36 130 46 154Q58 144 66 134Z", HC);
            F("M180 120Q204 128 196 152Q184 144 176 134Z", HC);
            SR("M90 62Q100 74 94 88M148 64Q142 76 150 86", HD, 3);
            return;
        }
        switch (hair) {
            case "buns":
                bangs();
                break;
            case "pigtails":
                bangs();
                bow(66, 104, 17, c("#f06a9f"));
                bow(174, 104, 17, c("#6fa8e0"));
                break;
            case "bow":
                bangs();
                bow(120, 52, 26, c("#f06a9f"));
                break;
            case "emo":
                F("M60 112Q58 56 120 50Q184 56 180 112Q152 88 126 100Q102 112 98 142Q72 136 60 112Z", HC);
                SR("M122 56Q106 92 100 138", c("#f48fb1"), 5);
                SR("M84 66Q110 52 144 64", a(HH, .7f), 4);
                break;
            default: // wavy: bangs + daisy
                bangs();
                float[][] petals = {{0, -8}, {8, -2}, {5, 8}, {-5, 8}, {-8, -2}};
                for (float[] pt : petals) E(78 + pt[0], 84 + pt[1], 6, 6, WHITE, null, 0);
                E(78, 84, 5, 5, c("#ffd23f"), null, 0);
        }
    }

    // ------------------------------------------------------------------ face
    private void face() {
        boolean d = dressed, em = emo;
        float bl = .25f + .65f * level;
        float[] xs = {98f, 142f};
        for (float x : xs) {
            E(x, 120, 9, 12, c("#3b2850"), null, 0);
            E(x + 3, 115, 3.6f, 3.6f, WHITE, null, 0);
            E(x - 3, 125, 1.8f, 1.8f, WHITE, null, 0);
            if (d) { // wide awake
                SR("M" + (x - 10) + " 112l-5-4", c("#3b2850"), 2);
                SR("M" + (x - 9) + " 101Q" + x + " 95 " + (x + 9) + " 101", HD, 3);
            } else { // sleepy lids
                E(x, 112, 11, 8.5f, SK, null, 0);
                SR("M" + (x - 9) + " 118Q" + x + " 122 " + (x + 9) + " 118", c("#3b2850"), 2.4f);
                SR("M" + (x - 10) + " 104L" + (x + 9) + " " + (x < 120 ? 100 : 106), HD, 3);
            }
        }
        if (em) {
            for (float x : xs) {
                float w = x < 120 ? x - 17 : x + 17;
                SRJ("M" + (x - 10) + " 114Q" + x + " 105 " + (x + 10) + " 114L" + w + " 108", c("#1d1a24"), 3);
            }
        }
        int blush = a(c(em ? "#d889c4" : "#ff8fb8"), d ? bl : .2f);
        E(84, 136, 9, 6, blush, null, 0);
        E(156, 136, 9, 6, blush, null, 0);
        E(120, 132, 2.6f, 2f, c("#e8a38e"), null, 0);
        if (d) {
            F("M108 141Q120 158 132 141Z", c(em ? "#8a2f66" : "#e8607e"));
            SR("M114 149Q120 153 126 149", c("#ff9bb0"), 2.5f);
        } else {
            SR("M112 144Q120 146 128 144", c("#b5606f"), 2.4f);
        }
    }

    private void glitter(int n) {
        long s = 5;
        for (int i = 0; i < n; i++) {
            s = (s * 9301 + 49297) % 233280;
            float x = 66f + s / 233280f * 108f;
            s = (s * 9301 + 49297) % 233280;
            float y = 182f + s / 233280f * 108f;
            E(Math.round(x), Math.round(y), 1f + (i % 3) * .8f, 1f + (i % 3) * .8f, a(WHITE, .9f), null, 0);
        }
    }

    // ------------------------------------------------------------------ shoes
    private void shoes(Outfit o) {
        if (!dressed) {
            for (float p : new float[]{104f, 136f}) E(p, 350, 20, 10, c("#d8d2c8"), WHITE, 2);
            return;
        }
        String ty = "auto".equals(shoe) ? o.shoeType : shoe;
        int col = o.shoe;
        for (float p : new float[]{104f, 136f}) {
            switch (ty) {
                case "sneaker":
                    E(p, 348, 21, 11, WHITE, c("#e8d8e0"), 2);
                    SR("M" + (p - 11) + " 344L" + (p + 5) + " 340M" + (p - 9) + " 350L" + (p + 7) + " 346", c("#f48fb1"), 2.4f);
                    SB("M" + (p - 21) + " 354Q" + p + " 362 " + (p + 21) + " 354", c("#ffc4dc"), 4);
                    break;
                case "boots":
                    P("M" + (p - 14) + " 322L" + (p + 14) + " 322L" + (p + 14) + " 344Q" + (p + 26) + " 346 " + (p + 24)
                            + " 356L" + (p - 24) + " 356Q" + (p - 24) + " 346 " + (p - 14) + " 344Z", c("#1d1a24"), c("#555555"), 2);
                    RR(p - 9, 331, 18, 5, 2, c("#cfcfe0"), null, 0);
                    RR(p - 24, 354, 48, 6, 3, c("#3a3544"), null, 0);
                    break;
                case "plat":
                    E(p, 344, 20, 10, col, WHITE, 2);
                    RR(p - 21, 348, 42, 10, 5, WHITE, c("#f3c9da"), 2);
                    break;
                default: // Mary Janes
                    E(p, 350, 20, 10, col, WHITE, 2);
                    SB("M" + (p - 12) + " 344Q" + p + " 338 " + (p + 12) + " 344", WHITE, 2.5f);
            }
        }
    }

    // ------------------------------------------------------------------ the whole girl
    private void drawGirl() {
        boolean d = dressed;
        Outfit o = d ? OUTFITS.get(theme) : null;
        String kind = d ? o.kind : "plain";
        boolean pack = d && acc.contains("pack");

        // fairy wings (flap gently)
        if (d && o.wings) {
            int wb = Color.argb(153, 190, 235, 255), wp = Color.argb(153, 255, 205, 230);
            cv.save();
            cv.rotate(9f * wing, 104, 160);
            rotE(52, 150, 46, 24, -35, wb, WHITE, 2);
            rotE(66, 200, 30, 15, -10, wp, WHITE, 2);
            cv.restore();
            cv.save();
            cv.rotate(-9f * wing, 136, 160);
            rotE(188, 150, 46, 24, 35, wb, WHITE, 2);
            rotE(174, 200, 30, 15, 10, wp, WHITE, 2);
            cv.restore();
        }

        hairBack();
        if (pack) {
            RR(72, 186, 96, 68, 26, c("#ffc4dc"), WHITE, 2.5f);
            RR(92, 226, 56, 22, 10, a(WHITE, .7f), null, 0);
        }

        // legs, socks, shoes
        SR("M106 240V340M134 240V340", SK, 20);
        Object sock = d ? o.sock : null;
        int st0 = d ? o.sockTop : 320;
        if (sock != null) SB("M106 " + st0 + "V340M134 " + st0 + "V340", sock, 22);
        shoes(o);

        // arms, hands, neck
        SR("M92 182Q70 214 74 250M148 182Q170 214 166 250", SK, 15);
        E(74, 254, 9, 9, SK, null, 0);
        E(166, 254, 9, 9, SK, null, 0);
        RR(108, 156, 24, 24, 0, SK, null, 0);

        switch (kind) {
            case "plain":
                P("M88 232L152 232L156 268L125 268L120 255L115 268L84 268Z", c("#c9c3cf"), c("#aaa4b4"), 2);
                P("M90 174Q120 164 150 174L154 238Q120 246 86 238Z", c("#fffdf8"), c("#e5dcd0"), 2);
                SR("M100 200Q110 206 104 218M136 196Q128 206 140 214", c("#e5dcd0"), 2);
                SR("M92 180Q84 194 80 204M148 180Q156 194 160 204", c("#fffdf8"), 20);
                break;
            case "dress":
                P("M90 174Q120 164 150 174L154 232Q188 270 198 302Q120 318 42 302Q52 270 86 232Z", o.fab, WHITE, 2.5f);
                E(86, 184, 15, 15, WHITE, c("#f3d9e6"), 2);
                E(154, 184, 15, 15, WHITE, c("#f3d9e6"), 2);
                P("M104 172Q120 188 136 172Q128 166 120 170Q112 166 104 172Z", WHITE, c("#f0d8e4"), 1);
                RR(88, 226, 64, 10, 0, a(o.bow, .9f), null, 0);
                bow(120, 231, 14, o.bow);
                break;
            case "two":
                P("M88 218L152 218Q178 252 186 280Q120 292 54 280Q62 252 88 218Z", o.fab, WHITE, 2.5f);
                P("M92 174Q120 166 148 174L151 214Q120 220 89 214Z", o.top, WHITE, 2);
                break;
            case "sailor":
                P("M88 224L152 224Q176 252 184 280Q120 292 56 280Q64 252 88 224Z", o.fab, WHITE, 2.5f);
                SB("M100 230L98 280M112 230L111 284M128 230L129 284M140 230L142 280", a(WHITE, .55f), 1.6f);
                P("M90 174Q120 164 150 174L154 232Q120 240 86 232Z", WHITE, c("#e5dcd0"), 2);
                P("M92 176L120 204L148 176L140 168Q120 176 100 168Z", c("#3d63b5"), WHITE, 2);
                bow(120, 198, 12, o.bow);
                SR("M92 180Q84 194 80 204M148 180Q156 194 160 204", WHITE, 20);
                SB("M84 200L76 195M156 200L164 195", c("#3d63b5"), 3);
                break;
            case "hoodie":
                P("M88 250L152 250L156 276L125 276L120 264L115 276L84 276Z", o.fab, WHITE, 2);
                P("M86 174Q120 160 154 174L162 262Q120 272 78 262Z", o.top, WHITE, 2.5f);
                P("M96 172Q120 198 144 172Q120 158 96 172Z", c("#b497e6"), WHITE, 2);
                SR("M110 186V214M130 186V214", WHITE, 3);
                E(110, 216, 3, 3, WHITE, null, 0);
                E(130, 216, 3, 3, WHITE, null, 0);
                P("M96 238Q120 250 144 238L148 258Q120 264 92 258Z", a(c("#b497e6"), .85f), a(WHITE, .85f), 2);
                SR("M92 182Q70 214 74 248M148 182Q170 214 166 248", o.top, 22);
                break;
            case "emo":
                P("M88 224L152 224Q178 256 188 284Q120 296 52 284Q62 256 88 224Z", "pl", c("#444444"), 2);
                paintSet(c("#cfcfe0"), Paint.Style.STROKE, 2, false, false);
                paint.setPathEffect(new DashPathEffect(new float[]{3, 3}, 0));
                cv.drawPath(path("M92 236Q120 250 148 236"), paint);
                P("M90 174Q120 164 150 174L154 236Q120 244 86 236Z", o.top, c("#444444"), 2);
                F("M120 208C102 196 106 182 120 192C134 182 138 196 120 208Z", c("#ff7fb7"));
                SB("M114 194L126 202M126 194L114 202", WHITE, 1.5f);
                SR("M92 182Q70 214 74 246M148 182Q170 214 166 246", "stp", 19);
                break;
            default: // berry
                F("M90 174Q120 164 150 174L154 238Q120 246 86 238Z", c("#fff6e8"));
                P("M88 226L152 226Q176 256 184 284Q120 296 56 284Q64 256 88 226Z", o.fab, WHITE, 2.5f);
                P("M90 176L117 172L113 240L88 238Z", o.top, WHITE, 2);
                P("M150 176L123 172L127 240L152 238Z", o.top, WHITE, 2);
                E(108, 192, 4, 4, c("#e8334f"), null, 0);
                E(108, 208, 4, 4, c("#e8334f"), null, 0);
                E(108, 224, 4, 4, c("#e8334f"), null, 0);
                SR("M92 182Q70 214 74 246M148 182Q170 214 166 246", o.top, 19);
        }

        if (pack) SR("M100 176L98 236M140 176L142 236", c("#f48fb1"), 6);
        if (d) glitter(Math.round(level * 26f));

        if (d && acc.contains("necklace")) {
            SB("M104 172Q120 196 136 172", c("#f06a9f"), 2.5f);
            E(120, 193, 7, 7, c("#ffd23f"), WHITE, 2);
            E(118, 192, 1.1f, 1.1f, c("#8f5a00"), null, 0);
            E(122, 192, 1.1f, 1.1f, c("#8f5a00"), null, 0);
        }
        if (d && (acc.contains("choker") || emo)) {
            SR("M106 171Q120 182 134 171", c("#1d1a24"), 5);
            E(120, 180, 4, 4, c("#cfcfe0"), c("#1d1a24"), 1.5f);
        }
        if (d && acc.contains("bag")) {
            SR("M152 180Q196 204 184 250", c("#c58a5a"), 4);
            RR(160, 248, 46, 44, 9, "dY", c("#e8a800"), 2.5f);
            E(183, 262, 5, 5, c("#f06a9f"), WHITE, 1.5f);
        }

        // head
        E(64, 122, 10, 10, SK, null, 0);
        E(176, 122, 10, 10, SK, null, 0);
        E(120, 112, 56, 52, SK, null, 0);
        face();
        hairFront();

        if (d && acc.contains("catears")) {
            PJ("M76 74L82 36L106 60Z", HD, WHITE, 2.5f);
            F("M84 66L86 48L98 60Z", c("#ffb3d1"));
            PJ("M164 74L158 36L134 60Z", HD, WHITE, 2.5f);
            F("M156 66L154 48L142 60Z", c("#ffb3d1"));
        }
        if (d && acc.contains("heart")) {
            String hh = "M0 8C-18-4-12-18 0-10C12-18 18-4 0 8Z";
            int lens = Color.argb(140, 255, 120, 170);
            for (float x : new float[]{98f, 142f}) {
                cv.save();
                cv.translate(x, 118);
                cv.scale(1.05f, 1.05f);
                PJ(hh, lens, c("#e03c85"), 2.5f);
                cv.restore();
            }
            SB("M110 112Q120 108 130 112M80 112L66 108M160 112L174 108", c("#e03c85"), 2.5f);
        }
        if (d && acc.contains("crown")) {
            PJ("M90 66L96 36L110 54L120 28L130 54L144 36L150 66Z", c("#ffd23f"), WHITE, 2.5f);
            E(120, 52, 4, 4, c("#f06a9f"), null, 0);
            E(100, 58, 3, 3, c("#6fd0c4"), null, 0);
            E(140, 58, 3, 3, c("#6fd0c4"), null, 0);
        }
    }
}
