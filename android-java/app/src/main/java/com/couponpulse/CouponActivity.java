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

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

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
        JSONArray coupons = DemoStore.filtered(
                this,
                search.getText().toString(),
                brand.getText().toString(),
                category.getText().toString()
        );
        render(coupons);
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
                long countdown = ChronoUnit.DAYS.between(
                        LocalDate.now(),
                        LocalDate.parse(coupon.optString("expiry_date"))
                );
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
        DemoStore.delete(this, id);
        loadCoupons();
        Toast.makeText(this, "Deleted", Toast.LENGTH_SHORT).show();
    }

    private void markUsed(int id) {
        DemoStore.markUsed(this, id);
        loadCoupons();
        Toast.makeText(this, "Marked used", Toast.LENGTH_SHORT).show();
    }

    private void setFavorite(int id, boolean favorite) {
        DemoStore.favorite(this, id, favorite);
        Toast.makeText(this, "Favorite updated", Toast.LENGTH_SHORT).show();
    }

    private void copyCode(String code) {
        ClipboardManager clipboard = (ClipboardManager) getSystemService(CLIPBOARD_SERVICE);
        clipboard.setPrimaryClip(ClipData.newPlainText("Coupon code", code));
        Toast.makeText(this, "Coupon code copied", Toast.LENGTH_SHORT).show();
    }

}
