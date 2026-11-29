package com.huangyc.moodcalendar;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.view.View;

import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CalendarView extends View {
    public interface OnDayClickListener { void onDayClick(String date); }
    private OnDayClickListener listener;
    private int year, month;
    private Map<String, Integer> moods = new HashMap<>();
    private Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private String today;
    private int cellW, cellH, startX, startY;

    public CalendarView(Context c) { super(c); }

    public void setData(int year, int month, List<DbHelper.Record> records, String today, OnDayClickListener l) {
        this.year = year; this.month = month; this.today = today; this.listener = l;
        moods.clear();
        for (DbHelper.Record r : records) moods.put(r.date, r.mood);
        invalidate();
    }

    @Override protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        int w = getWidth();
        float density = getResources().getDisplayMetrics().density;
        int pad = (int) (16 * density);
        startX = pad;
        startY = (int) (44 * density);
        cellW = (w - pad * 2) / 7;
        cellH = (int) (cellW * 0.92);

        String[] weeks = {"一","二","三","四","五","六","日"};
        paint.setTextAlign(Paint.Align.CENTER);
        paint.setTextSize(13 * density);
        paint.setColor(Color.parseColor("#7A7974"));
        for (int i = 0; i < 7; i++) {
            canvas.drawText(weeks[i], startX + cellW * i + cellW / 2f, startY - 12 * density, paint);
        }

        Calendar cal = Calendar.getInstance();
        cal.set(year, month, 1);
        int firstDay = (cal.get(Calendar.DAY_OF_WEEK) + 5) % 7;
        int daysInMonth = cal.getActualMaximum(Calendar.DAY_OF_MONTH);

        int[] moodColors = {0, Color.parseColor("#FDEAEA"), Color.parseColor("#FDF0E6"),
                Color.parseColor("#FBF6E3"), Color.parseColor("#EAF5E9"), Color.parseColor("#E4F2EF")};
        String[] emojis = {"", "😫", "😕", "😐", "🙂", "😄"};

        for (int d = 1; d <= daysInMonth; d++) {
            int idx = firstDay + d - 1;
            int col = idx % 7, row = idx / 7;
            float x = startX + col * cellW + 3;
            float y = startY + row * cellH + 3;
            RectF rect = new RectF(x, y, x + cellW - 6, y + cellH - 6);
            String date = String.format("%04d-%02d-%02d", year, month + 1, d);
            Integer mood = moods.get(date);

            paint.setStyle(Paint.Style.FILL);
            paint.setColor(mood == null ? Color.parseColor("#FAFAF9") : moodColors[mood]);
            float r = 10 * density;
            canvas.drawRoundRect(rect, r, r, paint);

            if (date.equals(today)) {
                paint.setStyle(Paint.Style.STROKE);
                paint.setStrokeWidth(2 * density);
                paint.setColor(Color.parseColor("#6B5CE7"));
                canvas.drawRoundRect(rect, r, r, paint);
                paint.setStyle(Paint.Style.FILL);
            }

            paint.setTextSize(11 * density);
            paint.setColor(Color.parseColor("#7A7974"));
            paint.setTextAlign(Paint.Align.LEFT);
            canvas.drawText(String.valueOf(d), x + 6 * density, y + 15 * density, paint);

            if (mood != null) {
                paint.setTextAlign(Paint.Align.CENTER);
                paint.setTextSize(19 * density);
                canvas.drawText(emojis[mood], x + cellW / 2f, y + cellH / 2f + 9 * density, paint);
            }
        }
        int rows = (firstDay + daysInMonth + 6) / 7;
        setMinimumHeight(startY + rows * cellH + (int) (20 * density));
    }

    @Override public boolean performClick() { return super.performClick(); }

    @Override public boolean onTouchEvent(android.view.MotionEvent e) {
        if (e.getAction() == android.view.MotionEvent.ACTION_UP && listener != null) {
            int x = (int) e.getX(), y = (int) e.getY();
            Calendar cal = Calendar.getInstance();
            cal.set(year, month, 1);
            int firstDay = (cal.get(Calendar.DAY_OF_WEEK) + 5) % 7;
            int daysInMonth = cal.getActualMaximum(Calendar.DAY_OF_MONTH);
            int col = (x - startX) / cellW;
            int row = (y - startY) / cellH;
            int d = row * 7 + col - firstDay + 1;
            if (col >= 0 && col < 7 && d >= 1 && d <= daysInMonth) {
                performClick();
                listener.onDayClick(String.format("%04d-%02d-%02d", year, month + 1, d));
            }
        }
        return true;
    }
}
