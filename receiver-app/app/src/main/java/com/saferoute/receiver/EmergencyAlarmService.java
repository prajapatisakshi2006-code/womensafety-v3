package com.saferoute.receiver;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.media.AudioAttributes;
import android.media.AudioFormat;
import android.media.AudioManager;
import android.media.AudioTrack;
import android.os.Build;
import android.os.IBinder;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.util.Log;
import androidx.core.app.NotificationCompat;

/**
 * Sounds a loud, piercing emergency siren at maximum volume on the receiver's phone.
 * Bypasses silent and Do Not Disturb modes using STREAM_ALARM with AudioAttributes.USAGE_ALARM.
 */
public class EmergencyAlarmService extends Service {
    private static final String TAG = "EmergencyAlarmService";
    public static final String ACTION_STOP_ALARM = "com.saferoute.receiver.ACTION_STOP_ALARM";
    private static final String CHANNEL_ID = "SafeRouteSosAlarmChannel";
    private static final int NOTIF_ID = 8899;

    private AudioTrack audioTrack;
    private Thread audioThread;
    private volatile boolean isRunning = false;
    private Vibrator vibrator;
    private AudioManager audioManager;
    private int originalAlarmVolume = -1;

    @Override
    public void onCreate() {
        super.onCreate();
        audioManager = (AudioManager) getSystemService(Context.AUDIO_SERVICE);
        vibrator = (Vibrator) getSystemService(Context.VIBRATOR_SERVICE);
        createNotificationChannel();
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    "Emergency Distress Alarm",
                    NotificationManager.IMPORTANCE_HIGH
            );
            channel.setDescription("Audible siren sound alerting you of an incoming SOS");
            channel.setBypassDnd(true);
            NotificationManager nm = getSystemService(NotificationManager.class);
            if (nm != null) nm.createNotificationChannel(channel);
        }
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        if (intent != null && ACTION_STOP_ALARM.equals(intent.getAction())) {
            stopAlarm();
            stopSelf();
            return START_NOT_STICKY;
        }

        String sender = intent != null ? intent.getStringExtra("sender") : "Emergency Contact";
        startForegroundAlarm(sender);
        startSirenSound();
        startVibration();

        return START_NOT_STICKY;
    }

    private void startForegroundAlarm(String sender) {
        Intent alertIntent = new Intent(this, EmergencyAlertActivity.class);
        alertIntent.setFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent contentPi = PendingIntent.getActivity(
                this, 0, alertIntent,
                Build.VERSION.SDK_INT >= Build.VERSION_CODES.M ? PendingIntent.FLAG_IMMUTABLE : 0
        );

        Intent stopIntent = new Intent(this, EmergencyAlarmService.class);
        stopIntent.setAction(ACTION_STOP_ALARM);
        PendingIntent stopPi = PendingIntent.getService(
                this, 1, stopIntent,
                Build.VERSION.SDK_INT >= Build.VERSION_CODES.M ? PendingIntent.FLAG_IMMUTABLE : 0
        );

        Notification notification = new NotificationCompat.Builder(this, CHANNEL_ID)
                .setContentTitle("🚨 EMERGENCY SOS ALERT RECEIVED!")
                .setContentText("Distress signal from: " + sender + ". Tap to view map.")
                .setSmallIcon(android.R.drawable.ic_dialog_alert)
                .setPriority(NotificationCompat.PRIORITY_MAX)
                .setCategory(NotificationCompat.CATEGORY_ALARM)
                .setOngoing(true)
                .setContentIntent(contentPi)
                .addAction(android.R.drawable.ic_lock_power_off, "Silence Siren", stopPi)
                .build();

        startForeground(NOTIF_ID, notification);
    }

    /**
     * Synthesizes a loud, piercing two-tone emergency siren wail (950Hz / 650Hz)
     * using AudioTrack on STREAM_ALARM. Works 100% offline with zero external audio files.
     */
    private void startSirenSound() {
        if (isRunning) return;
        isRunning = true;

        try {
            if (audioManager != null) {
                originalAlarmVolume = audioManager.getStreamVolume(AudioManager.STREAM_ALARM);
                int maxVolume = audioManager.getStreamMaxVolume(AudioManager.STREAM_ALARM);
                audioManager.setStreamVolume(AudioManager.STREAM_ALARM, maxVolume, 0);
            }
        } catch (Exception ignored) {}

        audioThread = new Thread(() -> {
            final int sampleRate = 44100;
            final int bufferSize = AudioTrack.getMinBufferSize(
                    sampleRate,
                    AudioFormat.CHANNEL_OUT_MONO,
                    AudioFormat.ENCODING_PCM_16BIT
            );

            AudioAttributes attrs = new AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_ALARM)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build();

            AudioFormat format = new AudioFormat.Builder()
                    .setSampleRate(sampleRate)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .build();

            audioTrack = new AudioTrack.Builder()
                    .setAudioAttributes(attrs)
                    .setAudioFormat(format)
                    .setBufferSizeInBytes(bufferSize)
                    .setTransferMode(AudioTrack.MODE_STREAM)
                    .build();

            audioTrack.play();

            short[] buffer = new short[bufferSize];
            double phase = 0;
            boolean highTone = true;
            long lastToneSwitch = System.currentTimeMillis();

            while (isRunning) {
                long now = System.currentTimeMillis();
                if (now - lastToneSwitch > 320) {
                    highTone = !highTone;
                    lastToneSwitch = now;
                }

                double freq = highTone ? 950.0 : 650.0;
                double phaseIncrement = (2.0 * Math.PI * freq) / sampleRate;

                for (int i = 0; i < buffer.length; i++) {
                    buffer[i] = (short) (Math.sin(phase) * Short.MAX_VALUE * 0.95);
                    phase += phaseIncrement;
                    if (phase > 2.0 * Math.PI) phase -= 2.0 * Math.PI;
                }

                audioTrack.write(buffer, 0, buffer.length);
            }

            try {
                audioTrack.stop();
                audioTrack.release();
            } catch (Exception ignored) {}
        });

        audioThread.setPriority(Thread.MAX_PRIORITY);
        audioThread.start();
    }

    private void startVibration() {
        try {
            if (vibrator != null) {
                long[] pattern = {0, 600, 200, 600, 200, 600, 400};
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    vibrator.vibrate(VibrationEffect.createWaveform(pattern, 0)); // loop
                } else {
                    vibrator.vibrate(pattern, 0);
                }
            }
        } catch (Exception ignored) {}
    }

    private void stopAlarm() {
        isRunning = false;

        if (audioThread != null) {
            audioThread.interrupt();
            audioThread = null;
        }

        if (vibrator != null) {
            try { vibrator.cancel(); } catch (Exception ignored) {}
        }

        if (audioManager != null && originalAlarmVolume != -1) {
            try {
                audioManager.setStreamVolume(AudioManager.STREAM_ALARM, originalAlarmVolume, 0);
            } catch (Exception ignored) {}
        }

        stopForeground(true);
    }

    @Override
    public void onDestroy() {
        stopAlarm();
        super.onDestroy();
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}
