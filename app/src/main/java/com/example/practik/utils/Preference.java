package com.example.practik.utils;

import android.content.Context;
import android.content.SharedPreferences;
import com.example.practik.models.User;

public class Preference {
    private SharedPreferences prefs;

    public Preference(Context ctx) {
        prefs = ctx.getSharedPreferences("app_prefs", Context.MODE_PRIVATE);
    }

    public void saveUser(User u) {
        prefs.edit()
                .putString("user_id", u.getId())
                .putString("user_email", u.getEmail())
                .putString("user_name", u.getName())
                .putString("user_role", u.getRole())
                .putString("user_token", u.getToken())
                .putBoolean("is_login", true)
                .apply();
    }

    public User getUser() {
        if (!isLogin()) return null;
        User u = new User();
        u.setId(prefs.getString("user_id", ""));
        u.setEmail(prefs.getString("user_email", ""));
        u.setName(prefs.getString("user_name", ""));
        u.setRole(prefs.getString("user_role", "User"));
        u.setToken(prefs.getString("user_token", ""));
        return u;
    }

    public String getToken() {
        return prefs.getString("user_token", null);
    }

    public boolean isLogin() {
        return prefs.getBoolean("is_login", false);
    }

    public void clear() {
        prefs.edit().clear().apply();
    }
}