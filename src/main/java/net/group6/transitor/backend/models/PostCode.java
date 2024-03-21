package net.group6.transitor.backend.models;

public class PostCode {
    private String postalCode;
    private int postalCodeNumber;
    private Coordinate coordinate;

    /**
     * Constructor for PostCode
     * 
     * @param postalCode
     * @param postalCodeNumber
     * @param coordinate
     */
    public PostCode(String postalCode, int postalCodeNumber, Coordinate coordinate) {
        this.postalCode = postalCode;
        this.postalCodeNumber = postalCodeNumber;
        this.coordinate = coordinate;
    }

    public PostCode() {

    }

    // Generate all getters and setters
    public String getPostalCode() {
        return postalCode;
    }

    public int getPostalCodeNumber() {
        return postalCodeNumber;
    }

    public Coordinate getCoordinate() {
        return coordinate;
    }

    public void setPostalCode(String postalCode) {
        this.postalCode = postalCode;
    }

    public void setPostalCodeNumber(int postalCodeNumber) {
        this.postalCodeNumber = postalCodeNumber;
    }

    public void setCoordinate(Coordinate coordinate) {
        this.coordinate = coordinate;
    }

    public String toString() {
        return "Postal Code: " + postalCode + ", Postal Code Number: " + postalCodeNumber + ", Longitude: "
                + coordinate.getLongitude()
                + ", Latitude: " + coordinate.getLatitude();
    }
}
