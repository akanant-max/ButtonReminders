package com.example.buttonreminders;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.text.InputType;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

/** Small helpers so every screen shares the same rounded, calm look. */
public final class Ui {
    private Ui() {
    }

    public static int dp(Context c, float v) {
        return Math.round(v * c.getResources().getDisplayMetrics().density);
    }

    public static GradientDrawable rounded(int color, float radiusPx) {
        GradientDrawable g = new GradientDrawable();
        g.setShape(GradientDrawable.RECTANGLE);
        g.setCornerRadius(radiusPx);
        g.setColor(color);
        return g;
    }

    public static GradientDrawable oval(int fill, int strokePx, int strokeColor) {
        GradientDrawable g = new GradientDrawable();
        g.setShape(GradientDrawable.OVAL);
        g.setColor(fill);
        if (strokePx > 0) g.setStroke(strokePx, strokeColor);
        return g;
    }

    public static Drawable ripple(Context c, int fillColor, float radiusPx) {
        return new RippleDrawable(
                ColorStateList.valueOf(c.getColor(R.color.ripple)),
                rounded(fillColor, radiusPx),
                rounded(Color.WHITE, radiusPx));
    }

    /** Full-width layout params with a top and bottom margin in dp. */
    public static LinearLayout.LayoutParams params(Context c, int topDp, int bottomDp) {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        p.topMargin = dp(c, topDp);
        p.bottomMargin = dp(c, bottomDp);
        return p;
    }

    public static TextView text(Context c, String s, float sp, int colorRes, boolean bold) {
        TextView t = new TextView(c);
        t.setText(s);
        t.setTextSize(sp);
        t.setTextColor(c.getColor(colorRes));
        if (bold) t.setTypeface(Typeface.DEFAULT_BOLD);
        return t;
    }

    /** Small grey section heading. */
    public static TextView label(Context c, String s) {
        return text(c, s, 13, R.color.text_secondary, true);
    }

    /** A rounded white (or dark teal) card that holds a group of controls. */
    public static LinearLayout card(Context c) {
        LinearLayout l = new LinearLayout(c);
        l.setOrientation(LinearLayout.VERTICAL);
        int p = dp(c, 16);
        l.setPadding(p, p, p, p);
        l.setBackground(rounded(c.getColor(R.color.card), dp(c, 24)));
        l.setElevation(dp(c, 2));
        return l;
    }

    public static Button button(Context c, String label, boolean primary) {
        Button b = new Button(c);
        b.setAllCaps(false);
        b.setText(label);
        b.setTextSize(16);
        b.setTypeface(Typeface.DEFAULT_BOLD);
        b.setStateListAnimator(null);
        b.setMinHeight(dp(c, 52));
        b.setMinimumHeight(dp(c, 52));
        int fill = c.getColor(primary ? R.color.accent : R.color.accent_soft);
        b.setBackground(ripple(c, fill, dp(c, 26)));
        b.setTextColor(c.getColor(primary ? R.color.on_accent : R.color.text_primary));
        return b;
    }

    public static EditText field(Context c, String hint, boolean multiline) {
        EditText e = new EditText(c);
        e.setHint(hint);
        e.setHintTextColor(c.getColor(R.color.text_secondary));
        e.setTextColor(c.getColor(R.color.text_primary));
        e.setTextSize(16);
        e.setBackground(rounded(c.getColor(R.color.card_field), dp(c, 16)));
        int p = dp(c, 14);
        e.setPadding(p, p, p, p);
        if (multiline) {
            e.setInputType(InputType.TYPE_CLASS_TEXT
                    | InputType.TYPE_TEXT_FLAG_MULTI_LINE
                    | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
            e.setMinLines(5);
            e.setGravity(Gravity.TOP);
        } else {
            e.setInputType(InputType.TYPE_CLASS_TEXT);
            e.setSingleLine(true);
        }
        return e;
    }

    /** A small pill used for quick choices (minutes, days). */
    public static void styleChip(Context c, TextView chip, boolean on) {
        chip.setBackground(on
                ? oval(c.getColor(R.color.accent), 0, 0)
                : oval(c.getColor(R.color.card_field), 0, 0));
        chip.setTextColor(c.getColor(on ? R.color.on_accent : R.color.text_secondary));
    }

    /**
     * The wrench-style header: a round emoji "head" with a rounded bar attached
     * to it that holds the name (and a small second line).
     */
    public static FrameLayout wrench(Context c, String emoji, String title, String subtitle,
                                     int circleDp, int pillDp, float emojiSp, float titleSp) {
        FrameLayout row = new FrameLayout(c);
        row.setClipChildren(false);
        int circle = dp(c, circleDp);
        int pillH = dp(c, pillDp);

        LinearLayout pill = new LinearLayout(c);
        pill.setOrientation(LinearLayout.VERTICAL);
        pill.setGravity(Gravity.CENTER_VERTICAL);
        pill.setBackground(ripple(c, c.getColor(R.color.card), pillH / 2f));
        pill.setElevation(dp(c, 3));
        pill.setPadding(circle / 2 + dp(c, 14), 0, dp(c, 20), 0);

        TextView name = text(c, title, titleSp, R.color.text_primary, true);
        name.setSingleLine(true);
        name.setEllipsize(TextUtils.TruncateAt.END);
        pill.addView(name, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        if (subtitle != null && !subtitle.isEmpty()) {
            TextView sub = text(c, subtitle, 12.5f, R.color.text_secondary, false);
            sub.setSingleLine(true);
            sub.setEllipsize(TextUtils.TruncateAt.END);
            pill.addView(sub, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        }

        FrameLayout.LayoutParams pl = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, pillH);
        pl.leftMargin = circle / 2;
        pl.gravity = Gravity.CENTER_VERTICAL;
        row.addView(pill, pl);

        TextView head = new TextView(c);
        head.setText(emoji);
        head.setTextSize(emojiSp);
        head.setGravity(Gravity.CENTER);
        head.setIncludeFontPadding(false);
        head.setBackground(oval(c.getColor(R.color.accent_soft), dp(c, 3), c.getColor(R.color.accent)));
        head.setElevation(dp(c, 5));
        row.addView(head, new FrameLayout.LayoutParams(
                circle, circle, Gravity.CENTER_VERTICAL | Gravity.START));
        return row;
    }

    /** One numbered line of an ordered list. */
    public static View stepRow(Context c, int number, String text, boolean highlight) {
        LinearLayout row = new LinearLayout(c);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.TOP);
        int p = dp(c, 10);
        row.setPadding(p, p, p, p);
        if (highlight) {
            row.setBackground(rounded(c.getColor(R.color.accent_soft), dp(c, 16)));
        }

        TextView badge = new TextView(c);
        badge.setText(String.valueOf(number));
        badge.setGravity(Gravity.CENTER);
        badge.setTextSize(14);
        badge.setTypeface(Typeface.DEFAULT_BOLD);
        badge.setTextColor(c.getColor(R.color.on_accent));
        badge.setBackground(oval(c.getColor(R.color.accent), 0, 0));
        row.addView(badge, new LinearLayout.LayoutParams(dp(c, 30), dp(c, 30)));

        TextView t = text(c, text, 17, R.color.text_primary, false);
        t.setLineSpacing(0f, 1.1f);
        LinearLayout.LayoutParams tp = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        tp.leftMargin = dp(c, 12);
        tp.topMargin = dp(c, 3);
        row.addView(t, tp);
        return row;
    }
}
