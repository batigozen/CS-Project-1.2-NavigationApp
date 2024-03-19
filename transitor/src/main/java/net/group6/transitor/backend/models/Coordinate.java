package net.group6.transitor.backend;

public class Coordinate {

    private double latitude;
    private double longitude;
    private String zipcode;

    /**
     * Constructor for Coordinate
     * 
     * @param latitude
     * @param longitude
     * @param zipcode
     */
    public Coordinate(double latitude, double longitude, String zipcode) {
        this.latitude = latitude;
        this.longitude = longitude;
        this.zipcode = zipcode;
    }

    /**
     * Getter for latitude
     * 
     * @return latitude
     */
    public double getLatitude() {
        return latitude;
    }

    /**
     * Getter for longitude
     * 
     * @return longitude
     */
    public double getLongitude() {
        return longitude;
    }

    /**
     * Getter for zipcode
     * 
     * @return zipcode
     */
    public String getZipcode() {
        return zipcode;
    }
}
