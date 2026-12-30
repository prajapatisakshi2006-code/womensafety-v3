package com.saferoute.receiver;

import android.Manifest;
import android.app.Activity;
import android.app.NotificationManager;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

public class MainActivity extends Activity {
    private static final int PERM_REQ_CODE = 4421;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        checkPermissions();

        Button btnTest = findViewById(R.id.btnTestAlarm);
        Button btnDnd = findViewById(R.id.btnOpenDnd);
        TextView tvStatus = findViewById(R.id.tvStatus);

        tvStatus.setText("🛡️ SafeRoute Emergency Listener is ACTIVE.\nWaiting for incoming [SAFEROUTE-SOS] alerts...");

        btnTest.setOnClickListener(v -> {
            Toast.makeText(this, "Simulating incoming SOS Alert...", Toast.LENGTH_SHORT).show();

            Intent soundIntent = new Intent(this, EmergencyAlarmService.class);
            soundIntent.putExtra("sender", "+919876543210 (Demo Contact)");
            soundIntent.putExtra("message", "[SAFEROUTE-SOS] 🚨 EMERGENCY SOS! I need help immediately. My LIVE GPS is: https://maps.google.com/?q=28.619400,77.213200 (±8m accuracy). Sent via SafeRoute.");
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                startForegroundService(soundIntent);
            } else {
                startService(soundIntent);
            }

            Intent alertIntent = new Intent(this, EmergencyAlertActivity.class);
            alertIntent.putExtra("sender", "+919876543210 (Demo Contact)");
            alertIntent.putExtra("message", "[SAFEROUTE-SOS] 🚨 EMERGENCY SOS! I need help immediately. My LIVE GPS is: https://maps.google.com/?q=28.619400,77.213200 (±8m accuracy). Sent via SafeRoute.");
            alertIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
            startActivity(alertIntent);
        });

        btnDnd.setOnClickListener(v -> {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                NotificationManager nm = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
                if (nm != null && !nm.isNotificationPolicyAccessGranted()) {
                    Intent intent = new Intent(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS);
                    startActivity(intent);
                } else {
                    Toast.makeText(this, "Do Not Disturb override is already granted!", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    private void checkPermissions() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECEIVE_SMS) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{
                    Manifest.permission.RECEIVE_SMS,
                    Manifest.permission.READ_SMS,
                    Manifest.permission.POST_NOTIFICATIONS
            }, PERM_REQ_CODE);
        }
    }
}
