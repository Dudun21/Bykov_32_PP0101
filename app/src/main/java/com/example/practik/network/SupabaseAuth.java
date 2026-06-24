package com.example.practik.network;

import org.json.JSONObject;
import java.util.concurrent.TimeUnit;
import okhttp3.Callback;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;

public class SupabaseAuth {
    public static final String SUPABASE_URL = "https://cfruhzxefothhmdecwoi.supabase.co";
    public static final String SUPABASE_KEY = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6ImNmcnVoenhlZm90aGhtZGVjd29pIiwicm9sZSI6ImFub24iLCJpYXQiOjE3ODEwOTQzNTEsImV4cCI6MjA5NjY3MDM1MX0.5V0mnekvQcB0qBpdvtVGuo6nISTBhsozh7-7fjNVdCI";

    private final OkHttpClient client = new OkHttpClient.Builder()
            .connectTimeout(30, TimeUnit.SECONDS)
            .build();

    public void register(String email, String pass, String name, Callback cb) {
        try {
            JSONObject json = new JSONObject();
            json.put("email", email);
            json.put("password", pass);
            json.put("data", new JSONObject().put("name", name));
            RequestBody body = RequestBody.create(MediaType.parse("application/json"), json.toString());
            Request req = new Request.Builder()
                    .url(SUPABASE_URL + "/auth/v1/signup")
                    .addHeader("apikey", SUPABASE_KEY)
                    .post(body)
                    .build();
            client.newCall(req).enqueue(cb);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void login(String email, String pass, Callback cb) {
        try {
            JSONObject json = new JSONObject();
            json.put("email", email);
            json.put("password", pass);
            RequestBody body = RequestBody.create(MediaType.parse("application/json"), json.toString());
            Request req = new Request.Builder()
                    .url(SUPABASE_URL + "/auth/v1/token?grant_type=password")
                    .addHeader("apikey", SUPABASE_KEY)
                    .post(body)
                    .build();
            client.newCall(req).enqueue(cb);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void getProfile(String userId, String token, Callback cb) {
        Request req = new Request.Builder()
                .url(SUPABASE_URL + "/rest/v1/users?id=eq." + userId)
                .addHeader("apikey", SUPABASE_KEY)
                .addHeader("Authorization", "Bearer " + token)
                .get()
                .build();
        client.newCall(req).enqueue(cb);
    }

    public void logout(String token, Callback cb) {
        Request req = new Request.Builder()
                .url(SUPABASE_URL + "/auth/v1/logout")
                .addHeader("apikey", SUPABASE_KEY)
                .addHeader("Authorization", "Bearer " + token)
                .post(RequestBody.create(null, new byte[0]))
                .build();
        client.newCall(req).enqueue(cb);
    }
}