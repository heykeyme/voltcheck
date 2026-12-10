package com.example.voltcheck.data;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

/**
 * Creates and opens the local SQLite database file "voltcheck.db" on the phone.
 * Android calls onCreate() the first time the app uses the database.
 *
 * One shared instance is used by the whole app (getInstance), so the database
 * is opened once instead of on every screen.
 */
public class BillDatabaseHelper extends SQLiteOpenHelper {

    private static BillDatabaseHelper instance;

    public static synchronized BillDatabaseHelper getInstance(Context context) {
        if (instance == null) {
            instance = new BillDatabaseHelper(context.getApplicationContext());
        }
        return instance;
    }

    private BillDatabaseHelper(Context context) {
        super(context, BillContract.DATABASE_NAME, null, BillContract.DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(BillContract.SQL_CREATE_TABLE);
    }

    /** Only runs if DATABASE_VERSION is increased later: rebuilds the table. */
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL(BillContract.SQL_DROP_TABLE);
        onCreate(db);
    }
}
