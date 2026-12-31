package com.couponpulse;

import android.os.Handler;
import android.os.Looper;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.Response;

abstract class AuthActivity extends AppCompatActivity {
    protected final Handler handler = new Handler(Looper.getMainLooper());

    protected void requestAuth(String path, String email, String password, boolean login) {
        try {
            JSONObject payload = new JSONObject();
            payload.put("email", email);
            payload.put("password", password);
            ApiClient.post(path, payload, new Callback() {
                @Override
                public void onFailure(Call call, IOException error) {
                    showMessage("Unable to connect to the server");
                }

                @Override
                public void onResponse(Call call, Response response) throws IOException {
                    String body = response.body().string();
                    if (!response.isSuccessful()) {
                        showMessage(errorMessage(body));
                        return;
                    }
                    if (login) {
                        try {
                            JSONObject json = new JSONObject(body);
                            TokenStore.save(AuthActivity.this, json.getJSONObject("data").getString("token"));
                            handler.post(AuthActivity.this::finish);
                        } catch (JSONException error) {
                            showMessage("Invalid server response");
                        }
                    } else {
                        handler.post(AuthActivity.this::finish);
                    }
                }
            });
        } catch (JSONException error) {
            showMessage("Invalid request");
        }
    }

    protected void showMessage(String message) {
        handler.post(() -> Toast.makeText(this, message, Toast.LENGTH_LONG).show());
    }

    private String errorMessage(String body) {
        try {
            return new JSONObject(body).optString("error", "Authentication failed");
        } catch (JSONException error) {
            return "Authentication failed";
        }
    }
}
