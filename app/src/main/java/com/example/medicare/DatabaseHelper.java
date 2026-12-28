package com.example.medicare;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {

    public DatabaseHelper(Context context) {
        super(context, "MedicineDB", null, 1);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE medicines (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "name TEXT NOT NULL," +
                "dose TEXT NOT NULL," +
                "hour INTEGER," +
                "minute INTEGER," +
                "taken_date TEXT DEFAULT '')");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db,
                          int oldVersion, int newVersion) {
        // Add database migrations for future versions.
    }

    public long addMedicine(String name, String dose,
                            int hour, int minute) {

        SQLiteDatabase db = getWritableDatabase();

        ContentValues values = new ContentValues();

        values.put("name", name);
        values.put("dose", dose);
        values.put("hour", hour);
        values.put("minute", minute);

        return db.insert("medicines", null, values);
    }

    public Cursor getAllMedicines() {
        return getReadableDatabase().rawQuery(
                "SELECT * FROM medicines ORDER BY hour, minute",
                null);
    }

    public Cursor getMedicine(int id) {
        return getReadableDatabase().query(
                "medicines", null, "id=?",
                new String[]{String.valueOf(id)},
                null, null, null);
    }

    public void deleteMedicine(int id) {
        getWritableDatabase().delete(
                "medicines", "id=?",
                new String[]{String.valueOf(id)});
    }

    public void markTaken(int id, String date) {
        ContentValues values = new ContentValues();
        values.put("taken_date", date);

        getWritableDatabase().update(
                "medicines", values, "id=?",
                new String[]{String.valueOf(id)});
    }
}
