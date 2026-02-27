package com.example.safepath;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class SetupProfileActivity extends AppCompatActivity {

    private EditText nameInput;
    private EditText emailInput;
    private EditText guardianNameInput;
    private EditText guardianPhoneInput;
    private EditText emergencyMessageInput;

    private Button saveProfileBtn;
    private String phoneNumber;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_setup_profile);

        phoneNumber = getIntent().getStringExtra("phone_number");

        nameInput = findViewById(R.id.nameInput);
        emailInput = findViewById(R.id.emailInput);
        guardianNameInput = findViewById(R.id.guardianNameInput);
        guardianPhoneInput = findViewById(R.id.guardianPhoneInput);
        emergencyMessageInput = findViewById(R.id.emergencyMessageInput);
        saveProfileBtn = findViewById(R.id.saveProfileBtn);

        loadExistingProfile();

        saveProfileBtn.setOnClickListener(v -> saveProfile());
    }

    private void loadExistingProfile() {

        if (phoneNumber == null) return;

        SharedPreferences prefs =
                getSharedPreferences(phoneNumber + "_PROFILE", MODE_PRIVATE);

        nameInput.setText(prefs.getString("name", ""));
        emailInput.setText(prefs.getString("email", ""));
        guardianNameInput.setText(prefs.getString("guardianName", ""));
        guardianPhoneInput.setText(prefs.getString("guardianPhone", ""));
        emergencyMessageInput.setText(prefs.getString("emergencyMessage", ""));
    }

    private void saveProfile() {

        String name = nameInput.getText().toString().trim();
        String email = emailInput.getText().toString().trim();
        String guardianName = guardianNameInput.getText().toString().trim();
        String guardianPhone = guardianPhoneInput.getText().toString().trim();
        String emergencyMessage = emergencyMessageInput.getText().toString().trim();

        // Name validation
        if (TextUtils.isEmpty(name)) {
            nameInput.setError("Name required");
            nameInput.requestFocus();
            return;
        }

        // Email validation (optional but must be valid if entered)
        if (!TextUtils.isEmpty(email) &&
                !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            emailInput.setError("Enter valid email");
            emailInput.requestFocus();
            return;
        }

        // Guardian phone validation (mandatory)
        if (!guardianPhone.matches("\\d{10}")) {
            guardianPhoneInput.setError("Enter valid 10 digit number");
            guardianPhoneInput.requestFocus();
            return;
        }

        // Default emergency message
        if (TextUtils.isEmpty(emergencyMessage)) {
            emergencyMessage = "🚨 EMERGENCY! I need help immediately.";
        }

        SharedPreferences prefs =
                getSharedPreferences(phoneNumber + "_PROFILE", MODE_PRIVATE);

        SharedPreferences.Editor editor = prefs.edit();

        editor.putString("name", name);
        editor.putString("email", email);
        editor.putString("guardianName", guardianName);
        editor.putString("guardianPhone", guardianPhone);
        editor.putString("emergencyMessage", emergencyMessage);
        editor.putBoolean("profile_completed", true);

        editor.apply();

        Toast.makeText(this,
                "Profile Saved Successfully!",
                Toast.LENGTH_SHORT).show();

        Intent intent = new Intent(this, MainActivity.class);
        intent.putExtra("phone_number", phoneNumber);
        startActivity(intent);
        finish();
    }
}