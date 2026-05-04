package com.example.electricitybill;

import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.telephony.SmsManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private EditText etName, etPhone, etUnits;
    private Button btnGenerate;
    private static final int SMS_PERMISSION_CODE = 101;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        // Setting up window insets for edge-to-edge support
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Initialize UI components
        etName = findViewById(R.id.et_name);
        etPhone = findViewById(R.id.et_phone);
        etUnits = findViewById(R.id.et_units);
        btnGenerate = findViewById(R.id.btn_generate);

        btnGenerate.setOnClickListener(v -> generateBill());
    }

    private void generateBill() {
        String name = etName.getText().toString().trim();
        String phone = etPhone.getText().toString().trim();
        String unitsStr = etUnits.getText().toString().trim();

        if (name.isEmpty() || phone.isEmpty() || unitsStr.isEmpty()) {
            Toast.makeText(this, "Please fill in all details", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            double units = Double.parseDouble(unitsStr);
            double billAmount = calculateBillAmount(units);

            String billMessage = String.format(Locale.getDefault(),
                    "Dear %s,\nYour electricity bill for %.2f units is ₹%.2f.",
                    name, units, billAmount);

            // Display Bill in Alert Dialog
            new AlertDialog.Builder(this)
                    .setTitle("Bill Summary")
                    .setMessage(billMessage)
                    .setPositiveButton("Send SMS", (dialog, which) -> checkPermissionAndSendSms(phone, billMessage))
                    .setNegativeButton("Cancel", null)
                    .show();

        } catch (NumberFormatException e) {
            Toast.makeText(this, "Invalid unit amount", Toast.LENGTH_SHORT).show();
        }
    }

    private double calculateBillAmount(double units) {
        double amount;
        if (units <= 100) {
            amount = units * 1.5;
        } else if (units <= 300) {
            amount = (100 * 1.5) + (units - 100) * 3.0;
        } else {
            amount = (100 * 1.5) + (200 * 3.0) + (units - 300) * 5.0;
        }
        return amount;
    }

    private void checkPermissionAndSendSms(String phone, String message) {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.SEND_SMS) == PackageManager.PERMISSION_GRANTED) {
            sendSms(phone, message);
        } else {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.SEND_SMS}, SMS_PERMISSION_CODE);
        }
    }

    private void sendSms(String phone, String message) {
        try {
            SmsManager smsManager = this.getSystemService(SmsManager.class);
            smsManager.sendTextMessage(phone, null, message, null, null);
            Toast.makeText(this, "Bill sent via SMS successfully!", Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            Toast.makeText(this, "Failed to send SMS: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == SMS_PERMISSION_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                // If permission granted after request, user needs to click Send again or we auto-send
                Toast.makeText(this, "Permission granted. Please click Send SMS again.", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Permission denied to send SMS", Toast.LENGTH_SHORT).show();
            }
        }
    }
}