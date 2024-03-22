package net.group6.transitor.backend.database;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.IOException;
import java.net.URISyntaxException;
import java.util.ArrayList;
import java.util.List;

import net.group6.transitor.backend.api.API;
import net.group6.transitor.backend.errors.RateLimitExcededException;
import net.group6.transitor.backend.models.Coordinate;
import net.group6.transitor.backend.models.PostCode;
import net.group6.transitor.backend.models.PostalCodeMap;
import net.group6.transitor.backend.utils.Utils;
import java.io.FileWriter;

/**
 * Database
 * 
 * A class that builds and contains database of the postal codes
 * 
 * @attribute constantPath The path to the file that contains the postal codes
 * @attribute coordinates The postal code map that contains all the postal codes
 * 
 * @method retrievePostalCode Retrieve the postal code from the database
 * @method load Create a new linked hash map that contains every information of
 *         each zip code
 * @method insertPostCode Insert a new zip code to the database
 * @method openAndReadCSV Take the zip code file and turn it into an array
 */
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
     * @throws IllegalArgumentException  Throws an exception if the zip code is not
     *                                   found
     * @throws RateLimitExcededException Throws an exception if the rate limit is
     *                                   exceeded
     */
    public PostCode retrievePostalCode(String zip) throws IllegalArgumentException, RateLimitExcededException {
        if (Utils.validatePostalCode(zip) == false) {
            throw new IllegalArgumentException("Zip code is invalid");
        }

        PostCode postcode = coordinates.get(zip);
        if (postcode == null) {
            // Zip code not found in local database, attempt to retrieve from API
            try {
                postcode = API.getPostCode(zip);
                if (postcode != null) {
                    // Save postcode to Database
                    coordinates.addPostCode(postcode);
                    // Save postcode to CSV
                    openAndWriteCSV(constantPath);

                }
            } catch (RateLimitExcededException e) {
                throw new RateLimitExcededException("Rate limit exceeded");
            } catch (IOException | URISyntaxException e) {
                throw new IllegalArgumentException("Zip code is invalid or not found");
            }
        }
        return postcode;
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
            String[] temp = data[i];
            // Definitions
            String zip = temp[0];
            double latitude = Double.valueOf(temp[1].replace(',', '.'));
            double longitude = Double.valueOf(temp[2].replace(',', '.'));
            int postalCodeNumber = Utils.getPostalCodeNumber(zip);

            PostCode postCode = new PostCode(zip, postalCodeNumber, new Coordinate(longitude, latitude));

            // Put into the LinkedHashMap and the temp list
            hashMap.addPostCode(postCode);
        }

        return hashMap;
    }

    /**
     * Insert a new zip code to the database in an ordered manner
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

    /**
     * Open and write the CSV file
     * 
     * @param filePath The path to the file that will be written
     */
    private void openAndWriteCSV(String filePath) {
        try {
            BufferedWriter writer = new BufferedWriter(new FileWriter(filePath));
            for (PostCode postCode : coordinates.getPostCodeArray()) {
                writer.write(postCode.getPostalCode() + ";" + postCode.getCoordinate().getLatitude() + ";"
                        + postCode.getCoordinate().getLongitude());
                writer.newLine();
            }
            writer.close();
        } catch (IOException e) {
            System.err.println("Error writing to CSV file");
        }
    }

    public PostalCodeMap getPostalCodeMap() {
        return coordinates;
    }
}
