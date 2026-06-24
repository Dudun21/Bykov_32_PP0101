package com.example.practik.activities;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.practik.R;
import com.example.practik.database.Database;
import com.example.practik.models.Product;
import com.example.practik.models.User;
import com.example.practik.network.SupabaseApi;
import com.example.practik.network.SupabaseAuth;
import com.example.practik.utils.Preference;
import org.json.JSONArray;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

public class ReceiveActivity extends AppCompatActivity {
    private EditText bc, name, qty, price;
    private Spinner catSp;
    private Button dateBtn, saveBtn, prodDateBtn;
    private String expDate;
    private String prodDate;
    private SupabaseApi api;
    private Preference pref;
    private Calendar cal;
    private Database db;
    private OkHttpClient client = new OkHttpClient();
    private List<String> catList = new ArrayList<>();
    private ArrayAdapter<String> catAdap;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_receive);
        db = new Database(this);
        ImageView back = findViewById(R.id.ivBack);
        back.setOnClickListener(v -> finish());
        api = new SupabaseApi();
        pref = new Preference(this);
        cal = Calendar.getInstance();
        bc = findViewById(R.id.etBarcode);
        name = findViewById(R.id.etName);
        qty = findViewById(R.id.etQuantity);
        price = findViewById(R.id.etPrice);
        catSp = findViewById(R.id.spinnerCategory);
        dateBtn = findViewById(R.id.btnDate);
        saveBtn = findViewById(R.id.btnSave);
        prodDateBtn = findViewById(R.id.btnProdDate);
        catAdap = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, catList);
        catSp.setAdapter(catAdap);
        loadCats();
        String code = getIntent().getStringExtra("barcode");
        if (code != null) {
            bc.setText(code);
            bc.setEnabled(false);
        }
        dateBtn.setOnClickListener(v -> pickDate());
        prodDateBtn.setOnClickListener(v -> pickProdDate());
        saveBtn.setOnClickListener(v -> save());
    }

    private void loadCats() {
        String url = SupabaseAuth.SUPABASE_URL + "/rest/v1/categories?select=name&order=name.asc";
        Request req = new Request.Builder()
                .url(url)
                .addHeader("Authorization", "Bearer " + pref.getToken())
                .addHeader("apikey", SupabaseAuth.SUPABASE_KEY)
                .get()
                .build();
        client.newCall(req).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                runOnUiThread(() -> {
                    catList.add("Другое");
                    catAdap.notifyDataSetChanged();
                });
            }

            @Override
            public void onResponse(Call call, Response res) throws IOException {
                if (res.isSuccessful() && res.body() != null) {
                    try {
                        JSONArray arr = new JSONArray(res.body().string());
                        catList.clear();
                        for (int i = 0; i < arr.length(); i++) {
                            catList.add(arr.getJSONObject(i).getString("name"));
                        }
                        if (catList.isEmpty()) {
                            catList.add("Другое");
                        }
                        runOnUiThread(() -> catAdap.notifyDataSetChanged());
                    } catch (Exception e) {
                        e.printStackTrace();
                        runOnUiThread(() -> {
                            catList.clear();
                            catList.add("Другое");
                            catAdap.notifyDataSetChanged();
                        });
                    }
                } else {
                    runOnUiThread(() -> {
                        catList.clear();
                        catList.add("Другое");
                        catAdap.notifyDataSetChanged();
                    });
                }
            }
        });
    }

    private void pickProdDate() {
        DatePickerDialog d = new DatePickerDialog(this,
                (view, year, month, day) -> {
                    cal.set(year, month, day);
                    prodDate = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(cal.getTime());
                    prodDateBtn.setText("Произведено: " + prodDate);
                },
                cal.get(Calendar.YEAR),
                cal.get(Calendar.MONTH),
                cal.get(Calendar.DAY_OF_MONTH)
        );
        d.show();
    }

    private void pickDate() {
        DatePickerDialog d = new DatePickerDialog(this,
                (view, year, month, day) -> {
                    cal.set(year, month, day);
                    expDate = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(cal.getTime());
                    dateBtn.setText("Годно до: " + expDate);
                },
                cal.get(Calendar.YEAR),
                cal.get(Calendar.MONTH),
                cal.get(Calendar.DAY_OF_MONTH)
        );
        d.show();
    }

    private void save() {
        String b = bc.getText().toString().trim();
        String n = name.getText().toString().trim();
        String c = catSp.getSelectedItem().toString();
        String qStr = qty.getText().toString().trim();
        String pStr = price.getText().toString().trim();
        if (b.isEmpty() || n.isEmpty() || prodDate == null || expDate == null || qStr.isEmpty() || pStr.isEmpty()) {
            Toast.makeText(this, "Заполните все поля", Toast.LENGTH_SHORT).show();
            return;
        }
        int q = Integer.parseInt(qStr);
        double p = Double.parseDouble(pStr);
        if (q <= 0) {
            Toast.makeText(this, "Количество должно быть больше 0", Toast.LENGTH_SHORT).show();
            return;
        }
        if (p < 0) {
            Toast.makeText(this, "Цена не может быть отрицательной", Toast.LENGTH_SHORT).show();
            return;
        }
        User user = pref.getUser();
        if (user == null || user.getToken() == null) {
            Toast.makeText(this, "Ошибка авторизации", Toast.LENGTH_SHORT).show();
            return;
        }
        String status = "active";
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
            Date d = sdf.parse(expDate);
            Date today = new Date();
            if (d != null && d.before(today)) {
                status = "expiring";
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        Product prod = new Product();
        prod.setBarcode(b);
        prod.setName(n);
        prod.setCategory(c);
        prod.setProductionDate(prodDate);
        prod.setExpireDate(expDate);
        prod.setQuantity(q);
        prod.setPrice(p);
        prod.setStatus(status);
        db.add(prod);
        api.addProduct(prod, user.getToken(), user.getId(), new SupabaseApi.SimpleCallback() {
            @Override
            public void onSuccess() {
                runOnUiThread(() -> {
                    Toast.makeText(ReceiveActivity.this, "Товар добавлен", Toast.LENGTH_SHORT).show();
                    finish();
                });
            }

            @Override
            public void onError(String error) {
                runOnUiThread(() -> {
                    Toast.makeText(ReceiveActivity.this, "Сохранено офлайн", Toast.LENGTH_SHORT).show();
                    finish();
                });
            }
        });
    }
}