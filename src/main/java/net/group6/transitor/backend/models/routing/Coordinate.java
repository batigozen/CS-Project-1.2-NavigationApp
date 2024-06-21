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

    public Coordinate() {
        
    }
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
     * Set the latitude of the coordinate
     * 
     * @param latitude The latitude
     */
    public void setLongitude(double longitude) {
        this.longitude = longitude;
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
     * Set the latitude of the coordinate
     * 
     * @param latitude The latitude
     */
    public void setLatitude(double latitude) {
        this.latitude = latitude;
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
