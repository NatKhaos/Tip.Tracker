package com.example.tiptracker;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

/**
 * Back end of the app: saves shifts in a local SQLite database on the phone.
 * Handles create, read, update and delete (CRUD).
 *
 * Version history:
 *  v1 - original shift table
 *  v2 - added job, gross sales and net sales
 */
public class ShiftDbHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "tiptracker.db";
    private static final int DB_VERSION = 2;

    private static final String TABLE = "shifts";
    private static final String COL_ID = "id";
    private static final String COL_DATE = "date";
    private static final String COL_JOB = "job";
    private static final String COL_TYPE = "shift_type";
    private static final String COL_HOURS = "hours";
    private static final String COL_WAGE = "wage";
    private static final String COL_GROSS = "gross_sales";
    private static final String COL_NET = "net_sales";
    private static final String COL_CASH = "cash_tips";
    private static final String COL_CARD = "card_tips";
    private static final String COL_TIPOUT = "tip_out";
    private static final String COL_NOTES = "notes";

    public ShiftDbHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + TABLE + " ("
                + COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_DATE + " TEXT NOT NULL, "
                + COL_JOB + " TEXT, "
                + COL_TYPE + " TEXT, "
                + COL_HOURS + " REAL, "
                + COL_WAGE + " REAL, "
                + COL_GROSS + " REAL DEFAULT 0, "
                + COL_NET + " REAL DEFAULT 0, "
                + COL_CASH + " REAL, "
                + COL_CARD + " REAL, "
                + COL_TIPOUT + " REAL, "
                + COL_NOTES + " TEXT)");
    }

    /** Adds the new columns without deleting shifts that were already saved. */
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 2) {
            db.execSQL("ALTER TABLE " + TABLE + " ADD COLUMN " + COL_JOB + " TEXT");
            db.execSQL("ALTER TABLE " + TABLE + " ADD COLUMN " + COL_GROSS + " REAL DEFAULT 0");
            db.execSQL("ALTER TABLE " + TABLE + " ADD COLUMN " + COL_NET + " REAL DEFAULT 0");
        }
    }

    private ContentValues toValues(Shift s) {
        ContentValues v = new ContentValues();
        v.put(COL_DATE, s.date);
        v.put(COL_JOB, s.job);
        v.put(COL_TYPE, s.shiftType);
        v.put(COL_HOURS, s.hours);
        v.put(COL_WAGE, s.wage);
        v.put(COL_GROSS, s.grossSales);
        v.put(COL_NET, s.netSales);
        v.put(COL_CASH, s.cashTips);
        v.put(COL_CARD, s.cardTips);
        v.put(COL_TIPOUT, s.tipOut);
        v.put(COL_NOTES, s.notes);
        return v;
    }

    private Shift fromCursor(Cursor c) {
        Shift s = new Shift();
        s.id = c.getLong(c.getColumnIndexOrThrow(COL_ID));
        s.date = c.getString(c.getColumnIndexOrThrow(COL_DATE));
        s.job = c.getString(c.getColumnIndexOrThrow(COL_JOB));
        s.shiftType = c.getString(c.getColumnIndexOrThrow(COL_TYPE));
        s.hours = c.getDouble(c.getColumnIndexOrThrow(COL_HOURS));
        s.wage = c.getDouble(c.getColumnIndexOrThrow(COL_WAGE));
        s.grossSales = c.getDouble(c.getColumnIndexOrThrow(COL_GROSS));
        s.netSales = c.getDouble(c.getColumnIndexOrThrow(COL_NET));
        s.cashTips = c.getDouble(c.getColumnIndexOrThrow(COL_CASH));
        s.cardTips = c.getDouble(c.getColumnIndexOrThrow(COL_CARD));
        s.tipOut = c.getDouble(c.getColumnIndexOrThrow(COL_TIPOUT));
        s.notes = c.getString(c.getColumnIndexOrThrow(COL_NOTES));
        return s;
    }

    /** CREATE: add a new shift. Returns the new id. */
    public long insertShift(Shift s) {
        return getWritableDatabase().insert(TABLE, null, toValues(s));
    }

    /** UPDATE: save changes to an existing shift. */
    public void updateShift(Shift s) {
        getWritableDatabase().update(TABLE, toValues(s),
                COL_ID + " = ?", new String[]{String.valueOf(s.id)});
    }

    /** DELETE: remove a shift. */
    public void deleteShift(long id) {
        getWritableDatabase().delete(TABLE,
                COL_ID + " = ?", new String[]{String.valueOf(id)});
    }

    /** READ: one shift by id (or null if not found). */
    public Shift getShift(long id) {
        Shift s = null;
        try (Cursor c = getReadableDatabase().query(TABLE, null,
                COL_ID + " = ?", new String[]{String.valueOf(id)},
                null, null, null)) {
            if (c.moveToFirst()) {
                s = fromCursor(c);
            }
        }
        return s;
    }

    /** READ: all shifts, newest first. */
    public List<Shift> getAllShifts() {
        return queryShifts(null, null);
    }

    /** READ: shifts between two dates (yyyy-MM-dd), inclusive. */
    public List<Shift> getShiftsBetween(String startDate, String endDate) {
        return queryShifts(COL_DATE + " >= ? AND " + COL_DATE + " <= ?",
                new String[]{startDate, endDate});
    }

    /** READ: list of every job name used so far (for suggestions and filters). */
    public List<String> getJobs() {
        List<String> jobs = new ArrayList<>();
        try (Cursor c = getReadableDatabase().rawQuery(
                "SELECT DISTINCT " + COL_JOB + " FROM " + TABLE
                        + " WHERE " + COL_JOB + " IS NOT NULL AND " + COL_JOB + " != ''"
                        + " ORDER BY " + COL_JOB + " COLLATE NOCASE", null)) {
            while (c.moveToNext()) {
                jobs.add(c.getString(0));
            }
        }
        return jobs;
    }

    private List<Shift> queryShifts(String where, String[] args) {
        List<Shift> list = new ArrayList<>();
        try (Cursor c = getReadableDatabase().query(TABLE, null, where, args,
                null, null, COL_DATE + " DESC, " + COL_ID + " DESC")) {
            while (c.moveToNext()) {
                list.add(fromCursor(c));
            }
        }
        return list;
    }
}