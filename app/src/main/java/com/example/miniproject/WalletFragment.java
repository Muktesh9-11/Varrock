package com.example.miniproject;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.google.android.material.snackbar.Snackbar;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import java.util.List;

public class WalletFragment extends AppCompatActivity {
    private TextView tvBalance;
    private EditText etAmount;
    private Button btnAddMoney, btnWithdraw;
    private FirestoreHelper firestoreHelper;
    private double balance;
    private static final String WALLET_BALANCE = "wallet_balance";
    private static final String PREF_NAME = "wallet_prefs";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.fragment_wallet);

        // Check if user is logged in
        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        if (currentUser == null) {
            Toast.makeText(this, "Please login to use wallet", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Initialize Firestore helper
        firestoreHelper = new FirestoreHelper(currentUser.getUid());

        initializeViews();
        loadWalletData();
        setupClickListeners();
    }

    private void initializeViews() {
        tvBalance = findViewById(R.id.tvBalance);
        etAmount = findViewById(R.id.etAmount);
        btnAddMoney = findViewById(R.id.btnAddMoney);
        btnWithdraw = findViewById(R.id.btnWithdraw);
    }

    private void loadWalletData() {
        // Load balance from Firestore
        firestoreHelper.getWalletBalance(new FirestoreHelper.FirestoreWalletCallback() {
            @Override
            public void onBalanceLoaded(double balance) {
                runOnUiThread(() -> {
                    tvBalance.setText(String.format("₹%.2f", balance));
                });

                // Load transactions after balance
                loadTransactionHistory();
            }

            @Override
            public void onFailure(Exception e) {
                runOnUiThread(() -> {
                    Toast.makeText(WalletFragment.this, "Failed to load wallet: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    tvBalance.setText("₹0.00");
                });
            }
        });
    }

    private void loadTransactionHistory() {
        firestoreHelper.getAllTransactions(new FirestoreHelper.FirestoreTransactionsCallback() {
            @Override
            public void onTransactionsLoaded(List<Transaction> transactions) {
                runOnUiThread(() -> {
                    displayTransactionHistory(transactions);
                });
            }

            @Override
            public void onFailure(Exception e) {
                Log.e("WalletFragment", "Error loading transactions: " + e.getMessage());
                runOnUiThread(() -> {
                    displayTransactionHistory(null);
                });
            }
        });
    }

    private void displayTransactionHistory(List<Transaction> transactions) {
        LinearLayout transactionContainer = findViewById(R.id.transactionContainer);
        if (transactionContainer == null) {
            Log.e("WalletFragment", "transactionContainer not found in layout");
            return;
        }

        transactionContainer.removeAllViews(); // Clear existing views

        if (transactions == null || transactions.isEmpty()) {
            // Show message when no transactions
            TextView noTransactions = new TextView(this);
            noTransactions.setText("No transactions yet");
            noTransactions.setTextSize(14);
            noTransactions.setTextColor(getResources().getColor(android.R.color.darker_gray));
            noTransactions.setPadding(32, 32, 32, 32);
            noTransactions.setGravity(android.view.Gravity.CENTER);
            transactionContainer.addView(noTransactions);
            return;
        }

        // Show only last 5 transactions to avoid clutter
        int displayCount = Math.min(transactions.size(), 5);

        for (int i = 0; i < displayCount; i++) {
            Transaction transaction = transactions.get(i);
            addTransactionToView(transactionContainer, transaction);
        }

        // Show "View All" button if there are more transactions
        if (transactions.size() > 5) {
            Button viewAllBtn = new Button(this);
            viewAllBtn.setText("View All Transactions (" + transactions.size() + ")");
            viewAllBtn.setBackgroundColor(getResources().getColor(android.R.color.transparent));
            viewAllBtn.setTextColor(getResources().getColor(R.color.teal_200));
            viewAllBtn.setOnClickListener(v -> showAllTransactions(transactions));
            transactionContainer.addView(viewAllBtn);
        }
    }

    private void addTransactionToView(LinearLayout container, Transaction transaction) {
        com.google.android.material.card.MaterialCardView card = new com.google.android.material.card.MaterialCardView(this);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        params.setMargins(0, 0, 0, 16);
        card.setLayoutParams(params);
        card.setCardElevation(4);
        card.setRadius(16);
        card.setCardBackgroundColor(getResources().getColor(android.R.color.white));

        // Create inner layout
        LinearLayout innerLayout = new LinearLayout(this);
        innerLayout.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        ));
        innerLayout.setOrientation(LinearLayout.HORIZONTAL);
        innerLayout.setPadding(32, 32, 32, 32);

        // Left side - Transaction details
        LinearLayout detailsLayout = new LinearLayout(this);
        detailsLayout.setLayoutParams(new LinearLayout.LayoutParams(
                0,
                LinearLayout.LayoutParams.WRAP_CONTENT,
                1
        ));
        detailsLayout.setOrientation(LinearLayout.VERTICAL);

        TextView typeText = new TextView(this);
        typeText.setText(transaction.getTransactionType().replace("_", " ").toUpperCase());
        typeText.setTextSize(14);
        typeText.setTypeface(null, android.graphics.Typeface.BOLD);
        typeText.setTextColor(getResources().getColor(android.R.color.black));

        TextView descText = new TextView(this);
        descText.setText(transaction.getDescription());
        descText.setTextSize(12);
        descText.setTextColor(getResources().getColor(android.R.color.darker_gray));

        TextView dateText = new TextView(this);
        dateText.setText(transaction.getCreatedAt());
        dateText.setTextSize(10);
        dateText.setTextColor(getResources().getColor(android.R.color.darker_gray));

        detailsLayout.addView(typeText);
        detailsLayout.addView(descText);
        detailsLayout.addView(dateText);

        // Right side - Amount
        TextView amountText = new TextView(this);
        amountText.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        ));
        amountText.setText(String.format("%s₹%.2f",
                transaction.getAmount() >= 0 ? "+" : "",
                transaction.getAmount()));
        amountText.setTextSize(14);
        amountText.setTypeface(null, android.graphics.Typeface.BOLD);
        amountText.setTextColor(transaction.getAmount() >= 0 ?
                getResources().getColor(android.R.color.holo_green_dark) :
                getResources().getColor(android.R.color.holo_red_dark));

        innerLayout.addView(detailsLayout);
        innerLayout.addView(amountText);
        card.addView(innerLayout);
        container.addView(card);
    }

    private void showAllTransactions(List<Transaction> transactions) {
        StringBuilder allTransactions = new StringBuilder();
        allTransactions.append("All Transactions\n\n");

        for (Transaction transaction : transactions) {
            allTransactions.append(String.format("• %s: %s₹%.2f\n   %s\n   %s\n\n",
                    transaction.getTransactionType().replace("_", " "),
                    transaction.getAmount() >= 0 ? "+" : "",
                    transaction.getAmount(),
                    transaction.getDescription(),
                    transaction.getCreatedAt()
            ));
        }

        new androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("All Transactions (" + transactions.size() + ")")
                .setMessage(allTransactions.toString())
                .setPositiveButton("OK", null)
                .show();
    }

    private void setupClickListeners() {
        btnAddMoney.setOnClickListener(v -> {
            String amountStr = etAmount.getText().toString().trim();
            if (amountStr.isEmpty()) {
                showServiceNotification("add_money", "0", "Please enter amount", false);
                Toast.makeText(this, "Please enter amount", Toast.LENGTH_SHORT).show();
                return;
            }

            try {
                double amount = Double.parseDouble(amountStr);
                if (amount <= 0) {
                    showServiceNotification("add_money", "0", "Please enter valid amount", false);
                    Toast.makeText(this, "Please enter valid amount", Toast.LENGTH_SHORT).show();
                    return;
                }

                // Add money to Firestore wallet
                firestoreHelper.addMoneyToWallet(amount, new FirestoreHelper.FirestoreCallback() {
                    @Override
                    public void onSuccess(String result) {
                        runOnUiThread(() -> {
                            loadWalletData();
                            etAmount.setText("");

                            // Show success notification
                            showServiceNotification("add_money", String.valueOf(amount),
                                    "₹" + amount + " added to wallet successfully!", true);

                            Toast.makeText(WalletFragment.this, "Money added successfully!", Toast.LENGTH_SHORT).show();
                        });
                    }

                    @Override
                    public void onFailure(Exception e) {
                        runOnUiThread(() -> {
                            showServiceNotification("add_money", "0", "Failed to add money: " + e.getMessage(), false);
                            Toast.makeText(WalletFragment.this, "Failed to add money: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                        });
                    }
                });

            } catch (NumberFormatException e) {
                showServiceNotification("add_money", "0", "Please enter valid amount", false);
                Toast.makeText(this, "Please enter valid number", Toast.LENGTH_SHORT).show();
            }
        });

        btnWithdraw.setOnClickListener(v -> {
            String amountStr = etAmount.getText().toString().trim();
            if (amountStr.isEmpty()) {
                showServiceNotification("withdraw_money", "0", "Please enter amount", false);
                Toast.makeText(this, "Please enter amount", Toast.LENGTH_SHORT).show();
                return;
            }

            try {
                double amount = Double.parseDouble(amountStr);
                if (amount <= 0) {
                    showServiceNotification("withdraw_money", "0", "Please enter valid amount", false);
                    Toast.makeText(this, "Please enter valid amount", Toast.LENGTH_SHORT).show();
                    return;
                }

                // Withdraw money from Firestore wallet
                firestoreHelper.withdrawMoneyFromWallet(amount, new FirestoreHelper.FirestoreCallback() {
                    @Override
                    public void onSuccess(String result) {
                        runOnUiThread(() -> {
                            loadWalletData();
                            etAmount.setText("");

                            // Show success notification
                            showServiceNotification("withdraw_money", String.valueOf(amount),
                                    "₹" + amount + " withdrawn from wallet successfully!", true);

                            Toast.makeText(WalletFragment.this, "Money withdrawn successfully!", Toast.LENGTH_SHORT).show();
                        });
                    }

                    @Override
                    public void onFailure(Exception e) {
                        runOnUiThread(() -> {
                            showServiceNotification("withdraw_money", "0", "Failed to withdraw: " + e.getMessage(), false);
                            Toast.makeText(WalletFragment.this, "Failed to withdraw: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                        });
                    }
                });

            } catch (NumberFormatException e) {
                showServiceNotification("withdraw_money", "0", "Please enter valid amount", false);
                Toast.makeText(this, "Please enter valid number", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showSnackbarNotification(String message, boolean isSuccess) {
        int backgroundColor = isSuccess ?
                ContextCompat.getColor(this, android.R.color.holo_green_dark) :
                ContextCompat.getColor(this, android.R.color.holo_red_dark);

        int textColor = ContextCompat.getColor(this, android.R.color.white);

        Snackbar snackbar = Snackbar.make(findViewById(android.R.id.content), message, Snackbar.LENGTH_LONG);

        snackbar.getView().setBackgroundColor(backgroundColor);
        snackbar.setTextColor(textColor);
        snackbar.show();
    }

    private void showServiceNotification(String action, String amount, String message, boolean isSuccess) {
        try {
            Intent serviceIntent = new Intent(this, WalletNotificationService.class);
            serviceIntent.putExtra("action", action);
            serviceIntent.putExtra("amount", amount);
            serviceIntent.putExtra("message", message);
            serviceIntent.putExtra("isSuccess", isSuccess);

            startService(serviceIntent);

        } catch (Exception e) {
            // Fallback to toast if service fails
            Toast.makeText(this, message, Toast.LENGTH_LONG).show();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Refresh wallet data when returning to this activity
        loadWalletData();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // Firestore doesn't need explicit closing
    }
}
