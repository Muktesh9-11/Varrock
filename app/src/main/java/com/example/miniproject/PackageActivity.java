package com.example.miniproject;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class PackageActivity extends AppCompatActivity {
    private EditText etDestination, etDuration;
    private Spinner spinnerPackageType, spinnerPassengers;
    private Button btnSearchPackages;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_package);

        initializeViews();
        setupSpinners();
        setupClickListeners();
    }

    private void initializeViews() {
        etDestination = findViewById(R.id.etDestination);
        etDuration = findViewById(R.id.etDuration);
        spinnerPackageType = findViewById(R.id.spinnerPackageType);
        spinnerPassengers = findViewById(R.id.spinnerPassengers);
        btnSearchPackages = findViewById(R.id.btnSearchPackages);
    }

    private void setupSpinners() {
        ArrayAdapter<CharSequence> packageTypeAdapter = ArrayAdapter.createFromResource(
                this,
                R.array.package_types,
                android.R.layout.simple_spinner_item
        );
        packageTypeAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerPackageType.setAdapter(packageTypeAdapter);

        ArrayAdapter<CharSequence> passengersAdapter = ArrayAdapter.createFromResource(
                this,
                R.array.passengers,
                android.R.layout.simple_spinner_item
        );
        passengersAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerPassengers.setAdapter(passengersAdapter);
    }

    private void setupClickListeners() {
        btnSearchPackages.setOnClickListener(v -> {
            String destination = etDestination.getText().toString();
            String duration = etDuration.getText().toString();
            String packageType = spinnerPackageType.getSelectedItem().toString();
            String passengers = spinnerPassengers.getSelectedItem().toString();

            if (destination.isEmpty() || duration.isEmpty()) {
                Toast.makeText(PackageActivity.this, "Please enter Destination and Duration", Toast.LENGTH_SHORT).show();
            } else {
                String message = String.format("Searching %s packages for %s\nDuration: %s days for %s",
                        packageType, destination, duration, passengers);
                Toast.makeText(PackageActivity.this, message, Toast.LENGTH_LONG).show();
            }
        });
    }
}