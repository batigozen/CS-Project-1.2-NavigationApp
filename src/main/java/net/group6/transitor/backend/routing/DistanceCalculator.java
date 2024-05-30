package net.group6.transitor.backend.routing;

import java.util.LinkedList;

import net.group6.transitor.backend.errors.NoRouteFoundException;
import net.group6.transitor.backend.logic.ConfigController;
import net.group6.transitor.backend.models.routing.Coordinate;
import net.group6.transitor.backend.models.routing.RouteConfig;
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
    protected RouteConfig routeConfig;
    protected Config config = ConfigController.getConfig();

    public DistanceCalculator(RouteConfig routeConfig) {
        this.routeConfig = routeConfig;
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
    public abstract LinkedList<Coordinate> getRoute(Coordinate coord1, Coordinate coord2) throws NoRouteFoundException;

    /**
     * Calculates the Haversine distance between two points.
     * 
     * @param lat1 Latitude of the first point
     * @param lon1 Longitude of the first point
     * @param lat2 Latitude of the second point
     * @param lon2 Longitude of the second point
     * @return Distance in kilometers
     */
    public static double haversine(double lat1, double lon1, double lat2, double lon2) {
        final double R = 6371.0; // Radius of the Earth in kilometers
        double latDistance = Math.toRadians(lat2 - lat1);
        double lonDistance = Math.toRadians(lon2 - lon1);
        double a = Math.sin(latDistance / 2) * Math.sin(latDistance / 2) +
                Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2)) *
                        Math.sin(lonDistance / 2) * Math.sin(lonDistance / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return R * c;
    }

    /**
     * Method to calculate walking time
     * 
     * @param distance
     * @return time in seconds
     */
    public double calcWalkingTime(double distance) {
        return distance / this.config.calculator.walkingSpeed * 3600;
    }

    /**
     * Method to calculate cycling time
     * 
     * @param distance
     * @return time in seconds
     */
    public double calcCyclingTime(double distance) {
        return distance / this.config.calculator.cyclingSpeed * 3600;
    }

    /**
     * Method to calculate bus time
     * 
     * @param distance
     * @return time in seconds
     */
    public double calcBusTime(double distance) {
        return distance / this.config.calculator.busSpeed * 3600;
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
