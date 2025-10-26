package com.example.myapplication.services;

import android.app.AlarmManager;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Intent;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.util.Log;

import androidx.annotation.Nullable;
import androidx.core.app.NotificationCompat;

import com.example.myapplication.R;
import com.example.myapplication.overlays.RepetitiveLockerActivity;

public class FocusLockForegroundService extends Service {

    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        String channelId = "focus_lock_service_channel";
        String channelName = "Focus Lock Active";

        NotificationManager nm = getSystemService(NotificationManager.class);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    channelId,
                    channelName,
                    NotificationManager.IMPORTANCE_HIGH
            );
            channel.setDescription("Notification channel for Focus Lock foreground service");
            nm.createNotificationChannel(channel);
        }

        Notification notification = new NotificationCompat.Builder(this, channelId)
                .setContentTitle("Focus Lock Active")
                .setContentText("Re-locking your phone...")
                .setSmallIcon(R.drawable.bell)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setOngoing(true)
                .build();

        // Safe call — this must happen BEFORE doing anything else
        startForeground(1090, notification);

        Log.i("FocusLockForegroundService", "we get to handler");

        AlarmManager am = (AlarmManager) getSystemService(ALARM_SERVICE);
        Intent overlay = new Intent(this, RepetitiveLockerActivity.class);
        overlay.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        PendingIntent pi = PendingIntent.getActivity(
                this, 0, overlay, PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);

//        long trigger = System.currentTimeMillis() + 50;
//        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && am.canScheduleExactAlarms()) {
//            am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, trigger, pi);
//        } else {
//            am.set(AlarmManager.RTC_WAKEUP, trigger, pi);
//        }

        try {
            pi.send(); // Launch immediately
        } catch (PendingIntent.CanceledException e) {
            e.printStackTrace();
        }
        // Delay to launch your relock Activity
//        new Handler(Looper.getMainLooper()).post(() -> {
//            Intent overlay = new Intent(this, RepetitiveLockerActivity.class);
//            overlay.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
//            startActivity(overlay);
//            stopForeground(true);
//            stopSelf();
//        });

        Log.i("FocusLockForegroundService", "we get to after handler");

        return START_STICKY;
    }
}
