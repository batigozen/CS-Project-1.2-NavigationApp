package net.group6.transitor.backend.models.postcode;

import net.group6.transitor.backend.models.routing.Coordinate;

/**
 * PostCode
 * 
 * A postal code is a code that represents a specific area
 * 
 * @attribute postalCode The postal code
 * @attribute postalCodeNumber The postal code number
 * @attribute coordinate The coordinate of the postal code
 * 
 * @see Coordinate
 */
public class PostCode {
    private String postalCode;
    private int postalCodeNumber;
    private Coordinate coordinate;
    private String neighbourhoodKey;
    private int districtKey;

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

    /**
     * Constructor for PostCode
     * 
     * @param postalCode
     * @param postalCodeNumber
     * @param coordinate
     * @param districtKey
     * @param neighbourhoodKey
     */
    public PostCode(String postalCode, int postalCodeNumber, Coordinate coordinate, int districtKey,
            String neighbourhoodKey) {
        this.postalCode = postalCode;
        this.postalCodeNumber = postalCodeNumber;
        this.coordinate = coordinate;
        this.districtKey = districtKey;
        this.neighbourhoodKey = neighbourhoodKey;
    }

    // Ggetters and setters
    public String getPostalCode() {
        return postalCode;
    }

    public int getPostalCodeNumber() {
        return postalCodeNumber;
    }

    public Coordinate getCoordinate() {
        return coordinate;
    }

    public String getNeighbourhoodKey() {
        return neighbourhoodKey;
    }

    public int getDistrictKey() {
        return districtKey;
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

    public String[] getDataArray() {
        return new String[] { postalCode, String.valueOf(coordinate.getLatitude()),
                String.valueOf(coordinate.getLongitude()) };
    }

    public String toString() {
        return String.format("Postal Code: %s (%.6f, %.6f)",
                postalCode, coordinate.getLongitude(), coordinate.getLatitude());
    }
}
