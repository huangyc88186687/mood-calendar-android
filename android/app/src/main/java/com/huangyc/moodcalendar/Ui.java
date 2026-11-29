package com.huangyc.moodcalendar;

import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

public class Ui {
    public static final int PRIMARY = Color.parseColor("#6B5CE7");
    public static final int TEXT = Color.parseColor("#2C2C2A");
    public static final int MUTED = Color.parseColor("#7A7974");
    public static final int BORDER = Color.parseColor("#E8E6E1");
    public static final int BG = Color.parseColor("#F7F6F3");

    public static LinearLayout vert(Context c) {
        LinearLayout l = new LinearLayout(c);
        l.setOrientation(LinearLayout.VERTICAL);
        return l;
    }
    public static LinearLayout horiz(Context c) {
        LinearLayout l = new LinearLayout(c);
        l.setOrientation(LinearLayout.HORIZONTAL);
        return l;
    }
    public static TextView tv(Context c, String text, int size, int color) {
        TextView t = new TextView(c);
        t.setText(text);
        t.setTextSize(size);
        t.setTextColor(color);
        return t;
    }
    public static TextView h2(Context c, String text) {
        TextView t = tv(c, text, 18, TEXT);
        t.setTypeface(null, Typeface.BOLD);
        return t;
    }
    public static TextView hint(Context c, String text) {
        TextView t = tv(c, text, 13, MUTED);
        t.setPadding(0, 4, 0, 16);
        return t;
    }
    public static Button btn(Context c, String text, boolean primary) {
        Button b = new Button(c);
        b.setText(text);
        b.setTextSize(14);
        b.setTextColor(primary ? Color.WHITE : TEXT);
        GradientDrawable gd = new GradientDrawable();
        gd.setColor(primary ? PRIMARY : Color.WHITE);
        gd.setCornerRadius(12);
        gd.setStroke(1, primary ? PRIMARY : BORDER);
        b.setBackground(gd);
        return b;
    }
    public static LinearLayout card(Context c) {
        LinearLayout l = vert(c);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, 0, 0, 24);
        l.setLayoutParams(lp);
        l.setBackgroundColor(Color.WHITE);
        GradientDrawable gd = new GradientDrawable();
        gd.setColor(Color.WHITE);
        gd.setCornerRadius(20);
        gd.setStroke(1, BORDER);
        l.setBackground(gd);
        l.setPadding(32, 32, 32, 32);
        return l;
    }
    public static void margins(ViewGroup.MarginLayoutParams lp, int l, int t, int r, int b) {
        lp.setMargins(l, t, r, b);
    }
}
