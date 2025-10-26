package com.example.myapplication.services;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.media.MediaPlayer;
import android.os.Build;
import android.os.CountDownTimer;
import android.os.IBinder;
import android.util.Log;

import androidx.annotation.Nullable;

import com.example.myapplication.PhoneLockActivity;
import com.example.myapplication.R;
import com.example.myapplication.overlays.LockOverlayActivity;
import com.example.myapplication.overlays.RepetitiveLockerActivity;


public class TimerService extends Service{

    private CountDownTimer mTimer;
    private MediaPlayer mTickPlayer, mRingPlayer;
    private static boolean mIsTimerRunning;
    public static boolean mIsOverlayActive;
    static Context mAppContext;
    public static boolean mIsMusicSet = false;

    public static long setTimerDuration = 15*60*1000;
    public static long setTimerToStartActivity = 15*60*1000;

    private final BroadcastReceiver screenReceiverRepetitiveLock = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            String action = intent.getAction();
            Log.i("TimerService", "Received broadcast: " + action);

            if (!isRunning(context)) return;

            if (Intent.ACTION_USER_PRESENT.equals(action)/* || Intent.ACTION_SCREEN_ON.equals(action)*/) {
//                if (!mIsOverlayActive) {
//                    Log.i("TimerService", "Re-launching focus lock overlay after unlock...");
//                    Intent overlay = new Intent(context, RepetitiveLockerActivity.class);
//                    overlay.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK
//                            | Intent.FLAG_ACTIVITY_CLEAR_TASK
//                            | Intent.FLAG_ACTIVITY_EXCLUDE_FROM_RECENTS);
//                    startActivity(overlay);
//                    mIsOverlayActive = true;
                    Intent serviceIntent = new Intent(context, FocusLockForegroundService.class);
                    context.startForegroundService(serviceIntent);
//                }
            }
//            String action = intent.getAction();
//            Log.i("TimerService", "Received broadcast: " + action);
//
//            if (Intent.ACTION_USER_PRESENT.equals(action) && isRunning(context)
//                    && !mIsOverlayActive) {
//
//                Log.i("TimerService", "Launching overlay...");
//                Intent overlay = new Intent(context, RepetitiveLockerActivity.class);
//                overlay.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK
//                        | Intent.FLAG_ACTIVITY_CLEAR_TASK
//                        | Intent.FLAG_ACTIVITY_EXCLUDE_FROM_RECENTS);
//                startActivity(overlay);
//            }
        }
    };

    public static void stopRunning(Context context) {
        mIsTimerRunning = false;
        context.getSharedPreferences("AppPrefs", MODE_PRIVATE)
                .edit().putBoolean("TIMER_RUNNING", false).apply();
    }

    @Override
    public void onCreate() {
        super.onCreate();

        IntentFilter filter = new IntentFilter();
        filter.addAction(Intent.ACTION_USER_PRESENT);
        filter.addAction(Intent.ACTION_SCREEN_ON);
        filter.addAction(Intent.ACTION_SCREEN_OFF);

        registerReceiver(screenReceiverRepetitiveLock, filter);
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        mAppContext = getApplicationContext();
        if(intent!=null && "STOP_TIMER".equals(intent.getAction())) {
            Log.i("TimerService", "we do get stop timer");
            stopEverything();
            return START_NOT_STICKY;
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            String channelId = "lock_timer_channel";
            NotificationChannel channel = new NotificationChannel(
                    channelId,
                    "Lock Timer",
                    NotificationManager.IMPORTANCE_LOW
            );
            NotificationManager manager = getSystemService(NotificationManager.class);
            if (manager != null) {
                manager.createNotificationChannel(channel);
            }

            Notification notification = new Notification.Builder(this, channelId)
                    .setContentTitle("Focus mode active")
                    .setContentText("22 minutes remaining")
                    //.setSmallIcon(R.drawable.ic_timer) // put your icon here
                    .build();
            startForeground(1, notification);
        }
        if (mIsMusicSet) {
            mTimer = new CountDownTimer(setTimerDuration, 4000) {
                public void onTick(long millisUntilFinished) {
                    playTick();
                }

                @Override
                public void onFinish() {
                    mIsTimerRunning = false;
                    getSharedPreferences("AppPrefs", MODE_PRIVATE).edit().putBoolean("TIMER_RUNNING", false).apply();
                    playRing();
                    stopSelf();
                }
            }.start();

        }
        else {
            mTimer = new CountDownTimer(setTimerDuration, 4000) {
                @Override
                public void onFinish() {
                    mIsTimerRunning = false;
                    getSharedPreferences("AppPrefs", MODE_PRIVATE).edit().putBoolean("TIMER_RUNNING", false).apply();
                }

                @Override
                public void onTick(long millisUntilFinished) {

                }
            }.start();
        }
        mIsTimerRunning = true;
        getSharedPreferences("AppPrefs", MODE_PRIVATE).edit().putBoolean("TIMER_RUNNING", true).apply();
        return START_STICKY;
    }

    private void playTick() {
        if (mTickPlayer == null) {
            // provide user with option to choose which tick sound it is.
            mTickPlayer = MediaPlayer.create(this, R.raw.tick_sound);
        }
        mTickPlayer.start();
    }

    private void playRing() {
        if (mRingPlayer == null) {
            mRingPlayer = MediaPlayer.create(this, R.raw.ring_sound);
        }
        mRingPlayer.start();
    }

    public static boolean isRunning(Context context) {
        if (mIsTimerRunning) return true;
        SharedPreferences prefs = context.getSharedPreferences("AppPrefs", MODE_PRIVATE);
        return prefs.getBoolean("TIMER_RUNNING", false);
    }

    @Override
    public void onDestroy() {
        mIsTimerRunning = false;
        getSharedPreferences(
                "AppPrefs", MODE_PRIVATE).edit().putBoolean("TIMER_RUNNING", false).apply();
        super.onDestroy();
    }

    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    public void stopEverything() {
        // Cancel timer
        if (mTimer != null) {
            mTimer.cancel();
            mTimer = null;
        }

        // Release tick player
        if (mTickPlayer != null) {
            mTickPlayer.release();
            mTickPlayer = null;
        }

        // Release ring player
        if (mRingPlayer != null) {
            mRingPlayer.release();
            mRingPlayer = null;
        }

        // Reset flags
        mIsTimerRunning = false;
        getSharedPreferences("AppPrefs", MODE_PRIVATE)
                .edit()
                .putBoolean("TIMER_RUNNING", false)
                .apply();

        // Stop the foreground service
        stopForeground(true);
        stopSelf();
    }
}
