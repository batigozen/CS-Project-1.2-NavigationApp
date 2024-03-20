package net.group6.transitor.backend;

import net.group6.transitor.backend.models.Coordinate;

/**
 * Class to calculate distance and time.
 * The average walking and cycling speeds are taken from the following source
 * 
 * @see <a href="https://en.wikipedia.org/wiki/Preferred_walking_speed">Average
 *      Walking
 *      Speed</a>
 * @see <a href="https://cyclinguphill.com/average-speeds-cycling/">Average
 *      Cycling Speed</a>
 */
public class DistanceCalculator {

    public static final double WALKING_SPEED = 5.1;
    public static final double CYCLING_SPEED = 22; // TODO ???

    // TODO Add unit test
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
     * @return Areal in kilometers between the two coordinates
     */
    public static double arealDistance(Coordinate coord1, Coordinate coord2) {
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

    /**
     * Method to calculate walking time
     * 
     * @param distance
     * @return time in hours and minutes (String format: x hr y min)
     */
    public static String calcWalkingTime(double distance) {
        double walkingTime = distance / WALKING_SPEED; // hours
        int hours = (int) walkingTime;
        int minutes = (int) ((walkingTime - hours) * 60);
        return formatTime(hours, minutes);
    }

    /**
     * Method to calculate cycling time
     * 
     * @param distance
     * @return time in hours and minutes (String format: x hr y min)
     */
    public static String calcCyclingTime(double distance) {
        double cyclingTime = distance / CYCLING_SPEED; // hours
        int hours = (int) cyclingTime;
        int minutes = (int) ((cyclingTime - hours) * 60);
        return formatTime(hours, minutes);
    }

    /**
     * Method to format time (makes the same format as google maps: x hr y min)
     * 
     * @param hours
     * @param minutes
     * @return time in hours and minutes (String format: x hr y min)
     */
    private static String formatTime(int hours, int minutes) {
        if (hours > 0 && minutes > 0) {
            return hours + "hr " + minutes + " min";
        } else if (hours > 0) {
            return hours + "hr";
        } else {
            return minutes + " min";
        }
    }
}
