package com.couponpulse;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.net.URLEncoder;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.Response;

public class CouponActivity extends androidx.appcompat.app.AppCompatActivity {
    private LinearLayout list;
    private EditText search;
    private EditText brand;
    private EditText category;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(32, 32, 32, 32);

        search = new EditText(this);
        search.setHint("Search title or code");
        brand = new EditText(this);
        brand.setHint("Brand");
        category = new EditText(this);
        category.setHint("Category");
        root.addView(search);
        root.addView(brand);
        root.addView(category);

        Button apply = new Button(this);
        apply.setText("Search");
        apply.setOnClickListener(view -> loadCoupons());
        root.addView(apply);

        Button add = new Button(this);
        add.setText("Add Coupon");
        add.setOnClickListener(view ->
                startActivity(new Intent(this, CouponFormActivity.class)));
        root.addView(add);

        ScrollView scroll = new ScrollView(this);
        list = new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(list);
        root.addView(scroll);
        setContentView(root);
        loadCoupons();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadCoupons();
    }

    private void loadCoupons() {
        String query;
        try {
            query = "?search=" + URLEncoder.encode(search.getText().toString(), "UTF-8")
                    + "&brand=" + URLEncoder.encode(brand.getText().toString(), "UTF-8")
                    + "&category=" + URLEncoder.encode(category.getText().toString(), "UTF-8");
        } catch (Exception error) {
            query = "";
        }
        ApiClient.authenticatedGet(
                "/api/coupons" + query,
                TokenStore.get(this),
                new CouponListCallback()
        );
    }

    private class CouponListCallback implements Callback {
        @Override
        public void onFailure(Call call, IOException error) {
            runOnUiThread(() -> Toast.makeText(
                    CouponActivity.this, "Unable to load coupons", Toast.LENGTH_LONG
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
                JSONArray coupons = new JSONObject(body).getJSONArray("data");
                runOnUiThread(() -> render(coupons));
            } catch (JSONException error) {
                runOnUiThread(() -> Toast.makeText(
                        CouponActivity.this, "Invalid coupon response", Toast.LENGTH_LONG
                ).show());
            }
        }
    }

    private void render(JSONArray coupons) {
        list.removeAllViews();
        for (int i = 0; i < coupons.length(); i++) {
            try {
                JSONObject coupon = coupons.getJSONObject(i);
                LinearLayout row = new LinearLayout(this);
                row.setOrientation(LinearLayout.VERTICAL);
                row.setPadding(16, 16, 16, 16);
                int id = coupon.getInt("id");
                TextView details = new TextView(this);
                int countdown = coupon.optInt("days_until_expiry");
                details.setText(coupon.getString("title") + "\n"
                        + coupon.getString("code") + " - " + coupon.getString("expiry_date")
                        + "\n" + countdown + " days");
                row.addView(details);

                Button edit = new Button(this);
                edit.setText("Edit");
                edit.setOnClickListener(view -> openForm(id));
                row.addView(edit);
                Button delete = new Button(this);
                delete.setText("Delete");
                delete.setOnClickListener(view -> deleteCoupon(id));
                row.addView(delete);
                Button use = new Button(this);
                use.setText("Mark Used");
                use.setOnClickListener(view -> markUsed(id));
                row.addView(use);
                Button favorite = new Button(this);
                favorite.setText("Favorite");
                favorite.setOnClickListener(view -> setFavorite(id, true));
                row.addView(favorite);
                Button copy = new Button(this);
                copy.setText("Copy Code");
                copy.setOnClickListener(view -> copyCode(coupon.optString("code")));
                row.addView(copy);
                list.addView(row);
            } catch (JSONException ignored) {
            }
        }
    }

    private void openForm(int id) {
        Intent intent = new Intent(this, CouponFormActivity.class);
        intent.putExtra("coupon_id", id);
        startActivity(intent);
    }

    private void deleteCoupon(int id) {
        ApiClient.authenticatedJson("DELETE", "/api/coupons/" + id,
                TokenStore.get(this), null, new SimpleCallback("Deleted", true));
    }

    private void markUsed(int id) {
        ApiClient.authenticatedJson("POST", "/api/coupons/" + id + "/use",
                TokenStore.get(this), new JSONObject(), new SimpleCallback("Marked used", true));
    }

    private void setFavorite(int id, boolean favorite) {
        try {
            JSONObject payload = new JSONObject().put("is_favorite", favorite);
            ApiClient.authenticatedJson("PUT", "/api/coupons/" + id + "/favorite",
                    TokenStore.get(this), payload, new SimpleCallback("Favorite updated", false));
        } catch (JSONException ignored) {
        }
    }

    private void copyCode(String code) {
        ClipboardManager clipboard = (ClipboardManager) getSystemService(CLIPBOARD_SERVICE);
        clipboard.setPrimaryClip(ClipData.newPlainText("Coupon code", code));
        Toast.makeText(this, "Coupon code copied", Toast.LENGTH_SHORT).show();
    }

    private class SimpleCallback implements Callback {
        private final String message;
        private final boolean reload;

        SimpleCallback(String message, boolean reload) {
            this.message = message;
            this.reload = reload;
        }

        @Override
        public void onFailure(Call call, IOException error) {
            runOnUiThread(() -> Toast.makeText(CouponActivity.this,
                    "Request failed", Toast.LENGTH_LONG).show());
        }

        @Override
        public void onResponse(Call call, Response response) throws IOException {
            response.close();
            runOnUiThread(() -> {
                Toast.makeText(CouponActivity.this, message, Toast.LENGTH_SHORT).show();
                if (reload) loadCoupons();
            });
        }
    }
}
