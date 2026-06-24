package com.example.practik.auth;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.practik.R;
import com.example.practik.network.SupabaseAuth;
import java.io.IOException;
import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.Response;

public class RegistrationActivity extends AppCompatActivity {
    private EditText nameIn, emailIn, passIn, confIn;
    private Button regBtn;
    private ProgressBar prog;
    private SupabaseAuth auth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_registration);
        auth = new SupabaseAuth();
        nameIn = findViewById(R.id.etDisplayName);
        emailIn = findViewById(R.id.etEmail);
        passIn = findViewById(R.id.etPassword);
        confIn = findViewById(R.id.etConfirmPassword);
        regBtn = findViewById(R.id.btnRegister);
        prog = findViewById(R.id.progressBar);
        Button back = findViewById(R.id.btnBackToLogin);
        back.setOnClickListener(v -> finish());
        regBtn.setOnClickListener(v -> register());
    }

    private void register() {
        String name = nameIn.getText().toString().trim();
        String email = emailIn.getText().toString().trim();
        String pass = passIn.getText().toString().trim();
        String conf = confIn.getText().toString().trim();
        if (name.isEmpty() || email.isEmpty() || pass.isEmpty() || conf.isEmpty()) {
            Toast.makeText(this, "Заполните все поля", Toast.LENGTH_SHORT).show();
            return;
        }
        if (name.length() < 3) {
            Toast.makeText(this, "Имя минимум 3 символа", Toast.LENGTH_SHORT).show();
            return;
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            Toast.makeText(this, "Неверный email", Toast.LENGTH_SHORT).show();
            return;
        }
        if (!pass.equals(conf)) {
            Toast.makeText(this, "Пароли не совпадают", Toast.LENGTH_SHORT).show();
            return;
        }
        if (pass.length() < 6) {
            Toast.makeText(this, "Пароль минимум 6 символов", Toast.LENGTH_SHORT).show();
            return;
        }
        loading(true);
        auth.register(email, pass, name, new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                runOnUiThread(() -> {
                    loading(false);
                    Toast.makeText(RegistrationActivity.this, "Ошибка сети", Toast.LENGTH_SHORT).show();
                });
            }

            @Override
            public void onResponse(Call call, Response res) throws IOException {
                runOnUiThread(() -> {
                    loading(false);
                    if (res.isSuccessful()) {
                        Toast.makeText(RegistrationActivity.this, "Регистрация успешна! Войдите в аккаунт.", Toast.LENGTH_LONG).show();
                        startActivity(new Intent(RegistrationActivity.this, LoginActivity.class));
                        finish();
                    } else {
                        Toast.makeText(RegistrationActivity.this, "Ошибка регистрации. Email может быть занят.", Toast.LENGTH_SHORT).show();
                    }
                });
            }
        });
    }

    private void loading(boolean show) {
        prog.setVisibility(show ? android.view.View.VISIBLE : android.view.View.GONE);
        regBtn.setEnabled(!show);
    }
}