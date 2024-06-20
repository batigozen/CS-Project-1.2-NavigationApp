package net.group6.transitor.backend.logic.Tests;

import org.json.JSONArray;
import org.json.JSONObject;
import org.json.JSONTokener;

import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.FileReader;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

public class Counter {

    private static String amenityFilePath = "src/main/java/net/group6/transitor/backend/logic/JsonFiles/amenity.geojson";
    private static String shopFilePath = "src/main/java/net/group6/transitor/backend/logic/JsonFiles/shop.geojson";
    private static String tourismFilePath = "src/main/java/net/group6/transitor/backend/logic/JsonFiles/tourism.geojson";
    private static String socioMeasuresFilePath = "src/main/java/net/group6/transitor/backend/logic/Tests/socio_measures.txt";
    private static Map<String, Map<Double, int[]>> socioMeasuresMap = new HashMap<>();

    static {
        loadSocioMeasures();
    }

    private static void loadSocioMeasures() {
        try (BufferedReader reader = new BufferedReader(new FileReader(socioMeasuresFilePath))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length == 5) {
                    double radius = Double.parseDouble(parts[0].trim());
                    String postCode = parts[1].trim();
                    int amenityCount = Integer.parseInt(parts[2].trim());
                    int shopCount = Integer.parseInt(parts[3].trim());
                    int tourismCount = Integer.parseInt(parts[4].trim());

                    socioMeasuresMap.putIfAbsent(postCode, new HashMap<>());
                    socioMeasuresMap.get(postCode).put(radius, new int[] { amenityCount, shopCount, tourismCount });
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static int countFeatures(String filePath, String postCode, double radius) {
        if (socioMeasuresMap.containsKey(postCode) && socioMeasuresMap.get(postCode).containsKey(radius)) {
            int[] counts = socioMeasuresMap.get(postCode).get(radius);
            switch (filePath) {
                case "src/main/java/net/group6/transitor/backend/logic/JsonFiles/amenity.geojson":
                    return counts[0];
                case "src/main/java/net/group6/transitor/backend/logic/JsonFiles/shop.geojson":
                    return counts[1];
                case "src/main/java/net/group6/transitor/backend/logic/JsonFiles/tourism.geojson":
                    return counts[2];
            }
        }
        return 0;
    }

    public static double getTotalAverage() {
        return ((double) getTotalAmenity() + (double) getTotalShop() + (double) getTotalTourism() / 3);
    }

    public static int getTotalAmenity() {
        return getTotalCount(amenityFilePath);
    }

    public static int getTotalShop() {
        return getTotalCount(shopFilePath);
    }

    public static int getTotalTourism() {
        return getTotalCount(tourismFilePath);
    }

    public static int getTotalCount(String filePath) {
        try {
            InputStream is = new FileInputStream(filePath);
            JSONObject obj = new JSONObject(new JSONTokener(is));
            JSONArray features = obj.getJSONArray("features");
            return features.length();
        } catch (Exception e) {
            e.printStackTrace();
            return -1;
        }
    }

    public static void main(String[] args) {

        System.out.println(Counter.getTotalAmenity());
        System.out.println(Counter.getTotalShop());
        System.out.println(Counter.getTotalTourism());
    }

}
