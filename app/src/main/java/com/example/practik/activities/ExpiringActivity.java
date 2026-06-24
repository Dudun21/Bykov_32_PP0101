package com.example.practik.activities;

import android.os.Bundle;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.practik.R;
import com.example.practik.adapters.ProductAdapter;
import com.example.practik.database.Database;
import com.example.practik.models.Product;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

public class ExpiringActivity extends AppCompatActivity {
    private ListView lv;
    private Database db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_product);
        ImageView back = findViewById(R.id.ivBack);
        back.setOnClickListener(v -> finish());
        db = new Database(this);
        lv = findViewById(R.id.listViewProducts);
        load();
    }

    private void load() {
        List<Product> all = db.getAll();
        List<Product> exp = new ArrayList<>();
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        Date today = new Date();
        for (Product p : all) {
            if (!"written_off".equals(p.getStatus())) {
                try {
                    Date d = sdf.parse(p.getExpireDate());
                    if (d != null) {
                        long diff = d.getTime() - today.getTime();
                        long days = TimeUnit.DAYS.convert(diff, TimeUnit.MILLISECONDS);
                        if (days < 0 || days <= 3) {
                            exp.add(p);
                        }
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }
        if (exp.isEmpty()) {
            Toast.makeText(this, "Просроченных товаров нет", Toast.LENGTH_SHORT).show();
        } else {
            lv.setAdapter(new ProductAdapter(this, exp));
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        load();
    }
}