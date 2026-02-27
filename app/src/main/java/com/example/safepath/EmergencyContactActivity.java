package com.example.safepath;

import android.Manifest;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.provider.ContactsContract;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

public class EmergencyContactActivity extends AppCompatActivity {

    private EditText contact1, contact2, contact3;
    private ImageView pickContact1, pickContact2, pickContact3;
    private Button saveBtn;

    private String phoneNumber;

    private static final int CONTACT_PERMISSION_CODE = 201;
    private static final int PICK_CONTACT_REQUEST = 202;

    private EditText currentTargetField;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_emergency_contact);

        phoneNumber = getIntent().getStringExtra("phone_number");

        contact1 = findViewById(R.id.contact1);
        contact2 = findViewById(R.id.contact2);
        contact3 = findViewById(R.id.contact3);

        pickContact1 = findViewById(R.id.pickContact1);
        pickContact2 = findViewById(R.id.pickContact2);
        pickContact3 = findViewById(R.id.pickContact3);

        saveBtn = findViewById(R.id.saveBtn);

        loadSavedContacts();

        pickContact1.setOnClickListener(v -> openContactPicker(contact1));
        pickContact2.setOnClickListener(v -> openContactPicker(contact2));
        pickContact3.setOnClickListener(v -> openContactPicker(contact3));

        saveBtn.setOnClickListener(v -> saveContacts());
    }

    private void openContactPicker(EditText targetField) {

        currentTargetField = targetField;

        if (ContextCompat.checkSelfPermission(this,
                Manifest.permission.READ_CONTACTS)
                != PackageManager.PERMISSION_GRANTED) {

            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.READ_CONTACTS},
                    CONTACT_PERMISSION_CODE);
        } else {
            pickContact();
        }
    }

    private void pickContact() {
        Intent intent = new Intent(Intent.ACTION_PICK,
                ContactsContract.CommonDataKinds.Phone.CONTENT_URI);
        startActivityForResult(intent, PICK_CONTACT_REQUEST);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == PICK_CONTACT_REQUEST && resultCode == RESULT_OK) {

            Uri contactUri = data.getData();

            Cursor cursor = getContentResolver().query(contactUri,
                    null, null, null, null);

            if (cursor != null && cursor.moveToFirst()) {

                int numberIndex = cursor.getColumnIndex(
                        ContactsContract.CommonDataKinds.Phone.NUMBER);

                String number = cursor.getString(numberIndex);

                // Clean number
                number = number.replaceAll("[^0-9]", "");

                if (currentTargetField != null) {
                    currentTargetField.setText(number);
                }

                cursor.close();
            }
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode,
                                           String[] permissions,
                                           int[] grantResults) {

        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == CONTACT_PERMISSION_CODE) {
            if (grantResults.length > 0 &&
                    grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                pickContact();
            } else {
                Toast.makeText(this,
                        "Permission denied!",
                        Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void loadSavedContacts() {

        SharedPreferences preferences =
                getSharedPreferences(phoneNumber + "_CONTACTS", MODE_PRIVATE);

        contact1.setText(preferences.getString("contact1", ""));
        contact2.setText(preferences.getString("contact2", ""));
        contact3.setText(preferences.getString("contact3", ""));
    }

    private void saveContacts() {

        SharedPreferences preferences =
                getSharedPreferences(phoneNumber + "_CONTACTS", MODE_PRIVATE);

        preferences.edit()
                .putString("contact1", contact1.getText().toString())
                .putString("contact2", contact2.getText().toString())
                .putString("contact3", contact3.getText().toString())
                .apply();

        Toast.makeText(this,
                "Contacts Saved Successfully!",
                Toast.LENGTH_SHORT).show();
    }
}