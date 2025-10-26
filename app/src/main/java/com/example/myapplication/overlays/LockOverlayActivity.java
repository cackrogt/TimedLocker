package com.example.myapplication.overlays;

import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.myapplication.R;
import com.example.myapplication.services.TimerService;

public class LockOverlayActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_overlay);
        setShowWhenLocked(true);
        setTurnScreenOn(true);
        Button unlockBtn = findViewById(R.id.unlock_button);
        unlockBtn.setEnabled(false);
        TimerService.mIsOverlayActive = true;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            startLockTask();
        }
        new Handler().postDelayed(
                () -> {
                    unlockBtn.setEnabled(true);
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                        stopLockTask();
                    }
                }, 1*15*1000);
        unlockBtn.setOnClickListener(v->{
            Intent stopIntent = new Intent(this, TimerService.class);
            stopIntent.setAction("STOP_TIMER");
            startService(stopIntent);
            finish();
        });
    }

    @Override
    protected  void onDestroy() {
        TimerService.mIsOverlayActive = false;
        super.onDestroy();
    }

    @Override
    public void onBackPressed() {
        // Disable back button
        Toast.makeText(this, "Back disabled during focus lock", Toast.LENGTH_SHORT).show();
    }
}
