package net.group6.transitor.backend.models;

public class PostCode {
    private String postalCode;
    private int postalCodeNumber;
    private double longitude;
    private double latitude;

    /**
     * Constructor for PostCode
     * 
     * @param postalCode
     * @param postalCodeNumber
     * @param longitude
     * @param latitude
     */
    public PostCode(String postalCode, int postalCodeNumber, double longitude, double latitude) {
        this.postalCode = postalCode;
        this.postalCodeNumber = postalCodeNumber;
        this.longitude = longitude;
        this.latitude = latitude;
    }

    // Generate all getters and setters
    public String getPostalCode() {
        return postalCode;
    }

    public void setPostalCode(String postalCode) {
        this.postalCode = postalCode;
    }

    public int getPostalCodeNumber() {
        return postalCodeNumber;
    }

    public void setPostalCodeNumber(int postalCodeNumber) {
        this.postalCodeNumber = postalCodeNumber;
    }

    public double getLongitude() {
        return longitude;
    }

    public void setLongitude(double longitude) {
        this.longitude = longitude;
    }

    public double getLatitude() {
        return latitude;
    }

    public void setLatitude(double latitude) {
        this.latitude = latitude;
    }

    public String toString() {
        return "Postal Code: " + postalCode + ", Postal Code Number: " + postalCodeNumber + ", Longitude: " + longitude
                + ", Latitude: " + latitude;
    }
}
