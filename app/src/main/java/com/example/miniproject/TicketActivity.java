package com.example.miniproject;

import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.pdf.PdfDocument;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.core.content.FileProvider;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class TicketActivity extends AppCompatActivity {

    private CardView ticketLayout;
    private Button btnSaveTicket, btnShareTicket;
    private StorageManager storageManager;
    private Booking currentBooking;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ticket);

        storageManager = new StorageManager(this);

        try {
            // Get booking data from intent
            currentBooking = (Booking) getIntent().getSerializableExtra("booking");

            if (currentBooking != null) {
                Log.d("TicketDebug", "Booking received: " + currentBooking.getBookingType());
                displayTicketData();
            } else {
                Log.e("TicketDebug", "No booking data received!");
                // Create sample data for demo
                createSampleBooking();
            }
        } catch (Exception e) {
            Log.e("TicketDebug", "Error in TicketActivity: " + e.getMessage());
            Toast.makeText(this, "Error loading ticket: " + e.getMessage(), Toast.LENGTH_LONG).show();
            createSampleBooking(); // Fallback to sample data
        }

        initializeViews();
        autoSaveRealTicket();
        setupClickListeners();
    }

    private void initializeViews() {
        ticketLayout = findViewById(R.id.ticketLayout);
        btnSaveTicket = findViewById(R.id.btnSaveTicket);
        btnShareTicket = findViewById(R.id.btnShareTicket);
    }
    private void autoSaveRealTicket() {
        if (currentBooking != null) {
            // Save the real ticket as receipt
            String fileName = storageManager.saveBookingReceipt(currentBooking);

            if (fileName != null) {
                Log.d("TicketActivity", "Real ticket auto-saved: " + fileName);
                // You can show a subtle notification or just log it
            }
        }
    }

    private void displayTicketData() {
        TextView tvBookingId = findViewById(R.id.tvBookingId);
        TextView tvBookingType = findViewById(R.id.tvBookingType);
        TextView tvRoute = findViewById(R.id.tvRoute);
        TextView tvJourneyDate = findViewById(R.id.tvJourneyDate);
        TextView tvPassengers = findViewById(R.id.tvPassengers);
        TextView tvTotalAmount = findViewById(R.id.tvTotalAmount);
        TextView tvBookingDate = findViewById(R.id.tvBookingDate);
        TextView tvStatus = findViewById(R.id.tvStatus);
        TextView tvAdditionalInfo = findViewById(R.id.tvAdditionalInfo);

        // Generate booking ID
        String bookingId = "BK" + System.currentTimeMillis();
        tvBookingId.setText(bookingId);

        tvBookingType.setText(currentBooking.getBookingType());
        tvRoute.setText(currentBooking.getFromCity() + " → " + currentBooking.getToCity());
        tvJourneyDate.setText(formatDate(currentBooking.getJourneyDate()));
        tvPassengers.setText(String.valueOf(currentBooking.getPassengers()));
        tvTotalAmount.setText(String.format("₹%.2f", currentBooking.getPrice()));
        tvBookingDate.setText(new SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault()).format(new Date()));
        tvStatus.setText(currentBooking.getStatus());

        // Set appropriate additional info based on booking type
        String additionalInfo = getAdditionalInfo(currentBooking.getBookingType());
        tvAdditionalInfo.setText(additionalInfo);
    }

    private String formatDate(String date) {
        try {
            // If date is in dd/MM/yyyy format, convert to more readable format
            if (date.contains("/")) {
                SimpleDateFormat inputFormat = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
                SimpleDateFormat outputFormat = new SimpleDateFormat("dd MMM yyyy", Locale.getDefault());
                Date parsedDate = inputFormat.parse(date);
                return outputFormat.format(parsedDate);
            }
            return date;
        } catch (Exception e) {
            return date; // Return original if parsing fails
        }
    }

    private String getAdditionalInfo(String bookingType) {
        switch (bookingType) {
            case "Train":
                return "• Please arrive at the station 1 hour before departure\n• Carry valid ID proof\n• E-ticket accepted";
            case "Flight":
                return "• Check-in 2 hours before departure\n• Carry valid government ID\n• Web check-in recommended";
            case "Bus":
                return "• Arrive 30 minutes before departure\n• Printout not required\n• Contact driver for pickup point";
            default:
                return "• Please carry valid ID proof\n• Keep this ticket for verification\n• Contact support for queries";
        }
    }

    private void createSampleBooking() {
        currentBooking = new Booking(
                "Train",
                "Mumbai",
                "Delhi",
                "25/12/2024",
                2,
                1500.00,
                "AC Chair Car"
        );
        displayTicketData();
    }

    private void setupClickListeners() {
        btnSaveTicket.setOnClickListener(v -> saveTicketToStorage());
        btnShareTicket.setOnClickListener(v -> shareTicketAsPDF());
    }

    private void saveTicketToStorage() {
        try {
            // Save as PDF
            String pdfFileName = saveTicketAsPDF();

            // Save as text receipt
            String textFileName = storageManager.saveBookingReceipt(currentBooking);

            if (pdfFileName != null && textFileName != null) {
                Toast.makeText(this, "Ticket saved successfully!", Toast.LENGTH_LONG).show();

                // Verify by reading back
                String receipt = storageManager.readBookingReceipt(textFileName);
                if (receipt != null) {
                    Log.d("TicketSave", "Receipt verified: " + receipt);
                }
            } else {
                Toast.makeText(this, "Failed to save ticket", Toast.LENGTH_SHORT).show();
            }

        } catch (Exception e) {
            Toast.makeText(this, "Error saving ticket: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            Log.e("TicketSave", "Error saving ticket", e);
        }
    }

    private String saveTicketAsPDF() {
        try {
            // Create PDF document
            PdfDocument document = new PdfDocument();

            // Measure the ticket layout first
            ticketLayout.measure(
                    View.MeasureSpec.makeMeasureSpec(ticketLayout.getWidth(), View.MeasureSpec.EXACTLY),
                    View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED)
            );
            ticketLayout.layout(0, 0, ticketLayout.getMeasuredWidth(), ticketLayout.getMeasuredHeight());

            int width = ticketLayout.getMeasuredWidth();
            int height = ticketLayout.getMeasuredHeight();

            PdfDocument.PageInfo pageInfo = new PdfDocument.PageInfo.Builder(width, height, 1).create();
            PdfDocument.Page page = document.startPage(pageInfo);

            // Get the canvas
            Canvas canvas = page.getCanvas();

            // Draw the ticket layout on the canvas
            ticketLayout.draw(canvas);

            // Finish the page
            document.finishPage(page);

            // Create file name with timestamp
            String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date());
            String fileName = "Ticket_" + timeStamp + ".pdf";

            // Get downloads directory
            File downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
            File file = new File(downloadsDir, fileName);

            // Save the document
            FileOutputStream fos = new FileOutputStream(file);
            document.writeTo(fos);
            document.close();
            fos.close();

            Log.d("PDFSave", "PDF saved successfully: " + file.getAbsolutePath());
            return file.getAbsolutePath();

        } catch (IOException e) {
            Log.e("PDFSave", "Error saving PDF", e);
            Toast.makeText(this, "Error saving PDF: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            return null;
        }
    }

    private void shareTicketAsPDF() {
        try {
            // First create the PDF
            String pdfPath = saveTicketAsPDF();

            if (pdfPath != null) {
                File pdfFile = new File(pdfPath);

                // Create share intent for PDF
                Intent shareIntent = new Intent(Intent.ACTION_SEND);
                shareIntent.setType("application/pdf");

                // Get URI for the file (for Android 7+ we need FileProvider)
                Uri pdfUri = FileProvider.getUriForFile(
                        TicketActivity.this,
                        getApplicationContext().getPackageName() + ".provider",
                        pdfFile
                );

                shareIntent.putExtra(Intent.EXTRA_STREAM, pdfUri);
                shareIntent.putExtra(Intent.EXTRA_SUBJECT,
                        "Your " + currentBooking.getBookingType() + " Ticket");
                shareIntent.putExtra(Intent.EXTRA_TEXT,
                        "Here's your " + currentBooking.getBookingType() + " ticket from " +
                                currentBooking.getFromCity() + " to " + currentBooking.getToCity());

                // Grant temporary read permission to the receiving app
                shareIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);

                // Create chooser with specific message
                Intent chooser = Intent.createChooser(shareIntent, "Share Your Ticket PDF");

                // Grant permissions to all apps that can handle the intent
                List<ResolveInfo> resInfoList = getPackageManager()
                        .queryIntentActivities(chooser, PackageManager.MATCH_DEFAULT_ONLY);

                for (ResolveInfo resolveInfo : resInfoList) {
                    String packageName = resolveInfo.activityInfo.packageName;
                    grantUriPermission(packageName, pdfUri,
                            Intent.FLAG_GRANT_READ_URI_PERMISSION);
                }

                startActivity(chooser);

            } else {
                Toast.makeText(this, "Failed to create PDF for sharing", Toast.LENGTH_SHORT).show();
            }

        } catch (Exception e) {
            Log.e("SharePDF", "Error sharing PDF", e);
            Toast.makeText(this, "Error sharing ticket: " + e.getMessage(), Toast.LENGTH_SHORT).show();

            // Fallback: Share as text
            shareTicketAsText();
        }
    }

    private void shareTicketAsText() {
        try {
            Intent shareIntent = new Intent(Intent.ACTION_SEND);
            shareIntent.setType("text/plain");

            String shareText = createShareableText();
            shareIntent.putExtra(Intent.EXTRA_SUBJECT, "Your Travel Ticket");
            shareIntent.putExtra(Intent.EXTRA_TEXT, shareText);

            startActivity(Intent.createChooser(shareIntent, "Share Ticket Details via"));

        } catch (Exception e) {
            Toast.makeText(this, "Error sharing ticket details", Toast.LENGTH_SHORT).show();
        }
    }

    private String createShareableText() {
        return "🚀 Travel Ticket\n" +
                "================\n" +
                "📋 Booking ID: BK" + System.currentTimeMillis() + "\n" +
                "🚆 Type: " + currentBooking.getBookingType() + "\n" +
                "📍 Route: " + currentBooking.getFromCity() + " → " + currentBooking.getToCity() + "\n" +
                "📅 Date: " + currentBooking.getJourneyDate() + "\n" +
                "👥 Passengers: " + currentBooking.getPassengers() + "\n" +
                "💰 Amount: ₹" + currentBooking.getPrice() + "\n" +
                "✅ Status: " + currentBooking.getStatus() + "\n" +
                "📝 Details: " + currentBooking.getBookingDetails() + "\n" +
                "🕒 Booked on: " + new SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault()).format(new Date()) + "\n\n" +
                getAdditionalInfo(currentBooking.getBookingType());
    }

    // Alternative method using Bitmap (if PDF doesn't work)
    private Bitmap getTicketBitmap() {
        try {
            ticketLayout.setDrawingCacheEnabled(true);
            ticketLayout.measure(
                    View.MeasureSpec.makeMeasureSpec(ticketLayout.getWidth(), View.MeasureSpec.EXACTLY),
                    View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED)
            );
            ticketLayout.layout(0, 0, ticketLayout.getMeasuredWidth(), ticketLayout.getMeasuredHeight());
            ticketLayout.buildDrawingCache(true);

            Bitmap bitmap = Bitmap.createBitmap(ticketLayout.getDrawingCache());
            ticketLayout.setDrawingCacheEnabled(false);

            return bitmap;
        } catch (Exception e) {
            Log.e("Bitmap", "Error creating bitmap", e);
            return null;
        }
    }
}