package com.huangyc.moodcalendar;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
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
    private Button[] moodBtns = new Button[5];
    private CheckBox[] tagBoxes = new CheckBox[10];
    private EditText noteEdit, dateEdit;
    private TextView savedTip;

    private int calYear, calMonth;
    private TextView calTitle;
    private CalendarView calView;

    private int statYear, statMonth;
    private TextView statTitle;
    private LinearLayout statContent;
    private TrendView trendView;

    private LinearLayout historyList;

    private LinearLayout[] pages = new LinearLayout[4];
    private Button[] tabs = new Button[4];

    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        db = new DbHelper(this);
        Calendar now = Calendar.getInstance();
        calYear = statYear = now.get(Calendar.YEAR);
        calMonth = statMonth = now.get(Calendar.MONTH);

        LinearLayout root = Ui.vert(this);
        root.setBackgroundColor(Ui.BG);
        LinearLayout header = Ui.vert(this);
        header.setPadding(32, 40, 32, 20);
        TextView title = Ui.tv(this, "情绪日历", 26, Ui.TEXT);
        title.setTypeface(null, Typeface.BOLD);
        header.addView(title);
        header.addView(Ui.tv(this, "每天记一句，月底看看自己被什么消耗、又被什么治愈。", 14, Ui.MUTED));
        root.addView(header);

        LinearLayout tabBar = Ui.horiz(this);
        tabBar.setPadding(24, 0, 24, 12);
        String[] tabNames = {"今日记录","情绪日历","月度分析","全部记录"};
        for (int i = 0; i < 4; i++) {
            final int idx = i;
            Button t = Ui.btn(this, tabNames[i], i == 0);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0,
                    ViewGroup.LayoutParams.WRAP_CONTENT, 1);
            lp.setMargins(4, 0, 4, 0);
            t.setLayoutParams(lp);
            t.setTextSize(12);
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
            Button b = tabs[i];
            b.setTextColor(i == idx ? Color.WHITE : Ui.TEXT);
            android.graphics.drawable.GradientDrawable gd = new android.graphics.drawable.GradientDrawable();
            gd.setColor(i == idx ? Ui.PRIMARY : Color.WHITE);
            gd.setCornerRadius(12);
            gd.setStroke(1, i == idx ? Ui.PRIMARY : Ui.BORDER);
            b.setBackground(gd);
        }
        if (idx == 1) renderCalendar();
        if (idx == 2) renderStats();
        if (idx == 3) renderHistory();
    }

    private LinearLayout buildRecordPage() {
        ScrollView sv = new ScrollView(this);
        LinearLayout p = Ui.vert(this);
        p.setPadding(24, 8, 24, 24);

        LinearLayout card = Ui.card(this);
        card.addView(Ui.h2(this, "今天感觉怎么样？"));
        card.addView(Ui.hint(this, "记下来就好，不用写长。数据只存这台设备。"));

        dateEdit = new EditText(this);
        dateEdit.setText(today());
        dateEdit.setFocusable(false);
        dateEdit.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { pickDate(dateEdit); }
        });
        card.addView(dateEdit);

        card.addView(Ui.tv(this, "选择心情", 14, Ui.MUTED));
        LinearLayout moodRow = Ui.horiz(this);
        for (int i = 0; i < 5; i++) {
            final int m = i + 1;
            Button b = Ui.btn(this, EMJ[m] + "\n" + MNAME[m], false);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, 150, 1);
            lp.setMargins(i == 0 ? 0 : 6, 0, i == 4 ? 0 : 6, 0);
            b.setLayoutParams(lp);
            b.setTextSize(13);
            b.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) {
                    selectedMood = m;
                    for (int j = 0; j < 5; j++) {
                        moodBtns[j].setTextColor(j == m - 1 ? Ui.PRIMARY : Ui.TEXT);
                    }
                }
            });
            moodBtns[i] = b;
            moodRow.addView(b);
        }
        card.addView(moodRow);

        card.addView(Ui.tv(this, "是什么影响了你？（可多选）", 14, Ui.MUTED));
        final LinearLayout tagRow1 = Ui.horiz(this), tagRow2 = Ui.horiz(this);
        for (int i = 0; i < 10; i++) {
            final CheckBox cb = new CheckBox(this);
            cb.setText(ALL_TAGS[i]);
            cb.setTextSize(13);
            final int idx = i;
            cb.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
                @Override public void onCheckedChanged(CompoundButton b, boolean checked) {
                    if (checked) selectedTags.add(ALL_TAGS[idx]);
                    else selectedTags.remove(ALL_TAGS[idx]);
                }
            });
            tagBoxes[i] = cb;
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0,
                    ViewGroup.LayoutParams.WRAP_CONTENT, 1);
            cb.setLayoutParams(lp);
            if (i < 5) tagRow1.addView(cb); else tagRow2.addView(cb);
        }
        card.addView(tagRow1);
        card.addView(tagRow2);

        noteEdit = new EditText(this);
        noteEdit.setHint("今天发生了什么？一句话就够。");
        noteEdit.setMinLines(2);
        card.addView(noteEdit);

        LinearLayout btnRow = Ui.horiz(this);
        Button save = Ui.btn(this, "保存记录", true);
        save.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { saveRecord(); }
        });
        btnRow.addView(save);
        savedTip = Ui.tv(this, "", 13, MCOLOR[4]);
        savedTip.setPadding(20, 0, 0, 0);
        btnRow.addView(savedTip);
        card.addView(btnRow);
        p.addView(card);

        sv.addView(p);
        LinearLayout wrapper = Ui.vert(this);
        wrapper.addView(sv, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1));
        return wrapper;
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
        for (int i = 0; i < 5; i++) {
            moodBtns[i].setTextColor(i == selectedMood - 1 ? Ui.PRIMARY : Ui.TEXT);
        }
        for (int i = 0; i < 10; i++) tagBoxes[i].setChecked(selectedTags.contains(ALL_TAGS[i]));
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
        p.setPadding(24, 8, 24, 24);
        LinearLayout card = Ui.card(this);

        LinearLayout head = Ui.horiz(this);
        calTitle = Ui.tv(this, "", 18, Ui.TEXT);
        calTitle.setTypeface(null, Typeface.BOLD);
        calTitle.setLayoutParams(new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        head.addView(calTitle);
        Button prev = Ui.btn(this, "‹", false);
        Button now = Ui.btn(this, "今", false);
        Button next = Ui.btn(this, "›", false);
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
        String[] names = {"很糟","不太好","一般","不错","很好"};
        for (int i = 0; i < 5; i++) {
            TextView t = Ui.tv(this, "■ " + names[i], 11, MCOLOR[i + 1]);
            t.setPadding(10, 8, 10, 0);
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
        p.setPadding(24, 8, 24, 24);
        LinearLayout card = Ui.card(this);
        LinearLayout head = Ui.horiz(this);
        statTitle = Ui.tv(this, "", 18, Ui.TEXT);
        statTitle.setTypeface(null, Typeface.BOLD);
        statTitle.setLayoutParams(new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        head.addView(statTitle);
        Button prev = Ui.btn(this, "‹", false);
        Button next = Ui.btn(this, "›", false);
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
                ViewGroup.LayoutParams.MATCH_PARENT, 260));
        card.addView(trendView);
        p.addView(card);
        sv.addView(p);
        LinearLayout wrapper = Ui.vert(this);
        wrapper.addView(sv, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1));
        return wrapper;
    }

    private void renderStats() {
        statTitle.setText(statYear + "年" + (statMonth + 1) + "月 分析");
        statContent.removeAllViews();
        List<DbHelper.Record> rs = db.month(statYear, statMonth);
        if (rs.isEmpty()) {
            statContent.addView(Ui.tv(this, "这个月还没有记录\n记几天就能看到规律了", 14, Ui.MUTED));
            trendView.setData(null);
            return;
        }
        int[] counts = new int[6];
        java.util.Map<String, Integer> tagCount = new java.util.HashMap<>();
        int total = 0;
        for (DbHelper.Record r : rs) {
            counts[r.mood]++; total += r.mood;
            for (String t : r.tags) tagCount.put(t, (tagCount.get(t) == null ? 0 : tagCount.get(t)) + 1);
        }
        double avg = (double) total / rs.size();
        statContent.addView(Ui.tv(this, "本月 " + rs.size() + " 天 · 平均 " + String.format("%.1f", avg) + " 分", 16, Ui.TEXT));

        for (int m = 5; m >= 1; m--) {
            int pct = counts[m] * 100 / rs.size();
            LinearLayout row = Ui.horiz(this);
            row.addView(Ui.tv(this, EMJ[m] + " " + MNAME[m], 13, Ui.TEXT));
            android.widget.ProgressBar bar = new android.widget.ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
            bar.setMax(100); bar.setProgress(pct);
            bar.setLayoutParams(new LinearLayout.LayoutParams(0, 18, 1));
            row.addView(bar);
            row.addView(Ui.tv(this, String.valueOf(counts[m]), 12, Ui.MUTED));
            statContent.addView(row);
        }

        if (!tagCount.isEmpty()) {
            List<java.util.Map.Entry<String, Integer>> entries = new ArrayList<>(tagCount.entrySet());
            java.util.Collections.sort(entries, new java.util.Comparator<java.util.Map.Entry<String, Integer>>() {
                @Override public int compare(java.util.Map.Entry<String, Integer> a, java.util.Map.Entry<String, Integer> b) {
                    return b.getValue() - a.getValue();
                }
            });
            StringBuilder sb = new StringBuilder("触发因素：");
            for (int i = 0; i < Math.min(5, entries.size()); i++) {
                if (i > 0) sb.append("  ");
                sb.append(entries.get(i).getKey()).append(" ").append(entries.get(i).getValue()).append("次");
            }
            TextView tv = Ui.tv(this, sb.toString(), 13, Ui.MUTED);
            tv.setPadding(0, 12, 0, 0);
            statContent.addView(tv);
        }
        trendView.setData(rs);
    }

    private LinearLayout buildHistoryPage() {
        ScrollView sv = new ScrollView(this);
        LinearLayout p = Ui.vert(this);
        p.setPadding(24, 8, 24, 24);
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
            item.setPadding(0, 18, 0, 18);
            TextView date = Ui.tv(this, r.date.substring(5), 12, Ui.MUTED);
            date.setWidth(100);
            date.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) { loadDate(r.date); switchPage(0); }
            });
            item.addView(date);
            item.addView(Ui.tv(this, EMJ[r.mood], 22, Ui.TEXT));
            LinearLayout body = Ui.vert(this);
            StringBuilder tags = new StringBuilder();
            for (String t : r.tags) { if (tags.length() > 0) tags.append(" "); tags.append(t); }
            if (tags.length() > 0) body.addView(Ui.tv(this, tags.toString(), 11, Ui.MUTED));
            body.addView(Ui.tv(this, r.note == null || r.note.isEmpty() ? "（无文字）" : r.note, 14, Ui.TEXT));
            body.setLayoutParams(new LinearLayout.LayoutParams(0,
                    ViewGroup.LayoutParams.WRAP_CONTENT, 1));
            item.addView(body);
            Button del = Ui.btn(this, "×", false);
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
            sep.setBackgroundColor(Ui.BORDER);
            sep.setLayoutParams(new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, 1));
            historyList.addView(sep);
        }
    }
}
