package com.example.myapplication.overlays;

import android.app.admin.DevicePolicyManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.os.PowerManager;
import android.util.Log;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.myapplication.PhoneLockActivity;
import com.example.myapplication.R;
import com.example.myapplication.receiver.AdminReceiver;
import com.example.myapplication.services.TimerService;

public class DelayedRepetitiveLockActivity extends AppCompatActivity {
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        TimerService.stopRunning(this);
        Log.i("TinSelnDelayedRepetitiveLockActivity", "this gets called");
        //setContentView(R.layout.activity_main);

        DevicePolicyManager dpm = (DevicePolicyManager) getSystemService(Context.DEVICE_POLICY_SERVICE);
        ComponentName compName = new ComponentName(this, AdminReceiver.class);
        if (dpm.isAdminActive(compName)) {
            Intent serviceIntent = new Intent(this, TimerService.class);
            startForegroundService(serviceIntent);
            dpm.lockNow();
        } else {
            Intent intent = new Intent(DevicePolicyManager.ACTION_ADD_DEVICE_ADMIN);
            intent.putExtra(DevicePolicyManager.EXTRA_DEVICE_ADMIN, compName);
            startActivity(intent);
        }
    }

    @Override
    protected  void onDestroy() {
        Log.i("TinSelnDelayedRepetitiveLockActivity", "we get the onDestroy for Rep");
        DevicePolicyManager dpm = (DevicePolicyManager) getSystemService(Context.DEVICE_POLICY_SERVICE);
        ComponentName compName = new ComponentName(this, AdminReceiver.class);
        if (TimerService.isRunning(getApplicationContext())) {
            if (dpm.isAdminActive(compName)) {
                dpm.lockNow();
            } else {
                Intent intent = new Intent(DevicePolicyManager.ACTION_ADD_DEVICE_ADMIN);
                intent.putExtra(DevicePolicyManager.EXTRA_DEVICE_ADMIN, compName);
                startActivity(intent);
            }

        }
        else {
            TimerService.mIsOverlayActive = false;
            super.onDestroy();
        }

    }

    @Override
    protected void onResume() {

        super.onResume();
        if (getIntent() != null && getIntent().getBooleanExtra("from_notification_preview", false)) {
            return;
        }

        Log.i("TinSelnDelayedRepetitiveLockActivity", "we get the onResume for Rep");
        DevicePolicyManager dpm = (DevicePolicyManager) getSystemService(Context.DEVICE_POLICY_SERVICE);
        ComponentName compName = new ComponentName(this, AdminReceiver.class);
        if (TimerService.isRunning(getApplicationContext())) {
            if (dpm.isAdminActive(compName)) {
                dpm.lockNow();
            } else {
                Intent intent = new Intent(DevicePolicyManager.ACTION_ADD_DEVICE_ADMIN);
                intent.putExtra(DevicePolicyManager.EXTRA_DEVICE_ADMIN, compName);
                startActivity(intent);
            }

        }
    }

    @Override
    protected void onRestart() {
        super.onRestart();
        if (getIntent() != null && getIntent().getBooleanExtra("from_notification_preview", false)) {
            return;
        }
        Log.i("TinSelnDelayedRepetitiveLockActivity", "we get the onRestart for Rep");
        DevicePolicyManager dpm = (DevicePolicyManager) getSystemService(Context.DEVICE_POLICY_SERVICE);
        ComponentName compName = new ComponentName(this, AdminReceiver.class);
        if (TimerService.isRunning(getApplicationContext())) {
            if (dpm.isAdminActive(compName)) {
                dpm.lockNow();
            } else {
                Intent intent = new Intent(DevicePolicyManager.ACTION_ADD_DEVICE_ADMIN);
                intent.putExtra(DevicePolicyManager.EXTRA_DEVICE_ADMIN, compName);
                startActivity(intent);
            }

        }
    }

    @Override
    public void onBackPressed() {
        // Disable back button
        Toast.makeText(this, "Back disabled during focus lock", Toast.LENGTH_SHORT).show();
    }
}
