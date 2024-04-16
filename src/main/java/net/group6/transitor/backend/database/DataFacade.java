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
import net.group6.transitor.utils.Config;
import net.group6.transitor.utils.Logger;
import net.group6.transitor.utils.Utils;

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
public class DataFacade {
    private Config config;
    private API api;

    // PostalCode HashMap
    private PostalCodeMap coordinates;

    // Database datafactory and datasource
    private final DataSourceFactory dataSourceFactory;
    private final DataSource postcodesDataSource;

    /**
     * Constructor
     * 
     * @param config The configuration object
     */
    public DataFacade(Config config) throws SQLException, IOException {
        // Set configuration
        this.config = config;
        this.api = new API(config);

        // Create SQL Database and connections based on the environment (dev/prod)
        String dataSourceString = "jdbc:sqlite:"
                + (config.environment.equals("dev") ? config.dev.database.path : config.prod.database.path);
        this.dataSourceFactory = new DataSourceFactory();
        this.dataSourceFactory.createDataSource(config.environment, dataSourceString);
        this.postcodesDataSource = dataSourceFactory.getDataSource(config.environment);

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
     * Load the CSV dataset into the database.
     * Should run only once.
     */
    public void loadCSVDataset() throws IOException {
        // Load Postcodes
        List<PostCode> postcodes = CSVInterface.readPostcodes(config.datasets.postcodes.postcodes);

        // Load Districts
        List<District> districts = CSVInterface.readDistricts(config.datasets.postcodes.districts);

        // Load Neighbourhoods for each district
        List<Neighbourhood> neighbourhoods = new ArrayList<>();
        for (District district : districts) {
            // Get district neighbourhoods path
            String neighbourhoodsPath = config.datasets.postcodes.generalDistrictPath.replace("{districtNumber}",
                    String.valueOf(district.getDistrictNumber()));
            neighbourhoodsPath = neighbourhoodsPath.replace("{districtName}", district.getDistrictName());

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
    public PostCode retrievePostalCode(String zip)
            throws IllegalArgumentException, RateLimitExcededException, SQLException, IOException, URISyntaxException {
        if (Utils.validatePostalCode(zip) == false) {
            throw new IllegalArgumentException("Zip code is invalid");
        }

        PostCode postcode = null;
        try {
            postcode = SQLInterface.readPostCode(postcodesDataSource, zip);
        } catch (IllegalArgumentException e) {
            e.printStackTrace();
            Logger.error("Zip code " + zip + " returned error: " + e.getMessage());
        } catch (SQLException e) {
            e.printStackTrace();
            Logger.error("Database error in retrieving the postcode: " + zip);
        }

        Logger.info("Retrieved postalcode: " + postcode);
        if (postcode == null) {
            // Zip code not found in local database, attempt to retrieve from API
            Logger.warning("Zip code not found in local database, attempting to retrieve from API: " + zip);
            try {
                postcode = api.getPostCode(zip);
                if (postcode != null) {
                    // Save postcode to HashMap
                    coordinates.addPostCode(postcode);

                    // Save postcode to database
                    SQLInterface.insertPostCode(postcodesDataSource, postcode);
                    Logger.info("Received postal code from API and inserted into DB: " + postcode);
                } else {
                    throw new IllegalArgumentException("Zip code is invalid or not found");
                }
            } finally {
                // Return the postal code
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
