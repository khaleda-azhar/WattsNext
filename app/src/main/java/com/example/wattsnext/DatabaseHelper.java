package com.example.wattsnext;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;


public class DatabaseHelper extends SQLiteOpenHelper {

    // Database name
    public static final String DATABASE_NAME = "wattsnext.db";

    // Table name
    public static final String TABLE_NAME = "bill_table";

    // Column names
    public static final String COL_ID = "id";
    public static final String COL_MONTH = "month";
    public static final String COL_UNIT = "unit";
    public static final String COL_TOTAL_CHARGES = "total_charges";
    public static final String COL_REBATE = "rebate";
    public static final String COL_FINAL_COST = "final_cost";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, 1);
    }

    // This method creates the table for the first time
    @Override
    public void onCreate(SQLiteDatabase db) {
        String createTable = "CREATE TABLE " + TABLE_NAME + " (" +
                COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_MONTH + " TEXT, " +
                COL_UNIT + " INTEGER, " +
                COL_TOTAL_CHARGES + " REAL, " +
                COL_REBATE + " REAL, " +
                COL_FINAL_COST + " REAL)";

        db.execSQL(createTable);
    }

    // This method runs when database version changes
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_NAME);
        onCreate(db);
    }

    // This method inserts bill data into database
    public boolean insertBill(String month, int unit, double totalCharges, double rebate, double finalCost) {
        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(COL_MONTH, month);
        values.put(COL_UNIT, unit);
        values.put(COL_TOTAL_CHARGES, totalCharges);
        values.put(COL_REBATE, rebate);
        values.put(COL_FINAL_COST, finalCost);

        long result = db.insert(TABLE_NAME, null, values);

        // If result is -1, insert failed
        return result != -1;
    }

    public ArrayList<String> getAllBillsForList() {
        ArrayList<String> billList = new ArrayList<>();

        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT " + COL_MONTH + ", " + COL_FINAL_COST +
                        " FROM " + TABLE_NAME +
                        " ORDER BY " + COL_ID + " DESC",
                null
        );

        if (cursor.moveToFirst()) {
            do {
                String month = cursor.getString(0);
                double finalCost = cursor.getDouble(1);

                String billText = month + " - RM " + String.format("%.2f", finalCost);
                billList.add(billText);

            } while (cursor.moveToNext());
        }

        cursor.close();
        return billList;
    }

    public ArrayList<Integer> getAllBillIds() {
        ArrayList<Integer> idList = new ArrayList<>();

        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT " + COL_ID +
                        " FROM " + TABLE_NAME +
                        " ORDER BY " + COL_ID + " DESC",
                null
        );

        if (cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(0);
                idList.add(id);
            } while (cursor.moveToNext());
        }

        cursor.close();
        return idList;
    }

    public Cursor getBillById(int id) {
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT * FROM " + TABLE_NAME +
                        " WHERE " + COL_ID + " = ?",
                new String[]{String.valueOf(id)}
        );

        return cursor;
    }

    public boolean deleteBill(int id) {
        SQLiteDatabase db = this.getWritableDatabase();

        int result = db.delete(
                TABLE_NAME,
                COL_ID + " = ?",
                new String[]{String.valueOf(id)}
        );

        return result > 0;
    }

    public boolean updateBill(int id, String month, int unit, double totalCharges, double rebate, double finalCost) {
        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(COL_MONTH, month);
        values.put(COL_UNIT, unit);
        values.put(COL_TOTAL_CHARGES, totalCharges);
        values.put(COL_REBATE, rebate);
        values.put(COL_FINAL_COST, finalCost);

        int result = db.update(
                TABLE_NAME,
                values,
                COL_ID + " = ?",
                new String[]{String.valueOf(id)}
        );

        return result > 0;
    }
}