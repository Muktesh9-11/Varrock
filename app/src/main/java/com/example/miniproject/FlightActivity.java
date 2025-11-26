package com.example.miniproject;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class FlightActivity extends AppCompatActivity {

    private TravelDatabaseHelper dbHelper;
    private EditText etDeparture, etArrival, etDepartDate, etReturnDate;
    private RadioGroup radioGroupTripType;
    private Spinner spinnerFlightClass, spinnerPassengers;
    private Button btnSearchFlights;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_flight);
        dbHelper = new TravelDatabaseHelper(this);

        initializeViews();
        setupSpinners();
        setupClickListeners();
    }

    private void initializeViews() {
        etDeparture = findViewById(R.id.etDeparture);
        etArrival = findViewById(R.id.etArrival);
        etDepartDate = findViewById(R.id.etDepartDate);
        etReturnDate = findViewById(R.id.etReturnDate);
        radioGroupTripType = findViewById(R.id.radioGroupTripType);
        spinnerFlightClass = findViewById(R.id.spinnerFlightClass);
        spinnerPassengers = findViewById(R.id.spinnerPassengers);
        btnSearchFlights = findViewById(R.id.btnSearchFlights);

        // Set current date as default
        String currentDate = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(new Date());
        etDepartDate.setText(currentDate);
    }

    private void setupSpinners() {
        // Spinners are automatically populated from arrays.xml via android:entries
        // But we can customize the adapters if needed
        ArrayAdapter<CharSequence> flightClassAdapter = ArrayAdapter.createFromResource(
                this,
                R.array.flight_classes,
                android.R.layout.simple_spinner_item
        );
        flightClassAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerFlightClass.setAdapter(flightClassAdapter);

        ArrayAdapter<CharSequence> passengersAdapter = ArrayAdapter.createFromResource(
                this,
                R.array.passengers,
                android.R.layout.simple_spinner_item
        );
        passengersAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerPassengers.setAdapter(passengersAdapter);
    }

    private void setupClickListeners() {
        radioGroupTripType.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == R.id.radioOneWay) {
                etReturnDate.setEnabled(false);
                etReturnDate.setText("");
            } else {
                etReturnDate.setEnabled(true);
            }
        });

        btnSearchFlights.setOnClickListener(v -> {
            String departure = etDeparture.getText().toString();
            String arrival = etArrival.getText().toString();
            String departDate = etDepartDate.getText().toString();
            String returnDate = etReturnDate.getText().toString();
            String flightClass = spinnerFlightClass.getSelectedItem().toString();
            String passengersStr= spinnerPassengers.getSelectedItem().toString();

            int passengers= Integer.parseInt(passengersStr.split(" ")[0]);
            RadioButton selectedRadio = findViewById(radioGroupTripType.getCheckedRadioButtonId());
            String tripType = selectedRadio.getText().toString();

            if (departure.isEmpty() || arrival.isEmpty()) {
                Toast.makeText(FlightActivity.this, "Please enter Departure and Arrival cities", Toast.LENGTH_SHORT).show();
                return;
            } else if (tripType.equals("Round Trip") && returnDate.isEmpty()) {
                Toast.makeText(FlightActivity.this, "Please enter Return Date for Round Trip", Toast.LENGTH_SHORT).show();
                return;
            } else {
                showBookingNotification(departure,arrival,departDate, flightClass, passengersStr);

                String message = String.format("Searching %s %s flights from %s to %s\nDepart: %s\nReturn: %s\nPassengers: %s",
                        flightClass, tripType, departure, arrival, departDate, returnDate, passengers);
                Toast.makeText(FlightActivity.this, message, Toast.LENGTH_LONG).show();
            }

            double basePrice = calculatePrice(flightClass, tripType, departure, arrival);
            double totalPrice = basePrice * passengers;

            String bookingDetails = flightClass + " class, " + tripType;
            if (tripType.equals("Round Trip")) {
                bookingDetails += " (Return: " + returnDate + ")";
            }


            Booking booking = new Booking(
                    "Flight", departure, arrival, departDate,
                    passengers,
                    totalPrice, // Sample price - calculate based on logic
                    bookingDetails
            );
            // Save to database
            long bookingId = dbHelper.addBooking(booking);
            if (bookingId != -1) {
                booking.setId((int) bookingId);
                showTicket(booking);
                // Show booking notification
                showBookingNotification(departure, arrival, departDate, flightClass, passengersStr);
                String message = String.format("Flight booked successfully! Booking ID: %d", bookingId);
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

    private double calculatePrice(String flightClass, String tripType, String from, String to) {
        // Base price calculation logic
        double basePrice = 2000.0; // Base price for one-way economy

        // Adjust price based on class
        switch (flightClass) {
            case "First Class":
                basePrice = 8000.0;
                break;
            case "Business Class":
                basePrice = 5000.0;
                break;
            case "Premium Economy":
                basePrice = 3000.0;
                break;
            case "Economy":
                basePrice = 2000.0;
                break;
        }

        // Adjust for round trip
        if (tripType.equals("Round Trip")) {
            basePrice *= 1.8; // Round trip discount
        }

        // You can add more complex logic based on distance between cities
        return basePrice;
    }

    private void showBookingNotification(String from, String to, String date, String trainClass, String passengers) {
        try {
            Intent serviceIntent = new Intent(this, BookingNotificationService.class);
            serviceIntent.putExtra("booking_type", "flight");
            serviceIntent.putExtra("from", from);
            serviceIntent.putExtra("to", to);
            serviceIntent.putExtra("date", date);
            serviceIntent.putExtra("passengers", passengers);

            startService(serviceIntent);

        } catch (Exception e) {
            Log.e("FlightActivity", "Error starting booking service: " + e.getMessage());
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