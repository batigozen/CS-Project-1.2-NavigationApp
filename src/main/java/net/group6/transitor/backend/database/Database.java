package net.group6.transitor.backend.database;

import java.io.IOException;
import java.net.URISyntaxException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import javax.sql.DataSource;

import net.group6.transitor.backend.api.API;
import net.group6.transitor.backend.errors.RateLimitExcededException;
import net.group6.transitor.backend.models.District;
import net.group6.transitor.backend.models.Neighbourhood;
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
    // Dataset paths
    private static final String baseDatasetPath = "datasets/MassZipLatLon/";
    private static final String postcodesDatasetPath = "datasets/MassZipLatLon/export_dataframe.csv-Table 1.csv";
    private static final String districtsDatasetPath = "datasets/MassZipLatLon/Areas in Maastricht-Table 1.csv";
    private static final String databasePath = "database/database.sqlite";

    // PostalCode HashMap
    private PostalCodeMap coordinates;

    // Database datafactory and datasource
    private final DataSourceFactory dataSourceFactory;
    private final DataSource postcodesDataSource;

    /**
     * Constructor
     */
    public Database() throws SQLException {
        // Create SQL Database and connections
        this.dataSourceFactory = new DataSourceFactory();
        this.dataSourceFactory.createDataSource("database", "jdbc:sqlite:" + databasePath);
        this.postcodesDataSource = dataSourceFactory.getDataSource("database");

        // Generate Tables if they don't exist
        SQLInterface.createPath("database");
        SQLInterface.createTables(postcodesDataSource);

        // Check if dataset has already been loaded into the database
        int codesCount = SQLInterface.getPostCodeCount(postcodesDataSource);
        int neighborhoodsCount = SQLInterface.getNeighborhoodCount(postcodesDataSource);
        int districtCount = SQLInterface.getDistrictCount(postcodesDataSource);

        if (codesCount < 2780 || districtCount < 7 || neighborhoodsCount < 44) {
            // Load dataset
            loadCSVDataset();
        }
    }

    /**
     * Create a new linked hash map that contains every information of each zip code
     * 
     * @return Returns the linked hash map that has the all zipcodes properties
     *         inside
     */
    public PostalCodeMap load() {
        // Load csv
        List<PostCode> data = CSVInterface.readPostcodes(postcodesDatasetPath);

        // Parse
        PostalCodeMap hashMap = new PostalCodeMap();
        for (PostCode postcode : data) {
            // Put into the LinkedHashMap and the temp list
            hashMap.addPostCode(postcode);
        }

        return hashMap;
    }

    public void loadCSVDataset() {
        // Load Postcodes
        List<PostCode> postcodes = CSVInterface.readPostcodes(postcodesDatasetPath);

        // Load Districts
        List<District> districts = CSVInterface.readDistricts(districtsDatasetPath);

        // Load Neighbourhoods for each district
        List<Neighbourhood> neighbourhoods = new ArrayList<>();
        for (District district : districts) {
            // Get district neighbourhoods path
            String neighbourhoodsPath = String.format("%sWijk 0%d %s-Table 1.csv", baseDatasetPath,
                    district.getDistrictNumber(),
                    district.getDistrictName());

            // Load district neighbourhoods
            List<Neighbourhood> districtNeighbourhoods = CSVInterface.readDistrictNeighbourhoods(neighbourhoodsPath,
                    district.getDistrictNumber());
            neighbourhoods.addAll(districtNeighbourhoods);
        }

        // Dump to database
        for (PostCode postcode : postcodes) {
            try {
                SQLInterface.insertPostCode(postcodesDataSource, postcode);
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }

        for (District district : districts) {
            try {
                SQLInterface.insertDistrict(postcodesDataSource, district);
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }

        for (Neighbourhood neighbourhood : neighbourhoods) {
            try {
                SQLInterface.insertNeighborhood(postcodesDataSource, neighbourhood);
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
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

        PostCode postcode = null;
        try {
            postcode = SQLInterface.readPostCode(postcodesDataSource, zip);
        } catch (IllegalArgumentException e) {
            e.printStackTrace();
            System.out.println(e.getMessage());
        } catch (SQLException e) {
            e.printStackTrace();
            System.out.println("Database error in retrieving the dataset");
        }

        System.out.println("Retrieved postalcode: " + postcode);
        if (postcode == null) {
            // Zip code not found in local database, attempt to retrieve from API
            System.out.println("Zip code not found in local database, attempting to retrieve from API");
            try {
                postcode = API.getPostCode(zip);
                if (postcode != null) {
                    // Save postcode to HashMap
                    coordinates.addPostCode(postcode);

                    // Save postcode to database
                    SQLInterface.insertPostCode(postcodesDataSource, postcode);
                    System.out.println("Received postal code from API and inserted into DB: " + postcode);
                } else {
                    throw new IllegalArgumentException("Zip code is invalid or not found");
                }
            } catch (RateLimitExcededException e) {
                throw new RateLimitExcededException("Rate limit exceeded");
            } catch (IOException | URISyntaxException e) {
                throw new IllegalArgumentException("Zip code is invalid or not found");
            } catch (SQLException e) {
                throw new IllegalArgumentException("Database error in updating the dataset");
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
