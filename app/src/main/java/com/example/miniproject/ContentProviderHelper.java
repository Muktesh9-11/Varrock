package com.example.miniproject;

import android.content.ContentResolver;
import android.database.Cursor;
import android.util.Log;

public class ContentProviderHelper {

    public static void queryTravelData(ContentResolver contentResolver) {
        try {
            Cursor cursor = contentResolver.query(
                    TravelContentProvider.CONTENT_URI,
                    null, null, null, null
            );

            if (cursor != null) {
                while (cursor.moveToNext()) {
                    int id = cursor.getInt(cursor.getColumnIndexOrThrow("_id"));
                    String type = cursor.getString(cursor.getColumnIndexOrThrow("type"));
                    String from = cursor.getString(cursor.getColumnIndexOrThrow("from"));
                    String to = cursor.getString(cursor.getColumnIndexOrThrow("to"));
                    String date = cursor.getString(cursor.getColumnIndexOrThrow("date"));
                    int price = cursor.getInt(cursor.getColumnIndexOrThrow("price"));
                    String status = cursor.getString(cursor.getColumnIndexOrThrow("status"));

                    Log.d("ContentProvider", String.format(
                            "ID: %d, Type: %s, From: %s, To: %s, Date: %s, Price: %d, Status: %s",
                            id, type, from, to, date, price, status
                    ));
                }
                cursor.close();
            }
        } catch (Exception e) {
            Log.e("ContentProvider", "Error querying data: " + e.getMessage());
        }
    }
}