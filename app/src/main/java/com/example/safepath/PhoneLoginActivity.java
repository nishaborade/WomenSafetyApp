package com.example.safepath;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class PhoneLoginActivity extends AppCompatActivity {

    private EditText phoneInput;
    private Button sendOtpBtn;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // ✅ CHECK LOGIN SESSION FIRST
        SharedPreferences loginPrefs =
                getSharedPreferences("LOGIN_PREFS", MODE_PRIVATE);

        boolean isLoggedIn = loginPrefs.getBoolean("is_logged_in", false);

        if (isLoggedIn) {
            String savedPhone = loginPrefs.getString("phone_number", null);

            Intent intent = new Intent(this, MainActivity.class);
            intent.putExtra("phone_number", savedPhone);
            startActivity(intent);
            finish();
            return;
        }

        setContentView(R.layout.activity_phone_login);

        phoneInput = findViewById(R.id.phoneInput);
        sendOtpBtn = findViewById(R.id.sendOtpBtn);

        sendOtpBtn.setOnClickListener(v -> validateAndProceed());
    }

    private void validateAndProceed() {

        String phone = phoneInput.getText().toString().trim();

        if (TextUtils.isEmpty(phone)) {
            phoneInput.setError("Phone number required");
            return;
        }

        // Remove +91 if entered
        if (phone.startsWith("+91")) {
            phone = phone.substring(3);
        }

        if (!phone.matches("\\d{10}")) {
            phoneInput.setError("Enter valid 10 digit number");
            return;
        }

        sendOtpBtn.setEnabled(false);

        String fullPhoneNumber = "+91" + phone;

        Toast.makeText(this, "Sending OTP...", Toast.LENGTH_SHORT).show();

        Intent intent = new Intent(this, OtpActivity.class);
        intent.putExtra("phone_number", fullPhoneNumber);
        startActivity(intent);

        sendOtpBtn.setEnabled(true);
    }
}