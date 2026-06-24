package com.example.practik.database;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.content.ContentValues;
import com.example.practik.models.Product;
import java.util.ArrayList;
import java.util.List;

public class Database extends SQLiteOpenHelper {
    private static final String DB = "inventory.db";
    private static final int VER = 4;
    private static final String TABLE = "products";

    public Database(Context ctx) {
        super(ctx, DB, null, VER);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String sql = "CREATE TABLE " + TABLE + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "barcode TEXT UNIQUE, " +
                "name TEXT, " +
                "category TEXT, " +
                "production_date TEXT, " +
                "expire_date TEXT, " +
                "status TEXT, " +
                "quantity INTEGER DEFAULT 1, " +
                "price REAL DEFAULT 0)";
        db.execSQL(sql);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int old, int newVer) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE);
        onCreate(db);
    }

    public void saveAll(List<Product> prods) {
        SQLiteDatabase db = getWritableDatabase();
        db.beginTransaction();
        try {
            db.delete(TABLE, null, null);
            for (Product p : prods) {
                ContentValues vals = new ContentValues();
                vals.put("id", p.getId());
                vals.put("barcode", p.getBarcode());
                vals.put("name", p.getName());
                vals.put("category", p.getCategory());
                vals.put("expire_date", p.getExpireDate());
                vals.put("status", p.getStatus());
                vals.put("quantity", p.getQuantity());
                vals.put("production_date", p.getProductionDate());
                vals.put("price", p.getPrice());
                db.insert(TABLE, null, vals);
            }
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
            db.close();
        }
    }

    public void add(Product p) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues vals = new ContentValues();
        vals.put("barcode", p.getBarcode());
        vals.put("name", p.getName());
        vals.put("category", p.getCategory());
        vals.put("production_date", p.getProductionDate());
        vals.put("expire_date", p.getExpireDate());
        vals.put("status", p.getStatus());
        vals.put("quantity", p.getQuantity());
        vals.put("price", p.getPrice());
        db.insert(TABLE, null, vals);
        db.close();
    }

    public List<Product> getAll() {
        List<Product> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.query(TABLE, null, null, null, null, null, null);
        if (c.moveToFirst()) {
            do {
                Product p = new Product();
                p.setId(c.getInt(c.getColumnIndexOrThrow("id")));
                p.setBarcode(c.getString(c.getColumnIndexOrThrow("barcode")));
                p.setName(c.getString(c.getColumnIndexOrThrow("name")));
                p.setCategory(c.getString(c.getColumnIndexOrThrow("category")));
                p.setExpireDate(c.getString(c.getColumnIndexOrThrow("expire_date")));
                p.setStatus(c.getString(c.getColumnIndexOrThrow("status")));
                p.setQuantity(c.getInt(c.getColumnIndexOrThrow("quantity")));
                p.setProductionDate(c.getString(c.getColumnIndexOrThrow("production_date")));
                p.setPrice(c.getDouble(c.getColumnIndexOrThrow("price")));
                list.add(p);
            } while (c.moveToNext());
        }
        c.close();
        db.close();
        return list;
    }

    public Product getByBarcode(String code) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.query(TABLE, null, "barcode=?", new String[]{code}, null, null, null);
        Product p = null;
        if (c.moveToFirst()) {
            p = new Product();
            p.setId(c.getInt(c.getColumnIndexOrThrow("id")));
            p.setBarcode(c.getString(c.getColumnIndexOrThrow("barcode")));
            p.setName(c.getString(c.getColumnIndexOrThrow("name")));
            p.setCategory(c.getString(c.getColumnIndexOrThrow("category")));
            p.setExpireDate(c.getString(c.getColumnIndexOrThrow("expire_date")));
            p.setStatus(c.getString(c.getColumnIndexOrThrow("status")));
            p.setQuantity(c.getInt(c.getColumnIndexOrThrow("quantity")));
            p.setProductionDate(c.getString(c.getColumnIndexOrThrow("production_date")));
            p.setPrice(c.getDouble(c.getColumnIndexOrThrow("price")));
        }
        c.close();
        db.close();
        return p;
    }

    public void updateStatus(int id, String status) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues vals = new ContentValues();
        vals.put("status", status);
        db.update(TABLE, vals, "id=?", new String[]{String.valueOf(id)});
        db.close();
    }

    public void update(Product p) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues vals = new ContentValues();
        vals.put("name", p.getName());
        vals.put("category", p.getCategory());
        vals.put("expire_date", p.getExpireDate());
        vals.put("quantity", p.getQuantity());
        vals.put("price", p.getPrice());
        db.update(TABLE, vals, "id=?", new String[]{String.valueOf(p.getId())});
        db.close();
    }
}