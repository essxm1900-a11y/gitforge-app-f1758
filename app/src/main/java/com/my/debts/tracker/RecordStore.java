package com.my.debts.tracker;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.ArrayList;
import java.util.List;

public class RecordStore {

    private static final String PREFS = "records_store";
    private static final String KEY = "items";

    private final SharedPreferences prefs;

    public RecordStore(Context context) {
        this.prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    public List<Record> all() {
        List<Record> items = new ArrayList<>();
        String raw = prefs.getString(KEY, "");
        if (raw == null || raw.isEmpty()) return items;
        for (String line : raw.split("\\n")) {
            if (line.trim().isEmpty()) continue;
            Record record = Record.parse(line);
            if (record != null) items.add(record);
        }
        return items;
    }

    public void save(List<Record> items) {
        StringBuilder builder = new StringBuilder();
        for (Record record : items) builder.append(record.serialize()).append("\n");
        prefs.edit().putString(KEY, builder.toString()).apply();
    }

    public void add(Record record) {
        List<Record> items = all();
        items.add(0, record);
        save(items);
    }

    public void remove(String id) {
        List<Record> items = all();
        List<Record> kept = new ArrayList<>();
        for (Record record : items) {
            if (!record.id.equals(id)) kept.add(record);
        }
        save(kept);
    }
}
