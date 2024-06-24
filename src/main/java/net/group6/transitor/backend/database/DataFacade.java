package net.group6.transitor.backend.database;

import java.io.IOException;
import java.net.URISyntaxException;
import java.sql.SQLException;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;

import com.zaxxer.hikari.HikariDataSource;

import javafx.geometry.Pos;
import lombok.Getter;
import net.group6.transitor.backend.api.ExternalApiInterface;
import net.group6.transitor.backend.errors.InvalidPostCodeException;
import net.group6.transitor.backend.errors.PostcodeNotFoundException;
import net.group6.transitor.backend.errors.RateLimitExcededException;
import net.group6.transitor.backend.errors.ServiceDownException;
import net.group6.transitor.backend.logic.ConfigController;
import net.group6.transitor.backend.models.postcode.*;
import net.group6.transitor.backend.models.routing.BusConnection;
import net.group6.transitor.backend.models.routing.Coordinate;
import net.group6.transitor.backend.models.socioeconomic.Demographic;
import net.group6.transitor.backend.models.socioeconomic.Feature;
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
    public static DataFacade instance;

    // Database datafactory and datasource
    private final DataSourceFactory dataSourceFactory;

    @Getter
    private final HikariDataSource postcodesDataSource;

    public static DataFacade getInstance() throws SQLException, IOException {
        if (instance == null) {
            instance = new DataFacade();
        }
        return instance;
    }
    /**
     * Constructor
     * 
     * @param config The configuration object
     */
    private DataFacade() throws SQLException, IOException {
        // Set configuration
        this.api = new ExternalApiInterface();

        // Create paths if not existent
        SQLInterface.createPath("database");

        // Create SQL Database and connections based on the environment (dev/prod)
        String dataSourceString = "jdbc:sqlite:"
                + (config.environment.equals("dev") ? config.dev.database.path : config.prod.database.path);
        this.dataSourceFactory = new DataSourceFactory();
        this.dataSourceFactory.createDataSource(config.environment, dataSourceString);
        this.postcodesDataSource = dataSourceFactory.getDataSource(config.environment);

        // Generate Tables if they don't exist
        SQLInterface.createTables(postcodesDataSource);

        // Check if dataset has already been loaded into the database
        int shopCount = SQLInterface.getShopCount(postcodesDataSource);
        int tourismCount = SQLInterface.getTourismCount(postcodesDataSource);
        int amenityCount = SQLInterface.getAmenityCount(postcodesDataSource);
        int demographicCount = SQLInterface.getDemographicCount(postcodesDataSource);
        int codesCount = SQLInterface.getPostCodeCount(postcodesDataSource);
        int neighborhoodsCount = SQLInterface.getNeighborhoodCount(postcodesDataSource);
        int districtCount = SQLInterface.getDistrictCount(postcodesDataSource);
        int agencyCount = SQLInterface.getAgencyCount(postcodesDataSource);
        int busRouteCount = SQLInterface.getBusRouteCount(postcodesDataSource);
        int shapeCount = SQLInterface.getShapeCount(postcodesDataSource);
        int stopCount = SQLInterface.getStopCount(postcodesDataSource);
        int stopTimeCount = SQLInterface.getStopTimeCount(postcodesDataSource);
        int transferCount = SQLInterface.getTransferCount(postcodesDataSource);
        int tripCount = SQLInterface.getTripCount(postcodesDataSource);
        Logger.info(
                "Found %d postcodes, %d districts, %d neighborhoods, %d agencies, %d bus routes, %d shapes, %d stops, %d stop times, %d transfers, %d trips"
                        .formatted(codesCount, districtCount, neighborhoodsCount, agencyCount, busRouteCount,
                                shapeCount, stopCount, stopTimeCount, transferCount, tripCount));

        // Check if postcode dataset has been loaded
        // TODO Beware of magin numbers!
        if (codesCount < 2780 || districtCount < 7 || neighborhoodsCount < 44 || demographicCount < 2780) {
            // Load dataset
            loadCSVDataset();
        }

        if(amenityCount < 2346 || shopCount < 697 || tourismCount < 259) {
            loadGEOJsonDataset();
        }

        // Check if bus route dataset has been loaded
        if (agencyCount < 36 || busRouteCount < 2645 || shapeCount < 3790606 ||
                stopCount < 67485
                || stopTimeCount < 12005956
                || transferCount < 90220 || tripCount < 645980) {
            // Load dataset
            loadBusRouteDataset();
        }
    }

    public void loadGEOJsonDataset() throws SQLException, IOException {
        // // Load GeoJSON dataset
        // // Load and process GeoJSON dataset
        GeoJSONReader geo = new GeoJSONReader(postcodesDataSource);

        List<Feature> amenities = geo.readGeoJSON(config.datasets.geojson.amenity);
        List<Feature> shops = geo.readGeoJSON(config.datasets.geojson.shop);
        List<Feature> tourism = geo.readGeoJSON(config.datasets.geojson.tourism);

        for (Feature f : amenities) {
            SQLInterface.insertAmenity(postcodesDataSource, f);
        }

        for (Feature f : shops) {
            SQLInterface.insertShop(postcodesDataSource, f);
        }

        for (Feature f : tourism) {
            SQLInterface.insertTourism(postcodesDataSource, f);
        }
    }
    
    /**
     * Load the CSV dataset into the database.
     * Should run only once.
     */
    public void loadCSVDataset() throws IOException, SQLException {
        //Load Demographics
        List<Demographic> demographics = CSVInterface.readDemographics(config.datasets.demographics);

        for (Demographic demographic : demographics) {
            SQLInterface.insertDemographic(postcodesDataSource, demographic);
        }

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
        // for (Demographic demographic : demographics) {
        //     SQLInterface.insertDemographic(postcodesDataSource, demographic);
        // }

        for (District district : districts) {
            SQLInterface.insertDistrict(postcodesDataSource, district);
        }

        for (PostCode postcode : postcodes) {
            SQLInterface.insertPostCode(postcodesDataSource, postcode);
        }

        // Due to CSV data incompleteness, this insertion is tricky
        for (Neighbourhood neighbourhood : neighbourhoods) {
            SQLInterface.insertNeighborhood(postcodesDataSource, neighbourhood);
        }
    }

    /**
     * Functional interface for inserting data into the database
     */
    @FunctionalInterface
    private interface ThrowingBiConsumer<T, U> {
        void accept(T t, U u) throws SQLException;
    }

    /**
     * Load the GTFS dataset into the database.
     * Should run only once.
     */
    public void loadBusRouteDataset() throws IOException, SQLException {
        SQLInterface.optimizeDatabaseForBulkInsert(this.postcodesDataSource);
        loadAndProcess(config.datasets.gtfs.agency, Agency.class, SQLInterface::insertAgencies);
        loadAndProcess(config.datasets.gtfs.routes, BusRoute.class, SQLInterface::insertBusRoutes);
        loadAndProcess(config.datasets.gtfs.shapes, Shape.class, SQLInterface::insertShapes);
        loadAndProcess(config.datasets.gtfs.stops, Stop.class, SQLInterface::insertStops);
        loadAndProcess(config.datasets.gtfs.trips, Trip.class, SQLInterface::insertTrips);
        loadAndProcess(config.datasets.gtfs.stopTimes, StopTime.class, SQLInterface::insertStopTimes);
        loadAndProcess(config.datasets.gtfs.transfers, Transfer.class, SQLInterface::insertTransfers);
        SQLInterface.resetDatabaseAfterBulkInsert(this.postcodesDataSource);
    }

    /**
     * Load and process a (.txt) dataset from a file,
     * parse it into the specified type and process it with the according inserter
     * function
     * 
     * @param filePath The path to the file
     * @param type     The class type of the dataset
     * @param inserter The inserter function
     * @throws IOException
     * @throws SQLException
     */
    private <T> void loadAndProcess(String filePath, Class<T> type,
            ThrowingBiConsumer<HikariDataSource, List<T>> inserter)
            throws IOException, SQLException {
        int counter = 0;
        BatchFileReader<T> reader = new BatchFileReader<>(filePath, type);

        while (!reader.isClosed()) {
            List<T> items = reader.readBatch(10000);
            // Insert each item into database
            inserter.accept(postcodesDataSource, items);
            counter += items.size();
            if (counter % 100000 == 0) {
                Logger.debug(String.format("Loaded %d %s and inserted into database", counter, type.getSimpleName()));
            }
        }
        reader.close();
        Logger.info(String.format("Loaded %d %s and inserted into database", counter, type.getSimpleName()));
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

    /**
     * Get all bus connections from database in batches
     * 
     * @param offset     The offset of the batch
     * @param batchSize  The size of the batch
     * @param startTime  The start time of the connection
     * @param startStops The start stops of the connection
     * @param endStops   The end stops of the connection
     * @return Returns a list of bus connections
     * @throws SQLException Throws an exception if the SQL query fails
     */
    // public List<BusConnection> getConnectionsBatch(int offset, int batchSize,
    // Time startTime,
    // List<Stop> startStops,
    // List<Stop> endStops) throws SQLException {
    // return SQLInterface.getConnectionsBatch(offset, batchSize, startTime,
    // startStops, endStops,
    // postcodesDataSource);
    // }

    public String getClosestPostCode(Coordinate coordinate) throws SQLException {
        return SQLInterface.getClosestPostcode(postcodesDataSource, coordinate);
    }

    /**
     * Get all bus direct connections from database
     * 
     * @param startTime  The start time of the connection
     * @param startStops The start stops of the connection
     * @param endStops   The end stops of the connection
     * @return Returns a list of bus connections
     * @throws SQLException Throws an exception if the SQL query fails
     */
    public List<BusConnection> getDirectConnections(List<Stop> startStops, List<Stop> endStops, LocalTime startTime)
            throws SQLException {
        return SQLInterface.getDirectConnections(postcodesDataSource, startStops, endStops, startTime);
    }

    // public List<BusConnection> getIndirectConnections(List<Stop> startStops, List<Stop> endStops, LocalTime startTime) {

    // }

    /**
     * Get all bus stops within a certain radius
     * 
     * @param from      The coordinate of the starting point
     * @param maxRadius The maximum radius
     * @return Returns a list of stops within the radius
     * @throws SQLException Throws an exception if the SQL query fails
     */
    public List<Stop> getStopsWithinRadius(Coordinate from, int maxRadius) throws SQLException {
        return SQLInterface.getStopsWithinRadius(postcodesDataSource, from, maxRadius);
    }

    /**
     * Get all bus stops within a certain radius
     * 
     * @param from      The coordinate of the starting point
     * @param maxRadius The maximum radius
     * @return Returns a list of stops within the radius
     * @throws SQLException Throws an exception if the SQL query fails
     */
    public LinkedList<Coordinate> getBusRouteCoordinates(BusConnection connection)
            throws SQLException {
        return SQLInterface.getBusCoordinates(postcodesDataSource, connection);
    }

    /**
     * Get information about a Bus Route
     * 
     * @param routeId The route ID
     * @return Returns the Bus Route
     */
    public BusRoute getBusRoute(int tripId) throws SQLException {
        return SQLInterface.getBusRoute(postcodesDataSource, tripId);
    }

    /**
     * Get information about a Stop
     * 
     * @param stopId The stop ID
     * @return Returns the Stop
     */
    public Stop getStop(String stopId) throws SQLException {
        return SQLInterface.getStop(postcodesDataSource, stopId);
    }

    public List<PostCode> getAllPostCodes() throws IOException {
        return CSVInterface.readPostcodes(config.datasets.postcodes.postcodes);
    }

    /**
     * Get all features from the database
     * 
     * @return Returns a list of demographics
     * @throws SQLException Throws an exception if the SQL query fails
     */
    public List<Feature> readFeatures() throws SQLException {
        return SQLInterface.readFeatures(postcodesDataSource);
    }

    /**
     * Get all demographics from the database
     * 
     * @return Returns a list of demographics
     * @throws SQLException Throws an exception if the SQL query fails
     */
    public List<PostCode> readAllPostCodes() throws SQLException {
        return SQLInterface.readAllPostCodes(postcodesDataSource);
    }
}
