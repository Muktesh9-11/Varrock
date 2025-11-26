package com.example.miniproject;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;
import java.util.ArrayList;
import java.util.List;

public class TravelDatabaseHelper extends SQLiteOpenHelper {

    // Database Information
    private static final String DATABASE_NAME = "VarrockTravel.db";
    private static final int DATABASE_VERSION = 1;

    // Table Names
    private static final String TABLE_BOOKINGS = "bookings";
    private static final String TABLE_USERS = "users";
    private static final String TABLE_WALLET = "wallet";
    private static final String TABLE_TRANSACTIONS = "transactions";

    // Common column names
    private static final String KEY_ID = "id";
    private static final String KEY_CREATED_AT = "created_at";

    // Bookings Table Columns
    private static final String KEY_BOOKING_TYPE = "booking_type";
    private static final String KEY_FROM_CITY = "from_city";
    private static final String KEY_TO_CITY = "to_city";
    private static final String KEY_JOURNEY_DATE = "journey_date";
    private static final String KEY_BOOKING_DATE = "booking_date";
    private static final String KEY_PASSENGERS = "passengers";
    private static final String KEY_PRICE = "price";
    private static final String KEY_STATUS = "status";
    private static final String KEY_BOOKING_DETAILS = "booking_details";

    // Users Table Columns
    private static final String KEY_USERNAME = "username";
    private static final String KEY_EMAIL = "email";
    private static final String KEY_PASSWORD = "password";
    private static final String KEY_PHONE = "phone";

    // Wallet Table Columns
    private static final String KEY_BALANCE = "balance";

    // Transactions Table Columns
    private static final String KEY_TRANSACTION_TYPE = "transaction_type";
    private static final String KEY_AMOUNT = "amount";
    private static final String KEY_DESCRIPTION = "description";

    // Create Tables SQL
    // Bookings Table
    private static final String CREATE_TABLE_BOOKINGS = "CREATE TABLE " + TABLE_BOOKINGS + "("
            + KEY_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
            + KEY_BOOKING_TYPE + " TEXT NOT NULL,"
            + KEY_FROM_CITY + " TEXT NOT NULL,"
            + KEY_TO_CITY + " TEXT NOT NULL,"
            + KEY_JOURNEY_DATE + " TEXT NOT NULL,"
            + KEY_BOOKING_DATE + " TEXT NOT NULL,"
            + KEY_PASSENGERS + " INTEGER DEFAULT 1,"
            + KEY_PRICE + " REAL NOT NULL,"
            + KEY_STATUS + " TEXT DEFAULT 'Confirmed',"
            + KEY_BOOKING_DETAILS + " TEXT,"
            + KEY_CREATED_AT + " DATETIME DEFAULT CURRENT_TIMESTAMP"
            + ")";

    // Users Table
    private static final String CREATE_TABLE_USERS = "CREATE TABLE " + TABLE_USERS + "("
            + KEY_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
            + KEY_USERNAME + " TEXT UNIQUE NOT NULL,"
            + KEY_EMAIL + " TEXT UNIQUE NOT NULL,"
            + KEY_PASSWORD + " TEXT NOT NULL,"
            + KEY_PHONE + " TEXT,"
            + KEY_CREATED_AT + " DATETIME DEFAULT CURRENT_TIMESTAMP"
            + ")";

    // Wallet Table
    private static final String CREATE_TABLE_WALLET = "CREATE TABLE " + TABLE_WALLET + "("
            + KEY_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
            + KEY_BALANCE + " REAL DEFAULT 0.0,"
            + KEY_CREATED_AT + " DATETIME DEFAULT CURRENT_TIMESTAMP"
            + ")";

    // Transactions Table
    private static final String CREATE_TABLE_TRANSACTIONS = "CREATE TABLE " + TABLE_TRANSACTIONS + "("
            + KEY_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
            + KEY_TRANSACTION_TYPE + " TEXT NOT NULL,"
            + KEY_AMOUNT + " REAL NOT NULL,"
            + KEY_DESCRIPTION + " TEXT,"
            + KEY_CREATED_AT + " DATETIME DEFAULT CURRENT_TIMESTAMP"
            + ")";

    public TravelDatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // Creating Tables
        db.execSQL(CREATE_TABLE_BOOKINGS);
        db.execSQL(CREATE_TABLE_USERS);
        db.execSQL(CREATE_TABLE_WALLET);
        db.execSQL(CREATE_TABLE_TRANSACTIONS);

        Log.d("Database", "All tables created successfully");

        // Insert sample data
        insertSampleData(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Drop older tables if existed
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_BOOKINGS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_WALLET);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_TRANSACTIONS);

        // Create tables again
        onCreate(db);
    }

    private void insertSampleData(SQLiteDatabase db) {
        // Insert sample bookings
        insertSampleBooking(db, "Train", "Mumbai", "Delhi", "2023-12-25", 2, 1500.0, "Rajdhani Express");
        insertSampleBooking(db, "Flight", "Delhi", "Bangalore", "2023-12-26", 1, 4500.0, "Air India AI-560");
        insertSampleBooking(db, "Bus", "Pune", "Goa", "2023-12-27", 3, 800.0, "Volvo AC Sleeper");

        // Insert default user
        ContentValues userValues = new ContentValues();
        userValues.put(KEY_USERNAME, "admin");
        userValues.put(KEY_EMAIL, "admin@varrock.com");
        userValues.put(KEY_PASSWORD, "1234");
        userValues.put(KEY_PHONE, "+91-9876543210");
        db.insert(TABLE_USERS, null, userValues);

        // Insert initial wallet balance
        ContentValues walletValues = new ContentValues();
        walletValues.put(KEY_BALANCE, 250.0);
        db.insert(TABLE_WALLET, null, walletValues);

        // Insert sample transactions
        insertSampleTransaction(db, "add_money", 1000.0, "Initial wallet top-up");
        insertSampleTransaction(db, "booking", -450.0, "Train booking payment");

        Log.d("Database", "Sample data inserted successfully");
    }

    private void insertSampleBooking(SQLiteDatabase db, String type, String from, String to,
                                     String date, int passengers, double price, String details) {
        ContentValues values = new ContentValues();
        values.put(KEY_BOOKING_TYPE, type);
        values.put(KEY_FROM_CITY, from);
        values.put(KEY_TO_CITY, to);
        values.put(KEY_JOURNEY_DATE, date);
        values.put(KEY_BOOKING_DATE, "2023-12-20");
        values.put(KEY_PASSENGERS, passengers);
        values.put(KEY_PRICE, price);
        values.put(KEY_BOOKING_DETAILS, details);
        db.insert(TABLE_BOOKINGS, null, values);
    }

    private void insertSampleTransaction(SQLiteDatabase db, String type, double amount, String description) {
        ContentValues values = new ContentValues();
        values.put(KEY_TRANSACTION_TYPE, type);
        values.put(KEY_AMOUNT, amount);
        values.put(KEY_DESCRIPTION, description);
        db.insert(TABLE_TRANSACTIONS, null, values);
    }

    // CRUD Operations for Bookings

    public long addBooking(Booking booking) {
        Log.d("DatabaseDebug", "Adding booking to database: " + booking.getBookingType());
        try{
        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(KEY_BOOKING_TYPE, booking.getBookingType());
        values.put(KEY_FROM_CITY, booking.getFromCity());
        values.put(KEY_TO_CITY, booking.getToCity());
        values.put(KEY_JOURNEY_DATE, booking.getJourneyDate());
        values.put(KEY_BOOKING_DATE, booking.getBookingDate());
        values.put(KEY_PASSENGERS, booking.getPassengers());
        values.put(KEY_PRICE, booking.getPrice());
        values.put(KEY_STATUS, booking.getStatus());
        values.put(KEY_BOOKING_DETAILS, booking.getBookingDetails());

        long id = db.insert(TABLE_BOOKINGS, null, values);
            Log.d("DatabaseDebug", "Insert result: " + id);
        return id;
        }catch (Exception e){
            Log.e("DatabaseDebug", "Error inserting booking: " + e.getMessage());
            return -1;
        }
    }

    public List<Booking> getAllBookings() {
        List<Booking> bookings = new ArrayList<>();
        String selectQuery = "SELECT * FROM " + TABLE_BOOKINGS + " ORDER BY " + KEY_CREATED_AT + " DESC";

        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(selectQuery, null);

        if (cursor.moveToFirst()) {
            do {
                Booking booking = new Booking();
                booking.setId(cursor.getInt(cursor.getColumnIndexOrThrow(KEY_ID)));
                booking.setBookingType(cursor.getString(cursor.getColumnIndexOrThrow(KEY_BOOKING_TYPE)));
                booking.setFromCity(cursor.getString(cursor.getColumnIndexOrThrow(KEY_FROM_CITY)));
                booking.setToCity(cursor.getString(cursor.getColumnIndexOrThrow(KEY_TO_CITY)));
                booking.setJourneyDate(cursor.getString(cursor.getColumnIndexOrThrow(KEY_JOURNEY_DATE)));
                booking.setBookingDate(cursor.getString(cursor.getColumnIndexOrThrow(KEY_BOOKING_DATE)));
                booking.setPassengers(cursor.getInt(cursor.getColumnIndexOrThrow(KEY_PASSENGERS)));
                booking.setPrice(cursor.getDouble(cursor.getColumnIndexOrThrow(KEY_PRICE)));
                booking.setStatus(cursor.getString(cursor.getColumnIndexOrThrow(KEY_STATUS)));
                booking.setBookingDetails(cursor.getString(cursor.getColumnIndexOrThrow(KEY_BOOKING_DETAILS)));

                bookings.add(booking);
            } while (cursor.moveToNext());
        }

        cursor.close();
        db.close();
        return bookings;
    }

    public List<Booking> getBookingsByType(String type) {
        List<Booking> bookings = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.query(TABLE_BOOKINGS, null,
                KEY_BOOKING_TYPE + " = ?",
                new String[]{type},
                null, null, KEY_CREATED_AT + " DESC");

        if (cursor.moveToFirst()) {
            do {
                Booking booking = new Booking();
                booking.setId(cursor.getInt(cursor.getColumnIndexOrThrow(KEY_ID)));
                booking.setBookingType(cursor.getString(cursor.getColumnIndexOrThrow(KEY_BOOKING_TYPE)));
                booking.setFromCity(cursor.getString(cursor.getColumnIndexOrThrow(KEY_FROM_CITY)));
                booking.setToCity(cursor.getString(cursor.getColumnIndexOrThrow(KEY_TO_CITY)));
                booking.setJourneyDate(cursor.getString(cursor.getColumnIndexOrThrow(KEY_JOURNEY_DATE)));
                booking.setPrice(cursor.getDouble(cursor.getColumnIndexOrThrow(KEY_PRICE)));
                booking.setStatus(cursor.getString(cursor.getColumnIndexOrThrow(KEY_STATUS)));

                bookings.add(booking);
            } while (cursor.moveToNext());
        }

        cursor.close();
        db.close();
        return bookings;
    }

    // Wallet Operations

    public double getWalletBalance() {
        SQLiteDatabase db = this.getReadableDatabase();
        double balance = 0.0;

        Cursor cursor = db.query(TABLE_WALLET,
                new String[]{KEY_BALANCE},
                null, null, null, null, null);

        if (cursor.moveToFirst()) {
            balance = cursor.getDouble(cursor.getColumnIndexOrThrow(KEY_BALANCE));
        }

        cursor.close();
        db.close();
        return balance;
    }

    public boolean updateWalletBalance(double newBalance) {
        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(KEY_BALANCE, newBalance);

        int rowsAffected = db.update(TABLE_WALLET, values, null, null);
        db.close();

        return rowsAffected > 0;
    }

    public boolean addMoneyToWallet(double amount) {
        double currentBalance = getWalletBalance();
        double newBalance = currentBalance + amount;

        boolean success = updateWalletBalance(newBalance);
        if (success) {
            addTransaction("add_money", amount, "Money added to wallet");
        }

        return success;
    }

    public boolean withdrawMoneyFromWallet(double amount) {
        double currentBalance = getWalletBalance();

        if (currentBalance < amount) {
            return false; // Insufficient balance
        }

        double newBalance = currentBalance - amount;
        boolean success = updateWalletBalance(newBalance);

        if (success) {
            addTransaction("withdraw_money", -amount, "Money withdrawn from wallet");
        }

        return success;
    }

    // Transaction Operations

    public long addTransaction(String type, double amount, String description) {
        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(KEY_TRANSACTION_TYPE, type);
        values.put(KEY_AMOUNT, amount);
        values.put(KEY_DESCRIPTION, description);

        long id = db.insert(TABLE_TRANSACTIONS, null, values);
        db.close();

        Log.d("Database", "Transaction added: " + type + " - " + amount);
        return id;
    }

    public List<Transaction> getAllTransactions() {
        List<Transaction> transactions = new ArrayList<>();
        String selectQuery = "SELECT * FROM " + TABLE_TRANSACTIONS + " ORDER BY " + KEY_CREATED_AT + " DESC";

        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(selectQuery, null);

        if (cursor.moveToFirst()) {
            do {
                Transaction transaction = new Transaction();
                transaction.setId(cursor.getInt(cursor.getColumnIndexOrThrow(KEY_ID)));
                transaction.setTransactionType(cursor.getString(cursor.getColumnIndexOrThrow(KEY_TRANSACTION_TYPE)));
                transaction.setAmount(cursor.getDouble(cursor.getColumnIndexOrThrow(KEY_AMOUNT)));
                transaction.setDescription(cursor.getString(cursor.getColumnIndexOrThrow(KEY_DESCRIPTION)));
                transaction.setCreatedAt(cursor.getString(cursor.getColumnIndexOrThrow(KEY_CREATED_AT)));

                transactions.add(transaction);
            } while (cursor.moveToNext());
        }

        cursor.close();
        db.close();
        return transactions;
    }

    // User Operations

    public boolean checkUserCredentials(String username, String password) {
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.query(TABLE_USERS,
                new String[]{KEY_ID},
                KEY_USERNAME + " = ? AND " + KEY_PASSWORD + " = ?",
                new String[]{username, password},
                null, null, null);

        boolean exists = cursor.getCount() > 0;

        cursor.close();
        db.close();
        return exists;
    }

    public long registerUser(String username, String email, String password, String phone) {
        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(KEY_USERNAME, username);
        values.put(KEY_EMAIL, email);
        values.put(KEY_PASSWORD, password);
        values.put(KEY_PHONE, phone);

        long id = db.insert(TABLE_USERS, null, values);
        db.close();

        return id;
    }


}