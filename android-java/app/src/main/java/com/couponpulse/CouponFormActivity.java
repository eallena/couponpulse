package com.couponpulse;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Toast;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.Response;

public class CouponFormActivity extends androidx.appcompat.app.AppCompatActivity {
    private int couponId;
    private EditText title;
    private EditText brand;
    private EditText code;
    private EditText discount;
    private EditText minimumPurchase;
    private EditText expiryDate;
    private EditText description;
    private EditText terms;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        couponId = getIntent().getIntExtra("coupon_id", 0);
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(32, 32, 32, 32);
        title = addField(layout, "Title");
        brand = addField(layout, "Brand");
        code = addField(layout, "Code");
        discount = addField(layout, "Discount");
        minimumPurchase = addField(layout, "Minimum Purchase");
        expiryDate = addField(layout, "Expiry Date (YYYY-MM-DD)");
        description = addField(layout, "Description");
        terms = addField(layout, "Terms");
        Button save = new Button(this);
        save.setText("Save");
        save.setOnClickListener(view -> saveCoupon());
        layout.addView(save);
        setContentView(layout);
        if (couponId > 0) loadCoupon();
    }

    private EditText addField(LinearLayout layout, String hint) {
        EditText field = new EditText(this);
        field.setHint(hint);
        layout.addView(field);
        return field;
    }

    private void loadCoupon() {
        ApiClient.authenticatedGet(
                "/api/coupons/" + couponId,
                TokenStore.get(this),
                new Callback() {
                    @Override
                    public void onFailure(Call call, IOException error) {
                    }

                    @Override
                    public void onResponse(Call call, Response response) throws IOException {
                        String body = response.body().string();
                        response.close();
                        try {
                            JSONObject coupon = new JSONObject(body).getJSONObject("data");
                            runOnUiThread(() -> populate(coupon));
                        } catch (JSONException ignored) {
                        }
                    }
                }
        );
    }

    private void populate(JSONObject coupon) {
        title.setText(coupon.optString("title"));
        brand.setText(coupon.optString("brand"));
        code.setText(coupon.optString("code"));
        discount.setText(String.valueOf(coupon.optDouble("discount")));
        minimumPurchase.setText(String.valueOf(coupon.optDouble("minimum_purchase")));
        expiryDate.setText(coupon.optString("expiry_date"));
        description.setText(coupon.optString("description"));
        terms.setText(coupon.optString("terms"));
    }

    private void saveCoupon() {
        try {
            JSONObject payload = new JSONObject();
            payload.put("title", title.getText().toString().trim());
            payload.put("brand", brand.getText().toString().trim());
            payload.put("code", code.getText().toString().trim());
            payload.put("discount", Double.parseDouble(discount.getText().toString()));
            payload.put("minimum_purchase",
                    Double.parseDouble(minimumPurchase.getText().toString()));
            payload.put("expiry_date", expiryDate.getText().toString().trim());
            payload.put("description", description.getText().toString().trim());
            payload.put("terms", terms.getText().toString().trim());
            String method = couponId > 0 ? "PUT" : "POST";
            String path = couponId > 0 ? "/api/coupons/" + couponId : "/api/coupons";
            ApiClient.authenticatedJson(method, path, TokenStore.get(this), payload,
                    new Callback() {
                        @Override
                        public void onFailure(Call call, IOException error) {
                            runOnUiThread(() -> Toast.makeText(
                                    CouponFormActivity.this,
                                    "Unable to save coupon",
                                    Toast.LENGTH_LONG
                            ).show());
                        }

                        @Override
                        public void onResponse(Call call, Response response) throws IOException {
                            boolean successful = response.isSuccessful();
                            response.close();
                            runOnUiThread(() -> {
                                if (successful) finish();
                                else Toast.makeText(CouponFormActivity.this,
                                        "Unable to save coupon", Toast.LENGTH_LONG).show();
                            });
                        }
                    });
        } catch (NumberFormatException | JSONException error) {
            Toast.makeText(this, "Enter valid coupon values", Toast.LENGTH_LONG).show();
        }
    }
}
