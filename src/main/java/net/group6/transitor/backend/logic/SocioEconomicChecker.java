package net.group6.transitor.backend.logic;


import java.util.HashMap;
import java.util.Map;

import net.group6.transitor.backend.logic.Tests.Counter;

import java.io.*;

/**
 * SocioEconomicChecker
 */
public class SocioEconomicChecker {

    private double radius;
    private String postCode;
    private Map<Double, Double[]> averagesMap = new HashMap<>();

    /**
     * Constructs a SocioEconomicChecker with a specified postal code and radius.
     *
     * @param postCode the postal code around which amenities will be checked.
     * @param radius   the radius within which amenities are considered close by.
     */
    public SocioEconomicChecker(String postCode, double radius) {
        this.postCode = postCode;
        initializeRadius(radius);
        loadAverages();
    }

    private void initializeRadius(double radius) {
        double[] list = { 0.25, 0.50, 0.75, 1.0, 2.0, 3.0, 4.0, 5.0 };
        for (double num : list) {
            if (radius == num) {
                this.radius = radius;
                return;
            }
        }
        this.radius = 1.0; // Default Value if not matched
    }

    private void loadAverages() {
        try (BufferedReader reader = new BufferedReader(
                new FileReader("src/main/java/net/group6/transitor/backend/logic/Tests/average_values.txt"))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length == 4) {
                    double key = Double.parseDouble(parts[0].trim());
                    Double[] values = new Double[] {
                            Double.parseDouble(parts[1].trim()),
                            Double.parseDouble(parts[2].trim()),
                            Double.parseDouble(parts[3].trim())
                    };
                    averagesMap.put(key, values);
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * Counts the number of general amenities within the specified radius.
     *
     * @return the count of amenities within the specified radius.
     */
    public int getAmenityCount() {
        return Counter.countFeatures("src/main/java/net/group6/transitor/backend/logic/JsonFiles/amenity.geojson",
                this.postCode, this.radius);
    }

    /**
     * Counts the number of shops within the specified radius.
     *
     * @return the count of shops within the specified radius.
     */
    public int getShopCount() {
        return Counter.countFeatures("src/main/java/net/group6/transitor/backend/logic/JsonFiles/shop.geojson",
                this.postCode, this.radius);
    }

    /**
     * Counts the number of tourism-related spots within the specified radius.
     *
     * @return the count of tourism spots within the specified radius.
     */
    public int getTourismCount() {
        return Counter.countFeatures("src/main/java/net/group6/transitor/backend/logic/JsonFiles/tourism.geojson",
                this.postCode, this.radius);
    }

    public double getScore() {

        Double[] averages = averagesMap.getOrDefault(radius, new Double[] { 1.0, 1.0, 1.0 });
        double averageAmenity = averages[0];
        double averageShop = averages[1];
        double averageTourism = averages[2];

        double amenityCount = getAmenityCount();
        double shopCount = getShopCount();
        double tourismCount = getTourismCount();

        double amenityRate = amenityCount / averageAmenity;
        double shopRate = shopCount / averageShop;
        double tourismRate = tourismCount / averageTourism;

        double lastRate = ((amenityRate + shopRate + tourismRate) / 3) * 100;

        return lastRate;

    }

    public double getScoreTwo() {

        int amenityCount = getAmenityCount();
        int shopCount = getShopCount();
        int tourismCount = getTourismCount();

        double amenityWeight;
        double shopWeight;
        double tourismWeight;
        int ageAverage = getAgeAverage();

        if (ageAverage >= 0 && ageAverage <= 18) {
            amenityWeight = 0.6;
            shopWeight = 0.3;
            tourismWeight = 0.1;
        } else if (ageAverage > 18 && ageAverage <= 30) {
            amenityWeight = 0.4;
            shopWeight = 0.3;
            tourismWeight = 0.3;
        } else if (ageAverage > 30 && ageAverage <= 50) {
            amenityWeight = 0.2;
            shopWeight = 0.4;
            tourismWeight = 0.4;
        } else {
            amenityWeight = 0.1;
            shopWeight = 0.5;
            tourismWeight = 0.4;
        }

        return (amenityCount * amenityWeight + shopCount * shopWeight + tourismCount * tourismWeight);
    }

    public double getRankTwo() {
        // Calculate the average score for all post codes, then divide the current score
        double score = getScoreTwo();
        return score / Counter.getTotalAverage();
    }

    private int getAgeAverage() {
        String csvFile = "datasets/demographics/CBS_2021_Maastricht_PostalCode_demographics.csv";
        String line;
        String cvsSplitBy = ";";

        try (BufferedReader br = new BufferedReader(new FileReader(csvFile))) {
            while ((line = br.readLine()) != null) {
                String[] values = line.split(cvsSplitBy);
                if (values[0].equals(this.postCode)) {
                    // Parse the number of people in each age group
                    int upTo15 = Integer.parseInt(values[4]);
                    int from15To25 = Integer.parseInt(values[5]);
                    int from25To45 = Integer.parseInt(values[6]);
                    int from45To65 = Integer.parseInt(values[7]);
                    int above65 = Integer.parseInt(values[8]);

                    // Calculate the total population for this postal code
                    int total = upTo15 + from15To25 + from25To45 + from45To65 + above65;

                    // Following if statement is to avoid any errors
                    if (total == 0) {
                        return 0;
                    }

                    // Calculate the weighted average age
                    double averageAge = (upTo15 * 7.5 + from15To25 * 20 + from25To45 * 35 +
                            from45To65 * 55
                            + above65 * 70) / total;

                    return (int) averageAge;
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return 0;
    }

    /**
     * Helper method to count features from a GeoJSON file.
     *
     * @param filePath the path to the GeoJSON file containing the features.
     * 
     * @return the count of features within the specified radius.
     */

    public String getPostCode() {
        return postCode;
    }

    public void setPostCode(String postCode) {
        this.postCode = postCode;
    }

    // For test purposes:
    public static void main(String[] args) {
        SocioEconomicChecker sc = new SocioEconomicChecker("6211HD", 1.0);

        int amenityCount = sc.getAmenityCount();
        int shopCount = sc.getShopCount();
        int tourismCount = sc.getTourismCount();

        System.out.println("Postal code: " + sc.getPostCode());
        System.out.println("Total Shop In The Current Radius: " + shopCount);
        System.out.println("Total Tourism In The Current Radius: " + tourismCount);
        System.out.println("Total Amenity In The Current Radius: " + amenityCount);

        System.out.println("\nOverall Rate: " + Math.floor(sc.getScore()) + "/100");

        System.out.println("\nScore: " + sc.getScoreTwo());
        System.out.println("Rank: " + sc.getRankTwo());
    }
}