package com.example.miniproject;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.Manifest;
import android.content.pm.PackageManager;
import androidx.core.content.ContextCompat;

import android.content.Intent;
import android.graphics.Color;
import android.os.Build;
import android.os.IBinder;
import android.util.Log;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;

public class WalletNotificationService extends Service {

    private static final String CHANNEL_ID = "wallet_transactions_channel";
    private static final int NOTIFICATION_ID = 1001;

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        Log.d("WalletService", "Service Started");

        if (intent != null) {
            String action = intent.getStringExtra("action");
            String amount = intent.getStringExtra("amount");
            String message = intent.getStringExtra("message");
            boolean isSuccess = intent.getBooleanExtra("isSuccess", true);

            if (action != null) {
                showTransactionNotification(action, amount, message, isSuccess);
            }
        }

        stopSelf();
        return START_NOT_STICKY;
    }

    private void showTransactionNotification(String action, String amount, String message, boolean isSuccess) {
        try {
            createNotificationChannel();

            // Create intent for when notification is clicked
            Intent intent = new Intent(this, WalletFragment.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            PendingIntent pendingIntent = PendingIntent.getActivity(this, 0, intent,
                    PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

            // Determine title and icon based on action
            String title;
            int color = Color.GREEN;

            if ("add_money".equals(action)) {
                title = "💰 Money Added";
                color = Color.GREEN;
            } else if ("withdraw_money".equals(action)) {
                title = "💸 Money Withdrawn";
                color = Color.RED;
            } else {
                title = "Wallet Update";
                color = Color.BLUE;
            }

            // Build notification
            NotificationCompat.Builder builder = new NotificationCompat.Builder(this, CHANNEL_ID)
                    .setSmallIcon(android.R.drawable.ic_dialog_info)
                    .setContentTitle(title)
                    .setContentText(message)
                    .setStyle(new NotificationCompat.BigTextStyle().bigText(message))
                    .setPriority(NotificationCompat.PRIORITY_HIGH)
                    .setContentIntent(pendingIntent)
                    .setAutoCancel(true)
                    .setColor(color)
                    .setVibrate(new long[]{0, 300, 200, 300})
                    .setDefaults(NotificationCompat.DEFAULT_SOUND);

            // Show notification
            NotificationManagerCompat notificationManager = NotificationManagerCompat.from(this);
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED) {
                notificationManager.notify(NOTIFICATION_ID, builder.build());
            } else {
                // If permission is not granted, you can log it.
                // You cannot request permission from a Service.
                Log.w("WalletService", "POST_NOTIFICATIONS permission not granted. Cannot show notification.");
            }

        } catch (Exception e) {
            Log.e("WalletService", "Error showing notification: " + e.getMessage());
        }
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    "Wallet Transactions",
                    NotificationManager.IMPORTANCE_HIGH
            );
            channel.setDescription("Notifications for wallet transactions");
            channel.enableLights(true);
            channel.setLightColor(Color.GREEN);
            channel.enableVibration(true);

            NotificationManager notificationManager = getSystemService(NotificationManager.class);
            notificationManager.createNotificationChannel(channel);
        }
    }


}