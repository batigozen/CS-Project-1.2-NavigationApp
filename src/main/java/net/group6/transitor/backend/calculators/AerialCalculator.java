package net.group6.transitor.backend.calculators;

import net.group6.transitor.backend.models.Coordinate;

/**
 * Class to calculate aerial distance and time.
 * The average walking and cycling speeds are taken from the following source
 * 
 * @see <a href="https://en.wikipedia.org/wiki/Preferred_walking_speed">Average
 *      Walking
 *      Speed</a>
 * @see <a href="https://cyclinguphill.com/average-speeds-cycling/">Average
 *      Cycling Speed</a>
 */
public class AerialCalculator extends DistanceCalculator {

    /**
     * Method to calculate distance between two coordinates using the Harvesine
     * formula.
     * 
     * @see <a href=
     *      "https://community.esri.com/t5/coordinate-reference-systems-blog/distance-on-a-sphere-the-haversine-formula/ba-p/902128#:~:text=For%20example%2C%20haversine(%CE%B8),longitude%20of%20the%20two%20points">Harvesine
     *      formula</a>
     * @see <a href=""
     * @see Coordinate
     * 
     * @param coord1 Coordinate of the first point
     * @param coord2 Coordinate of the second point
     * @return Aerial in kilometers between the two coordinates
     */
    @Override
    public double distance(Coordinate coord1, Coordinate coord2) {
        // Difference in longitude
        double theta = coord1.getLongitude() - coord2.getLongitude();
        double dist = Math.sin(Math.toRadians(coord1.getLatitude())) * Math.sin(Math.toRadians(coord2.getLatitude()))
                + Math.cos(Math.toRadians(coord1.getLatitude())) * Math.cos(Math.toRadians(coord2.getLatitude()))
                        * Math.cos(Math.toRadians(theta));
        dist = Math.acos(dist); // Inverse cosine
        dist = Math.toDegrees(dist); // Convert to degrees
        dist = dist * 60 * 1.1515; // Convert to nautical miles
        dist = dist * 1.609344; // Convert to kilometers
        return (dist); // Return distance in kilometers
    }
}
