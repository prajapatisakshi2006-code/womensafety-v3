package com.saferoute.receiver;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.TextView;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class EmergencyAlertActivity extends Activity {

    private String senderNumber = "";
    private String alertMessage = "";
    private String mapsUrl = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Wake screen and display directly over lock screen
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true);
            setTurnScreenOn(true);
        } else {
            getWindow().addFlags(
                    WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED |
                    WindowManager.LayoutParams.FLAG_DISMISS_KEYGUARD |
                    WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON |
                    WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON
            );
        }

        setContentView(R.layout.activity_alert);

        senderNumber = getIntent().getStringExtra("sender");
        alertMessage = getIntent().getStringExtra("message");
        if (senderNumber == null) senderNumber = "Emergency Contact";
        if (alertMessage == null) alertMessage = "Emergency distress signal received via SafeRoute.";

        // Extract Google Maps URL from text
        mapsUrl = extractMapsUrl(alertMessage);

        TextView tvTitle = findViewById(R.id.tvAlertTitle);
        TextView tvSender = findViewById(R.id.tvSender);
        TextView tvMessage = findViewById(R.id.tvMessage);
        Button btnMaps = findViewById(R.id.btnOpenMaps);
        Button btnCall = findViewById(R.id.btnCallSender);
        Button btnPolice = findViewById(R.id.btnCallPolice);
        Button btnSilence = findViewById(R.id.btnSilence);

        tvSender.setText("From: " + senderNumber);
        tvMessage.setText(alertMessage);

        btnMaps.setOnClickListener(v -> {
            if (!mapsUrl.isEmpty()) {
                Intent mapIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(mapsUrl));
                startActivity(mapIntent);
            }
        });

        btnCall.setOnClickListener(v -> {
            if (!senderNumber.isEmpty()) {
                Intent dialIntent = new Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + senderNumber));
                startActivity(dialIntent);
            }
        });

        btnPolice.setOnClickListener(v -> {
            Intent policeIntent = new Intent(Intent.ACTION_DIAL, Uri.parse("tel:112"));
            startActivity(policeIntent);
        });

        btnSilence.setOnClickListener(v -> {
            // Stop loud siren service
            Intent stopIntent = new Intent(this, EmergencyAlarmService.class);
            stopIntent.setAction(EmergencyAlarmService.ACTION_STOP_ALARM);
            startService(stopIntent);
            finish();
        });
    }

    private String extractMapsUrl(String text) {
        Pattern pattern = Pattern.compile("https?://(maps\\.google\\.com|www\\.google\\.com/maps)[^\\s]*");
        Matcher matcher = pattern.matcher(text);
        if (matcher.find()) {
            return matcher.group();
        }
        return "https://maps.google.com";
    }
}
