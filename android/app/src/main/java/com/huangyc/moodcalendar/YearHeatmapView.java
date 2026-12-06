package com.huangyc.moodcalendar;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.view.View;

import java.util.Calendar;
import java.util.Locale;
import java.util.Map;

/**
 * 年度热力图：12 行（月）× 31 列（日）的全年网格。
 * 不用 GitHub 那种 53 周列布局——手机宽度下每格只剩 3dp，纹理糊成一片；
 * 按月份排队每格能到 8dp，且与应用的月视图读法一致。
 */
public class YearHeatmapView extends View {
    private static final int ROWS = 12;
    private static final int COLS = 31;

    private int year = 0;
    private int month = -1;
    private Map<String, Integer> data;

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint label = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF cell = new RectF();
    private final Calendar cal = Calendar.getInstance(Locale.CHINA);

    public YearHeatmapView(Context c) {
        super(c);
        label.setTextSize(Ui.dp(c, 10));
        label.setColor(Ui.MUTED);
    }

    public void setData(int year, int month, Map<String, Integer> data) {
        this.year = year;
        this.month = month;
        this.data = data;
        requestLayout();
        invalidate();
    }

    private int cellSize(int width) {
        int labelW = Ui.dp(getContext(), 32);
        int gap = Math.max(2, Ui.dp(getContext(), 1));
        return Math.max(2, (width - labelW - (COLS - 1) * gap) / COLS);
    }

    @Override protected void onMeasure(int widthSpec, int heightSpec) {
        int w = MeasureSpec.getSize(widthSpec);
        int size = cellSize(w);
        int gap = Math.max(2, Ui.dp(getContext(), 1));
        int height = Ui.dp(getContext(), 14) + ROWS * (size + gap) - gap + Ui.dp(getContext(), 2);
        setMeasuredDimension(w, height);
    }

    @Override protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (year <= 0) return;

        int gap = Math.max(2, Ui.dp(getContext(), 1));
        int labelW = Ui.dp(getContext(), 32);
        int topPad = Ui.dp(getContext(), 14);
        int size = cellSize(getWidth());
        float radius = size * 0.26f;

        // 顶部日刻度只标四个，全标会挤成一条黑线
        int[] dayMarks = {1, 10, 20, 31};
        label.setTextAlign(Paint.Align.CENTER);
        for (int d : dayMarks) {
            float cx = labelW + (d - 1) * (size + gap) + size / 2f;
            canvas.drawText(String.valueOf(d), cx, Ui.dp(getContext(), 9), label);
        }

        // 行距只有 8dp 左右，逐行标月份必然压字；按季度标 1/4/7/10 月，
        // 当前查看的月份有高亮行兜底，不会找不到。
        label.setTextAlign(Paint.Align.RIGHT);
        for (int m = 0; m < ROWS; m++) {
            float rowTop = topPad + m * (size + gap);

            // 当前查看的月份铺一层淡底，方便在全年里定位
            if (m == month) {
                paint.setColor(0x145B4AD8);
                float gridRight = labelW + COLS * (size + gap) - gap;
                RectF band = new RectF(0, rowTop - gap / 2f, gridRight, rowTop + size + gap / 2f);
                canvas.drawRoundRect(band, Ui.dp(getContext(), 4), Ui.dp(getContext(), 4), paint);
            }

            if (m % 3 == 0) {
                canvas.drawText((m + 1) + "月",
                        labelW - Ui.dp(getContext(), 6), rowTop + size * 0.80f, label);
            }

            cal.clear();
            cal.set(year, m, 1, 12, 0, 0);
            int days = cal.getActualMaximum(Calendar.DAY_OF_MONTH);

            for (int d = 1; d <= days; d++) {
                String key = String.format(Locale.US, "%04d-%02d-%02d", year, m + 1, d);
                Integer mood = data == null ? null : data.get(key);

                float left = labelW + (d - 1) * (size + gap);
                cell.set(left, rowTop, left + size, rowTop + size);
                if (mood == null || mood < 1 || mood > 5) {
                    paint.setColor(0x1A5B4AD8);
                } else {
                    paint.setColor(Ui.MOOD[mood - 1]);
                }
                canvas.drawRoundRect(cell, radius, radius, paint);
            }
        }
    }
}
