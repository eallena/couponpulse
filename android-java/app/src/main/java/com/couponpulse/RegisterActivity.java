package com.couponpulse;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

public class RegisterActivity extends AuthActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(48, 48, 48, 48);

        TextView title = new TextView(this);
        title.setText("Create CouponPulse Account");
        title.setTextSize(22);
        layout.addView(title);

        EditText email = new EditText(this);
        email.setHint("Email");
        layout.addView(email);
        EditText password = new EditText(this);
        password.setHint("Password");
        password.setInputType(android.text.InputType.TYPE_CLASS_TEXT
                | android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD);
        layout.addView(password);

        Button register = new Button(this);
        register.setText("Register");
        register.setOnClickListener(view -> requestAuth(
                "/api/auth/register",
                email.getText().toString().trim(),
                password.getText().toString(),
                false
        ));
        layout.addView(register);
        setContentView(layout);
    }
}
