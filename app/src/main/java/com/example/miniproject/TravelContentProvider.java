package com.example.miniproject;

import android.content.ContentProvider;
import android.content.ContentValues;
import android.content.UriMatcher;
import android.database.Cursor;
import android.database.MatrixCursor;
import android.net.Uri;
import android.util.Log;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

public class TravelContentProvider extends ContentProvider {

    private static final String AUTHORITY = "com.example.miniproject.provider";
    private static final String BASE_PATH = "travel";
    public static final Uri CONTENT_URI = Uri.parse("content://" + AUTHORITY + "/" + BASE_PATH);

    // URI matcher codes
    private static final int TRAVEL_DATA = 1;
    private static final int TRAVEL_DATA_ID = 2;

    private static final UriMatcher uriMatcher = new UriMatcher(UriMatcher.NO_MATCH);
    static {
        uriMatcher.addURI(AUTHORITY, BASE_PATH, TRAVEL_DATA);
        uriMatcher.addURI(AUTHORITY, BASE_PATH + "/#", TRAVEL_DATA_ID);
    }

    @Override
    public boolean onCreate() {
        Log.d("ContentProvider", "Travel Content Provider Created");
        return true;
    }

    @Nullable
    @Override
    public Cursor query(@NonNull Uri uri, @Nullable String[] projection, @Nullable String selection,
                        @Nullable String[] selectionArgs, @Nullable String sortOrder) {

        MatrixCursor cursor = new MatrixCursor(new String[]{
                "_id", "type", "from", "to", "date", "price", "status"
        });

        // Add sample data
        cursor.addRow(new Object[]{1, "Train", "Mumbai", "Delhi", "2023-12-25", "1500", "Confirmed"});
        cursor.addRow(new Object[]{2, "Flight", "Delhi", "Bangalore", "2023-12-26", "4500", "Pending"});
        cursor.addRow(new Object[]{3, "Bus", "Pune", "Goa", "2023-12-27", "800", "Confirmed"});

        return cursor;
    }

    @Nullable
    @Override
    public String getType(@NonNull Uri uri) {
        return "vnd.android.cursor.dir/vnd.com.example.miniproject.travel";
    }

    @Nullable
    @Override
    public Uri insert(@NonNull Uri uri, @Nullable ContentValues values) {
        // For demo purposes - in real app, insert into database
        Log.d("ContentProvider", "Insert called with values: " + values);
        return Uri.withAppendedPath(CONTENT_URI, "1");
    }

    @Override
    public int delete(@NonNull Uri uri, @Nullable String selection, @Nullable String[] selectionArgs) {
        // For demo purposes
        return 1;
    }

    @Override
    public int update(@NonNull Uri uri, @Nullable ContentValues values,
                      @Nullable String selection, @Nullable String[] selectionArgs) {
        // For demo purposes
        return 1;
    }
}