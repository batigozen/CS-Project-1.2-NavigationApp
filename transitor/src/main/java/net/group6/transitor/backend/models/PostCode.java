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

}
