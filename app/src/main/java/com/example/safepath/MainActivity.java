package com.example.safepath;

import android.Manifest;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.telephony.SmsManager;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

public class MainActivity extends AppCompatActivity {

    Button sosBtn, contactBtn;

    private static final int SMS_PERMISSION_CODE = 1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        sosBtn = findViewById(R.id.sosBtn);
        contactBtn = findViewById(R.id.contactBtn);

        sosBtn.setOnClickListener(v -> sendSOS());

        contactBtn.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this,
                        EmergencyContactActivity.class))
        );
    }

    private void sendSOS() {

        if (ContextCompat.checkSelfPermission(this,
                Manifest.permission.SEND_SMS)
                != PackageManager.PERMISSION_GRANTED) {

            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.SEND_SMS},
                    SMS_PERMISSION_CODE);
        } else {
            sendMessageToAllContacts();
        }
    }

    private void sendMessageToAllContacts() {

        SharedPreferences preferences =
                getSharedPreferences("SOS_PREFS", MODE_PRIVATE);

        String num1 = preferences.getString("contact1", "");
        String num2 = preferences.getString("contact2", "");
        String num3 = preferences.getString("contact3", "");

        String message = "I am in danger. Please help me!";

        try {
            SmsManager smsManager = SmsManager.getDefault();

            if (!num1.isEmpty())
                smsManager.sendTextMessage(num1, null, message, null, null);

            if (!num2.isEmpty())
                smsManager.sendTextMessage(num2, null, message, null, null);

            if (!num3.isEmpty())
                smsManager.sendTextMessage(num3, null, message, null, null);

            Toast.makeText(this,
                    "SOS Sent to Saved Contacts!",
                    Toast.LENGTH_SHORT).show();

        } catch (Exception e) {
            Toast.makeText(this,
                    "SMS Failed!",
                    Toast.LENGTH_SHORT).show();
        }
    }
}