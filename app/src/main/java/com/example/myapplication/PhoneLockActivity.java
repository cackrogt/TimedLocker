package com.example.myapplication;

import android.Manifest;
import android.app.AlarmManager;
import android.app.PendingIntent;
import android.app.admin.DevicePolicyManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.util.Log;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.RequiresPermission;
import androidx.appcompat.app.AppCompatActivity;

import com.example.myapplication.overlays.RepetitiveLockerActivity;
import com.example.myapplication.overlays.SetTimerActivity;
import com.example.myapplication.overlays.SetTimerForLater;
import com.example.myapplication.receiver.AdminReceiver;
import com.example.myapplication.receiver.DelayedLockReceiver;
import com.example.myapplication.services.DelayedTimerService;
import com.example.myapplication.services.TimerService;
import com.google.android.material.materialswitch.MaterialSwitch;

public class PhoneLockActivity extends AppCompatActivity {

    DevicePolicyManager dpm;
    ComponentName compName;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        //Log.i("TinSelnAnkitPhoneLockActivity", "we start scheduling 0");
        super.onCreate(savedInstanceState);
        TimerService.stopRunning(this);

        dpm = (DevicePolicyManager) getSystemService(Context.DEVICE_POLICY_SERVICE);
        TimerService.mDPM = dpm;
        compName = new ComponentName(this, AdminReceiver.class);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) { // Android 13+
            if (checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED) {
                requestPermissions(
                        new String[]{android.Manifest.permission.POST_NOTIFICATIONS},
                        1001 // any unique request code
                );
            }
        }
        if (!Settings.canDrawOverlays(this)) {
            Intent intent = new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:" + getApplication().getPackageName()));
            startActivity(intent);
        }
        setUpUI();
    }

    private void setUpUI() {
        setContentView(R.layout.activity_main);
        handleBasicLockButtons();
        handleMusicToggleButton();
        handleDelayedLockButton();
        updateTimerValues();
        toggleBetweenLockVsOverlay();
    }

    private void toggleBetweenLockVsOverlay() {
        MaterialSwitch ms = findViewById(R.id.lockOrOverlay);
        ms.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                TimerService.mOverlayOrLock = 1;
            }
            else {
                TimerService.mOverlayOrLock = 0;
            }
        });
    }

    private void handleBasicLockButtons() {
        Button lockButton = findViewById(R.id.lock_button);

        lockButton.setOnClickListener(v -> {
            if (dpm.isAdminActive(compName)) {
                Intent serviceIntent = new Intent(this, TimerService.class);
                startForegroundService(serviceIntent);
                dpm.lockNow();
            } else {
                Intent intent = new Intent(DevicePolicyManager.ACTION_ADD_DEVICE_ADMIN);
                intent.putExtra(DevicePolicyManager.EXTRA_DEVICE_ADMIN, compName);
                startActivity(intent);
            }
        });

        TextView launchTimerView = findViewById(R.id.lockForText);
        launchTimerView.setOnClickListener((v)->{
            Intent setTimerActivity = new Intent(this, SetTimerActivity.class);
            startActivity(setTimerActivity);
        });
    }

    private void handleMusicToggleButton() {
        ImageButton musicToggle = findViewById(R.id.playTick);
        musicToggle.setImageResource(R.drawable.volume_off);
        musicToggle.setOnClickListener((v)->{
            TimerService.mIsMusicSet = !TimerService.mIsMusicSet;
            updateButtonIcon(TimerService.mIsMusicSet, musicToggle);
        });
    }

    private void handleDelayedLockButton() {
        Button lockButton = findViewById(R.id.lock_button2);


        lockButton.setOnClickListener(v -> {
            if (dpm.isAdminActive(compName)) {
                scheduleLockAfterDelay(DelayedTimerService.setTimerDuration);
            } else {
                Intent intent = new Intent(DevicePolicyManager.ACTION_ADD_DEVICE_ADMIN);
                intent.putExtra(DevicePolicyManager.EXTRA_DEVICE_ADMIN, compName);
                startActivity(intent);
            }
        });

        TextView launchTimerView = findViewById(R.id.lockAfterText);
        launchTimerView.setOnClickListener((v)->{
            Intent setTimerActivity = new Intent(this, SetTimerForLater.class);
            startActivity(setTimerActivity);
        });
    }
    @Override
    protected void onResume() {
        //Log.i("TinSelnAnkitPhoneLockActivity", "we start scheduling -1");
        super.onResume();
        setUpUI();
    }

    private void updateTimerValues() {
        long ms = DelayedTimerService.setTimerDuration;
        long mins = ms / 60000;
        long secs = (ms % 60000) / 1000;

        TextView view = findViewById(R.id.lockAfterText);
        view.setText(mins + " mins " + secs + " secs");

        long ms2 = TimerService.setTimerDuration;
        long mins2 = ms2 / 60000;
        long secs2 = (ms2 % 60000) / 1000;

        TextView view2 = findViewById(R.id.lockForText);
        view2.setText(mins2 + " mins " + secs2 + " secs");
    }
    @RequiresPermission(Manifest.permission.SCHEDULE_EXACT_ALARM)
    private void scheduleLockAfterDelay(long delayMillis) {
        Intent intent = new Intent(this, DelayedLockReceiver.class);
        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                this, 0, intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        AlarmManager alarmManager = (AlarmManager) getSystemService(ALARM_SERVICE);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) { // Android 12+
            if (!alarmManager.canScheduleExactAlarms()) {
                Intent intent2 = new Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM);
                startActivity(intent2);
                return; // wait until user grants it
            }
            else {
                //Log.i("TinSelnAnkitPhoneLockActivity", "we start scheduling 9");
            }
        }
        //Log.i("TinSelnAnkitPhoneLockActivity", "we start scheduling 3");

        alarmManager.setExactAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                System.currentTimeMillis() + delayMillis,
                pendingIntent
        );
        //Log.i("TinSelnAnkitPhoneLockActivity", "we start scheduling 4");
    }

    @Override
    public void onRequestPermissionsResult(int requestCode,
                                           @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == 1001) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                Log.i("TinSelnAnkitPhoneLockActivity", "Notification permission granted");
            } else {
                Toast.makeText(this,
                        "Notifications disabled — timer service may not show alerts.",
                        Toast.LENGTH_LONG).show();
            }
        }
    }

    private void updateButtonIcon(boolean shouldPlay, ImageButton musicToggle) {
        if(shouldPlay) {
            musicToggle.setImageResource(R.drawable.volume_up);
        }
        else {
            musicToggle.setImageResource(R.drawable.volume_off);
        }
    }
}