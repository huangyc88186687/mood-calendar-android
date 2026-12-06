package com.huangyc.moodcalendar;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.view.View;

/**
 * 星期分布：周一到周日各天的平均情绪分。
 * 颜色直接取情绪色阶，柱子高低是数值，颜色是读感，两者不冲突。
 */
public class WeekdayBarView extends View {
    private static final String[] NAMES = {"一", "二", "三", "四", "五", "六", "日"};

    private double[] avg = new double[7];
    private int[] counts = new int[7];

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint label = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF bar = new RectF();

    public WeekdayBarView(Context c) {
        super(c);
        label.setTextSize(Ui.dp(c, 10));
        label.setTextAlign(Paint.Align.CENTER);
    }

    public void setData(double[] avg, int[] counts) {
        this.avg = avg == null ? new double[7] : avg;
        this.counts = counts == null ? new int[7] : counts;
        invalidate();
    }

    @Override protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        int w = getWidth(), h = getHeight();
        int padB = Ui.dp(getContext(), 18);
        int padT = Ui.dp(getContext(), 20);
        float slot = (float) w / 7;
        float barW = Math.min(Ui.dp(getContext(), 22), slot * 0.46f);
        float maxH = h - padB - padT;

        // 基线：情绪分为 1 时贴底，5 时到顶
        float baseY = h - padB;
        paint.setColor(0x1F5B4AD8);
        paint.setStrokeWidth(Math.max(1, Ui.dp(getContext(), 1)));
        canvas.drawLine(0, baseY, w, baseY, paint);

        for (int i = 0; i < 7; i++) {
            float cx = slot * i + slot / 2f;
            float ratio = (float) Math.max(0.0, Math.min(4.0, avg[i] - 1.0)) / 4f;
            float top = baseY - ratio * maxH;

            if (counts[i] > 0) {
                int mood = Math.max(1, Math.min(5, (int) Math.round(avg[i])));
                paint.setColor(Ui.MOOD[mood - 1]);
                bar.set(cx - barW / 2f, top, cx + barW / 2f, baseY);
                canvas.drawRoundRect(bar, barW / 2f, barW / 2f, paint);

                label.setColor(Ui.TEXT_SUB);
                canvas.drawText(String.format("%.1f", avg[i]), cx, top - Ui.dp(getContext(), 6), label);
            } else {
                label.setColor(0x665B4AD8);
                canvas.drawText("—", cx, baseY - Ui.dp(getContext(), 6), label);
            }

            label.setColor(Ui.MUTED);
            canvas.drawText(NAMES[i], cx, h - Ui.dp(getContext(), 4), label);
        }
    }
}
