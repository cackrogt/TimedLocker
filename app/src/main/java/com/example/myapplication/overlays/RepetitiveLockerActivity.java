package com.example.myapplication.overlays;

import android.app.admin.DevicePolicyManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.myapplication.R;
import com.example.myapplication.receiver.AdminReceiver;
import com.example.myapplication.services.TimerService;

public class RepetitiveLockerActivity extends AppCompatActivity {
    protected void onCreate(Bundle savedInstanceState) {
        Log.i("TinSelnAnkitRepetitiveLockerActivity", "we get the onCreate for Rep");
        super.onCreate(savedInstanceState);
        //setContentView(R.layout.activity_main);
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
            finishActivity(1);
        }
    }
    @Override
    protected  void onDestroy() {
        Log.i("TinSelnAnkitRepetitiveLockerActivity", "we get the onDestroy for Rep");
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
        Log.i("TinSelnAnkitRepetitiveLockerActivity", "we get the onResume for Rep");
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
        super.onResume();
    }

    @Override
    protected void onRestart() {
        Log.i("TinSelnAnkitRepetitiveLockerActivity", "we get the onRestart for Rep");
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
        super.onRestart();
    }

    @Override
    public void onBackPressed() {
        // Disable back button
        Toast.makeText(this, "Back disabled during focus lock", Toast.LENGTH_SHORT).show();
    }
}
