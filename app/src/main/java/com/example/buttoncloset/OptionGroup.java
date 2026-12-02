package com.example.buttoncloset;

import android.content.Context;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.GridLayout;
import android.widget.TextView;

import androidx.core.content.ContextCompat;

import java.util.ArrayList;
import java.util.List;

/**
 * A two-column grid of tappable "button" options.
 * multi = false behaves like radio buttons, multi = true like checkboxes.
 */
final class OptionGroup {
    private final boolean multi;
    private final String[] values;
    private final int[] swatches; // optional colour dot per option (hair colour)
    private final Runnable onChange;
    private final float d;
    private final int pinkd, ink;
    private final List<TextView> items = new ArrayList<>();

    OptionGroup(Context ctx, GridLayout grid, String[] labels, String[] values,
                int[] swatches, boolean multi, Runnable onChange) {
        this.multi = multi;
        this.values = values;
        this.swatches = swatches;
        this.onChange = onChange;
        this.d = ctx.getResources().getDisplayMetrics().density;
        this.pinkd = ContextCompat.getColor(ctx, R.color.pinkd);
        this.ink = ContextCompat.getColor(ctx, R.color.ink);

        grid.setColumnCount(2);
        for (int i = 0; i < labels.length; i++) {
            TextView tv = new TextView(ctx);
            tv.setText(labels[i]);
            tv.setTextColor(ink);
            tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
            tv.setTypeface(Typeface.DEFAULT_BOLD);
            tv.setGravity(Gravity.CENTER_VERTICAL);
            tv.setBackgroundResource(R.drawable.bg_option);
            tv.setPadding(dp(12), dp(9), dp(12), dp(9));
            tv.setCompoundDrawablePadding(dp(9));
            tv.setClickable(true);
            tv.setFocusable(true);

            GridLayout.LayoutParams lp = new GridLayout.LayoutParams(
                    GridLayout.spec(i / 2),
                    GridLayout.spec(i % 2, 1f));
            lp.width = 0;
            lp.height = ViewGroup.LayoutParams.WRAP_CONTENT;
            lp.setMargins(dp(4), dp(4), dp(4), dp(4));
            grid.addView(tv, lp);

            final int idx = i;
            tv.setOnClickListener(v -> toggle(idx));
            items.add(tv);
        }
        refresh();
    }

    private int dp(int v) { return Math.round(v * d); }

    /** Select an option from code (does not fire the change callback). */
    void select(int index) {
        for (int i = 0; i < items.size(); i++) items.get(i).setSelected(i == index);
        refresh();
    }

    private void toggle(int idx) {
        TextView tv = items.get(idx);
        if (multi) {
            tv.setSelected(!tv.isSelected());
        } else {
            if (tv.isSelected()) return;
            for (TextView o : items) o.setSelected(false);
            tv.setSelected(true);
        }
        refresh();
        onChange.run();
    }

    private void refresh() {
        for (int i = 0; i < items.size(); i++) {
            TextView tv = items.get(i);
            boolean s = tv.isSelected();
            tv.setRotation(s ? -1.2f : 0f);
            tv.setCompoundDrawablesRelativeWithIntrinsicBounds(icon(i, s), null, null, null);
        }
    }

    private GradientDrawable icon(int i, boolean sel) {
        GradientDrawable g = new GradientDrawable();
        g.setShape(multi ? GradientDrawable.RECTANGLE : GradientDrawable.OVAL);
        if (multi) g.setCornerRadius(6 * d);
        g.setSize(dp(20), dp(20));
        int fillColor = swatches != null ? swatches[i] : (sel ? 0xFFF06A9F : 0xFFE8DCCB);
        g.setColor(fillColor);
        g.setStroke(dp(2), sel ? pinkd : 0xFFD9B9A0);
        return g;
    }

    /** Value of the selected option (single mode). */
    String getValue() {
        for (int i = 0; i < items.size(); i++) if (items.get(i).isSelected()) return values[i];
        return values[0];
    }

    /** Values of all selected options, in list order (multi mode). */
    List<String> getValues() {
        List<String> out = new ArrayList<>();
        for (int i = 0; i < items.size(); i++) if (items.get(i).isSelected()) out.add(values[i]);
        return out;
    }
}
