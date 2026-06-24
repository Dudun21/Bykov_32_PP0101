package com.example.practik.activities;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AlertDialog;
import com.example.practik.R;
import com.example.practik.adapters.UserAdapter;
import com.example.practik.models.User;
import com.example.practik.network.SupabaseApi;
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

public class UserActivity extends AppCompatActivity {
    private ListView lv;
    private List<User> users;
    private UserAdapter adap;
    private Preference pref;
    private EditText search;
    private OkHttpClient client = new OkHttpClient();
    private String myId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user);
        ImageView back = findViewById(R.id.ivBack);
        back.setOnClickListener(v -> finish());
        pref = new Preference(this);
        User me = pref.getUser();
        if (me != null) {
            myId = me.getId();
        }
        lv = findViewById(R.id.listViewUsers);
        search = findViewById(R.id.etSearch);
        users = new ArrayList<>();
        adap = new UserAdapter(this, users);
        lv.setAdapter(adap);
        load();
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
        lv.setOnItemClickListener((parent, view, position, id) -> {
            User u = adap.getItem(position);
            if (u == null) return;
            if ("Admin".equals(u.getRole())) {
                Toast.makeText(this, "Нельзя изменять Администратора", Toast.LENGTH_SHORT).show();
                return;
            }
            String[] opts = {"Изменить роль", "Удалить пользователя"};
            new AlertDialog.Builder(this)
                    .setTitle("Управление: " + u.getDisplayName())
                    .setItems(opts, (dialog, which) -> {
                        if (which == 0) {
                            showRoleDialog(u);
                        } else if (which == 1) {
                            showDeleteDialog(u);
                        }
                    })
                    .show();
        });
    }

    private void showRoleDialog(User u) {
        String[] roles = {"User", "Manager"};
        int checked = "Manager".equals(u.getRole()) ? 1 : 0;
        new AlertDialog.Builder(this)
                .setTitle("Роль для " + u.getDisplayName())
                .setSingleChoiceItems(roles, checked, (dialog, which) -> {
                    String newRole = roles[which];
                    dialog.dismiss();
                    changeRole(u.getId(), newRole);
                })
                .setNegativeButton("Отмена", null)
                .show();
    }

    private void filter(String q) {
        if (q.isEmpty()) {
            adap = new UserAdapter(this, users);
            lv.setAdapter(adap);
            return;
        }

        List<User> filtered = new ArrayList<>();
        for (User u : users) {
            String name = u.getDisplayName() != null ? u.getDisplayName().toLowerCase() : "";
            String email = u.getEmail() != null ? u.getEmail().toLowerCase() : "";
            if (name.contains(q) || email.contains(q)) {
                filtered.add(u);
            }
        }
        adap = new UserAdapter(this, filtered);
        lv.setAdapter(adap);
    }

    private void load() {
        String token = pref.getToken();
        if (token == null) {
            Toast.makeText(this, "Токен не найден", Toast.LENGTH_SHORT).show();
            return;
        }
        Request req = new Request.Builder()
                .url(SupabaseAuth.SUPABASE_URL + "/rest/v1/users?select=*")
                .addHeader("apikey", SupabaseAuth.SUPABASE_KEY)
                .addHeader("Authorization", "Bearer " + token)
                .build();
        client.newCall(req).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {}

            @Override
            public void onResponse(Call call, Response res) throws IOException {
                if (res.isSuccessful() && res.body() != null) {
                    try {
                        JSONArray arr = new JSONArray(res.body().string());
                        users.clear();
                        for (int i = 0; i < arr.length(); i++) {
                            JSONObject obj = arr.getJSONObject(i);
                            String id = obj.getString("id");
                            if (id.equals(myId)) continue;
                            String name = obj.getString("name");
                            String email = obj.getString("email");
                            String role = obj.getString("role");
                            users.add(new User(id, email, name, role));
                        }

                        runOnUiThread(() -> {
                            adap = new UserAdapter(UserActivity.this, users);
                            lv.setAdapter(adap);
                            if (users.isEmpty()) {
                                Toast.makeText(UserActivity.this, "Нет других пользователей", Toast.LENGTH_SHORT).show();
                            }
                        });
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            }
        });
    }

    private void changeRole(String userId, String newRole) {
        String token = pref.getToken();
        if (token == null) {
            Toast.makeText(this, "Токен не найден", Toast.LENGTH_SHORT).show();
            return;
        }
        try {
            JSONObject json = new JSONObject();
            json.put("role", newRole);
            RequestBody body = RequestBody.create(MediaType.parse("application/json"), json.toString());
            Request req = new Request.Builder()
                    .url(SupabaseAuth.SUPABASE_URL + "/rest/v1/users?id=eq." + userId)
                    .addHeader("apikey", SupabaseAuth.SUPABASE_KEY)
                    .addHeader("Authorization", "Bearer " + token)
                    .addHeader("Content-Type", "application/json")
                    .patch(body)
                    .build();
            client.newCall(req).enqueue(new Callback() {
                @Override
                public void onFailure(Call call, IOException e) {}

                @Override
                public void onResponse(Call call, Response res) {
                    runOnUiThread(() -> {
                        if (res.isSuccessful()) {
                            Toast.makeText(UserActivity.this, "Роль изменена на " + newRole, Toast.LENGTH_SHORT).show();
                            load();
                        }
                    });
                }
            });
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void showDeleteDialog(User u) {
        new AlertDialog.Builder(this)
                .setTitle("Удалить")
                .setMessage("Удалить " + u.getDisplayName() + "?")
                .setPositiveButton("Да", (dialog, which) -> deleteUser(u.getId()))
                .setNegativeButton("Нет", null)
                .show();
    }

    private void deleteUser(String userId) {
        String token = pref.getToken();
        if (token == null) {
            Toast.makeText(this, "Токен не найден", Toast.LENGTH_SHORT).show();
            return;
        }

        SupabaseApi api = new SupabaseApi();
        api.deleteUser(userId, token, new SupabaseApi.SimpleCallback() {
            @Override
            public void onSuccess() {
                runOnUiThread(() -> {
                    Toast.makeText(UserActivity.this, "Пользователь удален", Toast.LENGTH_SHORT).show();
                    load();
                });
            }

            @Override
            public void onError(String error) {}
        });
    }
}