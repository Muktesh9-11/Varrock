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

public class BusActivity extends AppCompatActivity {
    private EditText etBusFrom, etBusTo, etBusDate;
    private TravelDatabaseHelper dbHelper;
    private Spinner spinnerBusType, spinnerPassengers;
    private Button btnSearchBuses;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_bus);
        dbHelper = new TravelDatabaseHelper(this);


        initializeViews();
        setupSpinners();
        setupClickListeners();
    }

    private void initializeViews() {
        etBusFrom = findViewById(R.id.etBusFrom);
        etBusTo = findViewById(R.id.etBusTo);
        etBusDate = findViewById(R.id.etBusDate);
        spinnerBusType = findViewById(R.id.spinnerBusType);
        spinnerPassengers = findViewById(R.id.spinnerPassengers);
        btnSearchBuses = findViewById(R.id.btnSearchBuses);

        // Set current date as default
        String currentDate = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(new Date());
        etBusDate.setText(currentDate);
    }

    private void setupSpinners() {
        ArrayAdapter<CharSequence> busTypeAdapter = ArrayAdapter.createFromResource(
                this,
                R.array.bus_types,
                android.R.layout.simple_spinner_item
        );
        busTypeAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerBusType.setAdapter(busTypeAdapter);

        ArrayAdapter<CharSequence> passengersAdapter = ArrayAdapter.createFromResource(
                this,
                R.array.passengers,
                android.R.layout.simple_spinner_item
        );
        passengersAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerPassengers.setAdapter(passengersAdapter);
    }

    private void setupClickListeners() {
        btnSearchBuses.setOnClickListener(v -> {
            String from = etBusFrom.getText().toString();
            String to = etBusTo.getText().toString();
            String date = etBusDate.getText().toString();
            String busType = spinnerBusType.getSelectedItem().toString();
            String passengersStr = spinnerPassengers.getSelectedItem().toString();
            int passengers = Integer.parseInt(passengersStr.split(" ")[0]);
            if (from.isEmpty() || to.isEmpty()) {
                Toast.makeText(BusActivity.this, "Please enter From and To cities", Toast.LENGTH_SHORT).show();
            } else {
                showBookingNotification(from, to, date, busType, passengersStr);
                String message = String.format("Searching %s buses from %s to %s on %s for %s",
                        busType, from, to, date, passengers);
                Toast.makeText(BusActivity.this, message, Toast.LENGTH_LONG).show();
            }

            double basePrice = calculatePrice(busType, from, to);
            double totalPrice = basePrice * passengers;

            Booking booking = new Booking(
                    "Bus", from, to, date,
                    passengers,
                    totalPrice, // Sample price - calculate based on logic
                    busType + " type"+ passengersStr
            );
            // Save to database
            long bookingId = dbHelper.addBooking(booking);
            if (bookingId != -1) {
                booking.setId((int) bookingId);

                // Show ticket after successful booking
                showTicket(booking);
                // Show booking notification
                showBookingNotification(from, to, date, busType, passengersStr);
                String message = String.format("Bus booked successfully! Booking ID: %d", bookingId);
                Toast.makeText(this, message, Toast.LENGTH_LONG).show();
            } else {
                Toast.makeText(this, "Booking failed. Please try again.", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showTicket(Booking booking) {
        Intent intent = new Intent(this, TicketActivity.class);
        intent.putExtra("booking", booking);
        startActivity(intent);
    }

    private double calculatePrice(String busType, String from, String to) {
        // Base price calculation logic
        double basePrice = 300.0; // Base price for ordinary bus

        // Adjust price based on bus type
        switch (busType) {
            case "AC Sleeper":
                basePrice = 800.0;
                break;
            case "Non-AC Sleeper":
                basePrice = 600.0;
                break;
            case "AC Seater":
                basePrice = 500.0;
                break;
            case "Non-AC Seater":
                basePrice = 400.0;
                break;
            case "Volvo AC":
                basePrice = 1000.0;
                break;
            case "Ordinary":
                basePrice = 300.0;
                break;
        }

        // You can add more complex logic based on distance between cities
        return basePrice;
    }

    private void showBookingNotification(String from, String to, String date, String trainClass, String passengers) {
        try {
            Intent serviceIntent = new Intent(this, BookingNotificationService.class);
            serviceIntent.putExtra("booking_type", "Bus");
            serviceIntent.putExtra("from", from);
            serviceIntent.putExtra("to", to);
            serviceIntent.putExtra("date", date);
            serviceIntent.putExtra("passengers", passengers);

            startService(serviceIntent);

        } catch (Exception e) {
            Log.e("BusActivity", "Error starting booking service: " + e.getMessage());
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