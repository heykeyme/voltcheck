package com.example.voltcheck.data;

import static com.example.voltcheck.data.BillContract.COL_FINAL;
import static com.example.voltcheck.data.BillContract.COL_ID;
import static com.example.voltcheck.data.BillContract.COL_MONTH;
import static com.example.voltcheck.data.BillContract.COL_REBATE;
import static com.example.voltcheck.data.BillContract.COL_TOTAL;
import static com.example.voltcheck.data.BillContract.COL_UNIT;
import static com.example.voltcheck.data.BillContract.TABLE;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteStatement;

import androidx.annotation.Nullable;

import com.example.voltcheck.model.Bill;

import java.util.ArrayList;
import java.util.List;

/**
 * All database queries for bills (CRUD), written as SQL in Java.
 * Values are passed with "?" placeholders, never pasted into the SQL text,
 * so user input cannot break the query (no SQL injection).
 *
 *   CREATE  insert(bill)  INSERT INTO bill ...
 *   READ    getAll()      SELECT id, month, final_cost FROM bill ...
 *   READ    getById(id)   SELECT * FROM bill WHERE id = ?
 *   UPDATE  update(bill)  UPDATE bill SET ... WHERE id = ?
 *   DELETE  delete(id)    DELETE FROM bill WHERE id = ?
 */
public class BillDao {

    private static final String SQL_INSERT =
            "INSERT INTO " + TABLE + " (" + COL_MONTH + ", " + COL_UNIT + ", " + COL_REBATE + ", "
                    + COL_TOTAL + ", " + COL_FINAL + ") VALUES (?, ?, ?, ?, ?)";

    /** History list: month and final cost only, January first (calendar order, not A-Z). */
    private static final String SQL_SELECT_ALL =
            "SELECT " + COL_ID + ", " + COL_MONTH + ", " + COL_FINAL + " FROM " + TABLE
                    + " ORDER BY CASE " + COL_MONTH
                    + " WHEN 'January' THEN 1 WHEN 'February' THEN 2 WHEN 'March' THEN 3"
                    + " WHEN 'April' THEN 4 WHEN 'May' THEN 5 WHEN 'June' THEN 6"
                    + " WHEN 'July' THEN 7 WHEN 'August' THEN 8 WHEN 'September' THEN 9"
                    + " WHEN 'October' THEN 10 WHEN 'November' THEN 11 ELSE 12 END, " + COL_ID;

    private static final String SQL_SELECT_BY_ID =
            "SELECT " + COL_ID + ", " + COL_MONTH + ", " + COL_UNIT + ", " + COL_REBATE + ", "
                    + COL_TOTAL + ", " + COL_FINAL + " FROM " + TABLE + " WHERE " + COL_ID + " = ?";

    private static final String SQL_UPDATE =
            "UPDATE " + TABLE + " SET " + COL_MONTH + " = ?, " + COL_UNIT + " = ?, "
                    + COL_REBATE + " = ?, " + COL_TOTAL + " = ?, " + COL_FINAL + " = ?"
                    + " WHERE " + COL_ID + " = ?";

    private static final String SQL_DELETE = "DELETE FROM " + TABLE + " WHERE " + COL_ID + " = ?";

    private final BillDatabaseHelper helper;

    public BillDao(Context context) {
        helper = BillDatabaseHelper.getInstance(context);
    }

    /** CREATE: saves a new bill and returns its new id. */
    public long insert(Bill bill) {
        SQLiteDatabase db = helper.getWritableDatabase();
        try (SQLiteStatement stmt = db.compileStatement(SQL_INSERT)) {
            bindBill(stmt, bill);
            return stmt.executeInsert();
        }
    }

    /** READ all: id, month and final cost of every bill. */
    public List<Bill> getAll() {
        List<Bill> bills = new ArrayList<>();
        SQLiteDatabase db = helper.getReadableDatabase();
        try (Cursor c = db.rawQuery(SQL_SELECT_ALL, null)) {
            while (c.moveToNext()) {
                bills.add(new Bill(
                        c.getLong(c.getColumnIndexOrThrow(COL_ID)),
                        c.getString(c.getColumnIndexOrThrow(COL_MONTH)),
                        0, 0, 0,
                        c.getDouble(c.getColumnIndexOrThrow(COL_FINAL))));
            }
        }
        return bills;
    }

    /** READ one: every column of one bill, or null if it no longer exists. */
    @Nullable
    public Bill getById(long id) {
        SQLiteDatabase db = helper.getReadableDatabase();
        try (Cursor c = db.rawQuery(SQL_SELECT_BY_ID, new String[]{String.valueOf(id)})) {
            if (!c.moveToFirst()) {
                return null;
            }
            return new Bill(
                    c.getLong(c.getColumnIndexOrThrow(COL_ID)),
                    c.getString(c.getColumnIndexOrThrow(COL_MONTH)),
                    c.getInt(c.getColumnIndexOrThrow(COL_UNIT)),
                    c.getInt(c.getColumnIndexOrThrow(COL_REBATE)),
                    c.getDouble(c.getColumnIndexOrThrow(COL_TOTAL)),
                    c.getDouble(c.getColumnIndexOrThrow(COL_FINAL)));
        }
    }

    /** UPDATE: replaces the values of an existing bill. Returns true if a row was changed. */
    public boolean update(Bill bill) {
        SQLiteDatabase db = helper.getWritableDatabase();
        try (SQLiteStatement stmt = db.compileStatement(SQL_UPDATE)) {
            bindBill(stmt, bill);
            stmt.bindLong(6, bill.getId());
            return stmt.executeUpdateDelete() > 0;
        }
    }

    /** DELETE: removes one bill. Returns true if a row was deleted. */
    public boolean delete(long id) {
        SQLiteDatabase db = helper.getWritableDatabase();
        try (SQLiteStatement stmt = db.compileStatement(SQL_DELETE)) {
            stmt.bindLong(1, id);
            return stmt.executeUpdateDelete() > 0;
        }
    }

    /** Fills the 5 "?" for month, unit, rebate, total_charges, final_cost (in that order). */
    private static void bindBill(SQLiteStatement stmt, Bill bill) {
        stmt.bindString(1, bill.getMonth());
        stmt.bindLong(2, bill.getUnit());
        stmt.bindLong(3, bill.getRebate());
        stmt.bindDouble(4, bill.getTotalCharges());
        stmt.bindDouble(5, bill.getFinalCost());
    }
}
