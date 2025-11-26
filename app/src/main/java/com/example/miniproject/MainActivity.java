package com.example.miniproject;

import android.annotation.SuppressLint;
import android.os.Bundle;

import android.content.IntentFilter;
import android.content.Intent;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {
    private TravelBroadcastReceiver travelReceiver;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        registerChargerReceiver();
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }
    @SuppressLint("UnspecifiedRegisterReceiverFlag")
    private void registerChargerReceiver() {
        travelReceiver = new TravelBroadcastReceiver();
        IntentFilter filter = new IntentFilter();
        filter.addAction(Intent.ACTION_POWER_CONNECTED);
        filter.addAction(Intent.ACTION_POWER_DISCONNECTED);
        filter.addAction(TravelBroadcastReceiver.ACTION_BOOKING_UPDATE);
        filter.addAction(TravelBroadcastReceiver.ACTION_WALLET_UPDATE);
        filter.addAction(TravelBroadcastReceiver.ACTION_LOCATION_UPDATE);

        registerReceiver(travelReceiver, filter);
    }
}