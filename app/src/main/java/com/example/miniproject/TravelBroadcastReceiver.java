package com.example.miniproject;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.util.Log;
import android.widget.Toast;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.content.ContextCompat;
import android.Manifest;
import android.content.pm.PackageManager;

public class TravelBroadcastReceiver extends BroadcastReceiver {

    public static final String ACTION_BOOKING_UPDATE = "com.example.miniproject.BOOKING_UPDATE";
    public static final String ACTION_WALLET_UPDATE = "com.example.miniproject.WALLET_UPDATE";
    public static final String ACTION_LOCATION_UPDATE = "com.example.miniproject.LOCATION_UPDATE";

    @Override
    public void onReceive(Context context, Intent intent) {
        String action = intent.getAction();
        Log.d("BroadcastReceiver", "Received action: " + action);

        if (action != null) {
            switch (action) {
                case ACTION_BOOKING_UPDATE:
                    handleBookingUpdate(context, intent);
                    break;
                case ACTION_WALLET_UPDATE:
                    handleWalletUpdate(context, intent);
                    break;
                case ACTION_LOCATION_UPDATE:
                    handleLocationUpdate(context, intent);
                    break;
                case Intent.ACTION_POWER_CONNECTED:
                    // Show toast for charger connected
                    Toast.makeText(context, "Charger Connected", Toast.LENGTH_SHORT).show();
                    Log.d("ChargerStatus", "Charger Connected");
                    break;
                case Intent.ACTION_POWER_DISCONNECTED:
                    // Show toast for charger disconnected
                    Toast.makeText(context, "Charger Disconnected", Toast.LENGTH_SHORT).show();
                    Log.d("ChargerStatus", "Charger Disconnected");
                    break;
            }
        }
    }

    private void handleBookingUpdate(Context context, Intent intent) {
        String bookingType = intent.getStringExtra("booking_type");
        String status = intent.getStringExtra("status");

        String message = "Booking " + bookingType + " is " + status;
        Toast.makeText(context, message, Toast.LENGTH_SHORT).show();
        showNotification(context, "Booking Update", message);
    }

    private void handleWalletUpdate(Context context, Intent intent) {
        String transactionType = intent.getStringExtra("transaction_type");
        double amount = intent.getDoubleExtra("amount", 0);

        String message = String.format("%s: ₹%.2f", transactionType, amount);
        Toast.makeText(context, message, Toast.LENGTH_SHORT).show();
    }

    private void handleLocationUpdate(Context context, Intent intent) {
        String location = intent.getStringExtra("location");
        showNotification(context, "Location Update", "You're near " + location);
    }

    private void showNotification(Context context, String title, String message) {
        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, "broadcast_channel")
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle(title)
                .setContentText(message)
                .setPriority(NotificationCompat.PRIORITY_DEFAULT);

        if (ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED) {
            NotificationManagerCompat.from(context).notify(2001, builder.build());
        } else {
            Log.w("TravelBroadcastReceiver", "POST_NOTIFICATIONS permission not granted. Cannot show notification.");
        }
    }
}