package net.group6.transitor.backend.logic;

import net.group6.transitor.backend.database.DataFacade;
import net.group6.transitor.backend.models.postcode.PostCode;

public class AccessibilityCalculator {
    // Radius of the earth in kilometers
    private static final double EARTH_RADIUS_KM = 6371.0;
    private static DataFacade df;

    static {
        try {
            df = new DataFacade(); // Initialize DataFacade only once here
        } catch (Exception e) {
            e.printStackTrace(); // Properly handle initialization exceptions
        }
    }

    /**
     * Checks if a given point is within a specified radius of a postal code
     * location.
     *
     * @param postCode Postal code to check
     * @param pointLat Latitude of the point to check.
     * @param pointLon Longitude of the point to check.
     * @param radiusKm Radius in kilometers.
     * @return true if the point is within the radius, false otherwise.
     */
    public static boolean isWithinRadius(String postCode, double pointLat, double pointLon,
            double radiusKm) {
        double distance = calculateHaversineDistance(postCode, pointLat, pointLon);
        return distance <= radiusKm;
    }

    /**
     * Calculates the Haversine distance between two points.
     *
     * @param postCode Postcode to check
     * @param lat2     Latitude of the point to check.
     * @param lon2     Longitude of the point to check.
     * @return Distance in kilometers.
     */
    private static double calculateHaversineDistance(String postCode, double lat, double lon) {
        double lat1 = getLat(postCode);
        double lon1 = getLong(postCode);
        double latDistance = Math.toRadians(lat - lat1);
        double lonDistance = Math.toRadians(lon - lon1);
        double a = Math.sin(latDistance / 2) * Math.sin(latDistance / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat))
                        * Math.sin(lonDistance / 2) * Math.sin(lonDistance / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return EARTH_RADIUS_KM * c;
    }

    private static double getLat(String postCode) {
        try {
            PostCode postalCode = df.retrievePostalCode(postCode);
            return postalCode.getCoordinate().getLatitude();
        } catch (Exception e) {
            e.printStackTrace();
            return -1;
        }
    }

    private static double getLong(String postCode) {
        try {
            PostCode postalCode = df.retrievePostalCode(postCode);
            return postalCode.getCoordinate().getLongitude();
        } catch (Exception e) {
            e.printStackTrace();
            return -1;
        }
    }

    // For test purposes:
    public static void main(String[] args) {
        String postCode = "6224GP";
        double lat = 50.8406837;
        double longt = 5.7315284;

        if (isWithinRadius(postCode, lat, longt, 8.0)) {
            System.out.println("In radius");
        } else {
            System.out.println("Not in radius");
        }
    }
}
