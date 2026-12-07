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
 */
public class ShiftDbHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "tiptracker.db";
    private static final int DB_VERSION = 1;

    private static final String TABLE = "shifts";
    private static final String COL_ID = "id";
    private static final String COL_DATE = "date";
    private static final String COL_TYPE = "shift_type";
    private static final String COL_HOURS = "hours";
    private static final String COL_WAGE = "wage";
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
                + COL_TYPE + " TEXT, "
                + COL_HOURS + " REAL, "
                + COL_WAGE + " REAL, "
                + COL_CASH + " REAL, "
                + COL_CARD + " REAL, "
                + COL_TIPOUT + " REAL, "
                + COL_NOTES + " TEXT)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE);
        onCreate(db);
    }

    private ContentValues toValues(Shift s) {
        ContentValues v = new ContentValues();
        v.put(COL_DATE, s.date);
        v.put(COL_TYPE, s.shiftType);
        v.put(COL_HOURS, s.hours);
        v.put(COL_WAGE, s.wage);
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
        s.shiftType = c.getString(c.getColumnIndexOrThrow(COL_TYPE));
        s.hours = c.getDouble(c.getColumnIndexOrThrow(COL_HOURS));
        s.wage = c.getDouble(c.getColumnIndexOrThrow(COL_WAGE));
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
