package com.example.practik.sync;

import android.content.Context;
import android.widget.Toast;
import com.example.practik.database.Database;
import com.example.practik.models.Product;
import com.example.practik.network.NetworkUtil;
import com.example.practik.network.SupabaseApi;
import java.util.List;

public class DataSync {
    private Context ctx;
    private Database db;
    private SupabaseApi api;

    public DataSync(Context ctx) {
        this.ctx = ctx;
        this.db = new Database(ctx);
        this.api = new SupabaseApi();
    }

    public interface SyncListener {
        void onDone(List<Product> products);
        void onOffline(List<Product> products);
    }

    public void sync(SyncListener listener) {
        if (NetworkUtil.isOnline(ctx)) {
            api.getProducts(new SupabaseApi.ProductsCallback() {
                @Override
                public void onSuccess(List<Product> products) {
                    db.saveAll(products);
                    listener.onDone(products);
                }

                @Override
                public void onError(String error) {
                    listener.onDone(db.getAll());
                }
            });
        } else {
            Toast.makeText(ctx, "Автономный режим", Toast.LENGTH_SHORT).show();
            listener.onOffline(db.getAll());
        }
    }

    public Product findProduct(String code) {
        return db.getByBarcode(code);
    }
}