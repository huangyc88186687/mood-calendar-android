package com.huangyc.moodcalendar;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

public class DbHelper extends SQLiteOpenHelper {
    private static final String DB = "mood.db";
    public DbHelper(Context c) { super(c, DB, null, 1); }

    @Override public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE records (id INTEGER PRIMARY KEY AUTOINCREMENT, date TEXT UNIQUE, mood INTEGER, tags TEXT, note TEXT)");
    }
    @Override public void onUpgrade(SQLiteDatabase db, int old, int nw) {}

    public void save(String date, int mood, String tags, String note) {
        SQLiteDatabase db = getWritableDatabase();
        db.execSQL("INSERT OR REPLACE INTO records (date,mood,tags,note) VALUES (?,?,?,?)",
                new Object[]{date, mood, tags, note});
    }

    public void delete(int id) {
        getWritableDatabase().delete("records", "id=?", new String[]{String.valueOf(id)});
    }

    public Record get(String date) {
        Cursor c = getReadableDatabase().rawQuery("SELECT * FROM records WHERE date=?", new String[]{date});
        Record r = null;
        if (c.moveToFirst()) r = fromCursor(c);
        c.close();
        return r;
    }

    public List<Record> all() {
        List<Record> list = new ArrayList<>();
        Cursor c = getReadableDatabase().rawQuery("SELECT * FROM records ORDER BY date DESC", null);
        while (c.moveToNext()) list.add(fromCursor(c));
        c.close();
        return list;
    }

    public List<Record> year(int year) {
        String prefix = String.format("%04d-", year);
        List<Record> list = new ArrayList<>();
        Cursor c = getReadableDatabase().rawQuery("SELECT * FROM records WHERE date LIKE ? ORDER BY date", new String[]{prefix + "%"});
        while (c.moveToNext()) list.add(fromCursor(c));
        c.close();
        return list;
    }

    public List<Record> month(int year, int month) {
        String prefix = String.format("%04d-%02d-", year, month + 1);
        List<Record> list = new ArrayList<>();
        Cursor c = getReadableDatabase().rawQuery("SELECT * FROM records WHERE date LIKE ? ORDER BY date", new String[]{prefix + "%"});
        while (c.moveToNext()) list.add(fromCursor(c));
        c.close();
        return list;
    }

    private Record fromCursor(Cursor c) {
        Record r = new Record();
        r.id = c.getInt(c.getColumnIndex("id"));
        r.date = c.getString(c.getColumnIndex("date"));
        r.mood = c.getInt(c.getColumnIndex("mood"));
        String tags = c.getString(c.getColumnIndex("tags"));
        r.tags = tags == null || tags.isEmpty() ? new ArrayList<String>() : java.util.Arrays.asList(tags.split(","));
        r.note = c.getString(c.getColumnIndex("note"));
        return r;
    }

    public static class Record {
        public int id;
        public String date;
        public int mood;
        public List<String> tags;
        public String note;
    }
}
