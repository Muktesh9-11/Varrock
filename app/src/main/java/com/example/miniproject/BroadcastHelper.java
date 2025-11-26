package com.example.miniproject;

import android.content.Context;
import android.content.Intent;

public class BroadcastHelper {

    public static void sendBookingUpdate(Context context, String bookingType, String status) {
        Intent intent = new Intent(TravelBroadcastReceiver.ACTION_BOOKING_UPDATE);
        intent.putExtra("booking_type", bookingType);
        intent.putExtra("status", status);
        context.sendBroadcast(intent);
    }

    public static void sendWalletUpdate(Context context, String transactionType, double amount) {
        Intent intent = new Intent(TravelBroadcastReceiver.ACTION_WALLET_UPDATE);
        intent.putExtra("transaction_type", transactionType);
        intent.putExtra("amount", amount);
        context.sendBroadcast(intent);
    }

    public static void sendLocationUpdate(Context context, String location) {
        Intent intent = new Intent(TravelBroadcastReceiver.ACTION_LOCATION_UPDATE);
        intent.putExtra("location", location);
        context.sendBroadcast(intent);
    }
}
