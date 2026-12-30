package com.saferoute.receiver;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.os.PowerManager;
import android.provider.Telephony;
import android.telephony.SmsMessage;
import android.util.Log;

/**
 * BroadcastReceiver running on the emergency contact's phone.
 * Intercepts incoming SMS with highest priority (999).
 * When an SMS with [SAFEROUTE-SOS] is detected, it wakes the device,
 * overrides silent/DND mode, sounds a piercing alarm, and opens the alert HUD.
 */
public class SmsSosReceiver extends BroadcastReceiver {
    private static final String TAG = "SmsSosReceiver";
    public static final String SOS_HEADER = "[SAFEROUTE-SOS]";
    public static final String UPDATE_HEADER = "[SAFEROUTE-UPDATE]";

    @Override
    public void onReceive(Context context, Intent intent) {
        if (!Telephony.Sms.Intents.SMS_RECEIVED_ACTION.equals(intent.getAction())) {
            return;
        }

        SmsMessage[] messages = Telephony.Sms.Intents.getMessagesFromIntent(intent);
        if (messages == null || messages.length == 0) return;

        StringBuilder fullBody = new StringBuilder();
        String sender = messages[0].getDisplayOriginatingAddress();

        for (SmsMessage msg : messages) {
            fullBody.append(msg.getMessageBody());
        }

        String content = fullBody.toString();
        Log.d(TAG, "Incoming SMS from " + sender + ": " + content);

        if (content.contains(SOS_HEADER) || content.contains(UPDATE_HEADER)) {
            Log.w(TAG, "🚨 [SAFEROUTE-SOS] DETECTED! Waking phone and activating alarm...");

            // 1. Wake phone screen even if device is locked / asleep
            PowerManager pm = (PowerManager) context.getSystemService(Context.POWER_SERVICE);
            PowerManager.WakeLock wakeLock = null;
            if (pm != null) {
                wakeLock = pm.newWakeLock(
                        PowerManager.FULL_WAKE_LOCK |
                        PowerManager.ACQUIRE_CAUSES_WAKEUP |
                        PowerManager.ON_AFTER_RELEASE,
                        "SafeRoute:EmergencyWakeLock"
                );
                wakeLock.acquire(10000); // 10s wake lock
            }

            // 2. Start loud Emergency Alarm Sound Service
            Intent soundIntent = new Intent(context, EmergencyAlarmService.class);
            soundIntent.putExtra("sender", sender);
            soundIntent.putExtra("message", content);
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(soundIntent);
            } else {
                context.startService(soundIntent);
            }

            // 3. Launch full-screen Emergency Alert Activity
            Intent alertIntent = new Intent(context, EmergencyAlertActivity.class);
            alertIntent.putExtra("sender", sender);
            alertIntent.putExtra("message", content);
            alertIntent.addFlags(
                    Intent.FLAG_ACTIVITY_NEW_TASK |
                    Intent.FLAG_ACTIVITY_CLEAR_TOP |
                    Intent.FLAG_ACTIVITY_REORDER_TO_FRONT
            );
            context.startActivity(alertIntent);
        }
    }
}
