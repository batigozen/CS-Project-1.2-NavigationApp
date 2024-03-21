package net.group6.transitor.backend.database;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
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
     * Retrieve the postal code from the database
     * 
     * @param zip The zip code that will be retrieved
     * @return Returns the postal code that has the same zip code
     * @throws IllegalArgumentException Throws an exception if the zip code is not
     *                                  found
     */
    public PostCode retrievePostalCode(String zip) throws IllegalArgumentException {
        PostCode postCode = coordinates.get(zip);
        if (postCode == null) {
            throw new IllegalArgumentException("Zip code not found");
        }
        return coordinates.get(zip);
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

        // Parse
        PostalCodeMap hashMap = new PostalCodeMap();

        // Start from index 1 to skip headers row
        for (int i = 1; i < data.length; i++) {
            String[] temp = data[1];
            // Definitions
            String zip = temp[0];
            double latitude = Double.valueOf(temp[1].replace(',', '.'));
            double longitude = Double.valueOf(temp[2].replace(',', '.'));
            int postalCodeNumber = Utils.getPostalCodeNumber(zip);
            String postalCode = Utils.getPostalCodeLetters(zip);

            PostCode postCode = new PostCode(postalCode, postalCodeNumber, new Coordinate(longitude, latitude));

            // Put into the LinkedHashMap and the temp list
            hashMap.put(data[i][0], postCode);
        }

        return hashMap;
    }

    /**
     * Insert a new zip code to the database
     * 
     * @param postCode The zip code that will be inserted
     */
    public void insertPostCode(PostCode postCode) {
        throw new UnsupportedOperationException("Not implemented yet");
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
