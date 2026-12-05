package com.huangyc.moodcalendar;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

/**
 * 统一设计系统：尺寸全部走 dp，材质走 Glass（液态玻璃），
 * 避免布局在不同密度设备上塌缩——这是上一个版本最大的问题。
 */
public class Ui {
    // ---- 颜色 ----
    public static final int PRIMARY = Color.parseColor("#5B4AD8");
    public static final int PRIMARY_DARK = Color.parseColor("#4A3AC4");
    public static final int PRIMARY_SOFT = Color.parseColor("#EFEBFE");
    public static final int TEXT = Color.parseColor("#17171C");
    public static final int TEXT_SUB = Color.parseColor("#3B3B46");
    public static final int MUTED = Color.parseColor("#6E6C7B");
    public static final int BORDER = Color.parseColor("#E2DEF0");
    public static final int BG = Color.parseColor("#F7F4FD");
    public static final int SURFACE = Color.WHITE;
    public static final int DANGER = Color.parseColor("#D94A45");

    /** 情绪五档：低→高，颜色承担信息量，不靠读数 */
    public static final int[] MOOD = {
            Color.parseColor("#B3B1BB"),
            Color.parseColor("#8AA6D8"),
            Color.parseColor("#F2C14E"),
            Color.parseColor("#7BC47F"),
            Color.parseColor("#2FA36B")
    };

    // ---- 间距（dp）----
    public static final int GAP_XS = 4;
    public static final int GAP_S = 8;
    public static final int GAP_M = 12;
    public static final int GAP_L = 16;
    public static final int GAP_XL = 20;
    public static final int GAP_2XL = 24;
    public static final int RADIUS_CARD = 20;
    public static final int RADIUS_BTN = 14;

    public static float density(Context c) {
        return c.getResources().getDisplayMetrics().density;
    }

    public static int dp(Context c, float value) {
        return Math.round(value * density(c));
    }

    public static int screenWidth(Context c) {
        return c.getResources().getDisplayMetrics().widthPixels;
    }

    // ---- 容器 ----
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

    // ---- 文字 ----
    public static TextView tv(Context c, String text, float sp, int color) {
        TextView t = new TextView(c);
        t.setText(text);
        t.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
        t.setTextColor(color);
        t.setLineSpacing(dp(c, 3), 1f);
        return t;
    }

    public static TextView pageTitle(Context c, String text) {
        TextView t = tv(c, text, 25, TEXT);
        t.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        t.setLetterSpacing(-0.01f);
        return t;
    }

    public static TextView h2(Context c, String text) {
        TextView t = tv(c, text, 17, TEXT);
        t.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        return t;
    }

    public static TextView hint(Context c, String text) {
        TextView t = tv(c, text, 13, MUTED);
        t.setPadding(0, dp(c, 6), 0, dp(c, 14));
        return t;
    }

    public static TextView label(Context c, String text) {
        TextView t = tv(c, text, 13, MUTED);
        t.setPadding(0, dp(c, 14), 0, dp(c, 8));
        return t;
    }

    // ---- 玻璃卡片 ----
    public static LinearLayout card(Context c) {
        LinearLayout l = vert(c);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = dp(c, GAP_L);
        l.setLayoutParams(lp);
        l.setBackground(Glass.card(c));
        // 轻微浮起：玻璃需要离开背景一点，否则像贴在墙上
        l.setElevation(dp(c, 3));
        l.setPadding(dp(c, GAP_XL), dp(c, GAP_L), dp(c, GAP_XL), dp(c, GAP_XL));
        return l;
    }

    public static LinearLayout cardTight(Context c) {
        LinearLayout l = card(c);
        l.setPadding(dp(c, GAP_XL), dp(c, GAP_M), dp(c, GAP_XL), dp(c, GAP_L));
        return l;
    }

    // ---- 按钮 ----
    /**
     * TextView 自绘按钮。原生 Button 带 Material 默认最小高度、内边距与阴影，
     * 套自定义背景后尺寸会打架，直接弃用。
     */
    public static TextView btn(Context c, String text, boolean primary) {
        TextView b = new TextView(c);
        b.setText(text);
        b.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        b.setTextColor(primary ? Color.WHITE : TEXT);
        b.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        b.setGravity(Gravity.CENTER);
        b.setMinHeight(dp(c, 44));
        b.setPadding(dp(c, GAP_L), dp(c, GAP_M), dp(c, GAP_L), dp(c, GAP_M));
        b.setClickable(true);
        b.setFocusable(true);
        styleButton(c, b, primary);
        return b;
    }

    public static TextView btnQuiet(Context c, String text) {
        TextView b = btn(c, text, false);
        b.setTextColor(PRIMARY);
        b.setBackground(Glass.pressable(Glass.accent(c, dp(c, RADIUS_BTN))));
        return b;
    }

    public static void styleButton(Context c, TextView b, boolean primary) {
        b.setBackground(Glass.pressable(
                primary ? Glass.primaryButton(c) : Glass.softButton(c)));
    }

    /** 情绪选择块：选中填饱和情绪色，未选中留淡色倾向，色阶本身就是信息 */
    public static void styleMoodChip(Context c, TextView b, int mood, boolean selected) {
        b.setBackground(Glass.pressable(
                Glass.moodChip(c, MOOD[mood - 1], dp(c, RADIUS_BTN), selected)));
        b.setTextColor(selected ? TEXT : TEXT_SUB);
        b.setTypeface(Typeface.create("sans-serif-medium",
                selected ? Typeface.BOLD : Typeface.NORMAL));
    }

    // ---- 输入框 ----
    /** 去掉系统下划线，改用玻璃底板；下划线是原生控件最显廉价的细节之一 */
    public static android.widget.EditText input(Context c, String hint, int minLines) {
        android.widget.EditText e = new android.widget.EditText(c);
        e.setHint(hint);
        e.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        e.setTextColor(TEXT);
        e.setHintTextColor(Color.parseColor("#A9A6B8"));
        e.setBackground(Glass.panel(c, dp(c, RADIUS_BTN)));
        e.setPadding(dp(c, GAP_L), dp(c, GAP_M), dp(c, GAP_L), dp(c, GAP_M));
        e.setMinHeight(dp(c, 48));
        if (minLines > 1) {
            e.setMinLines(minLines);
            e.setGravity(Gravity.TOP | Gravity.START);
        }
        return e;
    }

    // ---- 标签 chip ----
    public static TextView chip(Context c, String text) {
        TextView t = tv(c, text, 13, TEXT_SUB);
        t.setGravity(Gravity.CENTER);
        t.setPadding(dp(c, GAP_M), dp(c, GAP_S), dp(c, GAP_M), dp(c, GAP_S));
        t.setClickable(true);
        t.setFocusable(true);
        return t;
    }

    public static void styleChip(Context c, TextView t, boolean selected) {
        if (selected) {
            t.setTextColor(PRIMARY_DARK);
            t.setBackground(Glass.pressable(Glass.accent(c, dp(c, 18))));
        } else {
            t.setTextColor(TEXT_SUB);
            t.setBackground(Glass.pressable(Glass.softButton(c)));
        }
    }

    // ---- 分段控件 ----
    public static LinearLayout segmentBar(Context c) {
        LinearLayout l = horiz(c);
        l.setBackground(Glass.panel(c, dp(c, 16), 0x8CFFFFFF, 0x5CFFFFFF));
        l.setPadding(dp(c, GAP_XS), dp(c, GAP_XS), dp(c, GAP_XS), dp(c, GAP_XS));
        return l;
    }

    public static void styleTab(Context c, TextView b, boolean selected) {
        if (selected) {
            b.setTextColor(Color.WHITE);
            b.setBackground(Glass.pressable(Glass.primaryButton(c)));
        } else {
            b.setTextColor(MUTED);
            GradientDrawable clear = new GradientDrawable();
            clear.setColor(Color.TRANSPARENT);
            clear.setCornerRadius(dp(c, RADIUS_BTN));
            b.setBackground(new RippleDrawable(
                    ColorStateList.valueOf(0x1A5B4AD8), clear, null));
        }
    }

    // ---- 进度条 ----
    /**
     * 自绘细进度条。系统 ProgressBar 默认带主题强调色与内边距，
     * 在玻璃上会出现突兀的青绿色和错位的高光。
     */
    public static LinearLayout progressBar(Context c, int percent, int color) {
        LinearLayout bar = horiz(c);
        GradientDrawable track = new GradientDrawable();
        track.setColor(0x1F5B4AD8);
        track.setCornerRadius(dp(c, 3));
        bar.setBackground(track);
        int p = Math.max(0, Math.min(100, percent));

        android.view.View fill = new android.view.View(c);
        GradientDrawable fg = new GradientDrawable();
        fg.setColor(color);
        fg.setCornerRadius(dp(c, 3));
        fill.setBackground(fg);
        bar.addView(fill, new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.MATCH_PARENT, Math.max(p, 0.5f)));

        android.view.View rest = new android.view.View(c);
        bar.addView(rest, new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.MATCH_PARENT, Math.max(100 - p, 0.5f)));
        return bar;
    }

    // ---- 分割线 ----
    public static android.view.View divider(Context c) {
        android.view.View v = new android.view.View(c);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, Math.max(1, dp(c, 1)));
        v.setLayoutParams(lp);
        v.setBackgroundColor(0x2E5B4AD8);
        return v;
    }

    /**
     * 状态栏与背景顶部同色，避免白条把画面割成两段。
     * 真正的沉浸式需要在根布局处理 insets，这里用同色近似，风险最低。
     */
    public static void applySystemBars(android.app.Activity a) {
        android.view.Window w = a.getWindow();
        w.setStatusBarColor(Color.parseColor("#F0E8FF"));
        w.setNavigationBarColor(Color.parseColor("#F8F5FF"));
        android.view.View dv = w.getDecorView();
        dv.setSystemUiVisibility(android.view.View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR
                | android.view.View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);
    }

    public static void margins(ViewGroup.MarginLayoutParams lp, int l, int t, int r, int b) {
        lp.setMargins(l, t, r, b);
    }
}
