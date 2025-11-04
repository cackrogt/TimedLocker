package com.example.myapplication.receiver;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.util.Log;

import androidx.core.app.NotificationCompat;

import com.example.myapplication.PhoneLockActivity;
import com.example.myapplication.R;
import com.example.myapplication.overlays.DelayedRepetitiveLockActivity;
import com.example.myapplication.overlays.RepetitiveLockerActivity;

public class DelayedLockReceiver extends BroadcastReceiver {

    private static final String CHANNEL_ID = "delayed_lock_channel";
    @Override
    public void onReceive(Context context, Intent intent) {
        Log.i("TinSelnAnkitDelayedLockReceiver", "Alarm fired — showing full-screen lock activity");

        Intent fullScreenIntent = new Intent(context, DelayedRepetitiveLockActivity.class);
        fullScreenIntent.putExtra("from_notification_preview", true);
        fullScreenIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);

        PendingIntent fullScreenPendingIntent = PendingIntent.getActivity(
                context, 0, fullScreenIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        NotificationManager notificationManager =
                (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);

        // Create the channel if needed
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    "Delayed Lock Notifications",
                    NotificationManager.IMPORTANCE_HIGH);
            channel.setDescription("Used for showing full-screen lock alerts");
            notificationManager.createNotificationChannel(channel);
        }

        Notification notification = new NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.bell)
                .setContentTitle("Focus Lock Starting")
                .setContentText("Locking the screen now for focus mode.")
                .setPriority(NotificationCompat.PRIORITY_LOW)
                .setCategory(NotificationCompat.CATEGORY_ALARM)
                .setFullScreenIntent(fullScreenPendingIntent, true)
                .setAutoCancel(true)
                .build();

        // Show the notification — this wakes the screen and launches the activity
        notificationManager.notify(42, notification);
    }
}