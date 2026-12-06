package com.huangyc.moodcalendar;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.view.View;

import java.util.Locale;

/**
 * 标签影响度：以「本月平均情绪分」为中线，双向条表示每个标签把情绪拉高还是拉低。
 * 只看次数会误判——"工作"出现最多不代表它最消耗你，要看它出现时的平均分。
 */
public class ImpactBarsView extends View {
    private static final double MAX_DEV = 2.0;

    private String[] tags = new String[0];
    private int[] counts = new int[0];
    private double[] avgs = new double[0];
    private double overall = 3;

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint tagPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint valPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF bar = new RectF();

    public ImpactBarsView(Context c) {
        super(c);
        tagPaint.setTextSize(Ui.dp(c, 12));
        tagPaint.setColor(Ui.TEXT_SUB);
        valPaint.setTextSize(Ui.dp(c, 11));
        valPaint.setColor(Ui.MUTED);
        valPaint.setTextAlign(Paint.Align.RIGHT);
    }

    public void setData(String[] tags, int[] counts, double[] avgs, double overall) {
        this.tags = tags == null ? new String[0] : tags;
        this.counts = counts == null ? new int[0] : counts;
        this.avgs = avgs == null ? new double[0] : avgs;
        this.overall = overall;
        requestLayout();
        invalidate();
    }

    public int rowCount() {
        return tags.length;
    }

    @Override protected void onMeasure(int widthSpec, int heightSpec) {
        int w = MeasureSpec.getSize(widthSpec);
        int rowH = Ui.dp(getContext(), 32);
        setMeasuredDimension(w, Math.max(1, tags.length) * rowH + Ui.dp(getContext(), 4));
    }

    @Override protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (tags.length == 0) return;

        int labelW = Ui.dp(getContext(), 54);
        int rightW = Ui.dp(getContext(), 72);
        int rowH = Ui.dp(getContext(), 32);
        float centerX = labelW + (getWidth() - labelW - rightW) / 2f;
        float half = (getWidth() - labelW - rightW) / 2f;
        float barH = Ui.dp(getContext(), 8);

        // 中线：0 偏离，条越长影响越大
        paint.setColor(0x335B4AD8);
        paint.setStrokeWidth(Math.max(1, Ui.dp(getContext(), 1)));
        canvas.drawLine(centerX, 0, centerX, getHeight(), paint);

        float textSize = tagPaint.getTextSize();
        for (int i = 0; i < tags.length; i++) {
            float cy = i * rowH + rowH / 2f;
            float baseline = cy + textSize / 3f;

            canvas.drawText(tags[i], 0, baseline, tagPaint);

            double dev = avgs[i] - overall;
            float len = (float) Math.min(1.0, Math.abs(dev) / MAX_DEV) * half;
            paint.setColor(dev >= 0 ? Ui.MOOD[4] : Ui.DANGER);

            if (dev >= 0) {
                bar.set(centerX, cy - barH / 2f, centerX + Math.max(len, Ui.dp(getContext(), 2)), cy + barH / 2f);
            } else {
                bar.set(centerX - Math.max(len, Ui.dp(getContext(), 2)), cy - barH / 2f, centerX, cy + barH / 2f);
            }
            canvas.drawRoundRect(bar, barH / 2f, barH / 2f, paint);

            String v = String.format(Locale.US, "%.1f · %d次", avgs[i], counts[i]);
            canvas.drawText(v, getWidth(), baseline, valPaint);
        }
    }
}
