package com.example.miniproject;

import android.os.Bundle;
import android.util.Log;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import java.util.List;

public class DatabaseViewActivity extends AppCompatActivity {

    private TextView tvDatabaseInfo;
    private FirestoreHelper firestoreHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_database_view);

        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();

        if (currentUser == null) {
            Toast.makeText(this, "Please login to view Firestore data", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Initialize Firestore helper
        firestoreHelper = new FirestoreHelper(currentUser.getUid());
        tvDatabaseInfo = findViewById(R.id.tvDatabaseInfo);

        displayDatabaseInfo();
    }

    private void displayDatabaseInfo() {
        tvDatabaseInfo.setText("Loading database information from Firestore...\n\nUser: " +
                FirebaseAuth.getInstance().getCurrentUser().getEmail());

        // Get wallet balance first
        firestoreHelper.getWalletBalance(new FirestoreHelper.FirestoreWalletCallback() {
            @Override
            public void onBalanceLoaded(double balance) {
                // Get bookings after wallet balance
                firestoreHelper.getAllBookings(new FirestoreHelper.FirestoreBookingsCallback() {
                    @Override
                    public void onBookingsLoaded(List<Booking> bookings) {
                        // Get transactions after bookings
                        firestoreHelper.getAllTransactions(new FirestoreHelper.FirestoreTransactionsCallback() {
                            @Override
                            public void onTransactionsLoaded(List<Transaction> transactions) {
                                updateUI(balance, bookings, transactions);
                            }

                            @Override
                            public void onFailure(Exception e) {
                                Log.e("DatabaseView", "Error loading transactions: " + e.getMessage());
                                updateUI(balance, bookings, null);
                            }
                        });
                    }

                    @Override
                    public void onFailure(Exception e) {
                        Log.e("DatabaseView", "Error loading bookings: " + e.getMessage());
                        updateUI(balance, null, null);
                    }
                });
            }

            @Override
            public void onFailure(Exception e) {
                Log.e("DatabaseView", "Error loading wallet: " + e.getMessage());
                tvDatabaseInfo.setText("Error loading data: " + e.getMessage() +
                        "\n\nMake sure you have internet connection and Firestore is properly configured.");
            }
        });
    }

    private void updateUI(double balance, List<Booking> bookings, List<Transaction> transactions) {
        StringBuilder info = new StringBuilder();

        info.append("=== FIREBASE FIRESTORE DATA ===\n");
        info.append("User: ").append(FirebaseAuth.getInstance().getCurrentUser().getEmail()).append("\n\n");

        // Wallet Information
        info.append("=== WALLET ===\n");
        info.append("Balance: ₹").append(String.format("%.2f", balance)).append("\n\n");

        // Bookings Information
        if (bookings != null && !bookings.isEmpty()) {
            info.append("=== BOOKINGS (Total: ").append(bookings.size()).append(") ===\n");
            for (Booking booking : bookings) {
                info.append("• ").append(booking.getBookingType())
                        .append(": ").append(booking.getFromCity())
                        .append(" → ").append(booking.getToCity())
                        .append(" - ₹").append(booking.getPrice())
                        .append(" - ").append(booking.getStatus())
                        .append("\n   ").append(booking.getJourneyDate())
                        .append(" | Passengers: ").append(booking.getPassengers())
                        .append("\n");
            }
            info.append("\n");
        } else {
            info.append("=== BOOKINGS ===\n");
            info.append("No bookings found\n\n");
        }

        // Transactions Information
        if (transactions != null && !transactions.isEmpty()) {
            info.append("=== TRANSACTIONS (Total: ").append(transactions.size()).append(") ===\n");
            for (Transaction transaction : transactions) {
                String amountStr = transaction.getAmount() >= 0 ?
                        "+₹" + String.format("%.2f", transaction.getAmount()) :
                        "-₹" + String.format("%.2f", Math.abs(transaction.getAmount()));

                info.append("• ").append(transaction.getTransactionType())
                        .append(": ").append(amountStr)
                        .append(" - ").append(transaction.getDescription())
                        .append("\n   ").append(transaction.getCreatedAt())
                        .append("\n");
            }
        } else {
            info.append("=== TRANSACTIONS ===\n");
            info.append("No transactions found\n");
        }

        tvDatabaseInfo.setText(info.toString());

        // Show success message
        Toast.makeText(this, "Firestore data loaded successfully!", Toast.LENGTH_SHORT).show();
    }
}