package com.example.practik.network;

import android.os.Handler;
import android.os.Looper;
import com.example.practik.models.Product;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class SupabaseApi {
    private final String URL = SupabaseAuth.SUPABASE_URL + "/rest/v1/products";
    private final String CAT_URL = SupabaseAuth.SUPABASE_URL + "/rest/v1/categories";
    private final String KEY = SupabaseAuth.SUPABASE_KEY;

    private final OkHttpClient client = new OkHttpClient();
    private final ExecutorService exec = Executors.newSingleThreadExecutor();
    private final Handler handler = new Handler(Looper.getMainLooper());

    public interface ProductsCallback {
        void onSuccess(List<Product> products);
        void onError(String error);
    }

    public interface SimpleCallback {
        void onSuccess();
        void onError(String error);
    }

    public void getProducts(ProductsCallback cb) {
        exec.execute(() -> {
            java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", java.util.Locale.US);
            sdf.setTimeZone(java.util.TimeZone.getTimeZone("UTC"));
            String ts = sdf.format(new java.util.Date(System.currentTimeMillis() - 24 * 60 * 60 * 1000));
            String filter = "or=(status.eq.active,status.eq.expiring,and(status.eq.written_off,written_off_at.gt." + ts + "))";
            String finalUrl = URL + "?select=*&" + filter;
            Request req = new Request.Builder()
                    .url(finalUrl)
                    .addHeader("apikey", KEY)
                    .addHeader("Authorization", "Bearer " + KEY)
                    .build();
            try (Response res = client.newCall(req).execute()) {
                if (res.isSuccessful() && res.body() != null) {
                    List<Product> list = parse(res.body().string());
                    handler.post(() -> cb.onSuccess(list));
                } else {
                    handler.post(() -> cb.onError("Ошибка: " + res.code()));
                }
            } catch (IOException e) {
                handler.post(() -> cb.onError("Ошибка сети"));
            }
        });
    }

    public void updateStatus(int id, String status, String token, String userId, SimpleCallback cb) {
        exec.execute(() -> {
            try {
                JSONObject json = new JSONObject();
                json.put("status", status);
                if ("written_off".equals(status)) {
                    json.put("count", 0);
                }
                RequestBody body = RequestBody.create(MediaType.parse("application/json"), json.toString());
                Request req = new Request.Builder()
                        .url(URL + "?id=eq." + id)
                        .addHeader("apikey", KEY)
                        .addHeader("Authorization", "Bearer " + token)
                        .addHeader("Content-Type", "application/json")
                        .patch(body)
                        .build();
                try (Response res = client.newCall(req).execute()) {
                    if (res.isSuccessful()) {
                        handler.post(cb::onSuccess);
                    } else {
                        String err = res.body() != null ? res.body().string() : "Код: " + res.code();
                        handler.post(() -> cb.onError(err));
                    }
                }
            } catch (Exception e) {
                handler.post(() -> cb.onError(e.getMessage()));
            }
        });
    }

    private Long getCatId(String name, String token) {
        try {
            String url = CAT_URL + "?name=eq." + name + "&select=id";
            Request req = new Request.Builder()
                    .url(url)
                    .addHeader("apikey", KEY)
                    .addHeader("Authorization", "Bearer " + token)
                    .get()
                    .build();
            try (Response res = client.newCall(req).execute()) {
                if (res.isSuccessful() && res.body() != null) {
                    JSONArray arr = new JSONArray(res.body().string());
                    if (arr.length() > 0) {
                        return arr.getJSONObject(0).getLong("id");
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public void deleteUser(String targetId, String token, SimpleCallback cb) {
        exec.execute(() -> {
            try {
                JSONObject json = new JSONObject();
                json.put("target_user_id", targetId);
                RequestBody body = RequestBody.create(MediaType.parse("application/json"), json.toString());
                Request req = new Request.Builder()
                        .url(SupabaseAuth.SUPABASE_URL + "/rest/v1/rpc/admin_delete_user")
                        .addHeader("apikey", KEY)
                        .addHeader("Authorization", "Bearer " + token)
                        .post(body)
                        .build();
                try (Response res = client.newCall(req).execute()) {
                    if (res.isSuccessful()) {
                        handler.post(cb::onSuccess);
                    } else {
                        String err = res.body() != null ? res.body().string() : "Код: " + res.code();
                        handler.post(() -> cb.onError(err));
                    }
                }
            } catch (Exception e) {
                handler.post(() -> cb.onError(e.getMessage()));
            }
        });
    }

    public void addProduct(Product p, String token, String userId, SimpleCallback cb) {
        exec.execute(() -> {
            try {
                Long catId = getCatId(p.getCategory(), token);
                if (catId == null) {
                    catId = 8L;
                }
                JSONObject json = new JSONObject();
                json.put("barcode", p.getBarcode());
                json.put("name", p.getName());
                json.put("category_id", catId);
                json.put("production_date", p.getProductionDate());
                json.put("expire_date", p.getExpireDate());
                json.put("status", p.getStatus());
                json.put("count", p.getQuantity());
                json.put("price", p.getPrice());
                RequestBody body = RequestBody.create(MediaType.parse("application/json"), json.toString());
                Request req = new Request.Builder()
                        .url(URL)
                        .addHeader("apikey", KEY)
                        .addHeader("Authorization", "Bearer " + token)
                        .addHeader("Content-Type", "application/json")
                        .post(body)
                        .build();
                try (Response res = client.newCall(req).execute()) {
                    if (res.isSuccessful()) {
                        handler.post(cb::onSuccess);
                    } else {
                        String err = res.body() != null ? res.body().string() : "Код: " + res.code();
                        handler.post(() -> cb.onError(err));
                    }
                }
            } catch (Exception e) {
                handler.post(() -> cb.onError(e.getMessage()));
            }
        });
    }

    private List<Product> parse(String data) {
        List<Product> list = new ArrayList<>();
        try {
            JSONArray arr = new JSONArray(data);
            for (int i = 0; i < arr.length(); i++) {
                JSONObject obj = arr.getJSONObject(i);
                Product p = new Product();
                p.setId(obj.getInt("id"));
                p.setBarcode(obj.optString("barcode", ""));
                p.setName(obj.getString("name"));
                p.setCategory(obj.optString("category", "Другое"));
                p.setExpireDate(obj.getString("expire_date"));
                p.setStatus(obj.getString("status"));
                p.setQuantity(obj.optInt("count", 1));
                p.setProductionDate(obj.optString("production_date", ""));
                p.setPrice(obj.optDouble("price", 0));
                list.add(p);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }
}