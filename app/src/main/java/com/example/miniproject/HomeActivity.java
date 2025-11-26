package com.example.miniproject;

import android.content.Intent;
import android.content.IntentFilter;
import android.os.Bundle;
import android.os.Environment;
import android.os.StatFs;
import android.util.Log;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import com.google.android.material.card.MaterialCardView;
import com.google.firebase.auth.FirebaseUser; // Import FirebaseUser

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class HomeActivity extends AppCompatActivity {
    private TravelBroadcastReceiver powerReceiver;

    private CardView cardTrain, cardFlight, cardBus, cardPackage, cardTravelMap;
    private MaterialCardView btnWallet;
    private Button btnViewDatabase, btnTestStorage;
    private TextView tvWalletAmount;
    private TravelDatabaseHelper dbHelper;
    private FirebaseAuthService authService;
    private TextView tvWelcomeUser;
    private StorageManager storageManager;
    private MultimediaManager multimediaManager;
    private FirestoreHelper firestoreHelper; // Add FirestoreHelper

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        // Register the broadcast receiver
        registerPowerReceiver();
        dbHelper = new TravelDatabaseHelper(this);
        multimediaManager = new MultimediaManager(this);
        storageManager = new StorageManager(this);
        authService = new FirebaseAuthService(this);

        // Initialize FirestoreHelper only if a user is logged in
        FirebaseUser currentUser = authService.getCurrentUser();
        if (currentUser != null) {
            firestoreHelper = new FirestoreHelper(currentUser.getUid());
        }

        initializeViews();
        displayUserInfo();
        setupClickListeners();

        // Initial balance update
        updateWalletBalance();
    }
32
    @Override
    protected void onResume() {
        super.onResume();
        // Update wallet balance every time the activity is resumed
        updateWalletBalance();
    }

    private void initializeViews() {
        tvWelcomeUser = findViewById(R.id.tvWelcomeUser);
        cardTrain = findViewById(R.id.cardTrain);
        cardFlight = findViewById(R.id.cardFlight);
        cardBus = findViewById(R.id.cardBus);
        cardPackage = findViewById(R.id.cardPackage);
        cardTravelMap = findViewById(R.id.cardTravelMap);
        btnWallet = findViewById(R.id.btnWallet);
        tvWalletAmount = findViewById(R.id.tvWalletAmount);
        btnViewDatabase = findViewById(R.id.btnViewDatabase);
        btnTestStorage = findViewById(R.id.btnTestStorage);
    }

    private void displayUserInfo() {
        if (authService.isUserSignedIn()) {
            FirebaseUser user = authService.getCurrentUser();
            if (user != null) {
                String welcomeText = "Welcome, " +
                        (user.getDisplayName() != null && !user.getDisplayName().isEmpty() ? user.getDisplayName() : user.getEmail());
                tvWelcomeUser.setText(welcomeText);
            }
        } else {
            // User not logged in, redirect to login
            redirectToLogin();
        }
    }

    // *** CORRECTED METHOD ***
    private void updateWalletBalance() {
        // Ensure firestoreHelper is initialized and user is logged in
        if (firestoreHelper != null) {
            firestoreHelper.getWalletBalance(new FirestoreHelper.FirestoreWalletCallback() {
                @Override
                public void onBalanceLoaded(double balance) {
                    // Update the UI on the main thread
                    runOnUiThread(() -> {
                        tvWalletAmount.setText(String.format("₹%.0f", balance));
                    });
                }

                @Override
                public void onFailure(Exception e) {
                    runOnUiThread(() -> {
                        // Handle error, maybe show a default value
                        tvWalletAmount.setText("₹--.--");
                        Log.e("HomeActivity", "Failed to load wallet balance: " + e.getMessage());
                    });
                }
            });
        } else {
            // Handle case where user is not logged in or firestoreHelper is null
            tvWalletAmount.setText("₹--.--");
        }
    }


    private void setupClickListeners() {
        Button btnLogout = findViewById(R.id.btnLogout);
        btnLogout.setOnClickListener(v -> logoutUser());
        // Train Card Click Listener
        cardTrain.setOnClickListener(v -> {
            Intent intent = new Intent(HomeActivity.this, TrainActivity.class);
            startActivity(intent);
            Toast.makeText(HomeActivity.this, "Opening Train Booking", Toast.LENGTH_SHORT).show();
        });

        // Flight Card Click Listener
        cardFlight.setOnClickListener(v -> {
            Intent intent = new Intent(HomeActivity.this, FlightActivity.class);
            startActivity(intent);
            Toast.makeText(HomeActivity.this, "Opening Flight Booking", Toast.LENGTH_SHORT).show();
        });

        // Bus Card Click Listener
        cardBus.setOnClickListener(v -> {
            Intent intent = new Intent(HomeActivity.this, BusActivity.class);
            startActivity(intent);
            Toast.makeText(HomeActivity.this, "Opening Bus Booking", Toast.LENGTH_SHORT).show();
        });

        // Package Card Click Listener
        cardPackage.setOnClickListener(v -> {
            Intent intent = new Intent(HomeActivity.this, PackageActivity.class);
            startActivity(intent);
            Toast.makeText(HomeActivity.this, "Opening Holiday Packages", Toast.LENGTH_SHORT).show();
        });
        // Travel Map Card Click Listener
        cardTravelMap.setOnClickListener(v -> {
            Intent intent = new Intent(HomeActivity.this, TravelMapActivity.class);
            startActivity(intent);
            Toast.makeText(HomeActivity.this, "Opening Travel Map", Toast.LENGTH_SHORT).show();
        });

        // Wallet Button Click Listener
        btnWallet.setOnClickListener(v -> {
            try {
                multimediaManager.playAudioFromResource(R.raw.notification_sound);
                Animation scaleAnim = AnimationUtils.loadAnimation(HomeActivity.this, R.anim.scale_down);
                btnWallet.startAnimation(scaleAnim);

                Intent intent = new Intent(HomeActivity.this, WalletFragment.class);
                startActivity(intent);
                overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
            } catch (Exception e) {
                Intent intent = new Intent(HomeActivity.this, WalletFragment.class);
                startActivity(intent);
                Toast.makeText(HomeActivity.this, "Opening Wallet", Toast.LENGTH_SHORT).show();
            }
        });

        btnViewDatabase.setOnClickListener(v -> {
            Intent intent = new Intent(HomeActivity.this, DatabaseViewActivity.class);
            startActivity(intent);
        });

        btnTestStorage.setOnClickListener(v -> {
            showRealStorageOptions();
        });
    }

    // ... (rest of your methods: saveLatestBookingReceipt, viewAllSavedReceipts, etc. remain the same)
    // ... (No changes needed for the methods below)

    private void saveLatestBookingReceipt() {
        // ... (your existing code)
        TravelDatabaseHelper dbHelper = new TravelDatabaseHelper(this);
        List<Booking> bookings = dbHelper.getAllBookings();
        if (bookings.isEmpty()) {
            Toast.makeText(this, "No bookings found. Please book a ticket first.", Toast.LENGTH_SHORT).show();
            dbHelper.close();
            return;
        }
        Booking latestBooking = bookings.get(0);
        String fileName = storageManager.saveBookingReceipt(latestBooking);
        if (fileName != null) {
            String receipt = storageManager.readBookingReceipt(fileName);
            new androidx.appcompat.app.AlertDialog.Builder(this)
                    .setTitle("Real Booking Receipt Saved ✓")
                    .setMessage(receipt)
                    .setPositiveButton("OK", null)
                    .setNeutralButton("View All Receipts", (dialog, which) -> viewAllSavedReceipts())
                    .show();
            Log.d("StorageTest", "Real receipt saved: " + receipt);
        } else {
            Toast.makeText(this, "Failed to save receipt", Toast.LENGTH_SHORT).show();
        }
        dbHelper.close();
    }

    private void viewAllSavedReceipts() {
        // ... (your existing code)
        File filesDir = getFilesDir();
        File[] receiptFiles = filesDir.listFiles((dir, name) -> name.startsWith("receipt_"));
        if (receiptFiles == null || receiptFiles.length == 0) {
            Toast.makeText(this, "No saved receipts found", Toast.LENGTH_SHORT).show();
            return;
        }
        String[] fileNames = new String[receiptFiles.length];
        for (int i = 0; i < receiptFiles.length; i++) {
            fileNames[i] = receiptFiles[i].getName() + " (" +
                    new SimpleDateFormat("dd-MM HH:mm", Locale.getDefault())
                            .format(new Date(receiptFiles[i].lastModified())) + ")";
        }
        new androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("Your Saved Receipts (" + receiptFiles.length + ")")
                .setItems(fileNames, (dialog, which) -> {
                    String receiptContent = storageManager.readBookingReceipt(receiptFiles[which].getName());
                    new androidx.appcompat.app.AlertDialog.Builder(this)
                            .setTitle("Booking Receipt")
                            .setMessage(receiptContent)
                            .setPositiveButton("OK", null)
                            .setNegativeButton("Delete", (d, w) -> deleteReceipt(receiptFiles[which]))
                            .show();
                })
                .show();
    }

    private void deleteReceipt(File receiptFile) {
        // ... (your existing code)
        if (receiptFile.delete()) {
            Toast.makeText(this, "Receipt deleted", Toast.LENGTH_SHORT).show();
            viewAllSavedReceipts(); // Refresh the list
        } else {
            Toast.makeText(this, "Failed to delete receipt", Toast.LENGTH_SHORT).show();
        }
    }

    private void showRealStorageOptions() {
        // ... (your existing code)
        String[] options = {
                "💾 Save Latest Booking Receipt",
                "📁 View All Saved Receipts",
                "🎫 Save All Bookings as Receipts",
                "📊 Storage Statistics",
                "🗑️ Clear All Receipts"
        };
        new androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("My Tickets Storage")
                .setItems(options, (dialog, which) -> {
                    switch (which) {
                        case 0: saveLatestBookingReceipt();break;
                        case 1: viewAllSavedReceipts(); break;
                        case 2: saveAllRealBookings(); break;
                        case 3: showRealStorageStats(); break;
                        case 4: clearAllReceipts(); break;
                    }
                })
                .show();
    }

    private void saveAllRealBookings() {
        // ... (your existing code)
        TravelDatabaseHelper dbHelper = new TravelDatabaseHelper(this);
        List<Booking> bookings = dbHelper.getAllBookings();
        if (bookings.isEmpty()) {
            Toast.makeText(this, "No bookings found", Toast.LENGTH_SHORT).show();
            dbHelper.close();
            return;
        }
        int savedCount = 0;
        for (Booking booking : bookings) {
            String fileName = storageManager.saveBookingReceipt(booking);
            if (fileName != null) {
                savedCount++;
            }
        }
        dbHelper.close();
        Toast.makeText(this, "Saved " + savedCount + " booking receipts", Toast.LENGTH_LONG).show();
    }

    private void showRealStorageStats() {
        // ... (your existing code)
        TravelDatabaseHelper dbHelper = new TravelDatabaseHelper(this);
        List<Booking> bookings = dbHelper.getAllBookings();
        dbHelper.close();
        File filesDir = getFilesDir();
        File[] receiptFiles = filesDir.listFiles((dir, name) -> name.startsWith("receipt_"));
        int receiptCount = receiptFiles != null ? receiptFiles.length : 0;
        Map<String, Integer> typeCount = new HashMap<>();
        if (receiptFiles != null) {
            for (File file : receiptFiles) {
                String name = file.getName();
                if (name.contains("_train_")) typeCount.put("Train", typeCount.getOrDefault("Train", 0) + 1);
                else if (name.contains("_flight_")) typeCount.put("Flight", typeCount.getOrDefault("Flight", 0) + 1);
                else if (name.contains("_bus_")) typeCount.put("Bus", typeCount.getOrDefault("Bus", 0) + 1);
            }
        }
        StringBuilder stats = new StringBuilder();
        stats.append("📊 Storage Statistics\n\n");
        stats.append("🎫 Total Bookings: ").append(bookings.size()).append("\n");
        stats.append("💾 Saved Receipts: ").append(receiptCount).append("\n\n");
        stats.append("By Type:\n");
        for (Map.Entry<String, Integer> entry : typeCount.entrySet()) {
            stats.append("• ").append(entry.getKey()).append(": ").append(entry.getValue()).append("\n");
        }
        stats.append("\n💿 Available Space: ").append(getAvailableStorage()).append(" MB");
        new androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("Storage Overview")
                .setMessage(stats.toString())
                .setPositiveButton("OK", null)
                .show();
    }

    private void clearAllReceipts() {
        // ... (your existing code)
        new androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("Clear All Receipts")
                .setMessage("Are you sure you want to delete all saved receipts?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    File filesDir = getFilesDir();
                    File[] receiptFiles = filesDir.listFiles((dir, name) -> name.startsWith("receipt_"));
                    int deletedCount = 0;
                    if (receiptFiles != null) {
                        for (File file : receiptFiles) {
                            if (file.delete()) {
                                deletedCount++;
                            }
                        }
                    }
                    Toast.makeText(this, "Deleted " + deletedCount + " receipts", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private String getAvailableStorage() {
        // ... (your existing code)
        File path = Environment.getDataDirectory();
        StatFs stat = new StatFs(path.getPath());
        long availableBytes = stat.getAvailableBytes();
        return String.valueOf(availableBytes / (1024 * 1024));
    }

    private void registerPowerReceiver() {
        // ... (your existing code)
        powerReceiver = new TravelBroadcastReceiver();
        IntentFilter filter = new IntentFilter();
        filter.addAction(Intent.ACTION_POWER_CONNECTED);
        filter.addAction(Intent.ACTION_POWER_DISCONNECTED);
        filter.addAction(Intent.ACTION_BATTERY_LOW);
        filter.addAction(Intent.ACTION_BATTERY_OKAY);
        registerReceiver(powerReceiver, filter);
        Log.d("HomeActivity", "Power broadcast receiver registered");
    }

    @Override
    protected void onDestroy() {
        // ... (your existing code)
        super.onDestroy();
        if (powerReceiver != null) {
            unregisterReceiver(powerReceiver);
            Log.d("HomeActivity", "Power broadcast receiver unregistered");
        }
    }

    private void logoutUser() {
        // ... (your existing code)
        new androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("Logout")
                .setMessage("Are you sure you want to logout?")
                .setPositiveButton("Logout", (dialog, which) -> {
                    authService.signOut();
                    redirectToLogin();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void redirectToLogin() {
        // ... (your existing code)
        Intent intent = new Intent(HomeActivity.this, login.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
