package com.example.safepath;

import android.Manifest;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.net.Uri;
import android.os.Bundle;
import android.telephony.SmsManager;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity implements SensorEventListener {

    private View sosBtn, contactBtn;

    private static final int LOCATION_PERMISSION_CODE = 102;
    private static final int CALL_PERMISSION_CODE = 103;
    private static final int SMS_PERMISSION_CODE = 104;

    private String phoneNumber;
    private FusedLocationProviderClient fusedLocationClient;
    private String pendingLocationLink = "";

    private String tempMessage, tempNum1, tempNum2;

    // Shake variables
    private SensorManager sensorManager;
    private Sensor accelerometer;
    private float lastX, lastY, lastZ;
    private static final float SHAKE_THRESHOLD = 15f;
    private long lastShakeTime = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        phoneNumber = getIntent().getStringExtra("phone_number");

        TextView greetingText = findViewById(R.id.greetingText);

        if (phoneNumber != null) {
            SharedPreferences profilePrefs =
                    getSharedPreferences(phoneNumber + "_PROFILE", MODE_PRIVATE);

            String name = profilePrefs.getString("name", "User");
            greetingText.setText("Hello " + name + " 👋");
        }

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

        sosBtn = findViewById(R.id.sosBtn);
        contactBtn = findViewById(R.id.contactBtn);

        sosBtn.setOnClickListener(v -> checkLocationPermission());

        contactBtn.setOnClickListener(v ->
                startActivity(new Intent(this,
                        EmergencyContactActivity.class)
                        .putExtra("phone_number", phoneNumber))
        );

        // Initialize shake sensor
        sensorManager = (SensorManager) getSystemService(SENSOR_SERVICE);
        if (sensorManager != null) {
            accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
        }
    }

    /* ---------------- SHAKE SENSOR ---------------- */

    @Override
    protected void onResume() {
        super.onResume();
        if (accelerometer != null) {
            sensorManager.registerListener(this, accelerometer,
                    SensorManager.SENSOR_DELAY_NORMAL);
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (sensorManager != null) {
            sensorManager.unregisterListener(this);
        }
    }

    @Override
    public void onSensorChanged(SensorEvent event) {

        if (event.sensor.getType() == Sensor.TYPE_ACCELEROMETER) {

            float x = event.values[0];
            float y = event.values[1];
            float z = event.values[2];

            float deltaX = x - lastX;
            float deltaY = y - lastY;
            float deltaZ = z - lastZ;

            lastX = x;
            lastY = y;
            lastZ = z;

            float shake = Math.abs(deltaX + deltaY + deltaZ);

            if (shake > SHAKE_THRESHOLD) {

                long currentTime = System.currentTimeMillis();

                if (currentTime - lastShakeTime > 2000) {
                    lastShakeTime = currentTime;

                    Toast.makeText(this,
                            "Shake detected! SOS Triggered!",
                            Toast.LENGTH_SHORT).show();

                    checkLocationPermission();
                }
            }
        }
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {
    }

    /* ---------------- PERMISSIONS ---------------- */

    private void checkLocationPermission() {
        if (ContextCompat.checkSelfPermission(this,
                Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {

            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION},
                    LOCATION_PERMISSION_CODE);

        } else {
            getLocationAndProceed();
        }
    }

    private void checkCallPermission() {
        if (ContextCompat.checkSelfPermission(this,
                Manifest.permission.CALL_PHONE)
                != PackageManager.PERMISSION_GRANTED) {

            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.CALL_PHONE},
                    CALL_PERMISSION_CODE);

        } else {
            makePhoneCall();
        }
    }

    private void checkSmsPermission() {
        if (ContextCompat.checkSelfPermission(this,
                Manifest.permission.SEND_SMS)
                != PackageManager.PERMISSION_GRANTED) {

            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.SEND_SMS},
                    SMS_PERMISSION_CODE);

        } else {
            sendSMS();
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode,
                                           @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {

        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == LOCATION_PERMISSION_CODE &&
                grantResults.length > 0 &&
                grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            getLocationAndProceed();
        }

        if (requestCode == CALL_PERMISSION_CODE &&
                grantResults.length > 0 &&
                grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            makePhoneCall();
        }

        if (requestCode == SMS_PERMISSION_CODE &&
                grantResults.length > 0 &&
                grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            sendSMS();
        }
    }

    /* ---------------- LOCATION ---------------- */

    private void getLocationAndProceed() {

        fusedLocationClient.getLastLocation()
                .addOnSuccessListener(location -> {

                    if (location != null) {
                        double lat = location.getLatitude();
                        double lng = location.getLongitude();
                        pendingLocationLink =
                                "https://maps.google.com/?q=" + lat + "," + lng;
                    } else {
                        pendingLocationLink = "Location unavailable";
                    }

                    checkCallPermission();
                });
    }

    /* ---------------- CALL + SMS ---------------- */

    private void makePhoneCall() {

        SharedPreferences contactPrefs =
                getSharedPreferences(phoneNumber + "_CONTACTS", MODE_PRIVATE);

        SharedPreferences profilePrefs =
                getSharedPreferences(phoneNumber + "_PROFILE", MODE_PRIVATE);

        String num1 = contactPrefs.getString("contact1", "");
        String num2 = contactPrefs.getString("contact2", "");

        String name = profilePrefs.getString("name", "User");
        String customMessage = profilePrefs.getString("emergencyMessage",
                "🚨 EMERGENCY! I need help!");

        if (num1 == null || num1.trim().isEmpty()) {
            Toast.makeText(this,
                    "No primary contact saved!",
                    Toast.LENGTH_LONG).show();
            return;
        }

        num1 = num1.replaceAll("[^0-9]", "");
        if (num2 != null) num2 = num2.replaceAll("[^0-9]", "");

        tempNum1 = num1;
        tempNum2 = num2;

        tempMessage = customMessage +
                "\n\nName: " + name +
                "\nLive Location:\n" + pendingLocationLink;

        try {
            Intent callIntent = new Intent(Intent.ACTION_CALL);
            callIntent.setData(Uri.parse("tel:" + num1));
            startActivity(callIntent);
        } catch (Exception e) {
            e.printStackTrace();
        }

        checkSmsPermission();
    }

    private void sendSMS() {
        try {

            SmsManager smsManager;

            if (android.os.Build.VERSION.SDK_INT >= 31) {
                smsManager = getSystemService(SmsManager.class);
            } else {
                smsManager = SmsManager.getDefault();
            }

            if (smsManager == null) {
                Toast.makeText(this, "SMS Manager not available", Toast.LENGTH_LONG).show();
                return;
            }

            ArrayList<String> parts = smsManager.divideMessage(tempMessage);

            smsManager.sendMultipartTextMessage(
                    tempNum1, null, parts, null, null);

            if (tempNum2 != null && !tempNum2.isEmpty()) {
                smsManager.sendMultipartTextMessage(
                        tempNum2, null, parts, null, null);
            }

            Toast.makeText(this,
                    "Emergency SMS Sent!",
                    Toast.LENGTH_LONG).show();

        } catch (Exception e) {
            Toast.makeText(this,
                    "SMS Failed: " + e.toString(),
                    Toast.LENGTH_LONG).show();
        }
    }
}