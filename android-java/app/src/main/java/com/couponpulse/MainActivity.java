package com.couponpulse;

import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.Button;
import android.widget.GridLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import org.json.JSONObject;

public class MainActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(48, 48, 48, 48);
        TextView title = new TextView(this);
        title.setText("CouponPulse Dashboard - Demo");
        title.setTextSize(22);
        layout.addView(title);

        GridLayout cards = new GridLayout(this);
        cards.setColumnCount(2);
        cards.setPadding(0, 32, 0, 32);
        JSONObject stats = DemoStore.statistics(this);
        cards.addView(statCard("Total", String.valueOf(stats.optInt("total"))));
        cards.addView(statCard("Active", String.valueOf(stats.optInt("active"))));
        cards.addView(statCard("Expiring Soon", String.valueOf(stats.optInt("expiring_soon"))));
        cards.addView(statCard("Expired", String.valueOf(stats.optInt("expired"))));
        layout.addView(cards);

        TextView notice = new TextView(this);
        notice.setText("Offline demo mode - no server required");
        layout.addView(notice);
        Button coupons = new Button(this);
        coupons.setText("Manage Coupons");
        coupons.setOnClickListener(clicked ->
                startActivity(new Intent(this, CouponActivity.class)));
        layout.addView(coupons);
        setContentView(layout);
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

}
