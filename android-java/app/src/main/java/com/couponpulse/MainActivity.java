package com.couponpulse;

import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.Button;
import android.widget.GridLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.Response;

public class MainActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        if (TokenStore.get(this) == null) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(48, 48, 48, 48);
        TextView title = new TextView(this);
        title.setText("CouponPulse Dashboard");
        title.setTextSize(22);
        layout.addView(title);

        GridLayout cards = new GridLayout(this);
        cards.setColumnCount(2);
        cards.setPadding(0, 32, 0, 32);
        cards.addView(statCard("Total", "0"));
        cards.addView(statCard("Active", "0"));
        cards.addView(statCard("Expiring Soon", "0"));
        cards.addView(statCard("Expired", "0"));
        layout.addView(cards);

        Button logout = new Button(this);
        logout.setText("Logout");
        logout.setOnClickListener(clicked -> logout());
        layout.addView(logout);
        Button coupons = new Button(this);
        coupons.setText("Manage Coupons");
        coupons.setOnClickListener(clicked ->
                startActivity(new Intent(this, CouponActivity.class)));
        layout.addView(coupons);
        setContentView(layout);
        loadStatistics(cards);
    }

    private TextView statCard(String label, String value) {
        TextView card = new TextView(this);
        card.setText(label + "\n" + value);
        card.setTextSize(16);
        card.setGravity(Gravity.CENTER);
        card.setPadding(32, 32, 32, 32);
        GridLayout.LayoutParams params = new GridLayout.LayoutParams();
        params.width = 0;
        params.columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f);
        params.setMargins(8, 8, 8, 8);
        card.setLayoutParams(params);
        card.setTag(label);
        return card;
    }

    private void loadStatistics(GridLayout cards) {
        ApiClient.authenticatedGet(
                "/api/coupons/dashboard",
                TokenStore.get(this),
                new Callback() {
                    @Override
                    public void onFailure(Call call, IOException error) {
                        runOnUiThread(() -> Toast.makeText(
                                MainActivity.this,
                                "Unable to load dashboard",
                                Toast.LENGTH_LONG
                        ).show());
                    }

                    @Override
                    public void onResponse(Call call, Response response) throws IOException {
                        String body = response.body().string();
                        response.close();
                        if (!response.isSuccessful()) {
                            return;
                        }
                        try {
                            JSONObject data = new JSONObject(body).getJSONObject("data");
                            updateCard(cards, "Total", data.optInt("total"));
                            updateCard(cards, "Active", data.optInt("active"));
                            updateCard(cards, "Expiring Soon", data.optInt("expiring_soon"));
                            updateCard(cards, "Expired", data.optInt("expired"));
                        } catch (JSONException error) {
                            runOnUiThread(() -> Toast.makeText(
                                    MainActivity.this,
                                    "Invalid dashboard response",
                                    Toast.LENGTH_LONG
                            ).show());
                        }
                    }
                }
        );
    }

    private void updateCard(GridLayout cards, String label, int value) {
        runOnUiThread(() -> {
            for (int i = 0; i < cards.getChildCount(); i++) {
                TextView card = (TextView) cards.getChildAt(i);
                if (label.equals(card.getTag())) {
                    card.setText(label + "\n" + value);
                    break;
                }
            }
        });
    }

    private void logout() {
        String token = TokenStore.get(this);
        ApiClient.authenticatedPost("/api/auth/logout", token, new okhttp3.Callback() {
            @Override
            public void onFailure(okhttp3.Call call, java.io.IOException error) {
                TokenStore.clear(MainActivity.this);
                startLogin();
            }

            @Override
            public void onResponse(okhttp3.Call call, okhttp3.Response response) {
                response.close();
                TokenStore.clear(MainActivity.this);
                startLogin();
            }
        });
    }

    private void startLogin() {
        runOnUiThread(() -> {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
        });
    }
}
