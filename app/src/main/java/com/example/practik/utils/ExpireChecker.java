package com.example.practik.utils;

import android.os.Handler;
import android.os.Looper;
import com.example.practik.database.Database;
import com.example.practik.models.Product;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ExpireChecker {
    private Database db;
    private ExecutorService exec = Executors.newSingleThreadExecutor();
    private Handler handler = new Handler(Looper.getMainLooper());

    public ExpireChecker(Database db) {
        this.db = db;
    }

    public void check(CheckListener listener) {
        exec.execute(() -> {
            List<Product> list = db.getAll();
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
            Date today = new Date();
            int count = 0;
            for (Product p : list) {
                if (!"written_off".equals(p.getStatus())) {
                    try {
                        Date d = sdf.parse(p.getExpireDate());
                        if (d != null && d.getTime() < today.getTime()) {
                            db.updateStatus(p.getId(), "expiring");
                            count++;
                        }
                    } catch (ParseException e) {
                        e.printStackTrace();
                    }
                }
            }
            final int finalCount = count;
            handler.post(() -> {
                if (listener != null) {
                    listener.onFinish(finalCount);
                }
            });
        });
    }

    public interface CheckListener {
        void onFinish(int expiredCount);
    }
}