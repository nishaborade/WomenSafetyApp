package com.example.safepath;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class SetupProfileActivity extends AppCompatActivity {

    EditText nameInput, contact1Input, contact2Input;
    Button saveProfileBtn;

    String phoneNumber;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_setup_profile);

        phoneNumber = getIntent().getStringExtra("phone_number");

        nameInput = findViewById(R.id.nameInput);
        contact1Input = findViewById(R.id.contact1Input);
        contact2Input = findViewById(R.id.contact2Input);
        saveProfileBtn = findViewById(R.id.saveProfileBtn);

        saveProfileBtn.setOnClickListener(v -> {

            String name = nameInput.getText().toString().trim();
            String contact1 = contact1Input.getText().toString().trim();
            String contact2 = contact2Input.getText().toString().trim();

            if (name.isEmpty()) {
                nameInput.setError("Name required");
                return;
            }

            if (contact1.length() != 10) {
                contact1Input.setError("Enter valid 10 digit number");
                return;
            }

            SharedPreferences prefs =
                    getSharedPreferences(phoneNumber + "_PROFILE", MODE_PRIVATE);

            SharedPreferences.Editor editor = prefs.edit();

            editor.putString("name", name);
            editor.putString("contact1", contact1);
            editor.putString("contact2", contact2);
            editor.putBoolean("profile_completed", true);
            editor.apply();

            Toast.makeText(this, "Profile Saved!", Toast.LENGTH_SHORT).show();

            Intent intent = new Intent(SetupProfileActivity.this, MainActivity.class);
            intent.putExtra("phone_number", phoneNumber);
            startActivity(intent);
            finish();
        });
    }
}