package net.group6.transitor.backend.database;

import java.io.IOException;
import java.net.URISyntaxException;
import java.sql.SQLException;

import javax.sql.DataSource;

import net.group6.transitor.backend.api.API;
import net.group6.transitor.backend.errors.RateLimitExcededException;
import net.group6.transitor.backend.models.Coordinate;
import net.group6.transitor.backend.models.PostCode;
import net.group6.transitor.backend.models.PostalCodeMap;
import net.group6.transitor.backend.utils.Utils;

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
    private final String databasePath = "database/database.sqlite";
    private PostalCodeMap coordinates;
    private final DataSourceFactory dataSourceFactory;
    private final DataSource postcodesDataSource;

    /**
     * Constructor
     */
    public Database() throws SQLException {
        // Load existing CSV File
        this.coordinates = load();

        // Create SQL Database and connections
        this.dataSourceFactory = new DataSourceFactory();
        this.dataSourceFactory.createDataSource("database", "jdbc:sqlite:" + databasePath);
        this.postcodesDataSource = dataSourceFactory.getDataSource("database");

        // Generate Tables if they don't exist
        SQLInterface.createPath("database");
        SQLInterface.createTables(postcodesDataSource);
    }

    /**
     * Create a new linked hash map that contains every information of each zip code
     * 
     * @return Returns the linked hash map that has the all zipcodes properties
     *         inside
     */
    public PostalCodeMap load() {
        // Load csv
        String[][] data = CSVInterface.openAndReadCSV(constantPath);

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
                    CSVInterface.openAndWriteCSV(constantPath, coordinates.getDataArray());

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
     * Get the postal code map
     * 
     * @return Returns the postal code map
     */
    public PostalCodeMap getPostalCodeMap() {
        return coordinates;
    }
}
