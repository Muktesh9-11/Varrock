package com.example.miniproject;

import android.util.Log;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.SetOptions;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class FirestoreHelper {
    private static final String TAG = "FirestoreHelper";

    private FirebaseFirestore db;
    private String userId;

    // Collection names
    private static final String COLLECTION_BOOKINGS = "bookings";
    private static final String COLLECTION_WALLET = "wallet";
    private static final String COLLECTION_TRANSACTIONS = "transactions";

    public FirestoreHelper() {
        this.db = FirebaseFirestore.getInstance();
        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        this.userId = currentUser != null ? currentUser.getUid() : "anonymous";
        Log.d(TAG, "FirestoreHelper initialized for user: " + userId);
    }

    public FirestoreHelper(String userId) {
        this.db = FirebaseFirestore.getInstance();
        this.userId = userId;
    }

    // Get user-specific collections
    private CollectionReference getUserBookingsCollection() {
        return db.collection("users")
                .document(userId)
                .collection(COLLECTION_BOOKINGS);
    }

    private CollectionReference getUserTransactionsCollection() {
        return db.collection("users")
                .document(userId)
                .collection(COLLECTION_TRANSACTIONS);
    }

    private DocumentReference getUserWalletDocument() {
        return db.collection("users")
                .document(userId)
                .collection(COLLECTION_WALLET)
                .document("balance");
    }

    // Booking Operations
    public void addBooking(Booking booking, FirestoreCallback callback) {
        try {
            Map<String, Object> bookingData = new HashMap<>();
            bookingData.put("bookingType", booking.getBookingType());
            bookingData.put("fromCity", booking.getFromCity());
            bookingData.put("toCity", booking.getToCity());
            bookingData.put("journeyDate", booking.getJourneyDate());
            bookingData.put("bookingDate", booking.getBookingDate());
            bookingData.put("passengers", booking.getPassengers());
            bookingData.put("price", booking.getPrice());
            bookingData.put("status", booking.getStatus() != null ? booking.getStatus() : "Confirmed");
            bookingData.put("bookingDetails", booking.getBookingDetails());
            bookingData.put("createdAt", System.currentTimeMillis());
            bookingData.put("userId", userId);

            Log.d(TAG, "Adding booking to Firestore: " + booking.getBookingType());

            getUserBookingsCollection()
                    .add(bookingData)
                    .addOnSuccessListener(documentReference -> {
                        Log.d(TAG, "Booking added with ID: " + documentReference.getId());
                        if (callback != null) {
                            callback.onSuccess(documentReference.getId());
                        }
                    })
                    .addOnFailureListener(e -> {
                        Log.e(TAG, "Error adding booking", e);
                        if (callback != null) {
                            callback.onFailure(e);
                        }
                    });
        } catch (Exception e) {
            Log.e(TAG, "Exception in addBooking", e);
            if (callback != null) {
                callback.onFailure(e);
            }
        }
    }

    public void getAllBookings(FirestoreBookingsCallback callback) {
        Log.d(TAG, "Fetching all bookings for user: " + userId);

        getUserBookingsCollection()
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        List<Booking> bookings = new ArrayList<>();
                        for (QueryDocumentSnapshot document : task.getResult()) {
                            try {
                                Booking booking = new Booking();
                                booking.setId(document.getId().hashCode());
                                booking.setBookingType(document.getString("bookingType"));
                                booking.setFromCity(document.getString("fromCity"));
                                booking.setToCity(document.getString("toCity"));
                                booking.setJourneyDate(document.getString("journeyDate"));
                                booking.setBookingDate(document.getString("bookingDate"));

                                Long passengers = document.getLong("passengers");
                                if (passengers != null) {
                                    booking.setPassengers(passengers.intValue());
                                } else {
                                    booking.setPassengers(1);
                                }

                                Double price = document.getDouble("price");
                                if (price != null) {
                                    booking.setPrice(price);
                                } else {
                                    booking.setPrice(0.0);
                                }

                                booking.setStatus(document.getString("status"));
                                booking.setBookingDetails(document.getString("bookingDetails"));

                                bookings.add(booking);
                                Log.d(TAG, "Loaded booking: " + booking.getBookingType());
                            } catch (Exception e) {
                                Log.e(TAG, "Error parsing booking document", e);
                            }
                        }
                        Log.d(TAG, "Total bookings loaded: " + bookings.size());
                        callback.onBookingsLoaded(bookings);
                    } else {
                        Log.e(TAG, "Error getting bookings", task.getException());
                        callback.onFailure(task.getException());
                    }
                });
    }

    // Wallet Operations
    public void getWalletBalance(FirestoreWalletCallback callback) {
        Log.d(TAG, "Fetching wallet balance for user: " + userId);

        getUserWalletDocument()
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        if (task.getResult().exists()) {
                            Double balance = task.getResult().getDouble("balance");
                            double finalBalance = balance != null ? balance : 0.0;
                            Log.d(TAG, "Wallet balance loaded: " + finalBalance);
                            callback.onBalanceLoaded(finalBalance);
                        } else {
                            // Initialize wallet with default balance
                            Log.d(TAG, "Wallet not found, initializing with default balance");
                            initializeWallet(250.0, callback);
                        }
                    } else {
                        Log.e(TAG, "Error getting wallet balance", task.getException());
                        callback.onFailure(task.getException());
                    }
                });
    }

    private void initializeWallet(double initialBalance, FirestoreWalletCallback callback) {
        Map<String, Object> walletData = new HashMap<>();
        walletData.put("balance", initialBalance);
        walletData.put("createdAt", System.currentTimeMillis());
        walletData.put("userId", userId);

        getUserWalletDocument()
                .set(walletData)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        Log.d(TAG, "Wallet initialized with balance: " + initialBalance);
                        callback.onBalanceLoaded(initialBalance);
                    } else {
                        Log.e(TAG, "Error initializing wallet", task.getException());
                        callback.onFailure(task.getException());
                    }
                });
    }

    public void updateWalletBalance(double newBalance, FirestoreCallback callback) {
        Map<String, Object> updateData = new HashMap<>();
        updateData.put("balance", newBalance);
        updateData.put("updatedAt", System.currentTimeMillis());

        getUserWalletDocument()
                .set(updateData, SetOptions.merge())
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        Log.d(TAG, "Wallet balance updated to: " + newBalance);
                        callback.onSuccess("Balance updated to ₹" + newBalance);
                    } else {
                        Log.e(TAG, "Error updating wallet balance", task.getException());
                        callback.onFailure(task.getException());
                    }
                });
    }

    public void addMoneyToWallet(double amount, FirestoreCallback callback) {
        Log.d(TAG, "Adding money to wallet: " + amount);

        getWalletBalance(new FirestoreWalletCallback() {
            @Override
            public void onBalanceLoaded(double currentBalance) {
                double newBalance = currentBalance + amount;
                updateWalletBalance(newBalance, callback);

                // Add transaction record
                addTransaction("add_money", amount, "Money added to wallet", null);
            }

            @Override
            public void onFailure(Exception e) {
                callback.onFailure(e);
            }
        });
    }

    public void withdrawMoneyFromWallet(double amount, FirestoreCallback callback) {
        Log.d(TAG, "Withdrawing money from wallet: " + amount);

        getWalletBalance(new FirestoreWalletCallback() {
            @Override
            public void onBalanceLoaded(double currentBalance) {
                if (currentBalance < amount) {
                    callback.onFailure(new Exception("Insufficient balance. Available: ₹" + currentBalance));
                    return;
                }

                double newBalance = currentBalance - amount;
                updateWalletBalance(newBalance, callback);

                // Add transaction record
                addTransaction("withdraw_money", -amount, "Money withdrawn from wallet", null);
            }

            @Override
            public void onFailure(Exception e) {
                callback.onFailure(e);
            }
        });
    }

    // Transaction Operations
    public void addTransaction(String type, double amount, String description, FirestoreCallback callback) {
        Map<String, Object> transactionData = new HashMap<>();
        transactionData.put("transactionType", type);
        transactionData.put("amount", amount);
        transactionData.put("description", description);
        transactionData.put("createdAt", System.currentTimeMillis());
        transactionData.put("userId", userId);

        getUserTransactionsCollection()
                .add(transactionData)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        Log.d(TAG, "Transaction added: " + type + " - " + amount);
                        if (callback != null) {
                            callback.onSuccess("Transaction recorded");
                        }
                    } else {
                        Log.e(TAG, "Error adding transaction", task.getException());
                        if (callback != null) {
                            callback.onFailure(task.getException());
                        }
                    }
                });
    }

    public void getAllTransactions(FirestoreTransactionsCallback callback) {
        Log.d(TAG, "Fetching all transactions for user: " + userId);

        getUserTransactionsCollection()
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        List<Transaction> transactions = new ArrayList<>();
                        for (QueryDocumentSnapshot document : task.getResult()) {
                            try {
                                Transaction transaction = new Transaction();
                                transaction.setId(document.getId().hashCode());
                                transaction.setTransactionType(document.getString("transactionType"));

                                Double amount = document.getDouble("amount");
                                if (amount != null) {
                                    transaction.setAmount(amount);
                                } else {
                                    transaction.setAmount(0.0);
                                }

                                transaction.setDescription(document.getString("description"));

                                Long createdAt = document.getLong("createdAt");
                                if (createdAt != null) {
                                    transaction.setCreatedAt(formatDate(createdAt));
                                } else {
                                    transaction.setCreatedAt("Unknown date");
                                }

                                transactions.add(transaction);
                            } catch (Exception e) {
                                Log.e(TAG, "Error parsing transaction document", e);
                            }
                        }
                        Log.d(TAG, "Total transactions loaded: " + transactions.size());
                        callback.onTransactionsLoaded(transactions);
                    } else {
                        Log.e(TAG, "Error getting transactions", task.getException());
                        callback.onFailure(task.getException());
                    }
                });
    }

    private String formatDate(long timestamp) {
        return new java.text.SimpleDateFormat("dd-MM-yyyy HH:mm", java.util.Locale.getDefault())
                .format(new java.util.Date(timestamp));
    }

    // Callback interfaces
    public interface FirestoreCallback {
        void onSuccess(String result);
        void onFailure(Exception e);
    }

    public interface FirestoreBookingsCallback {
        void onBookingsLoaded(List<Booking> bookings);
        void onFailure(Exception e);
    }

    public interface FirestoreWalletCallback {
        void onBalanceLoaded(double balance);
        void onFailure(Exception e);
    }

    public interface FirestoreTransactionsCallback {
        void onTransactionsLoaded(List<Transaction> transactions);
        void onFailure(Exception e);
    }
}