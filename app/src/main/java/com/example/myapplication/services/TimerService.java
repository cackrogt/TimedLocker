package com.example.myapplication.services;

import static android.view.ViewGroup.LayoutParams.MATCH_PARENT;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.app.admin.DevicePolicyManager;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.graphics.PixelFormat;
import android.media.MediaPlayer;
import android.os.Build;
import android.os.CountDownTimer;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.WindowManager;

import androidx.annotation.Nullable;
import androidx.core.app.NotificationCompat;

import com.example.myapplication.R;
import com.example.myapplication.overlays.RepetitiveLockerActivity;


public class TimerService extends Service{

    private CountDownTimer mTimer;

    public static DevicePolicyManager mDPM;
    private MediaPlayer mTickPlayer, mRingPlayer;
    private static boolean mIsTimerRunning;
    public static boolean mIsOverlayActive;
    static Context mAppContext;
    public static boolean mIsMusicSet = false;

    public static long setTimerDuration = 15*60*1000;
    public static long setTimerToStartActivity = 15*60*1000;
    public static int mOverlayOrLock = 0; // 0 -> lock, 1-> Overlay;

    private static final String CHANNEL_ID = "focus_lock_service_channel";

    private final BroadcastReceiver screenReceiverRepetitiveLock = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            String action = intent.getAction();
            Log.i("TinSelnAnkitTimerService", "Received broadcast: " + action);

            if (!isRunning(context)) return;
            Log.i("TinSelnAnkitTimerService", "Running Context Present: " + action);
            if (Intent.ACTION_USER_PRESENT.equals(action)) {
                Log.i("TinSelnAnkitTimerService", "user action Match: " + action);
                // Intent serviceIntent = new Intent(context, FocusLockForegroundService.class);
                // context.startForegroundService(serviceIntent);
//                Intent serviceIntent = new Intent(context, RepetitiveLockerActivity.class);
//                serviceIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
//                context.startActivity(serviceIntent);

//                Intent lockIntent = new Intent(context, RepetitiveLockerActivity.class);
//                lockIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK
//                        | Intent.FLAG_ACTIVITY_CLEAR_TOP
//                        | Intent.FLAG_ACTIVITY_EXCLUDE_FROM_RECENTS);
//
//// Optional: delay a few ms to ensure unlock animation finishes
//                new Handler(Looper.getMainLooper()).postDelayed(() -> {
//                    try {
//                        Log.i("TinSelnLooperTimerService", " We try to start the activity");
//                        context.startActivity(lockIntent);
//                    }
//                    catch(Exception e) {
//                        Log.i("TinSelnLooperTimerService", " E when we try to start: " + e.getMessage());
//                    }
//                }, 1000);
                if(mOverlayOrLock == 0) {
                    mDPM.lockNow();
                }
                if(mOverlayOrLock == 1) {
                    Log.i("TinSelnLooperTimerService", " We try to start the wmoverlay");
                    WindowManager wm = (WindowManager) getSystemService(WINDOW_SERVICE);
                    WindowManager.LayoutParams p = new WindowManager.LayoutParams(
                            MATCH_PARENT, MATCH_PARENT,
                            Build.VERSION.SDK_INT >= 26 ?
                                    WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY :
                                    WindowManager.LayoutParams.TYPE_PHONE,
                            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE |
                                    WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL |
                                    WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
                            PixelFormat.TRANSLUCENT);

                    View overlay = LayoutInflater.from(context).inflate(R.layout.activity_overlay, null);
                    wm.addView(overlay, p);
                }
                //mDPM.lockNow();
            }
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
        createNotificationChannel();
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    "Focus Lock Service",
                    NotificationManager.IMPORTANCE_LOW
            );
            channel.setDescription("Maintains focus lock active in background");
            NotificationManager manager = getSystemService(NotificationManager.class);
            manager.createNotificationChannel(channel);
        }
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        mAppContext = getApplicationContext();
        if(intent!=null && "STOP_TIMER".equals(intent.getAction())) {
            Log.i("TinSelnAnkitTimerService", "we do get stop timer");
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
                    .setSmallIcon(R.drawable.bell)
                    .setOngoing(true)
                    .setPriority(Notification.PRIORITY_LOW)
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
                    unregisterReceiver(screenReceiverRepetitiveLock);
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
                    unregisterReceiver(screenReceiverRepetitiveLock);
                    stopSelf();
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
