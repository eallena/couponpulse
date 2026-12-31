package com.couponpulse;

import org.json.JSONObject;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

import okhttp3.Callback;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public final class ApiClient {
    private static final MediaType JSON = MediaType.get("application/json; charset=utf-8");
    private static final OkHttpClient CLIENT = new OkHttpClient.Builder()
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(10, TimeUnit.SECONDS)
            .build();

    private ApiClient() {
    }

    public static void post(String path, JSONObject payload, Callback callback) {
        RequestBody body = RequestBody.create(payload.toString(), JSON);
        Request request = new Request.Builder()
                .url(Config.API_URL + path)
                .post(body)
                .build();
        CLIENT.newCall(request).enqueue(callback);
    }

    public static void authenticatedPost(String path, String token, Callback callback) {
        Request request = new Request.Builder()
                .url(Config.API_URL + path)
                .addHeader("Authorization", "Bearer " + token)
                .post(RequestBody.create(new byte[0], null))
                .build();
        CLIENT.newCall(request).enqueue(callback);
    }

    public static void authenticatedGet(String path, String token, Callback callback) {
        Request request = new Request.Builder()
                .url(Config.API_URL + path)
                .addHeader("Authorization", "Bearer " + token)
                .get()
                .build();
        CLIENT.newCall(request).enqueue(callback);
    }

    public static void authenticatedJson(String method, String path, String token,
                                          JSONObject payload, Callback callback) {
        RequestBody body = payload == null
                ? RequestBody.create(new byte[0], null)
                : RequestBody.create(payload.toString(), JSON);
        Request request = new Request.Builder()
                .url(Config.API_URL + path)
                .addHeader("Authorization", "Bearer " + token)
                .method(method, body)
                .build();
        CLIENT.newCall(request).enqueue(callback);
    }
}
