package com.example.miniproject;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class TrainActivity extends AppCompatActivity {
    private EditText etFrom, etTo, etDate;
    private TravelDatabaseHelper dbHelper;
    private Spinner spinnerClass, spinnerPassengers;
    private Button btnSearchTrains;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_train);

        dbHelper = new TravelDatabaseHelper(this);

        initializeViews();
        setupSpinners();
        setupClickListeners();
    }

    private void initializeViews() {
        etFrom = findViewById(R.id.etFrom);
        etTo = findViewById(R.id.etTo);
        etDate = findViewById(R.id.etDate);
        spinnerClass = findViewById(R.id.spinnerClass);
        spinnerPassengers = findViewById(R.id.spinnerPassengers);
        btnSearchTrains = findViewById(R.id.btnSearchTrains);

        // Set current date as default
        String currentDate = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(new Date());
        etDate.setText(currentDate);
    }

    private void setupSpinners() {
        ArrayAdapter<CharSequence> classAdapter = ArrayAdapter.createFromResource(
                this,
                R.array.train_classes,
                android.R.layout.simple_spinner_item
        );
        classAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerClass.setAdapter(classAdapter);

        ArrayAdapter<CharSequence> passengersAdapter = ArrayAdapter.createFromResource(
                this,
                R.array.passengers,
                android.R.layout.simple_spinner_item
        );
        passengersAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerPassengers.setAdapter(passengersAdapter);
    }

    private void setupClickListeners() {
        btnSearchTrains.setOnClickListener(v -> {
            String from = etFrom.getText().toString();
            String to = etTo.getText().toString();
            String date = etDate.getText().toString();
            String trainClass = spinnerClass.getSelectedItem().toString();
            String passengersStr = spinnerPassengers.getSelectedItem().toString();

            Log.d("BookingDebug", "Starting booking process...");
            Log.d("BookingDebug", "From: " + from + ", To: " + to + ", Date: " + date);

            int passengers = Integer.parseInt(passengersStr.split(" ")[0]);


            if (from.isEmpty() || to.isEmpty()) {
                Toast.makeText(TrainActivity.this, "Please enter From and To stations", Toast.LENGTH_SHORT).show();
                return;
            } else {
                showBookingNotification(from, to, date, trainClass, passengersStr);
                String message = String.format("Searching %s trains from %s to %s on %s for %s",
                        trainClass, from, to, date, passengers);

            }

            double basePrice = calculatePrice(trainClass, from, to);
            double totalPrice = basePrice * passengers;

            Booking booking = new Booking(
                    "Train", from, to, date,
                    passengers,
                    totalPrice, // Sample price - calculate based on logic
                    trainClass + " class"+ passengersStr
            );
            Log.d("BookingDebug", "Booking object created: " + booking.getBookingType());

            // Save to database
            long bookingId = dbHelper.addBooking(booking);
            Log.d("BookingDebug", "Database insert result: " + bookingId);

            if (bookingId != -1) {
                booking.setId((int) bookingId);

                // Save to Firestore
                FirestoreHelper firestoreHelper = new FirestoreHelper();
                firestoreHelper.addBooking(booking, new FirestoreHelper.FirestoreCallback() {
                    @Override
                    public void onSuccess(String result) {
                        Log.d("Firestore", "Train booking saved to Firestore: " + result);
                    }

                    @Override
                    public void onFailure(Exception e) {
                        Log.e("Firestore", "Failed to save train booking to Firestore: " + e.getMessage());
                    }
                });

                // Show ticket after successful booking
                showTicket(booking);

                // Show booking notification
                showBookingNotification(from, to, date, trainClass, passengersStr);

                String message = String.format("Train booked successfully! Booking ID: %d", bookingId);
                Toast.makeText(this, message, Toast.LENGTH_LONG).show();
            } else {
                Toast.makeText(this, "Booking failed. Please try again.", Toast.LENGTH_SHORT).show();
            }
        });
    }



    private void showTicket(Booking booking) {
        Log.d("BookingDebug", "showTicket method called with booking: " + booking.getFromCity() + " to " + booking.getToCity());
        try {
            Intent intent = new Intent(this, TicketActivity.class);
        intent.putExtra("booking", booking);
        startActivity(intent);
            Log.d("BookingDebug", "TicketActivity started successfully");
            } catch (Exception e) {
            Log.e("BookingDebug", "Error starting TicketActivity: " + e.getMessage());
            Toast.makeText(this, "Error showing ticket: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }

    }

    private double calculatePrice(String trainClass, String from, String to) {
        // Simple price calculation logic
        double basePrice = 500.0; // Base price

        // Adjust price based on class
        switch (trainClass) {
            case "First AC":
                basePrice = 1500.0;
                break;
            case "Second AC":
                basePrice = 1000.0;
                break;
            case "Third AC":
                basePrice = 700.0;
                break;
            case "Sleeper":
                basePrice = 400.0;
                break;
            case "Chair Car":
                basePrice = 300.0;
                break;
        }

        // You can add more complex logic based on distance between stations
        return basePrice;
    }

    private void showBookingNotification(String from, String to, String date, String trainClass, String passengers) {
        try {
            Intent serviceIntent = new Intent(this, BookingNotificationService.class);
            serviceIntent.putExtra("booking_type", "train");
            serviceIntent.putExtra("from", from);
            serviceIntent.putExtra("to", to);
            serviceIntent.putExtra("date", date);
            serviceIntent.putExtra("passengers", passengers);

            startService(serviceIntent);

        } catch (Exception e) {
            Log.e("TrainActivity", "Error starting booking service: " + e.getMessage());
        }
    }




    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (dbHelper != null) {
            dbHelper.close();
        }
    }
}