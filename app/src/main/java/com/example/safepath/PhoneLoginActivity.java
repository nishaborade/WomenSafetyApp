package com.example.safepath;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import androidx.appcompat.app.AppCompatActivity;

public class PhoneLoginActivity extends AppCompatActivity {

    EditText phoneInput;
    Button sendOtpBtn;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_phone_login);

        phoneInput = findViewById(R.id.phoneInput);
        sendOtpBtn = findViewById(R.id.sendOtpBtn);

        sendOtpBtn.setOnClickListener(v -> {

            String phone = phoneInput.getText().toString().trim();

            // Check empty
            if (phone.isEmpty()) {
                phoneInput.setError("Mobile number required");
                phoneInput.requestFocus();
                return;
            }

            // Check length
            if (phone.length() != 10) {
                phoneInput.setError("Enter valid 10 digit number");
                phoneInput.requestFocus();
                return;
            }

            // Add country code
            String fullPhoneNumber = "+91" + phone;

            // Pass number to OTP screen
            Intent intent = new Intent(PhoneLoginActivity.this, OtpActivity.class);
            intent.putExtra("phone_number", fullPhoneNumber);
            startActivity(intent);
        });
    }
}