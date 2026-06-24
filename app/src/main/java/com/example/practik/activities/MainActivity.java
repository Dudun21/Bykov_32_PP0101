package com.example.practik.activities;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.text.InputType;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import com.example.practik.R;
import com.example.practik.auth.LoginActivity;
import com.example.practik.database.Database;
import com.example.practik.models.Product;
import com.example.practik.models.User;
import com.example.practik.network.SupabaseAuth;
import com.example.practik.sync.DataSync;
import com.example.practik.utils.ExpireChecker;
import com.example.practik.utils.Preference;
import com.google.android.material.navigation.NavigationView;
import com.google.zxing.integration.android.IntentIntegrator;
import com.google.zxing.integration.android.IntentResult;
import org.json.JSONObject;
import java.io.IOException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.TimeUnit;
import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class MainActivity extends AppCompatActivity {
    private TextView info;
    private DataSync sync;
    private Database db;
    private Product curProd;
    private String role;
    private DrawerLayout drawer;
    private NavigationView nav;
    private Preference pref;
    private LinearLayout btnCont;
    private OkHttpClient client = new OkHttpClient();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        androidx.appcompat.app.AppCompatDelegate.setDefaultNightMode(androidx.appcompat.app.AppCompatDelegate.MODE_NIGHT_NO);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        pref = new Preference(this);
        User u = pref.getUser();
        role = u != null ? u.getRole() : "User";
        db = new Database(this);
        sync = new DataSync(this);
        info = findViewById(R.id.tvProductInfo);
        info.setTextColor(0xFF757575);
        init();
        checkPerm();
        checkExp();
        loadData();
        setupBtns();
    }

    private void init() {
        Toolbar tb = findViewById(R.id.toolbar);
        setSupportActionBar(tb);
        drawer = findViewById(R.id.drawerLayout);
        nav = findViewById(R.id.navView);
        btnCont = findViewById(R.id.buttonContainer);
        info = findViewById(R.id.tvProductInfo);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        getSupportActionBar().setHomeAsUpIndicator(R.drawable.ic_menu);
        Menu m = nav.getMenu();
        m.findItem(R.id.nav_users).setVisible("Admin".equals(role));
        m.findItem(R.id.nav_stats).setVisible("Admin".equals(role) || "Manager".equals(role));
        nav.setNavigationItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_sync) {
                loadData();
            } else if (id == R.id.nav_list) {
                startActivity(new Intent(this, ProductActivity.class));
            } else if (id == R.id.nav_categories) {
                startActivity(new Intent(this, CategoryActivity.class));
            } else if (id == R.id.nav_users) {
                startActivity(new Intent(this, UserActivity.class));
            } else if (id == R.id.nav_stats) {
                startActivity(new Intent(this, StatsActivity.class));
            } else if (id == R.id.nav_logout) {
                logout();
            }
            drawer.closeDrawers();
            return true;
        });
    }

    private void setupBtns() {
        btnCont.removeAllViews();
        addBtn("ОТКРЫТЬ СКАНЕР", v -> startScan());
        addBtn("ВВЕСТИ ШТРИХ-КОД", v -> showBarcodeDialog());
        if ("Manager".equals(role) || "Admin".equals(role)) {
            addBtn("ПРИЁМКА ТОВАРА", v -> startActivity(new Intent(this, ReceiveActivity.class)));
            addBtn("СПИСОК ПРОСРОЧКИ", v -> startActivity(new Intent(this, ExpiringActivity.class)));
        }
    }

    private void showBarcodeDialog() {
        AlertDialog.Builder b = new AlertDialog.Builder(this);
        b.setTitle("Введите штрих-код");
        final EditText input = new EditText(this);
        input.setHint("1234567890123");
        input.setInputType(InputType.TYPE_CLASS_NUMBER);
        b.setView(input);
        b.setPositiveButton("Найти", (dialog, which) -> {
            String code = input.getText().toString().trim();
            if (!code.isEmpty()) {
                checkProduct(code);
            } else {
                Toast.makeText(this, "Введите штрих-код", Toast.LENGTH_SHORT).show();
            }
        });
        b.setNegativeButton("Отмена", null);
        b.show();
    }

    private void addBtn(String text, View.OnClickListener listener) {
        androidx.appcompat.widget.AppCompatButton btn = new androidx.appcompat.widget.AppCompatButton(this);
        btn.setText(text);
        btn.setTextColor(android.graphics.Color.WHITE);
        btn.setBackgroundResource(R.drawable.bg_button);
        btn.setAllCaps(false);
        btn.setTextSize(16);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        p.topMargin = 24;
        btn.setLayoutParams(p);
        btn.setOnClickListener(listener);
        btnCont.addView(btn);
    }

    private void checkExp() {
        new ExpireChecker(db).check(count -> {
            if (count > 0) {
                Toast.makeText(this, "Найдено просрочек: " + count, Toast.LENGTH_LONG).show();
            }
        });
    }

    private void loadData() {
        sync.sync(new DataSync.SyncListener() {
            @Override
            public void onDone(List<Product> products) {
                Toast.makeText(MainActivity.this, "Синхронизация: " + products.size() + " товаров", Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onOffline(List<Product> products) {
                Toast.makeText(MainActivity.this, "Офлайн режим: " + products.size() + " товаров", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void startScan() {
        IntentIntegrator in = new IntentIntegrator(this);
        in.setPrompt("Наведите камеру на штрихкод");
        in.initiateScan();
    }

    @Override
    protected void onActivityResult(int req, int res, Intent data) {
        super.onActivityResult(req, res, data);
        IntentResult r = IntentIntegrator.parseActivityResult(req, res, data);
        if (r != null && r.getContents() != null) {
            checkProduct(r.getContents());
        } else {
            Toast.makeText(this, "Сканирование отменено", Toast.LENGTH_SHORT).show();
        }
    }

    private void checkProduct(String code) {
        curProd = sync.findProduct(code);
        if (curProd != null) {
            showCard(curProd);
        } else {
            if ("Manager".equals(role) || "Admin".equals(role)) {
                showAddDialog(code);
            } else {
                info.setText("Товар не найден");
                hideWriteOff();
            }
        }
    }

    private void showCard(Product p) {
        String st;
        int color;
        if ("expiring".equals(p.getStatus())) {
            st = "СТАТУС: ПРОСРОЧКА";
            color = 0xFFFFEBEE;
        } else if ("written_off".equals(p.getStatus())) {
            st = "СТАТУС: СПИСАН";
            color = 0xFFF5F5F5;
        } else {
            st = "СТАТУС: ГОДЕН";
            color = 0xFFE8F5E9;
            try {
                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
                Date d = sdf.parse(p.getExpireDate());
                if (d != null) {
                    long diff = TimeUnit.DAYS.convert(d.getTime() - new Date().getTime(), TimeUnit.MILLISECONDS);
                    if (diff < 0) {
                        st = "СТАТУС: ПРОСРОЧКА";
                        color = 0xFFFFEBEE;
                    } else if (diff <= 3) {
                        st = "СКОРО ПРОСРОЧКА";
                        color = 0xFFFFF8E1;
                    }
                }
            } catch (ParseException e) {
                e.printStackTrace();
            }
        }
        java.text.DecimalFormat df = new java.text.DecimalFormat("#0.00");
        String price = df.format(p.getPrice());
        String txt = "Наименование: " + p.getName() +
                "\nКатегория: " + p.getCategory() +
                "\nШтрихкод: " + p.getBarcode() +
                "\nЦена: " + price + " ₽" +
                "\nСрок годности: " + p.getExpireDate() +
                "\nКоличество: " + p.getQuantity() +
                "\n\n" + st;
        info.setText(txt);
        info.setTextColor(0xFF000000);
        info.setBackgroundColor(color);
        info.setPadding(16, 16, 16, 16);
        if (!"written_off".equals(p.getStatus()) && ("Admin".equals(role) || "Manager".equals(role))) {
            showWriteOff();
        } else {
            hideWriteOff();
        }
    }

    private void showAddDialog(String code) {
        new AlertDialog.Builder(this)
                .setTitle("Товар не найден")
                .setMessage("Товар с штрихкодом " + code + " не найден.\nХотите добавить?")
                .setPositiveButton("Добавить", (dialog, which) -> {
                    Intent i = new Intent(this, ReceiveActivity.class);
                    i.putExtra("barcode", code);
                    startActivity(i);
                })
                .setNegativeButton("Отмена", null)
                .show();
    }

    private void showWriteOff() {
        Button btn = findViewById(R.id.btnWriteOff);
        if (btn != null) {
            btn.setVisibility(View.VISIBLE);
            btn.setOnClickListener(v -> {
                if (curProd != null) {
                    android.view.LayoutInflater inflater = getLayoutInflater();
                    View dv = inflater.inflate(R.layout.dialog_write_off, null);
                    TextView maxTv = dv.findViewById(R.id.tvMaxQuantity);
                    EditText etAm = dv.findViewById(R.id.etWriteOffAmount);
                    maxTv.setText("Доступно: " + curProd.getQuantity() + " шт.");
                    new AlertDialog.Builder(this)
                            .setTitle("Списание: " + curProd.getName())
                            .setView(dv)
                            .setPositiveButton("Подтвердить", (dialog, which) -> {
                                String amStr = etAm.getText().toString().trim();
                                if (amStr.isEmpty()) {
                                    Toast.makeText(this, "Введите количество", Toast.LENGTH_SHORT).show();
                                    return;
                                }
                                int am = Integer.parseInt(amStr);
                                if (am <= 0 || am > curProd.getQuantity()) {
                                    Toast.makeText(this, "Недопустимое количество", Toast.LENGTH_SHORT).show();
                                    return;
                                }
                                int newQ = curProd.getQuantity() - am;
                                String token = pref.getToken();
                                sendWriteOff(curProd.getId(), newQ, am, token, btn);
                            })
                            .setNegativeButton("Отмена", null)
                            .show();
                }
            });
        }
    }

    private void sendWriteOff(long id, int newQ, int am, String token, Button btn) {
        try {
            JSONObject json = new JSONObject();
            json.put("count", newQ);
            if (newQ == 0) {
                json.put("status", "written_off");
            }
            RequestBody body = RequestBody.create(json.toString(), MediaType.parse("application/json; charset=utf-8"));
            String url = SupabaseAuth.SUPABASE_URL + "/rest/v1/products?id=eq." + id;
            Request req = new Request.Builder()
                    .url(url)
                    .patch(body)
                    .addHeader("Authorization", "Bearer " + token)
                    .addHeader("apikey", SupabaseAuth.SUPABASE_KEY)
                    .build();
            client.newCall(req).enqueue(new Callback() {
                @Override
                public void onFailure(Call call, IOException e) {}

                @Override
                public void onResponse(Call call, Response res) {
                    runOnUiThread(() -> {
                        if (res.isSuccessful()) {
                            Toast.makeText(MainActivity.this, "Списано: " + am + " шт.", Toast.LENGTH_SHORT).show();
                            curProd.setQuantity(newQ);
                            if (newQ == 0) {
                                curProd.setStatus("written_off");
                                btn.setVisibility(View.GONE);
                            }
                            db.update(curProd);
                            showCard(curProd);
                            loadData();
                        }
                    });
                }
            });
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void hideWriteOff() {
        Button btn = findViewById(R.id.btnWriteOff);
        if (btn != null) {
            btn.setVisibility(View.GONE);
        }
    }

    private void logout() {
        String token = pref.getToken();
        if (token != null) {
            new SupabaseAuth().logout(token, new Callback() {
                @Override
                public void onFailure(Call call, IOException e) { doLogout(); }

                @Override
                public void onResponse(Call call, Response res) { doLogout(); }
            });
        } else {
            doLogout();
        }
    }

    private void doLogout() {
        pref.clear();
        Intent i = new Intent(this, LoginActivity.class);
        i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(i);
        finish();
    }

    private void checkPerm() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.CAMERA}, 100);
        }
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            drawer.openDrawer(nav);
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}