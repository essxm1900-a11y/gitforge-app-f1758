package com.my.debts.tracker;

public class Record {
    public final String id;
    public final String title;
    public final double value;
    public final String date;

    public Record(String id, String title, double value, String date) {
        this.id = id;
        this.title = title;
        this.value = value;
        this.date = date;
    }

    public String serialize() {
        return id + "|" + title.replace("|", " ") + "|" + value + "|" + date;
    }

    public static Record parse(String line) {
        String[] parts = line.split("\\|");
        if (parts.length < 4) return null;
        try {
            return new Record(parts[0], parts[1], Double.parseDouble(parts[2]), parts[3]);
        } catch (NumberFormatException error) {
            return null;
        }
    }
}
