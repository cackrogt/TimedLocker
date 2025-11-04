package com.example.myapplication.overlays;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.myapplication.R;
import com.example.myapplication.services.DelayedTimerService;
import com.example.myapplication.services.TimerService;

import java.util.concurrent.Delayed;

public class SetTimerForLater extends AppCompatActivity {
    protected void onCreate(Bundle savedInstance) {
        super.onCreate(savedInstance);
        setContentView(R.layout.timer_view);
        Button setValues = findViewById(R.id.setTimerButton);
        setValues.setOnClickListener((v)->{
            setNewTimerValues();
        });
    }

    private void setNewTimerValues() {
        EditText minutes = findViewById(R.id.minInput);
        EditText seconds = findViewById(R.id.secInput);

        String minVal = minutes.getText().toString().trim();
        String secVal = seconds.getText().toString().trim();

        long minValLong = minVal.isEmpty() ? 0 : Long.parseLong(minVal);
        long secValLong = secVal.isEmpty() ? 15 : Long.parseLong(secVal);

        long time = (minValLong*60*1000) + (secValLong*1000);
        DelayedTimerService.setTimerDuration = time;
        finish();
    }
}
