package com.example.myapplication.services;

import android.app.Service;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.IBinder;
import android.util.Log;

import androidx.annotation.Nullable;

import com.example.myapplication.overlays.LockOverlayActivity;

public class OverlayDisplayService extends Service {

    public static boolean mIsOverlayActive;

    private final BroadcastReceiver screenReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            String action = intent.getAction();
            Log.i("TimerService", "Received broadcast: " + action);

            if (Intent.ACTION_USER_PRESENT.equals(action) && TimerService.isRunning(context)
                    && !mIsOverlayActive) {

                Log.i("TimerService", "Launching overlay...");
                Intent overlay = new Intent(context, LockOverlayActivity.class);
                overlay.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK
                        | Intent.FLAG_ACTIVITY_CLEAR_TASK
                        | Intent.FLAG_ACTIVITY_EXCLUDE_FROM_RECENTS);
                startActivity(overlay);
            }
        }
    };

    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    @Override
    public void onCreate() {
        super.onCreate();

        IntentFilter filter = new IntentFilter();
        filter.addAction(Intent.ACTION_USER_PRESENT);
        filter.addAction(Intent.ACTION_SCREEN_ON);
        filter.addAction(Intent.ACTION_SCREEN_OFF);

        registerReceiver(screenReceiver, filter);
    }

    @Override
    public int onStartCommand(Intent intent, int flag, int startId) {
        if(intent.getAction().equals("SHOW_OVERLAY") && !mIsOverlayActive) {

        }
        return START_STICKY;
    }
}
