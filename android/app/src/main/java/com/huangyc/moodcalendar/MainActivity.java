package com.huangyc.moodcalendar;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class MainActivity extends Activity {
    private DbHelper db;
    private String[] ALL_TAGS = {"工作","人际","家人","独处","运动","睡眠","健康","钱","天气","宠物"};
    private String[] EMJ = {"","😫","😕","😐","🙂","😄"};
    private String[] MNAME = {"","很糟","不太好","一般","不错","很好"};
    private int[] MCOLOR = {0, Color.parseColor("#D64545"), Color.parseColor("#E8834A"),
            Color.parseColor("#D4B04A"), Color.parseColor("#7BB87A"), Color.parseColor("#4A9E8F")};

    private int selectedMood = 0;
    private List<String> selectedTags = new ArrayList<>();
    private TextView[] moodBtns = new TextView[5];
    private TextView[] tagBoxes = new TextView[10];
    private EditText noteEdit, dateEdit;
    private TextView savedTip;

    private int calYear, calMonth;
    private TextView calTitle;
    private CalendarView calView;

    private int statYear, statMonth;
    private TextView statTitle;
    private LinearLayout statContent;
    private TrendView trendView;
    private YearHeatmapView yearView;
    private WeekdayBarView weekdayView;
    private LinearLayout impactBox;

    private LinearLayout historyList;

    private LinearLayout[] pages = new LinearLayout[4];
    private TextView[] tabs = new TextView[4];
    private GlassBackdrop backdrop;

    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        db = new DbHelper(this);
        Calendar now = Calendar.getInstance();
        calYear = statYear = now.get(Calendar.YEAR);
        calMonth = statMonth = now.get(Calendar.MONTH);
        Ui.applySystemBars(this);

        LinearLayout root = Ui.vert(this);
        // 流体背景：玻璃必须背后有色可透，否则半透明白块会显得脏
        backdrop = new GlassBackdrop(this);
        root.setBackground(backdrop);

        LinearLayout header = Ui.vert(this);
        header.setPadding(Ui.dp(this, 20), Ui.dp(this, 18), Ui.dp(this, 20), 0);
        header.addView(Ui.pageTitle(this, "情绪日历"));
        TextView subTitle = Ui.tv(this,
                "每天记一句，月底看看自己被什么消耗、又被什么治愈。", 13, Ui.MUTED);
        subTitle.setPadding(0, Ui.dp(this, 5), 0, 0);
        header.addView(subTitle);
        root.addView(header);

        LinearLayout tabBar = Ui.segmentBar(this);
        LinearLayout.LayoutParams barLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        barLp.setMargins(Ui.dp(this, 16), Ui.dp(this, 14), Ui.dp(this, 16), Ui.dp(this, 6));
        tabBar.setLayoutParams(barLp);
        String[] tabNames = {"今日记录", "情绪日历", "月度分析", "全部记录"};
        for (int i = 0; i < 4; i++) {
            final int idx = i;
            TextView t = Ui.tv(this, tabNames[i], 12.5f, Ui.MUTED);
            t.setGravity(Gravity.CENTER);
            t.setMinHeight(Ui.dp(this, 38));
            t.setPadding(Ui.dp(this, 4), Ui.dp(this, 10), Ui.dp(this, 4), Ui.dp(this, 10));
            t.setClickable(true);
            t.setFocusable(true);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0,
                    ViewGroup.LayoutParams.WRAP_CONTENT, 1);
            lp.setMargins(Ui.dp(this, 2), 0, Ui.dp(this, 2), 0);
            t.setLayoutParams(lp);
            Ui.styleTab(this, t, i == 0);
            t.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) { switchPage(idx); }
            });
            tabs[i] = t;
            tabBar.addView(t);
        }
        root.addView(tabBar);

        pages[0] = buildRecordPage();
        pages[1] = buildCalendarPage();
        pages[2] = buildStatsPage();
        pages[3] = buildHistoryPage();
        for (int i = 0; i < 4; i++) {
            root.addView(pages[i], new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, 0, 1));
            pages[i].setVisibility(i == 0 ? View.VISIBLE : View.GONE);
        }
        setContentView(root);
        loadDate(today());
        renderCalendar();
        renderStats();
        renderHistory();
    }

    private String today() {
        return new SimpleDateFormat("yyyy-MM-dd", Locale.CHINA).format(new Date());
    }

    private void switchPage(int idx) {
        for (int i = 0; i < 4; i++) {
            pages[i].setVisibility(i == idx ? View.VISIBLE : View.GONE);
            Ui.styleTab(this, tabs[i], i == idx);
        }
        if (idx == 1) renderCalendar();
        if (idx == 2) renderStats();
        if (idx == 3) renderHistory();
    }

    @Override protected void onResume() {
        super.onResume();
        if (backdrop != null) backdrop.start();
    }

    @Override protected void onPause() {
        super.onPause();
        if (backdrop != null) backdrop.stop();
    }

    private LinearLayout buildRecordPage() {
        ScrollView sv = new ScrollView(this);
        sv.setClipToPadding(false);
        LinearLayout p = Ui.vert(this);
        p.setPadding(Ui.dp(this, 16), Ui.dp(this, 10), Ui.dp(this, 16), Ui.dp(this, 24));

        LinearLayout card = Ui.card(this);
        card.addView(Ui.h2(this, "今天感觉怎么样？"));
        card.addView(Ui.hint(this, "记下来就好，不用写长。数据只存这台设备。"));

        dateEdit = Ui.input(this, "日期", 1);
        dateEdit.setText(today());
        dateEdit.setFocusable(false);
        dateEdit.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { pickDate(dateEdit); }
        });
        card.addView(dateEdit);

        card.addView(Ui.label(this, "选择心情"));
        LinearLayout moodRow = Ui.horiz(this);
        for (int i = 0; i < 5; i++) {
            final int m = i + 1;
            TextView b = Ui.tv(this, EMJ[m] + "\n" + MNAME[m], 13, Ui.TEXT_SUB);
            b.setGravity(Gravity.CENTER);
            b.setClickable(true);
            b.setFocusable(true);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, Ui.dp(this, 68), 1);
            lp.setMargins(i == 0 ? 0 : Ui.dp(this, 3), 0, i == 4 ? 0 : Ui.dp(this, 3), 0);
            b.setLayoutParams(lp);
            Ui.styleMoodChip(this, b, m, false);
            b.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) {
                    selectedMood = m;
                    refreshMoodChips();
                }
            });
            moodBtns[i] = b;
            moodRow.addView(b);
        }
        card.addView(moodRow);

        card.addView(Ui.label(this, "是什么影响了你？（可多选）"));
        LinearLayout tagRow1 = Ui.horiz(this), tagRow2 = Ui.horiz(this);
        for (int i = 0; i < 10; i++) {
            final int idx = i;
            TextView chip = Ui.chip(this, ALL_TAGS[i]);
            chip.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) {
                    String tag = ALL_TAGS[idx];
                    if (selectedTags.contains(tag)) selectedTags.remove(tag);
                    else selectedTags.add(tag);
                    Ui.styleChip(MainActivity.this, (TextView) v, selectedTags.contains(tag));
                }
            });
            tagBoxes[i] = chip;
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0,
                    ViewGroup.LayoutParams.WRAP_CONTENT, 1);
            lp.setMargins(Ui.dp(this, 2), Ui.dp(this, 3), Ui.dp(this, 2), Ui.dp(this, 3));
            chip.setLayoutParams(lp);
            if (i < 5) tagRow1.addView(chip); else tagRow2.addView(chip);
        }
        card.addView(tagRow1);
        card.addView(tagRow2);

        card.addView(Ui.label(this, "备注"));
        noteEdit = Ui.input(this, "今天发生了什么？一句话就够。", 2);
        card.addView(noteEdit);

        LinearLayout btnRow = Ui.horiz(this);
        btnRow.setPadding(0, Ui.dp(this, 14), 0, 0);
        TextView save = Ui.btn(this, "保存记录", true);
        save.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        save.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { saveRecord(); }
        });
        btnRow.addView(save);
        savedTip = Ui.tv(this, "", 13, Ui.MOOD[4]);
        savedTip.setPadding(Ui.dp(this, 14), 0, 0, 0);
        savedTip.setGravity(Gravity.CENTER_VERTICAL);
        btnRow.addView(savedTip);
        card.addView(btnRow);
        p.addView(card);

        sv.addView(p);
        LinearLayout wrapper = Ui.vert(this);
        wrapper.addView(sv, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1));
        return wrapper;
    }

    /** 心情块选中态：选中填情绪色，其余回落到白玻璃 */
    private void refreshMoodChips() {
        for (int j = 0; j < 5; j++) {
            Ui.styleMoodChip(this, moodBtns[j], j + 1, j + 1 == selectedMood);
        }
    }

    private void pickDate(final EditText target) {
        final Calendar c = Calendar.getInstance();
        try {
            String[] parts = target.getText().toString().split("-");
            c.set(Integer.parseInt(parts[0]), Integer.parseInt(parts[1]) - 1, Integer.parseInt(parts[2]));
        } catch (Exception ignored) {}
        DatePicker dp = new DatePicker(this);
        dp.init(c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH), null);
        new AlertDialog.Builder(this).setTitle("选择日期").setView(dp)
                .setPositiveButton("确定", new DialogInterface.OnClickListener() {
                    @Override public void onClick(DialogInterface d, int w) {
                        target.setText(String.format("%04d-%02d-%02d",
                                dp.getYear(), dp.getMonth() + 1, dp.getDayOfMonth()));
                        loadDate(target.getText().toString());
                    }
                }).setNegativeButton("取消", null).show();
    }

    private void loadDate(String date) {
        DbHelper.Record r = db.get(date);
        selectedMood = r == null ? 0 : r.mood;
        selectedTags = r == null ? new ArrayList<String>() : new ArrayList<>(r.tags);
        refreshMoodChips();
        for (int i = 0; i < 10; i++) {
            Ui.styleChip(this, tagBoxes[i], selectedTags.contains(ALL_TAGS[i]));
        }
        noteEdit.setText(r == null || r.note == null ? "" : r.note);
        dateEdit.setText(date);
    }

    private void saveRecord() {
        if (selectedMood == 0) { Toast.makeText(this, "先选一个心情", Toast.LENGTH_SHORT).show(); return; }
        String date = dateEdit.getText().toString();
        String tags = android.text.TextUtils.join(",", selectedTags);
        db.save(date, selectedMood, tags, noteEdit.getText().toString().trim());
        savedTip.setText("已保存 ✓");
        Toast.makeText(this, "已保存 " + date, Toast.LENGTH_SHORT).show();
        renderCalendar();
        renderStats();
        renderHistory();
    }

    private LinearLayout buildCalendarPage() {
        ScrollView sv = new ScrollView(this);
        LinearLayout p = Ui.vert(this);
        p.setPadding(Ui.dp(this, 16), Ui.dp(this, 10), Ui.dp(this, 16), Ui.dp(this, 24));
        LinearLayout card = Ui.card(this);

        LinearLayout head = Ui.horiz(this);
        calTitle = Ui.tv(this, "", 18, Ui.TEXT);
        calTitle.setTypeface(null, Typeface.BOLD);
        calTitle.setLayoutParams(new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        head.addView(calTitle);
        TextView prev = navBtn("‹");
        TextView now = navBtn("今");
        TextView next = navBtn("›");
        prev.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { calMonth--; if (calMonth < 0) { calMonth = 11; calYear--; } renderCalendar(); }
        });
        now.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                Calendar c = Calendar.getInstance(); calYear = c.get(Calendar.YEAR); calMonth = c.get(Calendar.MONTH); renderCalendar();
            }
        });
        next.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { calMonth++; if (calMonth > 11) { calMonth = 0; calYear++; } renderCalendar(); }
        });
        head.addView(prev); head.addView(now); head.addView(next);
        card.addView(head);

        calView = new CalendarView(this);
        card.addView(calView, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        LinearLayout legend = Ui.horiz(this);
        legend.setGravity(Gravity.CENTER);
        String[] names = {"很糟", "不太好", "一般", "不错", "很好"};
        for (int i = 0; i < 5; i++) {
            TextView t = Ui.tv(this, "● " + names[i], 11, Ui.MOOD[i]);
            t.setPadding(Ui.dp(this, 6), Ui.dp(this, 10), Ui.dp(this, 6), 0);
            legend.addView(t);
        }
        card.addView(legend);
        p.addView(card);
        sv.addView(p);
        LinearLayout wrapper = Ui.vert(this);
        wrapper.addView(sv, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1));
        return wrapper;
    }

    private void renderCalendar() {
        calTitle.setText(calYear + "年" + (calMonth + 1) + "月");
        calView.setData(calYear, calMonth, db.month(calYear, calMonth), today(),
                new CalendarView.OnDayClickListener() {
                    @Override public void onDayClick(String date) {
                        loadDate(date);
                        switchPage(0);
                    }
                });
    }

    private LinearLayout buildStatsPage() {
        ScrollView sv = new ScrollView(this);
        LinearLayout p = Ui.vert(this);
        p.setPadding(Ui.dp(this, 16), Ui.dp(this, 10), Ui.dp(this, 16), Ui.dp(this, 24));
        LinearLayout card = Ui.card(this);
        LinearLayout head = Ui.horiz(this);
        statTitle = Ui.tv(this, "", 18, Ui.TEXT);
        statTitle.setTypeface(null, Typeface.BOLD);
        statTitle.setLayoutParams(new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        head.addView(statTitle);
        TextView prev = navBtn("‹");
        TextView next = navBtn("›");
        prev.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { statMonth--; if (statMonth < 0) { statMonth = 11; statYear--; } renderStats(); }
        });
        next.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { statMonth++; if (statMonth > 11) { statMonth = 0; statYear++; } renderStats(); }
        });
        head.addView(prev); head.addView(next);
        card.addView(head);

        statContent = Ui.vert(this);
        card.addView(statContent);
        trendView = new TrendView(this);
        trendView.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, Ui.dp(this, 210)));
        card.addView(trendView);

        impactBox = Ui.vert(this);
        card.addView(impactBox);
        p.addView(card);

        LinearLayout yearCard = Ui.card(this);
        yearCard.addView(Ui.h2(this, "年度热力图"));
        yearCard.addView(Ui.hint(this, "一年 365 天铺开，颜色越沉表示当天情绪越好，浅灰是没记录的日子。高亮一行是当前查看的月份。"));
        yearView = new YearHeatmapView(this);
        yearView.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        yearCard.addView(yearView);
        p.addView(yearCard);

        LinearLayout weekCard = Ui.card(this);
        weekCard.addView(Ui.h2(this, "一周里的规律"));
        weekCard.addView(Ui.hint(this, "按星期几统计全年平均分。周末是不是真的更轻松，看这里。"));
        weekdayView = new WeekdayBarView(this);
        weekdayView.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, Ui.dp(this, 170)));
        weekCard.addView(weekdayView);
        p.addView(weekCard);

        sv.addView(p);
        LinearLayout wrapper = Ui.vert(this);
        wrapper.addView(sv, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1));
        return wrapper;
    }

    private void renderStats() {
        statTitle.setText(statYear + "年" + (statMonth + 1) + "月 分析");
        statContent.removeAllViews();
        impactBox.removeAllViews();

        // 年度数据同时喂给热力图和星期分布，两处都按整年统计，避免只看一个月得出的结论失真
        List<DbHelper.Record> yearRecords = db.year(statYear);
        java.util.Map<String, Integer> byDate = new java.util.HashMap<>();
        for (DbHelper.Record r : yearRecords) byDate.put(r.date, r.mood);
        yearView.setData(statYear, statMonth, byDate);
        fillWeekday(yearRecords);

        List<DbHelper.Record> rs = db.month(statYear, statMonth);
        if (rs.isEmpty()) {
            statContent.addView(Ui.tv(this, "这个月还没有记录\n记几天就能看到规律了", 14, Ui.MUTED));
            trendView.setData(null);
            return;
        }
        int[] counts = new int[6];
        java.util.Map<String, Integer> tagCount = new java.util.HashMap<>();
        java.util.Map<String, Integer> tagSum = new java.util.HashMap<>();
        int total = 0;
        for (DbHelper.Record r : rs) {
            counts[r.mood]++; total += r.mood;
            for (String t : r.tags) {
                tagCount.put(t, (tagCount.get(t) == null ? 0 : tagCount.get(t)) + 1);
                tagSum.put(t, (tagSum.get(t) == null ? 0 : tagSum.get(t)) + r.mood);
            }
        }
        double avg = (double) total / rs.size();
        int streak = longestStreak(rs);
        statContent.addView(Ui.tv(this, "本月 " + rs.size() + " 天 · 平均 "
                + String.format("%.1f", avg) + " 分 · 最长连续 " + streak + " 天", 16, Ui.TEXT));

        for (int m = 5; m >= 1; m--) {
            int pct = counts[m] * 100 / rs.size();
            LinearLayout row = Ui.horiz(this);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(0, Ui.dp(this, 5), 0, Ui.dp(this, 5));
            TextView name = Ui.tv(this, EMJ[m] + " " + MNAME[m], 13, Ui.TEXT);
            name.setWidth(Ui.dp(this, 86));
            row.addView(name);
            LinearLayout bar = Ui.progressBar(this, pct, Ui.MOOD[m - 1]);
            LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(
                    0, Ui.dp(this, 6), 1);
            blp.setMargins(Ui.dp(this, 4), 0, Ui.dp(this, 8), 0);
            row.addView(bar, blp);
            TextView count = Ui.tv(this, String.valueOf(counts[m]), 12, Ui.MUTED);
            count.setWidth(Ui.dp(this, 24));
            count.setGravity(Gravity.END);
            row.addView(count);
            statContent.addView(row);
        }

        if (!tagCount.isEmpty()) {
            // 以本月平均分为中线：次数只说明出现了多少，平均分才说明它把情绪往哪边推
            final java.util.Map<String, Double> tagAvg = new java.util.HashMap<>();
            for (java.util.Map.Entry<String, Integer> e : tagCount.entrySet()) {
                tagAvg.put(e.getKey(), tagSum.get(e.getKey()) / (double) e.getValue());
            }
            List<String> picked = new ArrayList<>(tagCount.keySet());
            java.util.Collections.sort(picked, new java.util.Comparator<String>() {
                @Override public int compare(String a, String b) {
                    double da = Math.abs(tagAvg.get(a) - avg);
                    double db = Math.abs(tagAvg.get(b) - avg);
                    if (Math.abs(da - db) > 0.05) return da > db ? -1 : 1;
                    return tagCount.get(b) - tagCount.get(a);
                }
            });

            impactBox.addView(Ui.label(this, "什么在影响你"));
            int n = Math.min(5, picked.size());
            String[] tags = new String[n];
            int[] cnt = new int[n];
            double[] av = new double[n];
            for (int i = 0; i < n; i++) {
                String t = picked.get(i);
                tags[i] = t;
                cnt[i] = tagCount.get(t);
                av[i] = tagAvg.get(t);
            }
            ImpactBarsView impact = new ImpactBarsView(this);
            impact.setLayoutParams(new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            impact.setData(tags, cnt, av, avg);
            impactBox.addView(impact);

            TextView legend = Ui.tv(this, "向右比平均好，向左比平均差。", 11, Ui.MUTED);
            legend.setPadding(0, Ui.dp(this, 8), 0, 0);
            impactBox.addView(legend);
        }
        trendView.setData(rs);
    }

    private LinearLayout buildHistoryPage() {
        ScrollView sv = new ScrollView(this);
        LinearLayout p = Ui.vert(this);
        p.setPadding(Ui.dp(this, 16), Ui.dp(this, 10), Ui.dp(this, 16), Ui.dp(this, 24));
        LinearLayout card = Ui.card(this);
        card.addView(Ui.h2(this, "全部记录"));
        card.addView(Ui.hint(this, "点日期可跳到那天修改，删除不可恢复。"));
        historyList = Ui.vert(this);
        card.addView(historyList);
        p.addView(card);
        sv.addView(p);
        LinearLayout wrapper = Ui.vert(this);
        wrapper.addView(sv, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1));
        return wrapper;
    }

    private void renderHistory() {
        historyList.removeAllViews();
        List<DbHelper.Record> rs = db.all();
        if (rs.isEmpty()) {
            historyList.addView(Ui.tv(this, "还没有记录，从「今日记录」开始吧", 14, Ui.MUTED));
            return;
        }
        for (final DbHelper.Record r : rs) {
            LinearLayout item = Ui.horiz(this);
            item.setGravity(Gravity.CENTER_VERTICAL);
            item.setPadding(0, Ui.dp(this, 14), 0, Ui.dp(this, 14));

            // 左侧色点直接标出情绪强弱，扫一眼就能看出趋势
            android.view.View dot = new android.view.View(this);
            GradientDrawable dotBg = new GradientDrawable();
            dotBg.setShape(GradientDrawable.OVAL);
            dotBg.setColor(Ui.MOOD[r.mood - 1]);
            dot.setBackground(dotBg);
            LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(
                    Ui.dp(this, 8), Ui.dp(this, 8));
            dlp.setMargins(0, 0, Ui.dp(this, 10), 0);
            item.addView(dot, dlp);

            TextView date = Ui.tv(this, r.date.substring(5), 12, Ui.MUTED);
            date.setWidth(Ui.dp(this, 42));
            date.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) { loadDate(r.date); switchPage(0); }
            });
            item.addView(date);

            LinearLayout body = Ui.vert(this);
            StringBuilder tags = new StringBuilder();
            for (String t : r.tags) { if (tags.length() > 0) tags.append("  "); tags.append(t); }
            body.addView(Ui.tv(this, r.note == null || r.note.isEmpty() ? "（无文字）" : r.note, 14, Ui.TEXT));
            if (tags.length() > 0) body.addView(Ui.tv(this, tags.toString(), 11, Ui.MUTED));
            body.setLayoutParams(new LinearLayout.LayoutParams(0,
                    ViewGroup.LayoutParams.WRAP_CONTENT, 1));
            item.addView(body);

            TextView del = Ui.btnQuiet(this, "×");
            del.setTextSize(15);
            del.setPadding(0, 0, 0, 0);
            del.setLayoutParams(new LinearLayout.LayoutParams(Ui.dp(this, 32), Ui.dp(this, 32)));
            del.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) {
                    new AlertDialog.Builder(MainActivity.this).setTitle("删除记录")
                            .setMessage("删除 " + r.date + " 的记录？不可恢复。")
                            .setPositiveButton("删除", new DialogInterface.OnClickListener() {
                                @Override public void onClick(DialogInterface d, int w) {
                                    db.delete(r.id); renderHistory(); renderCalendar(); renderStats();
                                    Toast.makeText(MainActivity.this, "已删除", Toast.LENGTH_SHORT).show();
                                }
                            }).setNegativeButton("取消", null).show();
                }
            });
            item.addView(del);
            historyList.addView(item);
            android.view.View sep = new android.view.View(this);
            sep.setBackgroundColor(0x1F5B4AD8);
            sep.setLayoutParams(new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, Math.max(1, Ui.dp(this, 1))));
            historyList.addView(sep);
        }
    }

    /** 上一月/下一月的方形图标按钮 */
    private TextView navBtn(String label) {
        TextView b = Ui.btnQuiet(this, label);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                Ui.dp(this, 38), Ui.dp(this, 38));
        lp.setMargins(Ui.dp(this, 4), 0, 0, 0);
        b.setLayoutParams(lp);
        b.setMinHeight(0);
        b.setPadding(0, 0, Ui.dp(this, 2), 0);
        b.setTextSize(15);
        return b;
    }

    /** 星期分布：按自然周一到周日统计全年平均值 */
    private void fillWeekday(List<DbHelper.Record> yearRecords) {
        double[] sum = new double[7];
        int[] cnt = new int[7];
        Calendar cal = Calendar.getInstance(Locale.CHINA);
        for (DbHelper.Record r : yearRecords) {
            int[] ymd = parseYmd(r.date);
            if (ymd == null) continue;
            cal.clear();
            cal.set(ymd[0], ymd[1] - 1, ymd[2], 12, 0, 0);
            int idx = (cal.get(Calendar.DAY_OF_WEEK) + 5) % 7;
            sum[idx] += r.mood;
            cnt[idx]++;
        }
        double[] avg = new double[7];
        for (int i = 0; i < 7; i++) avg[i] = cnt[i] == 0 ? 0 : sum[i] / cnt[i];
        weekdayView.setData(avg, cnt);
    }

    /** 本月最长连续记录天数：断一天就重新计数 */
    private int longestStreak(List<DbHelper.Record> rs) {
        if (rs.size() < 2) return rs.size();
        int best = 1, cur = 1;
        for (int i = 1; i < rs.size(); i++) {
            long prev = dayNo(rs.get(i - 1).date);
            long now = dayNo(rs.get(i).date);
            cur = (now - prev == 1) ? cur + 1 : 1;
            if (cur > best) best = cur;
        }
        return best;
    }

    private static long dayNo(String date) {
        int[] ymd = parseYmd(date);
        if (ymd == null) return -1;
        Calendar c = Calendar.getInstance(Locale.CHINA);
        c.clear();
        c.set(ymd[0], ymd[1] - 1, ymd[2], 12, 0, 0);
        return c.getTimeInMillis() / 86400000L;
    }

    private static int[] parseYmd(String s) {
        if (s == null || s.length() < 10) return null;
        try {
            return new int[]{Integer.parseInt(s.substring(0, 4)),
                    Integer.parseInt(s.substring(5, 7)),
                    Integer.parseInt(s.substring(8, 10))};
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
