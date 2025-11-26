package com.example.miniproject;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Environment;
import android.util.Log;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class StorageManager {

    private Context context;

    public StorageManager(Context context) {
        this.context = context;
    }

    // Save booking receipt as image
    public String saveBookingReceipt(Booking booking) {
        try {
            // Create receipt content
            String receiptContent = createReceiptContent(booking);

            // Save to internal storage
            String fileName = "receipt_" + booking.getBookingType().toLowerCase() + "_" +
                    System.currentTimeMillis() + ".txt";
            FileOutputStream fos = context.openFileOutput(fileName, Context.MODE_PRIVATE);
            fos.write(receiptContent.getBytes());
            fos.close();

            Log.d("StorageManager", "Receipt saved: " + fileName);
            return fileName;

        } catch (IOException e) {
            Log.e("StorageManager", "Error saving receipt: " + e.getMessage());
            return null;
        }
    }

    // Read booking receipt
    public String readBookingReceipt(String fileName) {
        try {
            FileInputStream fis = context.openFileInput(fileName);
            StringBuilder content = new StringBuilder();
            int ch;
            while ((ch = fis.read()) != -1) {
                content.append((char) ch);
            }
            fis.close();
            return content.toString();

        } catch (IOException e) {
            Log.e("StorageManager", "Error reading receipt: " + e.getMessage());
            return null;
        }
    }

    // Save image to external storage

    // Load image from storage
    public Bitmap loadImageFromStorage(String fileName) {
        try {
            FileInputStream fis = context.openFileInput(fileName);
            Bitmap bitmap = BitmapFactory.decodeStream(fis);
            fis.close();
            return bitmap;
        } catch (IOException e) {
            Log.e("StorageManager", "Error loading image: " + e.getMessage());
            return null;
        }
    }

    private String createReceiptContent(Booking booking) {
        return String.format(
                "=== VARROCK TRAVEL RECEIPT ===\n\n" +
                        "Booking ID: VR%d\n" +
                        "Booking Type: %s\n" +
                        "Route: %s → %s\n" +
                        "Journey Date: %s\n" +
                        "Passengers: %d\n" +
                        "Total Amount: ₹%.2f\n" +
                        "Booking Date: %s\n" +
                        "Status: %s\n" +
                        "Details: %s\n\n" +
                        "Generated on: %s\n\n" +
                        "Thank you for choosing Varrock Travel!",
                booking.getId(),
                booking.getBookingType(),
                booking.getFromCity(),
                booking.getToCity(),
                booking.getJourneyDate(),
                booking.getPassengers(),
                booking.getPrice(),
                booking.getBookingDate(),
                booking.getStatus(),
                booking.getBookingDetails(),
                new SimpleDateFormat("dd-MM-yyyy HH:mm", Locale.getDefault()).format(new Date())
        );
    }

    private boolean isExternalStorageWritable() {
        String state = Environment.getExternalStorageState();
        return Environment.MEDIA_MOUNTED.equals(state);
    }

    private boolean isExternalStorageReadable() {
        String state = Environment.getExternalStorageState();
        return Environment.MEDIA_MOUNTED.equals(state) ||
                Environment.MEDIA_MOUNTED_READ_ONLY.equals(state);
    }
}