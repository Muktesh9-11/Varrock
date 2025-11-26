package com.example.miniproject;

import java.io.Serializable;

public class Booking implements Serializable {
    private int id;
    private String bookingType;
    private String fromCity;
    private String toCity;
    private String journeyDate;
    private String bookingDate;
    private int passengers;
    private double price;
    private String status;
    private String bookingDetails;
    private String createdAt;

    // Constructors
    public Booking() {}

    public Booking(String bookingType, String fromCity, String toCity, String journeyDate,
                   int passengers, double price, String bookingDetails) {
        this.bookingType = bookingType;
        this.fromCity = fromCity;
        this.toCity = toCity;
        this.journeyDate = journeyDate;
        this.passengers = passengers;
        this.price = price;
        this.bookingDetails = bookingDetails;
        this.status = "Confirmed";
        this.bookingDate = java.text.SimpleDateFormat.getDateInstance().format(new java.util.Date());
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getBookingType() { return bookingType; }
    public void setBookingType(String bookingType) { this.bookingType = bookingType; }

    public String getFromCity() { return fromCity; }
    public void setFromCity(String fromCity) { this.fromCity = fromCity; }

    public String getToCity() { return toCity; }
    public void setToCity(String toCity) { this.toCity = toCity; }

    public String getJourneyDate() { return journeyDate; }
    public void setJourneyDate(String journeyDate) { this.journeyDate = journeyDate; }

    public String getBookingDate() { return bookingDate; }
    public void setBookingDate(String bookingDate) { this.bookingDate = bookingDate; }

    public int getPassengers() { return passengers; }
    public void setPassengers(int passengers) { this.passengers = passengers; }

    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getBookingDetails() { return bookingDetails; }
    public void setBookingDetails(String bookingDetails) { this.bookingDetails = bookingDetails; }

    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
}