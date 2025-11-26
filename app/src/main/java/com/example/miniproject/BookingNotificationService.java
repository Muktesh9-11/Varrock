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

public class BookingNotificationService extends Service {

    private static final String CHANNEL_ID = "booking_notifications_channel";
    private static final int BOOKING_NOTIFICATION_ID = 1002;

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        Log.d("BookingService", "Booking Service Started");

        if (intent != null) {
            String bookingType = intent.getStringExtra("booking_type");
            String from = intent.getStringExtra("from");
            String to = intent.getStringExtra("to");
            String date = intent.getStringExtra("date");
            String passengers = intent.getStringExtra("passengers");

            if (bookingType != null) {
                showBookingNotification(bookingType, from, to, date, passengers);
            }
        }

        stopSelf();
        return START_NOT_STICKY;
    }

    private void showBookingNotification(String bookingType, String from, String to, String date, String passengers) {
        try {
            createBookingNotificationChannel();

            // Create intent for when notification is clicked
            Intent intent = new Intent(this, HomeActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            PendingIntent pendingIntent = PendingIntent.getActivity(this, 0, intent,
                    PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

            String title = "Booking Search";
            String message = String.format("Searching %s from %s to %s on %s for %s",
                    bookingType, from, to, date, passengers);

            // Build notification
            NotificationCompat.Builder builder = new NotificationCompat.Builder(this, CHANNEL_ID)
                    .setSmallIcon(android.R.drawable.ic_dialog_info)
                    .setContentTitle(title)
                    .setContentText(message)
                    .setStyle(new NotificationCompat.BigTextStyle().bigText(message))
                    .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                    .setContentIntent(pendingIntent)
                    .setAutoCancel(true)
                    .setColor(Color.BLUE)
                    .setDefaults(NotificationCompat.DEFAULT_SOUND);

            // Show notification
            NotificationManagerCompat notificationManager = NotificationManagerCompat.from(this);
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED) {
                notificationManager.notify(BOOKING_NOTIFICATION_ID, builder.build());
            } else {
                // Since a Service has no UI, it cannot request permission.
                // We can only log that the notification was blocked.
                Log.w("BookingService", "POST_NOTIFICATIONS permission not granted. Cannot show notification.");
            }

        } catch (Exception e) {
            Log.e("BookingService", "Error showing booking notification: " + e.getMessage());
        }
    }

    private void createBookingNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    "Booking Notifications",
                    NotificationManager.IMPORTANCE_DEFAULT
            );
            channel.setDescription("Notifications for travel bookings");

            NotificationManager notificationManager = getSystemService(NotificationManager.class);
            notificationManager.createNotificationChannel(channel);
        }
    }
}
