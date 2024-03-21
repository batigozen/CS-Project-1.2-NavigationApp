package net.group6.transitor.backend.database;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import net.group6.transitor.backend.models.Coordinate;
import net.group6.transitor.backend.models.PostCode;
import net.group6.transitor.backend.models.PostalCodeMap;
import net.group6.transitor.backend.utils.Utils;

public class Database {

    private final String constantPath = "datasets/MassZipLatLon/export_dataframe.csv-Table 1.csv";
    private PostalCodeMap coordinates;

    public Database() {
        this.coordinates = load();
    }

    /**
     * Create a new linked hash map that contains every information of each zip code
     * 
     * @return Returns the linked hash map that has the all zipcodes properties
     *         inside
     */
    public PostalCodeMap load() {
        // Load csv
        String[][] data = openAndReadCSV(constantPath);
        System.out.println(Arrays.deepToString(data));

        // Parse
        PostalCodeMap hashMap = new PostalCodeMap();

        // We use this object to be able to initialize the point values more easily
        List<PostCode> tempPostCodes = new ArrayList<>();

        for (int i = 0; i < data.length; i++) {
            // Definitions
            System.out.println(data[i]);
            System.out.println(data[i][0] + " Type: " + data[i][0].getClass());
            System.out.println(data[i][1] + " Type: " + data[i][1].getClass());
            System.out.println(data[i][2] + " Type: " + data[i][2].getClass());
            String zip = data[i][0];
            // double latitude = Double.valueOf(data[i][1]);
            // double longitude = Double.valueOf(data[i][2]);
            // int postalCodeNumber = Utils.getPostalCodeNumber(zip);
            // String postalCode = Utils.getPostalCodeLetters(zip);

            // PostCode postCode = new PostCode(postalCode, postalCodeNumber, new
            // Coordinate(longitude, latitude));

            // // Put into the LinkedHashMap and the temp list
            // hashMap.put(data[i][0], postCode);
            // tempPostCodes.add(postCode);
        }

        return hashMap;
    }

    /**
     * Take the zip code file and turn it into an array. Note: The first columns
     * refers to zip, second latitude, and third longitude
     * 
     * @param filePath Path to the file that contains zip codes
     * @return Return the array that contains all lines of zip code file
     */

    // Open CSV file and read
    private String[][] openAndReadCSV(String filePath) {
        List<String[]> data = new ArrayList<>(); // Define the ArrayList

        // Read the file and add the columns to the ArrayList
        try {
            BufferedReader reader = new BufferedReader(new FileReader(filePath));
            String line;
            while ((line = reader.readLine()) != null) {
                String[] columns = line.split(";"); // Seperate the line with ";"
                data.add(columns);

            }
            reader.close();
        } catch (IOException e) {
            System.err.println("ZIP CSV file not found");
        }

        String[][] dataArray = data.toArray(new String[0][]); // ArrayList to Array

        return dataArray;
    }

    public PostalCodeMap getPostalCodeMap() {
        return coordinates;
    }
}
