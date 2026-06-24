package com.example.practik.activities;

import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.example.practik.R;
import com.example.practik.database.Database;
import com.example.practik.models.Product;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

public class StatsActivity extends AppCompatActivity {
    private TextView tvTotal, tvExp, tvOff, tvSoon, tvOk;
    private Database db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_stats);
        ImageView back = findViewById(R.id.ivBack);
        back.setOnClickListener(v -> finish());
        db = new Database(this);
        tvTotal = findViewById(R.id.tvTotal);
        tvExp = findViewById(R.id.tvExpired);
        tvOff = findViewById(R.id.tvWrittenOff);
        tvSoon = findViewById(R.id.tvExpiring);
        tvOk = findViewById(R.id.tvOk);
        load();
    }

    private void load() {
        List<Product> all = db.getAll();
        int total = all.size();
        int exp = 0, off = 0, soon = 0, ok = 0;
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        Date today = new Date();
        for (Product p : all) {
            if ("expiring".equals(p.getStatus())) {
                exp++;
            } else if ("written_off".equals(p.getStatus())) {
                off++;
            } else {
                try {
                    Date d = sdf.parse(p.getExpireDate());
                    if (d != null) {
                        long diff = TimeUnit.DAYS.convert(d.getTime() - today.getTime(), TimeUnit.MILLISECONDS);
                        if (diff <= 3) {
                            soon++;
                        } else {
                            ok++;
                        }
                    }
                } catch (ParseException e) {
                    ok++;
                }
            }
        }
        tvTotal.setText("Всего товаров: " + total);
        tvExp.setText("Просрочено: " + exp);
        tvOff.setText("Списано: " + off);
        tvSoon.setText("Истекает скоро (3 дня): " + soon);
        tvOk.setText("Годные: " + ok);
    }
}