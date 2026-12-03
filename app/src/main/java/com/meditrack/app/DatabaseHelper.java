package com.meditrack.app;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "MediTrack.db";
    private static final int DATABASE_VERSION = 1;

    // Users table
    private static final String TABLE_USERS = "users";
    private static final String COL_USER_ID = "id";
    private static final String COL_USER_NAME = "name";
    private static final String COL_USER_EMAIL = "email";
    private static final String COL_USER_PASSWORD = "password";

    // Medicines table
    private static final String TABLE_MEDICINES = "medicines";
    private static final String COL_MED_ID = "id";
    private static final String COL_MED_NAME = "name";
    private static final String COL_MED_DOSAGE = "dosage";
    private static final String COL_MED_INSTRUCTIONS = "instructions";
    private static final String COL_MED_TIME = "time";
    private static final String COL_MED_START = "start_date";
    private static final String COL_MED_END = "end_date";
    private static final String COL_MED_STATUS = "status";

    // History table
    private static final String TABLE_HISTORY = "history";
    private static final String COL_HIST_ID = "id";
    private static final String COL_HIST_MED_NAME = "medicine_name";
    private static final String COL_HIST_STATUS = "status";
    private static final String COL_HIST_TIMESTAMP = "timestamp";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createUsers = "CREATE TABLE " + TABLE_USERS + " (" +
                COL_USER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_USER_NAME + " TEXT, " +
                COL_USER_EMAIL + " TEXT UNIQUE, " +
                COL_USER_PASSWORD + " TEXT)";

        String createMedicines = "CREATE TABLE " + TABLE_MEDICINES + " (" +
                COL_MED_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_MED_NAME + " TEXT, " +
                COL_MED_DOSAGE + " TEXT, " +
                COL_MED_INSTRUCTIONS + " TEXT, " +
                COL_MED_TIME + " TEXT, " +
                COL_MED_START + " TEXT, " +
                COL_MED_END + " TEXT, " +
                COL_MED_STATUS + " TEXT)";

        String createHistory = "CREATE TABLE " + TABLE_HISTORY + " (" +
                COL_HIST_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_HIST_MED_NAME + " TEXT, " +
                COL_HIST_STATUS + " TEXT, " +
                COL_HIST_TIMESTAMP + " TEXT)";

        db.execSQL(createUsers);
        db.execSQL(createMedicines);
        db.execSQL(createHistory);

        // Pre-populate sample data so app looks rich on first launch
        db.execSQL("INSERT INTO " + TABLE_MEDICINES + " (name, dosage, instructions, time, start_date, end_date, status) " +
                "VALUES ('Paracetamol', '500mg', 'After breakfast', '08:00 AM', '01 Nov 2026', '10 Nov 2026', 'Pending')");
        db.execSQL("INSERT INTO " + TABLE_MEDICINES + " (name, dosage, instructions, time, start_date, end_date, status) " +
                "VALUES ('Vitamin C', '1000mg', 'With lunch', '12:00 PM', '01 Nov 2026', '30 Nov 2026', 'Pending')");
        db.execSQL("INSERT INTO " + TABLE_HISTORY + " (medicine_name, status, timestamp) " +
                "VALUES ('Paracetamol', 'Taken', 'Taken at 08:05 AM (01 Nov 2026)')");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_MEDICINES);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_HISTORY);
        onCreate(db);
    }

    // --- User Methods ---
    public boolean registerUser(String name, String email, String password) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_USER_NAME, name);
        values.put(COL_USER_EMAIL, email);
        values.put(COL_USER_PASSWORD, password);
        long result = db.insert(TABLE_USERS, null, values);
        return result != -1;
    }

    public String loginUser(String email, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT " + COL_USER_NAME + " FROM " + TABLE_USERS +
                " WHERE " + COL_USER_EMAIL + "=? AND " + COL_USER_PASSWORD + "=?", new String[]{email, password});
        if (cursor.moveToFirst()) {
            String name = cursor.getString(0);
            cursor.close();
            return name;
        }
        cursor.close();
        return null;
    }

    public void updateUserProfile(String email, String newName) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_USER_NAME, newName);
        db.update(TABLE_USERS, values, COL_USER_EMAIL + "=?", new String[]{email});
    }

    // --- Medicine Methods ---
    public long addMedicine(String name, String dosage, String instructions, String time, String startDate, String endDate) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_MED_NAME, name);
        values.put(COL_MED_DOSAGE, dosage);
        values.put(COL_MED_INSTRUCTIONS, instructions);
        values.put(COL_MED_TIME, time);
        values.put(COL_MED_START, startDate);
        values.put(COL_MED_END, endDate);
        values.put(COL_MED_STATUS, "Pending");
        return db.insert(TABLE_MEDICINES, null, values);
    }

    public void updateMedicineTime(int id, String newTime) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_MED_TIME, newTime);
        db.update(TABLE_MEDICINES, values, COL_MED_ID + "=?", new String[]{String.valueOf(id)});
    }

    public void updateMedicineStatus(int id, String status) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_MED_STATUS, status);
        db.update(TABLE_MEDICINES, values, COL_MED_ID + "=?", new String[]{String.valueOf(id)});
    }

    public List<Medicine> getAllMedicines() {
        List<Medicine> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_MEDICINES + " ORDER BY " + COL_MED_ID + " DESC", null);
        if (cursor.moveToFirst()) {
            do {
                list.add(new Medicine(
                        cursor.getInt(0),
                        cursor.getString(1),
                        cursor.getString(2),
                        cursor.getString(3),
                        cursor.getString(4),
                        cursor.getString(5),
                        cursor.getString(6),
                        cursor.getString(7)
                ));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return list;
    }

    // --- History Methods ---
    public void addHistoryRecord(String medName, String status, String timestamp) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_HIST_MED_NAME, medName);
        values.put(COL_HIST_STATUS, status);
        values.put(COL_HIST_TIMESTAMP, timestamp);
        db.insert(TABLE_HISTORY, null, values);
    }

    public List<HistoryRecord> getAllHistory() {
        List<HistoryRecord> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_HISTORY + " ORDER BY " + COL_HIST_ID + " DESC", null);
        if (cursor.moveToFirst()) {
            do {
                list.add(new HistoryRecord(
                        cursor.getInt(0),
                        cursor.getString(1),
                        cursor.getString(2),
                        cursor.getString(3)
                ));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return list;
    }
}
