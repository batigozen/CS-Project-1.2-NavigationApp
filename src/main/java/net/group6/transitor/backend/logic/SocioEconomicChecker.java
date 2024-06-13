package net.group6.transitor.backend.logic;

import org.json.JSONArray;
import org.json.JSONObject;
import org.json.JSONTokener;

import net.group6.transitor.backend.logic.Tests.SocioEconomicTesting;

import java.io.FileInputStream;
import java.io.InputStream;

/**
 * SocioEconomicChecker
 */
public class SocioEconomicChecker {

    private double radius;
    private String postCode;

    /**
     * Constructs a SocioEconomicChecker with a specified postal code and radius.
     *
     * @param postCode the postal code around which amenities will be checked.
     * @param radius   the radius within which amenities are considered close by.
     */
    public SocioEconomicChecker(String postCode, double radius) {
        this.postCode = postCode;
        this.radius = radius;
    }

    /**
     * Counts the number of general amenities within the specified radius.
     *
     * @return the count of amenities within the specified radius.
     */
    public int getAmenityCount() {
        return countFeatures("src/main/java/net/group6/transitor/backend/logic/JsonFiles/amenity.geojson");
    }

    /**
     * Counts the number of shops within the specified radius.
     *
     * @return the count of shops within the specified radius.
     */
    public int getShopCount() {
        return countFeatures("src/main/java/net/group6/transitor/backend/logic/JsonFiles/shop.geojson");
    }

    /**
     * Counts the number of tourism-related spots within the specified radius.
     *
     * @return the count of tourism spots within the specified radius.
     */
    public int getTourismCount() {
        return countFeatures("src/main/java/net/group6/transitor/backend/logic/JsonFiles/tourism.geojson");
    }

    public double getScore(int amenityCount, int shopCount, int tourismCount) {

        SocioEconomicTesting scTest = new SocioEconomicTesting(this.radius);

        double[] averages = scTest.getAverageValues();

        final double averageAmenity = averages[0];
        final double averageShop = averages[1];
        final double averageTourism = averages[2];

        double amenityRate = amenityCount / averageAmenity;
        double shopRate = shopCount / averageShop;
        double tourismRate = tourismCount / averageTourism;

        double lastRate = ((amenityRate + shopRate + tourismRate) / 3) * 100;

        return lastRate;

    }

    /**
     * Helper method to count features from a GeoJSON file.
     *
     * @param filePath the path to the GeoJSON file containing the features.
     * @return the count of features within the specified radius.
     */
    private int countFeatures(String filePath) {
        int count = 0;
        try {
            InputStream is = new FileInputStream(filePath);
            JSONObject obj = new JSONObject(new JSONTokener(is));
            JSONArray features = obj.getJSONArray("features");

            for (int i = 0; i < features.length(); i++) {
                JSONObject feature = features.getJSONObject(i);
                JSONObject geometry = feature.getJSONObject("geometry");
                JSONArray coordinates = geometry.getJSONArray("coordinates");

                double longitude = coordinates.getDouble(0);
                double latitude = coordinates.getDouble(1);

                if (AccessibilityCalculator.isWithinRadius(this.postCode, latitude, longitude, this.radius)) {
                    count++;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return count;
    }

    // For test purposes:
    public static void main(String[] args) {
        SocioEconomicChecker sc = new SocioEconomicChecker("6229GT", 1.0);

        int amenityCount = sc.getAmenityCount();
        int shopCount = sc.getShopCount();
        int tourismCount = sc.getTourismCount();

        System.out.println("Total Shop In The Current Radius: " + shopCount);
        System.out.println("Total Tourism In The Current Radius: " + tourismCount);
        System.out.println("Total Amenity In The Current Radius: " + amenityCount);

        System.out.println("Overall Rate: " + Math.floor(sc.getScore(amenityCount, shopCount, tourismCount)) + "/100");
    }
}