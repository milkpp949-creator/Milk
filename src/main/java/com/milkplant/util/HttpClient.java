package com.milkplant.util;

import com.google.gson.Gson;
import okhttp3.*;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

public class HttpClient {

    private static final OkHttpClient CLIENT = new OkHttpClient.Builder()
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .build();

    public static final Gson GSON = new Gson();
    public static final MediaType JSON_MEDIA = MediaType.get("application/json; charset=utf-8");

    private static String accessToken = null;

    public static void setAccessToken(String token) {
        accessToken = token;
    }

    public static String getAccessToken() {
        return accessToken;
    }

    public static void clearToken() {
        accessToken = null;
    }

    public static boolean isLoggedIn() {
        return accessToken != null;
    }

    public static String get(String path, String query) throws IOException {
        String url = SupabaseConfig.REST_URL + "/" + path + (query != null ? "?" + query : "");
        Request request = new Request.Builder()
                .url(url)
                .get()
                .addHeader("apikey", SupabaseConfig.SUPABASE_ANON_KEY)
                .addHeader("Authorization", "Bearer " + getBearer())
                .addHeader("Accept", "application/json")
                .build();
        return execute(request);
    }

    public static String post(String path, String jsonBody) throws IOException {
        RequestBody body = RequestBody.create(jsonBody, JSON_MEDIA);
        Request request = new Request.Builder()
                .url(SupabaseConfig.REST_URL + "/" + path)
                .post(body)
                .addHeader("apikey", SupabaseConfig.SUPABASE_ANON_KEY)
                .addHeader("Authorization", "Bearer " + getBearer())
                .addHeader("Content-Type", "application/json")
                .addHeader("Prefer", "return=representation")
                .build();
        return execute(request);
    }

    public static String patch(String path, String query, String jsonBody) throws IOException {
        RequestBody body = RequestBody.create(jsonBody, JSON_MEDIA);
        String url = SupabaseConfig.REST_URL + "/" + path + (query != null ? "?" + query : "");
        Request request = new Request.Builder()
                .url(url)
                .patch(body)
                .addHeader("apikey", SupabaseConfig.SUPABASE_ANON_KEY)
                .addHeader("Authorization", "Bearer " + getBearer())
                .addHeader("Content-Type", "application/json")
                .addHeader("Prefer", "return=representation")
                .build();
        return execute(request);
    }

    public static String delete(String path, String query) throws IOException {
        String url = SupabaseConfig.REST_URL + "/" + path + (query != null ? "?" + query : "");
        Request request = new Request.Builder()
                .url(url)
                .delete()
                .addHeader("apikey", SupabaseConfig.SUPABASE_ANON_KEY)
                .addHeader("Authorization", "Bearer " + getBearer())
                .build();
        return execute(request);
    }

    public static String authPost(String path, String jsonBody) throws IOException {
        RequestBody body = RequestBody.create(jsonBody, JSON_MEDIA);
        Request request = new Request.Builder()
                .url(SupabaseConfig.AUTH_URL + "/" + path)
                .post(body)
                .addHeader("apikey", SupabaseConfig.SUPABASE_ANON_KEY)
                .addHeader("Content-Type", "application/json")
                .build();
        return execute(request);
    }

    private static String execute(Request request) throws IOException {
        try (Response response = CLIENT.newCall(request).execute()) {
            String responseBody = response.body() != null ? response.body().string() : "";
            if (!response.isSuccessful()) {
                throw new IOException("HTTP " + response.code() + ": " + responseBody);
            }
            return responseBody;
        }
    }

    private static String getBearer() {
        return accessToken != null ? accessToken : SupabaseConfig.SUPABASE_ANON_KEY;
    }
}
