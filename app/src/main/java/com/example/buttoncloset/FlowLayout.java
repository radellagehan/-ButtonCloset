package com.example.buttoncloset;

import android.content.Context;
import android.util.AttributeSet;
import android.view.View;
import android.view.ViewGroup;

/** Wraps children onto several centered lines (used for the little outfit chips). */
public class FlowLayout extends ViewGroup {
    private final int hGap, vGap;

    public FlowLayout(Context c) { this(c, null); }

    public FlowLayout(Context c, AttributeSet attrs) {
        super(c, attrs);
        float d = getResources().getDisplayMetrics().density;
        hGap = Math.round(6 * d);
        vGap = Math.round(6 * d);
    }

    @Override
    protected void onMeasure(int wSpec, int hSpec) {
        int maxW = MeasureSpec.getSize(wSpec) - getPaddingLeft() - getPaddingRight();
        int lw = 0, lh = 0, y = 0;
        for (int i = 0; i < getChildCount(); i++) {
            View ch = getChildAt(i);
            if (ch.getVisibility() == GONE) continue;
            measureChild(ch, wSpec, MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED));
            int cw = ch.getMeasuredWidth(), chh = ch.getMeasuredHeight();
            if (lw > 0 && lw + hGap + cw > maxW) { y += lh + vGap; lw = 0; lh = 0; }
            lw += (lw > 0 ? hGap : 0) + cw;
            lh = Math.max(lh, chh);
        }
        int h = y + lh + getPaddingTop() + getPaddingBottom();
        setMeasuredDimension(resolveSize(MeasureSpec.getSize(wSpec), wSpec), resolveSize(h, hSpec));
    }

    @Override
    protected void onLayout(boolean changed, int l, int t, int r, int b) {
        int pl = getPaddingLeft();
        int maxW = r - l - pl - getPaddingRight();
        int y = getPaddingTop();
        int n = getChildCount(), i = 0;
        while (i < n) {
            int j = i, lw = 0, lh = 0;
            while (j < n) {
                View ch = getChildAt(j);
                if (ch.getVisibility() == GONE) { j++; continue; }
                int cw = ch.getMeasuredWidth();
                int add = (lw > 0 ? hGap : 0) + cw;
                if (lw > 0 && lw + add > maxW) break;
                lw += add;
                lh = Math.max(lh, ch.getMeasuredHeight());
                j++;
            }
            int x = pl + (maxW - lw) / 2;
            for (int k = i; k < j; k++) {
                View ch = getChildAt(k);
                if (ch.getVisibility() == GONE) continue;
                ch.layout(x, y, x + ch.getMeasuredWidth(), y + ch.getMeasuredHeight());
                x += ch.getMeasuredWidth() + hGap;
            }
            y += lh + vGap;
            i = j;
        }
    }
}
