package net.group6.transitor.backend.calculators;

import net.group6.transitor.backend.models.Coordinate;

/**
 * Class to calculate areal distance and time.
 * The average walking and cycling speeds are taken from the following source
 * 
 * @see <a href="https://en.wikipedia.org/wiki/Preferred_walking_speed">Average
 *      Walking
 *      Speed</a>
 * @see <a href="https://cyclinguphill.com/average-speeds-cycling/">Average
 *      Cycling Speed</a>
 */
public abstract class DistanceCalculator {
    public static final double WALKING_SPEED = 5.1;
    public static final double CYCLING_SPEED = 22; // TODO ???

    public abstract double distance(Coordinate coord1, Coordinate coord2);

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
