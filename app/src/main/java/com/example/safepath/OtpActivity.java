package com.example.safepath;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;

public class OtpActivity extends AppCompatActivity {

    EditText otpInput;
    Button verifyOtpBtn;
    TextView otpInfo;

    String phoneNumber;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_otp);

        // ✅ Safe back arrow setup
        ActionBar actionBar = getSupportActionBar();
        if (actionBar != null) {
            actionBar.setDisplayHomeAsUpEnabled(true);
        }

        otpInput = findViewById(R.id.otpInput);
        verifyOtpBtn = findViewById(R.id.verifyOtpBtn);
        otpInfo = findViewById(R.id.otpInfo);

        // Receive phone number
        phoneNumber = getIntent().getStringExtra("phone_number");

        if (phoneNumber != null) {
            otpInfo.setText("Enter OTP sent to " + phoneNumber);
        }

        verifyOtpBtn.setOnClickListener(v -> {

            String otp = otpInput.getText().toString().trim();

            if (otp.isEmpty()) {
                otpInput.setError("OTP required");
                otpInput.requestFocus();
                return;
            }

            if (otp.length() != 6) {
                otpInput.setError("Enter valid 6 digit OTP");
                otpInput.requestFocus();
                return;
            }

            Toast.makeText(this,
                    "OTP Verified Successfully!",
                    Toast.LENGTH_SHORT).show();

            checkProfileStatus();
        });
    }

    // ✅ Handle back arrow click
    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }

    private void checkProfileStatus() {

        SharedPreferences loginPrefs =
                getSharedPreferences("LOGIN_PREFS", MODE_PRIVATE);

        loginPrefs.edit()
                .putBoolean("is_logged_in", true)
                .putString("phone_number", phoneNumber)
                .apply();

        SharedPreferences prefs =
                getSharedPreferences(phoneNumber + "_PROFILE", MODE_PRIVATE);

        boolean isProfileCompleted =
                prefs.getBoolean("profile_completed", false);

        if (!isProfileCompleted) {
            Intent intent = new Intent(this, SetupProfileActivity.class);
            intent.putExtra("phone_number", phoneNumber);
            startActivity(intent);
        } else {
            Intent intent = new Intent(this, MainActivity.class);
            intent.putExtra("phone_number", phoneNumber);
            startActivity(intent);
        }

        finish();
    }
}