package com.huangyc.moodcalendar;

import android.content.Context;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.LayerDrawable;
import android.graphics.drawable.RippleDrawable;
import android.content.res.ColorStateList;

/**
 * 液态玻璃材质工厂。
 *
 * 玻璃质感靠三层叠加，而不是单色半透明：
 *   1. 填充层——垂直渐变，顶部亮、底部沉，表达玻璃厚度；
 *   2. 高光层——顶部白色柔光快速衰减，模拟顶面反光；
 *   3. 描边层——高亮细边，模拟边缘折射。
 * 背后必须有色可透，纯白底上做玻璃是看不见的，所以背景另有流动渐变层。
 */
public final class Glass {

    // 玻璃填充：顶部 64% 白，底部 38% 白——必须让背景色透上来，否则就是白墙
    private static final int FILL_TOP = 0xA4FFFFFF;
    private static final int FILL_BOTTOM = 0x62FFFFFF;
    // 顶部反光：强→弱→消失，六段近似控制衰减位置
    private static final int[] SHEEN = {
            0x8CFFFFFF, 0x3CFFFFFF, 0x14FFFFFF, 0x00FFFFFF, 0x00FFFFFF, 0x00FFFFFF
    };
    private static final int EDGE_LIGHT = 0xC4FFFFFF;

    private static final int RIPPLE_ON_GLASS = 0x1A5B4AD8;

    private Glass() {
    }

    /** 主卡片玻璃，圆角 20dp */
    public static Drawable card(Context c) {
        return panel(c, Ui.dp(c, 20), FILL_TOP, FILL_BOTTOM);
    }

    /** 小面板玻璃，用于分段控件、输入框等，圆角可指定 */
    public static Drawable panel(Context c, int radiusPx) {
        return panel(c, radiusPx, FILL_TOP, FILL_BOTTOM);
    }

    public static Drawable panel(Context c, int radiusPx, int topColor, int bottomColor) {
        GradientDrawable fill = new GradientDrawable(
                GradientDrawable.Orientation.TOP_BOTTOM, new int[]{topColor, bottomColor});
        fill.setShape(GradientDrawable.RECTANGLE);
        fill.setCornerRadius(radiusPx);
        fill.setStroke(Math.max(1, Ui.dp(c, 1)), EDGE_LIGHT);
        return layer(c, fill, radiusPx);
    }

    /** 主操作按钮：有色玻璃，比纯色块更通透 */
    public static Drawable primaryButton(Context c) {
        int r = Ui.dp(c, 14);
        GradientDrawable fill = new GradientDrawable(
                GradientDrawable.Orientation.TOP_BOTTOM,
                new int[]{0xFF8B7BF5, 0xFF6350DE});
        fill.setCornerRadius(r);
        fill.setStroke(Math.max(1, Ui.dp(c, 1)), 0x66FFFFFF);
        return layer(c, fill, r);
    }

    /** 次级按钮：白玻璃 */
    public static Drawable softButton(Context c) {
        return panel(c, Ui.dp(c, 14), 0x8EFFFFFF, 0x66FFFFFF);
    }

    /** 品牌色浅玻璃，用于选中态、强调块 */
    public static Drawable accent(Context c, int radiusPx) {
        GradientDrawable fill = new GradientDrawable(
                GradientDrawable.Orientation.TOP_BOTTOM,
                new int[]{0xF0E8FF, 0xE4DDFC});
        fill.setCornerRadius(radiusPx);
        fill.setStroke(Math.max(1, Ui.dp(c, 1)), 0x99FFFFFF);
        return layer(c, fill, radiusPx);
    }

    /**
     * 情绪色玻璃。
     * 选中：接近原色的饱和情绪色，文字压深色——白字在黄/绿上对比不足；
     * 未选中：85% 白叠加的淡情绪色，只留色阶暗示，不与选中态抢视觉。
     */
    public static Drawable moodChip(Context c, int moodColor, int radiusPx, boolean selected) {
        int top = selected ? blend(0x18, moodColor) : blend(0xDE, moodColor);
        int bottom = selected ? blend(0x06, moodColor) : blend(0xC6, moodColor);
        GradientDrawable fill = new GradientDrawable(
                GradientDrawable.Orientation.TOP_BOTTOM, new int[]{top, bottom});
        fill.setCornerRadius(radiusPx);
        fill.setStroke(Math.max(1, Ui.dp(c, 1)), selected ? 0xCCFFFFFF : 0xA8FFFFFF);
        return layer(c, fill, radiusPx);
    }

    /** 点击涟漪包在玻璃外层，保证按压反馈不破坏材质 */
    public static Drawable pressable(Drawable glass) {
        return new RippleDrawable(ColorStateList.valueOf(RIPPLE_ON_GLASS), glass, null);
    }

    /**
     * 把填充层与顶部反光层组合。反光层圆角略小，避免溢到描边外。
     */
    private static Drawable layer(Context c, GradientDrawable fill, int radiusPx) {
        GradientDrawable sheen = new GradientDrawable(
                GradientDrawable.Orientation.TOP_BOTTOM, SHEEN);
        sheen.setCornerRadius(radiusPx);
        LayerDrawable ld = new LayerDrawable(new Drawable[]{fill, sheen});
        ld.setLayerInset(1, Math.max(1, Ui.dp(c, 1)), Math.max(1, Ui.dp(c, 1)),
                Math.max(1, Ui.dp(c, 1)), Math.max(1, Ui.dp(c, 1)));
        return ld;
    }

    /** 在基础色上叠加白色，alpha 由 overlay 的透明度决定 */
    private static int blend(int overlay, int base) {
        int a = (overlay >>> 24) & 0xFF;
        float f = a / 255f;
        int br = (base >> 16) & 0xFF, bg = (base >> 8) & 0xFF, bb = base & 0xFF;
        int r = Math.round(255 * f + br * (1 - f));
        int g = Math.round(255 * f + bg * (1 - f));
        int b = Math.round(255 * f + bb * (1 - f));
        return 0xFF000000 | (r << 16) | (g << 8) | b;
    }
}
