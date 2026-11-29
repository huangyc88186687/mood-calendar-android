package com.huangyc.moodcalendar;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.view.View;

import java.util.List;

public class TrendView extends View {
    private List<DbHelper.Record> records;
    private Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private int[] colors = {0, Color.parseColor("#D64545"), Color.parseColor("#E8834A"),
            Color.parseColor("#D4B04A"), Color.parseColor("#7BB87A"), Color.parseColor("#4A9E8F")};

    public TrendView(Context c) { super(c); }

    public void setData(List<DbHelper.Record> records) {
        this.records = records;
        invalidate();
    }

    @Override protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (records == null || records.isEmpty()) return;
        int w = getWidth(), h = getHeight();
        float density = getResources().getDisplayMetrics().density;
        int padL = (int) (34 * density), padR = (int) (12 * density);
        int padT = (int) (14 * density), padB = (int) (28 * density);
        int pw = w - padL - padR, ph = h - padT - padB;

        paint.setTextSize(10 * density);
        for (int v = 1; v <= 5; v++) {
            float y = padT + ph - (v - 1) / 4f * ph;
            paint.setColor(Color.parseColor("#EAE9E5"));
            paint.setStrokeWidth(1);
            canvas.drawLine(padL, y, w - padR, y, paint);
            paint.setColor(Color.parseColor("#7A7974"));
            paint.setTextAlign(Paint.Align.RIGHT);
            canvas.drawText(String.valueOf(v), padL - 6 * density, y + 4 * density, paint);
        }

        int n = records.size();
        float[] xs = new float[n], ys = new float[n];
        for (int i = 0; i < n; i++) {
            DbHelper.Record r = records.get(i);
            xs[i] = n == 1 ? padL + pw / 2f : padL + (float) i / (n - 1) * pw;
            ys[i] = padT + ph - (r.mood - 1) / 4f * ph;
        }

        paint.setColor(Color.parseColor("#6B5CE7"));
        paint.setStrokeWidth(2 * density);
        for (int i = 1; i < n; i++) canvas.drawLine(xs[i - 1], ys[i - 1], xs[i], ys[i], paint);

        for (int i = 0; i < n; i++) {
            paint.setColor(colors[records.get(i).mood]);
            canvas.drawCircle(xs[i], ys[i], 4 * density, paint);
        }

        paint.setColor(Color.parseColor("#7A7974"));
        paint.setTextAlign(Paint.Align.CENTER);
        int[] idxs = {0, n / 2, n - 1};
        for (int i : idxs) {
            if (records.get(i).date.length() >= 5)
                canvas.drawText(records.get(i).date.substring(5), xs[i], h - 8 * density, paint);
        }
    }
}
