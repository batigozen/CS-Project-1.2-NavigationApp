package net.group6.transitor.backend.database;

import java.io.IOException;
import java.net.URISyntaxException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.zaxxer.hikari.HikariDataSource;

import net.group6.transitor.backend.api.ExternalApiInterface;
import net.group6.transitor.backend.errors.InvalidPostCodeException;
import net.group6.transitor.backend.errors.PostcodeNotFoundException;
import net.group6.transitor.backend.errors.RateLimitExcededException;
import net.group6.transitor.backend.errors.ServiceDownException;
import net.group6.transitor.backend.logic.ConfigController;
import net.group6.transitor.backend.models.postcode.*;
import net.group6.transitor.backend.models.bus.*;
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
    private Config config = ConfigController.getConfig();
    private ExternalApiInterface api;

    // Database datafactory and datasource
    private final DataSourceFactory dataSourceFactory;
    private final HikariDataSource postcodesDataSource;

    /**
     * Constructor
     * 
     * @param config The configuration object
     */
    public DataFacade() throws SQLException, IOException {
        // Set configuration
        this.api = new ExternalApiInterface();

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

        // Check if postcode dataset has been loaded
        if (codesCount < 2780 || districtCount < 7 || neighborhoodsCount < 44) {
            // Load dataset
            loadCSVDataset();
        }

        // Check i f bus route dataset has been loaded
        if (true) {
            // Load dataset
            loadBusRouteDataset();
        }
    }

    /**
     * Load the CSV dataset into the database.
     * Should run only once.
     */
    public void loadCSVDataset() throws IOException, SQLException {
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
            SQLInterface.insertPostCode(postcodesDataSource, postcode);

        }

        for (District district : districts) {
            SQLInterface.insertDistrict(postcodesDataSource, district);

        }

        for (Neighbourhood neighbourhood : neighbourhoods) {
            SQLInterface.insertNeighborhood(postcodesDataSource, neighbourhood);

        }
    }

    /**
     * Load the text datasets for bus routes into the database.
     * Should run only once.
     */
    public void loadBusRouteDataset() throws IOException, SQLException {
        // Configuration paths for datasets
        Config config = ConfigController.getConfig();

        // Load Bus Agencies
        List<Agency> agencies = CSVInterface.readBusAgencies(config.datasets.gtfs.agency);
        Logger.info("Loaded %d agencies".formatted(agencies.size()));

        // Load Bus Routes
        List<BusRoute> gtfs = CSVInterface.readBusRoutes(config.datasets.gtfs.routes);
        Logger.info("Loaded %d bus routes".formatted(gtfs.size()));

        // Load Shapes
        List<Shape> shapes = CSVInterface.readShapes(config.datasets.gtfs.shapes);
        Logger.info("Loaded %d shapes".formatted(shapes.size()));

        // Load Stops
        List<Stop> stops = CSVInterface.readStops(config.datasets.gtfs.stops);
        Logger.info("Loaded %d stops".formatted(stops.size()));

        // Load Stop Times
        List<StopTime> stopTimes = CSVInterface.readStopTimes(config.datasets.gtfs.stopTimes);
        Logger.info("Loaded %d stop times".formatted(stopTimes.size()));

        // Load Transfers
        List<Transfer> transfers = CSVInterface.readTransfers(config.datasets.gtfs.transfers);
        Logger.info("Loaded %d transfers".formatted(transfers.size()));

        // Load Trips
        List<Trip> trips = CSVInterface.readTrips(config.datasets.gtfs.trips);
        Logger.info("Loaded %d trips".formatted(trips.size()));

        // Assuming SQLInterface class has methods to insert these entities into a
        // database
        for (Agency agency : agencies) {
            // SQLInterface.insertAgency(gtfsDataSource, agency);
        }

        for (BusRoute route : gtfs) {
            // SQLInterface.insertBusRoute(gtfsDataSource, route);
        }

        for (Shape shape : shapes) {
            // SQLInterface.insertShape(gtfsDataSource, shape);
        }

        for (Stop stop : stops) {
            // SQLInterface.insertStop(gtfsDataSource, stop);
        }

        for (StopTime stopTime : stopTimes) {
            // SQLInterface.insertStopTime(gtfsDataSource, stopTime);
        }

        for (Transfer transfer : transfers) {
            // SQLInterface.insertTransfer(gtfsDataSource, transfer);
        }

        for (Trip trip : trips) {
            // SQLInterface.insertTrip(gtfsDataSource, trip);
        }
    }

    /**
     * Retrieve the postal code from the database or API
     * 
     * @param zip The zip code that will be retrieved
     * @return Returns the postal code that has the same zip code
     * @throws IllegalArgumentException  Throws an exception if the zip code is not
     *                                   found
     * @throws RateLimitExcededException Throws an exception if the rate limit is
     *                                   exceeded
     * @throws SQLException              Throws an exception if the SQL query fails
     * @throws IOException               Throws an exception if the file is not
     *                                   found
     * @throws URISyntaxException        Throws an exception if the URI is invalid
     * @throws ServiceDownException      Throws an exception if the service is down
     */
    public PostCode retrievePostalCode(String zip)
            throws RateLimitExcededException, ServiceDownException, PostcodeNotFoundException, InvalidPostCodeException,
            SQLException, IOException, URISyntaxException {

        // Validate postcode code
        if (Utils.validatePostalCode(zip) == false) {
            throw new InvalidPostCodeException("Zip code is invalid");
        }

        PostCode postcode = null;
        try {
            // Read postcode from local database (either dev or prod database)
            postcode = SQLInterface.readPostCode(postcodesDataSource, zip);
        } catch (PostcodeNotFoundException e) {
            // Postcode code not found in local database, attempt to retrieve from API
            Logger.warning("Postal code (%s) not found in local database, attempting to retrieve from API (%s)"
                    .formatted(zip, Config.getApiParameters(config).url));
            postcode = api.getPostCode(zip);
            if (postcode != null) {
                // Save postcode to database
                SQLInterface.insertPostCode(postcodesDataSource, postcode);
                Logger.info(
                        String.format("Received postal code from API and inserted into \"%s\" DB: ", config.environment)
                                + postcode);
            } else {
                throw new PostcodeNotFoundException(
                        "Postal code %s not found in \"%s\" database or API (%s)".formatted(zip, config.environment,
                                Config.getApiParameters(config).url));
            }
        }
        return postcode;
    }
}
