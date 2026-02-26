package com.example.safepath;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class EmergencyContactActivity extends AppCompatActivity {

    EditText contact1, contact2, contact3;
    Button saveBtn;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_emergency_contact);

        contact1 = findViewById(R.id.contact1);
        contact2 = findViewById(R.id.contact2);
        contact3 = findViewById(R.id.contact3);
        saveBtn = findViewById(R.id.saveBtn);

        // 🔥 LOAD SAVED NUMBERS WHEN SCREEN OPENS
        SharedPreferences preferences = getSharedPreferences("SOS_PREFS", MODE_PRIVATE);

        contact1.setText(preferences.getString("contact1", ""));
        contact2.setText(preferences.getString("contact2", ""));
        contact3.setText(preferences.getString("contact3", ""));

        saveBtn.setOnClickListener(v -> {

            String num1 = contact1.getText().toString();
            String num2 = contact2.getText().toString();
            String num3 = contact3.getText().toString();

            SharedPreferences.Editor editor = preferences.edit();

            editor.putString("contact1", num1);
            editor.putString("contact2", num2);
            editor.putString("contact3", num3);
            editor.apply();

            Toast.makeText(this, "Contacts Saved!", Toast.LENGTH_SHORT).show();
        });
    }
}