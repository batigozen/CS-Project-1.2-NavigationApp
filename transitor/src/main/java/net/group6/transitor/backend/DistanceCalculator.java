package net.group6.transitor.backend;

public class DistanceCalculator { // Class to calculate distance between two points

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
}
