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
import java.util.ArrayList;
import java.util.List;

public class ProductActivity extends AppCompatActivity {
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
        android.widget.EditText search = findViewById(R.id.etSearch);
        search.addTextChangedListener(new android.text.TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                List<Product> all = db.getAll();
                List<Product> filtered = new ArrayList<>();
                String q = s.toString().toLowerCase().trim();
                for (Product p : all) {
                    if (p.getName().toLowerCase().contains(q) || p.getBarcode().contains(q)) {
                        filtered.add(p);
                    }
                }
                lv.setAdapter(new ProductAdapter(ProductActivity.this, filtered));
            }

            @Override
            public void afterTextChanged(android.text.Editable s) {}
        });
    }

    private void load() {
        List<Product> prods = db.getAll();
        String cat = getIntent().getStringExtra("CATEGORY_FILTER");
        if (cat != null) {
            List<Product> filtered = new ArrayList<>();
            for (Product p : prods) {
                if (cat.equalsIgnoreCase(p.getCategory())) {
                    filtered.add(p);
                }
            }
            prods = filtered;
        }
        if (prods.isEmpty()) {
            Toast.makeText(this, "Нет доступных товаров", Toast.LENGTH_SHORT).show();
        } else {
            lv.setAdapter(new ProductAdapter(this, prods));
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        load();
    }
}