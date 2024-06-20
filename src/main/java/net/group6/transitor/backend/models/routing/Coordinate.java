package net.group6.transitor.backend.models.routing;

/**
 * Coordinate
 * 
 * A coordinate is a point on the map
 * 
 * @attribute longitude The longitude of the coordinate
 * @attribute latitude The latitude of the coordinate
 */
public class Coordinate {
    private double longitude;
    private double latitude;

    /**
     * Create a new Coordinate instance
     * 
     * @param latitude  The latitude of the coordinate
     * @param longitude The longitude of the coordinate
     *
     */
    public Coordinate(double latitude, double longitude) {
        this.longitude = longitude;
        this.latitude = latitude;
    }

    /**
     * Get the longitude of the coordinate
     * 
     * @return The longitude
     */
    public double getLongitude() {
        return longitude;
    }

    /**
     * Get the latitude of the coordinate
     * 
     * @return The latitude
     */
    public double getLatitude() {
        return latitude;
    }

    public String toString() {
        return "lat: " + latitude + ", lon:" + longitude;
    }
}
