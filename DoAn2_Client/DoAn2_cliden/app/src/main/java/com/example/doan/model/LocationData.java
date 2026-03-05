package com.example.doan.model;

public class LocationData {
    public double latitude;
    public double longitude;
    public String timestamp;

    public LocationData() {}

    public LocationData(double latitude, double longitude, String timestamp) {
        this.latitude = latitude;
        this.longitude = longitude;
        this.timestamp = timestamp;
    }
}
