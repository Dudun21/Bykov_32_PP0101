package com.example.practik.activities;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import com.example.practik.R;
import com.example.practik.network.SupabaseAuth;
import com.example.practik.utils.Preference;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class CategoryActivity extends AppCompatActivity {
    private ListView lv;
    private ImageView addBtn;
    private EditText search;
    private List<String> cats;
    private List<String> filterCats;
    private ArrayAdapter<String> adap;
    private Preference pref;
    private String role;
    private OkHttpClient client = new OkHttpClient();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_category);
        pref = new Preference(this);
        role = pref.getUser() != null ? pref.getUser().getRole() : "User";
        ImageView back = findViewById(R.id.ivBack);
        back.setOnClickListener(v -> finish());
        lv = findViewById(R.id.listViewCategories);
        addBtn = findViewById(R.id.ivAddCategory);
        search = findViewById(R.id.etSearchCategory);
        cats = new ArrayList<>();
        filterCats = new ArrayList<>();
        adap = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, filterCats);
        lv.setAdapter(adap);
        if ("Admin".equals(role)) {
            addBtn.setVisibility(View.VISIBLE);
        }
        addBtn.setOnClickListener(v -> showDialog());
        lv.setOnItemClickListener((parent, view, position, id) -> {
            String cat = filterCats.get(position);
            Intent i = new Intent(CategoryActivity.this, ProductActivity.class);
            i.putExtra("CATEGORY_FILTER", cat);
            startActivity(i);
        });
        search.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filter(s.toString().toLowerCase().trim());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
        load();
    }

    private void filter(String q) {
        filterCats.clear();
        if (q.isEmpty()) {
            filterCats.addAll(cats);
        } else {
            for (String c : cats) {
                if (c.toLowerCase().contains(q)) {
                    filterCats.add(c);
                }
            }
        }
        adap.notifyDataSetChanged();
    }

    private void load() {
        String url = SupabaseAuth.SUPABASE_URL + "/rest/v1/categories?select=name&order=name.asc";
        Request req = new Request.Builder()
                .url(url)
                .addHeader("Authorization", "Bearer " + pref.getToken())
                .addHeader("apikey", SupabaseAuth.SUPABASE_KEY)
                .get()
                .build();

        client.newCall(req).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {}

            @Override
            public void onResponse(Call call, Response res) throws IOException {
                if (res.isSuccessful() && res.body() != null) {
                    try {
                        JSONArray arr = new JSONArray(res.body().string());
                        cats.clear();
                        for (int i = 0; i < arr.length(); i++) {
                            cats.add(arr.getJSONObject(i).getString("name"));
                        }
                        runOnUiThread(() -> {
                            filterCats.clear();
                            filterCats.addAll(cats);
                            adap.notifyDataSetChanged();
                        });
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            }
        });
    }

    private void showDialog() {
        final EditText input = new EditText(this);
        input.setHint("Название");
        int p = (int) (16 * getResources().getDisplayMetrics().density);
        input.setPadding(p, p, p, p);
        new AlertDialog.Builder(this)
                .setTitle("Новая категория")
                .setView(input)
                .setPositiveButton("Создать", (dialog, which) -> {
                    String name = input.getText().toString().trim();
                    if (!name.isEmpty()) {
                        addCategory(name);
                    }
                })
                .setNegativeButton("Отмена", null)
                .show();
    }

    private void addCategory(String name) {
        try {
            JSONObject json = new JSONObject();
            json.put("name", name);
            RequestBody body = RequestBody.create(json.toString(), MediaType.parse("application/json; charset=utf-8"));
            Request req = new Request.Builder()
                    .url(SupabaseAuth.SUPABASE_URL + "/rest/v1/categories")
                    .addHeader("Authorization", "Bearer " + pref.getToken())
                    .addHeader("apikey", SupabaseAuth.SUPABASE_KEY)
                    .post(body)
                    .build();
            client.newCall(req).enqueue(new Callback() {
                @Override
                public void onFailure(Call call, IOException e) {}

                @Override
                public void onResponse(Call call, Response res) {
                    runOnUiThread(() -> {
                        if (res.isSuccessful()) {
                            Toast.makeText(CategoryActivity.this, "Категория добавлена", Toast.LENGTH_SHORT).show();
                            load();
                        }
                    });
                }
            });
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}