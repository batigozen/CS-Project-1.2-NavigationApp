package net.group6.transitor.backend.calculators;

import java.util.LinkedList;

import net.group6.transitor.backend.models.Coordinate;
import net.group6.transitor.utils.Config;

/**
 * Class to calculate aerial distance and time.
 * The average walking and cycling speeds are taken from the following source
 * 
 * @see <a href="https://en.wikipedia.org/wiki/Preferred_walking_speed">Average
 *      Walking
 *      Speed</a>
 * @see <a href="https://cyclinguphill.com/average-speeds-cycling/">Average
 *      Cycling Speed</a>
 * 
 * @see <a href=
 *      "https://yadda.icm.edu.pl/baztech/element/bwmeta1.element.baztech-article-BGPK-3454-3160/c/httpwww_bg_utp_edu_plartarchiwum20motoryzacji2011golebiewski2.pdf">Average
 *      Bus Speed</a>
 */
public abstract class DistanceCalculator {
    public static final double WALKING_SPEED = 5.1;
    public static final double CYCLING_SPEED = 22; // TODO ???
    public static final double BUS_SPEED = 27;
    protected Config config;

    public DistanceCalculator(Config config) {
        this.config = config;
    }

    /**
     * Abstract Method to calculate distance between two coordinates
     * 
     * @param coordinates List of coordinates
     * @return distance in km
     */
    public abstract double getDistance(LinkedList<Coordinate> coordinates);

    /**
     * Abstract Method to calculate route between two coordinates
     * 
     * @param coord1 Coordinate of the first point
     * @param coord2 Coordinate of the second point
     * @return distance in km
     */
    public abstract LinkedList<Coordinate> getRoute(Coordinate coord1, Coordinate coord2);

    /**
     * Method to calculate walking time
     * 
     * @param distance
     * @return time in seconds
     */
    public static double calcWalkingTime(double distance) {
        return distance / WALKING_SPEED * 3600;
    }

    /**
     * Method to calculate cycling time
     * 
     * @param distance
     * @return time in seconds
     */
    public static double calcCyclingTime(double distance) {
        return distance / CYCLING_SPEED * 3600;
    }

    /**
     * Method to calculate bus time
     * 
     * @param distance
     * @return time in seconds
     */
    public static double calcBusTime(double distance) {
        return distance / BUS_SPEED * 3600;
    }

    /**
     * Method to convert time from seconds to hours and minutes
     * 
     * @param time Time in seconds
     * @return time in hours and minutes (String format: x hr y min)
     */
    public static String convertTimeSeconds(double time) {
        int hours = (int) time / 3600;
        int minutes = (int) (time % 3600) / 60;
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
