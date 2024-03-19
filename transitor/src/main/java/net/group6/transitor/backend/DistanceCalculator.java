package net.group6.transitor.backend;

public class DistanceCalculator { // Class to calculate distance between two points

    public static final double WALKING_SPEED = 5.0;
    public static final double CYCLING_SPEED = 18.0;

    // TODO Add unit test
    // TODO Add reference to Haversine formula
    /**
     * Method to calculate distance between two coordinates
     * 
     * @param lat1
     * @param lon1
     * @param lat2
     * @param lon2
     * @return distance
     */
    public static double distance(double lat1, double lon1, double lat2, double lon2) {
        // Method to calculate distance between two points

        // Difference in longitude
        double theta = lon1 - lon2;
        double dist = Math.sin(Math.toRadians(lat1)) * Math.sin(Math.toRadians(lat2))
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2)) * Math.cos(Math.toRadians(theta));
        dist = Math.acos(dist); // Inverse cosine
        dist = Math.toDegrees(dist); // Convert to degrees
        dist = dist * 60 * 1.1515; // Convert to nautical miles
        dist = dist * 1.609344; // Convert to kilometers
        return (dist); // Return distance
    }

    /**
     * Method to calculate walking time
     * 
     * @param distance
     * @return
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
     * @return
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
     * @return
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
