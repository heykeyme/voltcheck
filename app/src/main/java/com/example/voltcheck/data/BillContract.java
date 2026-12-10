package com.example.voltcheck.data;

/**
 * The SQLite table "bill": its name, its columns and the SQL that creates it.
 * Same structure as the database design: id, month, unit, rebate, total_charges, final_cost.
 */
public final class BillContract {

    public static final String DATABASE_NAME = "voltcheck.db";
    public static final int DATABASE_VERSION = 1;

    public static final String TABLE = "bill";
    public static final String COL_ID = "id";
    public static final String COL_MONTH = "month";
    public static final String COL_UNIT = "unit";
    public static final String COL_REBATE = "rebate";
    public static final String COL_TOTAL = "total_charges";
    public static final String COL_FINAL = "final_cost";

    public static final String SQL_CREATE_TABLE =
            "CREATE TABLE " + TABLE + " ("
                    + COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                    + COL_MONTH + " TEXT NOT NULL CHECK (" + COL_MONTH + " IN ("
                    + "'January','February','March','April','May','June',"
                    + "'July','August','September','October','November','December')), "
                    + COL_UNIT + " INTEGER NOT NULL CHECK (" + COL_UNIT + " BETWEEN 1 AND 1000), "
                    + COL_REBATE + " INTEGER NOT NULL CHECK (" + COL_REBATE + " BETWEEN 0 AND 5), "
                    + COL_TOTAL + " REAL NOT NULL, "
                    + COL_FINAL + " REAL NOT NULL)";

    public static final String SQL_DROP_TABLE = "DROP TABLE IF EXISTS " + TABLE;

    private BillContract() {
    }
}
