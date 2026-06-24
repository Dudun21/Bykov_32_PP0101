package com.example.practik.auth;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.practik.R;
import com.example.practik.activities.MainActivity;
import com.example.practik.models.User;
import com.example.practik.network.SupabaseAuth;
import com.example.practik.utils.Preference;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.IOException;
import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.Response;

public class LoginActivity extends AppCompatActivity {
    private EditText emailIn, passIn;
    private Button loginBtn, regBtn;
    private ProgressBar prog;
    private SupabaseAuth auth;
    private Preference pref;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        androidx.appcompat.app.AppCompatDelegate.setDefaultNightMode(androidx.appcompat.app.AppCompatDelegate.MODE_NIGHT_NO);
        super.onCreate(savedInstanceState);
        pref = new Preference(this);
        if (pref.isLogin()) {
            startActivity(new Intent(this, MainActivity.class));
            finish();
            return;
        }
        setContentView(R.layout.activity_login);
        auth = new SupabaseAuth();
        emailIn = findViewById(R.id.etEmail);
        passIn = findViewById(R.id.etPassword);
        loginBtn = findViewById(R.id.btnLogin);
        regBtn = findViewById(R.id.btnGoToRegister);
        prog = findViewById(R.id.progressBar);
        loginBtn.setOnClickListener(v -> login());
        regBtn.setOnClickListener(v -> startActivity(new Intent(this, RegistrationActivity.class)));
    }

    private void login() {
        String email = emailIn.getText().toString().trim();
        String pass = passIn.getText().toString().trim();
        if (email.isEmpty() || pass.isEmpty()) {
            Toast.makeText(this, "Заполните все поля", Toast.LENGTH_SHORT).show();
            return;
        }

        loading(true);

        auth.login(email, pass, new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                runOnUiThread(() -> {
                    loading(false);
                    Toast.makeText(LoginActivity.this, "Ошибка сети", Toast.LENGTH_SHORT).show();
                });
            }

            @Override
            public void onResponse(Call call, Response res) throws IOException {
                String body = res.body().string();
                if (!res.isSuccessful()) {
                    runOnUiThread(() -> {
                        loading(false);
                        Toast.makeText(LoginActivity.this, "Неверный email или пароль", Toast.LENGTH_SHORT).show();
                    });
                    return;
                }
                try {
                    JSONObject obj = new JSONObject(body);
                    String userId = obj.getJSONObject("user").getString("id");
                    String token = obj.getString("access_token");
                    String userEmail = obj.getJSONObject("user").getString("email");
                    loadProfile(userId, userEmail, token);
                } catch (Exception e) {
                    runOnUiThread(() -> {
                        loading(false);
                        Toast.makeText(LoginActivity.this, "Ошибка обработки данных", Toast.LENGTH_SHORT).show();
                    });
                }
            }
        });
    }

    private void loadProfile(String userId, String email, String token) {
        auth.getProfile(userId, token, new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                runOnUiThread(() -> {
                    loading(false);
                    Toast.makeText(LoginActivity.this, "Ошибка загрузки профиля", Toast.LENGTH_SHORT).show();
                });
            }

            @Override
            public void onResponse(Call call, Response res) throws IOException {
                if (res.isSuccessful() && res.body() != null) {
                    try {
                        JSONArray arr = new JSONArray(res.body().string());
                        if (arr.length() > 0) {
                            JSONObject profile = arr.getJSONObject(0);
                            String name = profile.optString("name", email.split("@")[0]);
                            String role = profile.optString("role", "User");
                            User u = new User(userId, email, name, role, token);
                            pref.saveUser(u);
                            runOnUiThread(() -> {
                                loading(false);
                                Toast.makeText(LoginActivity.this, "Добро пожаловать, " + name, Toast.LENGTH_SHORT).show();
                                startActivity(new Intent(LoginActivity.this, MainActivity.class));
                                finish();
                            });
                            return;
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
                runOnUiThread(() -> {
                    loading(false);
                    Toast.makeText(LoginActivity.this, "Ошибка получения роли", Toast.LENGTH_SHORT).show();
                });
            }
        });
    }

    private void loading(boolean show) {
        prog.setVisibility(show ? View.VISIBLE : View.GONE);
        loginBtn.setEnabled(!show);
        regBtn.setEnabled(!show);
    }
}