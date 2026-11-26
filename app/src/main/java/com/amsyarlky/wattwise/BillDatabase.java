package com.amsyarlky.wattwise;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import java.util.ArrayList;
import java.util.List;

/** Keeps every input and both outputs. Money lives here as whole numbers, never floats. */
public final class BillDatabase extends SQLiteOpenHelper {
    private static final String TABLE = "bills";
    public BillDatabase(Context context) { this(context,"wattwise.db"); }
    public BillDatabase(Context context, String filename) { super(context,filename,null,1); }
    @Override public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE bills (_id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "month INTEGER NOT NULL UNIQUE CHECK(month BETWEEN 1 AND 12), "
                + "units INTEGER NOT NULL CHECK(units BETWEEN 1 AND 1000), "
                + "rebate INTEGER NOT NULL CHECK(rebate BETWEEN 0 AND 5), "
                + "total_mills INTEGER NOT NULL CHECK(total_mills >= 0), "
                + "final_cents INTEGER NOT NULL CHECK(final_cents >= 0))");
    }
    @Override public void onUpgrade(SQLiteDatabase db,int oldVersion,int newVersion) {
        throw new IllegalStateException("A database migration is required.");
    }
    private Bill read(Cursor cursor) {
        return new Bill(cursor.getLong(0),cursor.getInt(1),cursor.getInt(2),cursor.getInt(3),
                cursor.getInt(4),cursor.getLong(5));
    }
    public List<Bill> all() {
        List<Bill> bills=new ArrayList<>();
        try (Cursor cursor=getReadableDatabase().query(TABLE,null,null,null,null,null,"month ASC")) {
            while(cursor.moveToNext()) bills.add(read(cursor));
        }
        return bills;
    }
    public Bill find(long id) { return queryOne("_id = ?",String.valueOf(id)); }
    public Bill findMonth(int month) { return queryOne("month = ?",String.valueOf(month)); }
    private Bill queryOne(String where,String argument) {
        try (Cursor cursor=getReadableDatabase().query(TABLE,null,where,new String[]{argument},null,null,null)) {
            return cursor.moveToFirst() ? read(cursor) : null;
        }
    }
    public long save(long id,int month,int units,int rebate) {
        BillCalculator.validate(month,units,rebate);
        ContentValues values=new ContentValues();
        values.put("month",month); values.put("units",units); values.put("rebate",rebate);
        values.put("total_mills",BillCalculator.totalMills(units));
        values.put("final_cents",BillCalculator.finalCents(units,rebate));
        if(id < 0) return getWritableDatabase().insertOrThrow(TABLE,null,values);
        if(getWritableDatabase().update(TABLE,values,"_id = ?",new String[]{String.valueOf(id)})!=1)
            throw new IllegalStateException("This bill no longer exists.");
        return id;
    }
    public boolean delete(long id) {
        return getWritableDatabase().delete(TABLE,"_id = ?",new String[]{String.valueOf(id)})==1;
    }
}
