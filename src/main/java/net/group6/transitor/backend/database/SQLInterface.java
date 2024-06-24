package net.group6.transitor.backend.database;

import java.io.File;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Time;
import java.time.LocalTime;
import java.util.*;
import java.util.stream.Collectors;

import com.zaxxer.hikari.HikariDataSource;

import kotlin.jvm.Strictfp;
import net.group6.transitor.backend.errors.PostcodeNotFoundException;
import net.group6.transitor.backend.models.bus.*;
import net.group6.transitor.backend.models.postcode.*;
import net.group6.transitor.backend.models.routing.*;
import net.group6.transitor.backend.models.socioeconomic.Demographic;
import net.group6.transitor.backend.models.socioeconomic.Feature;
import net.group6.transitor.utils.Logger;
import net.group6.transitor.utils.Utils;

/**
 * The SQLInterface interface provides methods for interacting with an SQL
 * database.
 */
public class SQLInterface {

    public static final double MAX_LAT = 51.098, MIN_LAT = 50.598, MAX_LON = 6.096, MIN_LON = 5.295;

    /**
     * Creates the necessary directory for the database file.
     *
     * @param path the path to the database file
     */
    public static void createPath(String path) {
        File directory = new File("database");
        if (!directory.exists()) {
            directory.mkdir();
        }
    }

    /**
     * Creates the necessary tables in the specified database connection.
     *
     * @param conn the database connection
     */
    public static void createTables(HikariDataSource datasource) throws SQLException {

        String createDistrictTable = "CREATE TABLE IF NOT EXISTS district ("
                + "key INTEGER PRIMARY KEY, "
                + "name TEXT);";

        String createDistrictPostalcodesTable = "CREATE TABLE IF NOT EXISTS district_postalcodes ("
                + "district_key INTEGER, "
                + "postalcode INTEGER CHECK (postalcode >= 1000 AND postalcode <= 9999), "
                + "PRIMARY KEY (district_key, postalcode), "
                + "FOREIGN KEY (district_key) REFERENCES district(key));";

        String createPostcodesTable = "CREATE TABLE IF NOT EXISTS postcodes ("
                + "key TEXT PRIMARY KEY, "
                + "number INTEGER, "
                + "longitude REAL, "
                + "latitude REAL);";

        String createNeighborhoodTable = "CREATE TABLE IF NOT EXISTS neighborhood ("
                + "key TEXT PRIMARY KEY, "
                + "name TEXT, "
                + "district_key INTEGER, "
                + "start_postcode TEXT, "
                + "end_postcode TEXT, "
                + "FOREIGN KEY (district_key) REFERENCES district(key), "
                + "FOREIGN KEY (start_postcode) REFERENCES postcodes(key), "
                + "FOREIGN KEY (end_postcode) REFERENCES postcodes(key));";

        String createAgenciesTable = "CREATE TABLE IF NOT EXISTS agencies ("
                + "agency_id TEXT PRIMARY KEY, "
                + "agency_name TEXT NOT NULL, "
                + "agency_url TEXT NOT NULL, "
                + "agency_timezone TEXT NOT NULL, "
                + "agency_phone TEXT);";

        String createBusRoutesTable = "CREATE TABLE IF NOT EXISTS busroutes ("
                + "route_id INTEGER PRIMARY KEY, "
                + "agency_id TEXT NOT NULL, "
                + "route_short_name TEXT, "
                + "route_long_name TEXT, "
                + "route_desc TEXT, "
                + "route_type INTEGER, "
                + "route_color TEXT, "
                + "route_text_color TEXT, "
                + "route_url TEXT, "
                + "FOREIGN KEY (agency_id) REFERENCES agencies(agency_id));";

        String createShapesTable = "CREATE TABLE IF NOT EXISTS shapes ("
                + "shape_id INTEGER PRIMARY KEY);";

        String createShapePointsTable = "CREATE TABLE IF NOT EXISTS shape_points ("
                + "shape_id INTEGER, "
                + "shape_pt_sequence INTEGER, "
                + "shape_pt_lat REAL, "
                + "shape_pt_lon REAL, "
                + "shape_dist_traveled REAL, "
                + "PRIMARY KEY (shape_id, shape_pt_sequence), "
                + "FOREIGN KEY (shape_id) REFERENCES shapes(shape_id));";

        String createStopsTable = "CREATE TABLE IF NOT EXISTS stops ("
                + "stop_id TEXT PRIMARY KEY, "
                + "stop_code INTEGER, "
                + "stop_name TEXT NOT NULL, "
                + "stop_lat REAL, "
                + "stop_lon REAL, "
                + "location_type INTEGER, "
                + "parent_station TEXT, "
                + "stop_timezone TEXT, "
                + "wheelchair_boarding INTEGER, "
                + "platform_code TEXT, "
                + "zone_id TEXT);";

        String createStopTimesTable = "CREATE TABLE IF NOT EXISTS stoptimes ("
                + "trip_id INTEGER, "
                + "stop_sequence INTEGER, "
                + "stop_id TEXT, "
                + "stop_headsign TEXT, "
                + "arrival_time TEXT, "
                + "departure_time TEXT, "
                + "pickup_type INTEGER, "
                + "drop_off_type INTEGER, "
                + "timepoint INTEGER, "
                + "shape_dist_traveled REAL, "
                + "fare_units_traveled REAL, "
                + "PRIMARY KEY (trip_id, stop_id, stop_sequence), "
                + "FOREIGN KEY (trip_id) REFERENCES trips(trip_id) DEFERRABLE INITIALLY DEFERRED, "
                + "FOREIGN KEY (stop_id) REFERENCES stops(stop_id) DEFERRABLE INITIALLY DEFERRED);";

        String createTransfersTable = "CREATE TABLE IF NOT EXISTS transfers ("
                + "from_stop_id TEXT, "
                + "to_stop_id TEXT, "
                + "from_route_id INTEGER, "
                + "to_route_id INTEGER, "
                + "from_trip_id INTEGER, "
                + "to_trip_id INTEGER, "
                + "transfer_type INTEGER, "
                + "PRIMARY KEY (from_stop_id, to_stop_id, from_trip_id, to_trip_id), "
                + "FOREIGN KEY (from_stop_id) REFERENCES stops(stop_id), "
                + "FOREIGN KEY (to_stop_id) REFERENCES stops(stop_id), "
                + "FOREIGN KEY (from_route_id) REFERENCES busroutes(route_id), "
                + "FOREIGN KEY (to_route_id) REFERENCES busroutes(route_id), "
                + "FOREIGN KEY (from_trip_id) REFERENCES trips(trip_id), "
                + "FOREIGN KEY (to_trip_id) REFERENCES trips(trip_id));";

        String createTripsTable = "CREATE TABLE IF NOT EXISTS trips ("
                + "trip_id INTEGER PRIMARY KEY, "
                + "route_id INTEGER NOT NULL, "
                + "service_id INTEGER, "
                + "realtime_trip_id TEXT, "
                + "trip_headsign TEXT, "
                + "trip_short_name TEXT, "
                + "trip_long_name TEXT, "
                + "direction_id INTEGER, "
                + "block_id TEXT, "
                + "shape_id INTEGER, "
                + "wheelchair_accessible INTEGER, "
                + "bikes_allowed INTEGER, "
                + "FOREIGN KEY (route_id) REFERENCES busroutes(route_id), "
                + "FOREIGN KEY (shape_id) REFERENCES shapes(shape_id) DEFERRABLE INITIALLY DEFERRED);";

        String createDemographicsTable = "CREATE TABLE IF NOT EXISTS demographic ("
                + "key TEXT PRIMARY KEY, "
                + "total INTEGER, "
                + "up_to_15 INTEGER, "
                + "\"15_to_25\" INTEGER, "
                + "\"25_to_45\" INTEGER, "
                + "\"45_to_65\" INTEGER, "
                + "\"65_and_older\" INTEGER, "
                + "FOREIGN KEY (key) REFERENCES postcodes(key));";

        String createAmenitiesTable = "CREATE TABLE IF NOT EXISTS amenity ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "name VARCHAR(255) NOT NULL, "
                + "postcode VARCHAR(20) NOT NULL, "
                + "weight INTEGER, "
                + "FOREIGN KEY (postcode) REFERENCES postcodes(key));";

        String createShopsTable = "CREATE TABLE IF NOT EXISTS shop ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "name VARCHAR(255) NOT NULL, "
                + "postcode VARCHAR(20) NOT NULL, "
                + "weight INTEGER, "
                + "FOREIGN KEY (postcode) REFERENCES postcodes(key));";

        String createTourismTable = "CREATE TABLE IF NOT EXISTS tourism ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "name VARCHAR(255) NOT NULL, "
                + "postcode VARCHAR(20) NOT NULL, "
                + "weight INTEGER, "
                + "FOREIGN KEY (postcode) REFERENCES postcodes(key));";

        String createIndexes = "CREATE INDEX IF NOT EXISTS idx_stops_lat_lon ON stops(stop_lat, stop_lon);"
                + "CREATE INDEX IF NOT EXISTS idx_busroutes_agency_id ON busroutes(agency_id);"
                + "CREATE INDEX IF NOT EXISTS idx_stoptimes_trip_id ON stoptimes(trip_id);"
                + "CREATE INDEX IF NOT EXISTS idx_stoptimes_stop_id ON stoptimes(stop_id);"
                + "CREATE INDEX IF NOT EXISTS idx_stoptimes_stop_id_departure_time ON stoptimes(stop_id, departure_time);"
                + "CREATE INDEX IF NOT EXISTS idx_transfers_from_stop_id ON transfers(from_stop_id);"
                + "CREATE INDEX IF NOT EXISTS idx_transfers_to_stop_id ON transfers(to_stop_id);"
                + "CREATE INDEX IF NOT EXISTS idx_transfers_from_route_id ON transfers(from_route_id);"
                + "CREATE INDEX IF NOT EXISTS idx_transfers_to_route_id ON transfers(to_route_id);"
                + "CREATE INDEX IF NOT EXISTS idx_transfers_from_trip_id ON transfers(from_trip_id);"
                + "CREATE INDEX IF NOT EXISTS idx_transfers_to_trip_id ON transfers(to_trip_id);"
                + "CREATE INDEX IF NOT EXISTS idx_trips_route_id ON trips(route_id);"
                + "CREATE INDEX IF NOT EXISTS idx_trips_shape_id ON trips(shape_id);"
                + "CREATE INDEX IF NOT EXISTS idx_shape_points_shape_id ON shape_points(shape_id);"
                + "CREATE INDEX IF NOT EXISTS idx_stops_stop_id ON stops(stop_id);";

        try (Connection connection = datasource.getConnection()) {
            // Use the connection for your operation
            Statement stmt = connection.createStatement();
            // Create tables
            stmt.execute(createShopsTable);
            stmt.execute(createTourismTable);
            stmt.execute(createDistrictTable);
            stmt.execute(createDistrictPostalcodesTable);
            stmt.execute(createPostcodesTable);
            stmt.execute(createNeighborhoodTable);
            stmt.execute(createAgenciesTable);
            stmt.execute(createBusRoutesTable);
            stmt.execute(createShapesTable);
            stmt.execute(createShapePointsTable);
            stmt.execute(createStopsTable);
            stmt.execute(createStopTimesTable);
            stmt.execute(createTransfersTable);
            stmt.execute(createTripsTable);
            stmt.execute(createDemographicsTable);
            stmt.execute(createAmenitiesTable);
            stmt.execute(createIndexes);

            // Close the statement
            stmt.close();
            // Log the successful creation of tables
            Logger.info("Tables have been created.");
        } catch (Exception e) {
            // Handle the exception
            Logger.error(e.getMessage());
            throw e;
        }
    }

    /**
     * Disables foreign key checks for the given data source.
     *
     * @param dataSource the data source
     * @throws SQLException if an SQL exception occurs
     */
    private static void disableForeignKeyChecks(HikariDataSource dataSource) throws SQLException {
        try (Connection conn = dataSource.getConnection();
                PreparedStatement pstmt = conn.prepareStatement("PRAGMA foreign_keys = OFF;")) {
            pstmt.execute();
        }
    }

    /**
     * Enables foreign key checks for the given data source.
     *
     * @param dataSource the data source
     * @throws SQLException if an SQL exception occurs
     */
    private static void enableForeignKeyChecks(HikariDataSource dataSource) throws SQLException {
        try (Connection conn = dataSource.getConnection();
                PreparedStatement pstmt = conn.prepareStatement("PRAGMA foreign_keys = ON;")) {
            pstmt.execute();
        }
    }

    /**
     * Optimizes the database settings for bulk insert operations.
     *
     * @param dataSource the data source
     * @throws SQLException if an SQL exception occurs
     */
    public static void optimizeDatabaseForBulkInsert(HikariDataSource dataSource) throws SQLException {
        Connection connection = dataSource.getConnection(); // Obtain a connection from the data source
        try {
            Statement statement = connection.createStatement();
            try {
                // Set the database to optimal settings for bulk inserts
                statement.execute("PRAGMA synchronous = OFF"); // Minimize I/O operations
                statement.execute("PRAGMA journal_mode = MEMORY"); // Store journal in memory to speed up transactions
                statement.execute("PRAGMA cache_size = 10000"); // Increase cache size to speed up operations
                statement.execute("PRAGMA temp_store = MEMORY"); // Store temporary tables and indices in memory
            } finally {
                statement.close(); // Ensure the statement is closed after operation
            }
        } finally {
            connection.close(); // Ensure the connection is closed after operations
        }
    }

    /**
     * Resets the database to default values after bulk insert operations.
     *
     * @param dataSource the data source
     * @throws SQLException if an SQL exception occurs
     */
    public static void resetDatabaseAfterBulkInsert(HikariDataSource dataSource) throws SQLException {
        Connection connection = dataSource.getConnection(); // Obtain connection from the data source
        try {
            Statement statement = connection.createStatement();
            try {
                // Reset to default values that ensure data safety and are more suited for
                // regular operations
                statement.execute("PRAGMA synchronous = FULL"); // Default value, safe for most applications
                statement.execute("PRAGMA journal_mode = DELETE"); // Default, durable and safe for most scenarios
                statement.execute("PRAGMA cache_size = 2000"); // Default cache size
                statement.execute("PRAGMA temp_store = DEFAULT"); // Use default storage location for temp data
            } finally {
                statement.close(); // Ensure the statement is closed after operation
            }
        } finally {
            connection.close(); // Ensure the connection is closed after operations
        }
    }

    /**
     * Return the number of districts in the database.
     * 
     * @param dataSource the data source
     * @return the count
     * @throws SQLException if an SQL exception occurs
     */
    public static int getDistrictCount(HikariDataSource dataSource) throws SQLException {
        String sql = "SELECT COUNT(*) FROM district;";
        return getCount(dataSource, sql);
    }

    /**
     * Return the number of postcodes in the database.
     * 
     * @param dataSource the data source
     * @return the count
     * @throws SQLException if an SQL exception occurs
     */
    public static int getPostCodeCount(HikariDataSource dataSource) throws SQLException {
        String sql = "SELECT COUNT(*) FROM postcodes;";
        return getCount(dataSource, sql);
    }

    /**
     * return the number of postcodes for which demographics data exists
     *
     * @param dataSource the data source
     * @return the count
     * @throws SQLException if an SQL exception occurs
     */
    public static int getDemographicCount(HikariDataSource dataSource) throws SQLException {
        String sql = "SELECT COUNT(*) FROM demographic;";
        return getCount(dataSource, sql);
    }

    /**
     * Return the number of amenity in the database.
     * 
     * @param dataSource the data source
     * @return the count
     * @throws SQLException if an SQL exception occurs
     */
    public static int getAmenityCount(HikariDataSource dataSource) throws SQLException {
        String sql = "SELECT COUNT(*) FROM amenity;";
        return getCount(dataSource, sql);
    }

    /**
     * Return the number of shops in the database.
     * 
     * @param dataSource the data source
     * @return the count
     * @throws SQLException if an SQL exception occurs
     */
    public static int getShopCount(HikariDataSource dataSource) throws SQLException {
        String sql = "SELECT COUNT(*) FROM shop;";
        return getCount(dataSource, sql);
    }

    /**
     * Return the number of tourism in the database.
     * 
     * @param dataSource the data source
     * @return the count
     * @throws SQLException if an SQL exception occurs
     */
    public static int getTourismCount(HikariDataSource dataSource) throws SQLException {
        String sql = "SELECT COUNT(*) FROM tourism;";
        return getCount(dataSource, sql);
    }

    /**
     * Return the number of neighborhoods in the database.
     * 
     * @param dataSource the data source
     * @return the count
     * @throws SQLException if an SQL exception occurs
     */
    public static int getNeighborhoodCount(HikariDataSource dataSource) throws SQLException {
        String sql = "SELECT COUNT(*) FROM neighborhood;";
        return getCount(dataSource, sql);
    }

    /**
     * Return the number of agencies in the database.
     * 
     * @param dataSource the data source
     * @return the count
     * @throws SQLException if an SQL exception occurs
     */
    public static int getAgencyCount(HikariDataSource dataSource) throws SQLException {
        String sql = "SELECT COUNT(*) FROM agencies;";
        return getCount(dataSource, sql);
    }

    /**
     * Return the number of bus routes in the database.
     * 
     * @param dataSource the data source
     * @return the count
     * @throws SQLException if an SQL exception occurs
     */
    public static int getBusRouteCount(HikariDataSource dataSource) throws SQLException {
        String sql = "SELECT COUNT(*) FROM busroutes;";
        return getCount(dataSource, sql);
    }

    /**
     * Return the number of shapes in the database.
     * 
     * @param dataSource the data source
     * @return the count
     * @throws SQLException if an SQL exception occurs
     */
    public static int getShapeCount(HikariDataSource dataSource) throws SQLException {
        String sql = "SELECT COUNT(*) FROM shape_points;";
        return getCount(dataSource, sql);
    }

    /**
     * Return the number of stops in the database.
     * 
     * @param dataSource the data source
     * @return the count
     * @throws SQLException if an SQL exception occurs
     */
    public static int getStopCount(HikariDataSource dataSource) throws SQLException {
        String sql = "SELECT COUNT(*) FROM stops;";
        return getCount(dataSource, sql);
    }

    /**
     * Return the number of stop times in the database.
     * 
     * @param dataSource the data source
     * @return the count
     * @throws SQLException if an SQL exception occurs
     */
    public static int getStopTimeCount(HikariDataSource dataSource) throws SQLException {
        String sql = "SELECT COUNT(*) FROM stoptimes;";
        return getCount(dataSource, sql);
    }

    /**
     * Return the number of transfers in the database.
     * 
     * @param dataSource the data source
     * @return the count
     * @throws SQLException if an SQL exception occurs
     */
    public static int getTransferCount(HikariDataSource dataSource) throws SQLException {
        String sql = "SELECT COUNT(*) FROM transfers;";
        return getCount(dataSource, sql);
    }

    /**
     * Return the number of trips in the database.
     * 
     * @param dataSource the data source
     * @return the count
     * @throws SQLException if an SQL exception occurs
     */
    public static int getTripCount(HikariDataSource dataSource) throws SQLException {
        String sql = "SELECT COUNT(*) FROM trips;";
        return getCount(dataSource, sql);
    }

    /**
     * Helper method to execute a count query and return the result.
     * 
     * @param dataSource the data source
     * @param sql        the SQL query
     * @return the count
     * @throws SQLException if an SQL exception occurs
     */
    private static int getCount(HikariDataSource dataSource, String sql) throws SQLException {
        int count = 0;
        try (Connection connection = dataSource.getConnection();
                PreparedStatement pstmt = connection.prepareStatement(sql);
                ResultSet rs = pstmt.executeQuery()) {
            if (rs.next()) {
                count = rs.getInt(1);
            }
        }
        return count;
    }

    /**
     * Inserts a district into the database.
     * Update both the district and district_postalcodes tables.
     *
     * @param dataSource the data source
     * @param district   the district
     * @throws SQLException if an SQL exception occurs
     */
    public static void insertDistrict(HikariDataSource dataSource, District district) throws SQLException {
        String insertDistrictSql = "INSERT OR IGNORE INTO district (key, name) VALUES (?, ?);";
        String insertPostalCodeSql = "INSERT OR IGNORE INTO district_postalcodes (district_key, postalcode) VALUES (?, ?);";

        try (Connection connection = dataSource.getConnection()) {
            // Start a transaction
            connection.setAutoCommit(false);

            // Insert the district
            try (PreparedStatement insertDistrictStmt = connection.prepareStatement(insertDistrictSql)) {
                insertDistrictStmt.setInt(1, district.getDistrictNumber());
                insertDistrictStmt.setString(2, district.getDistrictName());
                insertDistrictStmt.executeUpdate();
            } catch (SQLException e) {
                connection.rollback(); // Rollback transaction if insertion fails
                throw e;
            }

            // Insert the postal codes for the district
            try (PreparedStatement insertPostalCodeStmt = connection.prepareStatement(insertPostalCodeSql)) {
                for (Integer postalCode : district.getPostalCodes()) {
                    insertPostalCodeStmt.setInt(1, district.getDistrictNumber());
                    insertPostalCodeStmt.setInt(2, postalCode);
                    insertPostalCodeStmt.addBatch();
                }
                insertPostalCodeStmt.executeBatch();
            } catch (SQLException e) {
                connection.rollback(); // Rollback transaction if any postal code insertion fails
                throw e;
            }

            // Commit the transaction
            connection.commit();
            // Restore the default behavior
            connection.setAutoCommit(true);
        }
    }

    /**
     * Inserts a postcode into the database.
     *
     * @param datasource the data source
     * @param postcode   the postcode
     * @throws SQLException if an SQL exception occurs
     */
    public static void insertPostCode(HikariDataSource datasource, PostCode postcode)
            throws SQLException {
        String sql = "INSERT OR IGNORE INTO postcodes(key, number, longitude, latitude) VALUES(?, ?, ?, ?);";

        try (Connection connection = datasource.getConnection();
                PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, postcode.getPostalCode());
            pstmt.setInt(2, postcode.getPostalCodeNumber());
            pstmt.setDouble(3, postcode.getCoordinate().getLongitude());
            pstmt.setDouble(4, postcode.getCoordinate().getLatitude());
            pstmt.executeUpdate();
        }
    }

    public static void insertDemographic(HikariDataSource datasource, Demographic demographic)
            throws SQLException {
        String sql = "INSERT OR IGNORE INTO demographic(key, total, up_to_15, \"15_to_25\", \"25_to_45\", \"45_to_65\", \"65_and_older\") VALUES(?, ?, ?, ?, ?, ?, ?);";

        try (Connection connection = datasource.getConnection();
                PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, demographic.getPostCode());
            pstmt.setInt(2, demographic.getTotal());
            pstmt.setInt(3, demographic.getUpTo15());
            pstmt.setInt(4, demographic.getFrom15To25());
            pstmt.setInt(5, demographic.getFrom25To45());
            pstmt.setInt(6, demographic.getFrom45To65());
            pstmt.setInt(7, demographic.getOlderThan65());
            pstmt.executeUpdate();
        }
    }

    public static void insertAmenity(HikariDataSource datasource, Feature feature)
            throws SQLException {
        String sql = "INSERT OR IGNORE INTO amenity(name, postcode) VALUES(?, ?);";

        try (Connection connection = datasource.getConnection();
                PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, feature.getName());
            pstmt.setString(2, feature.getPostCode().getPostalCode());
            pstmt.executeUpdate();
        }
    }

    public static void insertShop(HikariDataSource datasource, Feature feature)
            throws SQLException {
        String sql = "INSERT OR IGNORE INTO shop(name, postcode) VALUES(?, ?);";

        try (Connection connection = datasource.getConnection();
                PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, feature.getName());
            pstmt.setString(2, feature.getPostCode().getPostalCode());
            pstmt.executeUpdate();
        }
    }

    public static void insertTourism(HikariDataSource datasource, Feature feature)
            throws SQLException {
        String sql = "INSERT OR IGNORE INTO tourism(name, postcode) VALUES(?, ?);";

        try (Connection connection = datasource.getConnection();
                PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, feature.getName());
            pstmt.setString(2, feature.getPostCode().getPostalCode());
            pstmt.executeUpdate();
        }
    }

    public static List<Feature> readFeatures(HikariDataSource dataSource) throws SQLException {
        List<Feature> features = new LinkedList<>();
        String amenitySql = "SELECT name, postcode, longitude, latitude FROM amenity a LEFT JOIN postcodes p ON a.postcode = p.\"key\";";
        String shopSql = "SELECT name, postcode, longitude, latitude FROM shop s LEFT JOIN postcodes p ON s.postcode = p.\"key\";";
        String turismSql = "SELECT name, postcode, longitude, latitude FROM tourism t LEFT JOIN postcodes p ON t.postcode = p.\"key\";";

        try (Connection connection = dataSource.getConnection();
                PreparedStatement pstmt = connection.prepareStatement(amenitySql);
                ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                PostCode postCode;
                try {
                    postCode = new PostCode(rs.getString("postcode"), 0, new Coordinate(rs.getDouble("latitude"), rs.getDouble("longitude")));
                    Feature feature = new Feature(
                    rs.getString("name"),
                    postCode);
                    features.add(feature);
                } catch (SQLException e) {
                }
            }
        }

        try (Connection connection = dataSource.getConnection();
                PreparedStatement pstmt = connection.prepareStatement(shopSql);
                ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                PostCode postCode;
                try {
                    postCode = new PostCode(rs.getString("postcode"), 0, new Coordinate(rs.getDouble("latitude"), rs.getDouble("longitude")));
                    Feature feature = new Feature(
                    rs.getString("name"),
                    postCode);
                    features.add(feature);
                } catch (SQLException e) {
                }
            }
        }

        try (Connection connection = dataSource.getConnection();
                PreparedStatement pstmt = connection.prepareStatement(turismSql);
                ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                PostCode postCode;
                try {
                    postCode = new PostCode(rs.getString("postcode"), 0, new Coordinate(rs.getDouble("latitude"), rs.getDouble("longitude")));
                    Feature feature = new Feature(
                    rs.getString("name"),
                    postCode);
                    features.add(feature);
                } catch (SQLException e) {
                }
            }
        }
        return features;
    }

    public static List<PostCode> readAllPostCodes(HikariDataSource dataSource) throws SQLException {
        List<PostCode> postcodes = new ArrayList<>();
        String sql = "SELECT * FROM postcodes;";

        try (Connection connection = dataSource.getConnection();
                PreparedStatement pstmt = connection.prepareStatement(sql);
                ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                String postalCode = rs.getString("key");
                int postalCodeNumber = rs.getInt("number");
                double longitude = rs.getDouble("longitude");
                double latitude = rs.getDouble("latitude");
                Coordinate coordinate = new Coordinate(latitude, longitude);
                postcodes.add(new PostCode(postalCode, postalCodeNumber, coordinate));
            }
        }
        return postcodes;
    }

    /**
     * Inserts a neighborhood into the database.
     *
     * @param datasource    the data source
     * @param neighbourhood the neighborhood
     * @throws SQLException if an SQL exception occurs
     */
    public static void insertNeighborhood(HikariDataSource datasource, Neighbourhood neighbourhood)
            throws SQLException {
        String sql = "INSERT OR IGNORE INTO neighborhood(key, name, district_key, start_postcode, end_postcode) VALUES(?, ?, ?, ?, ?)";

        // Disable foreign key checks to allow inserting neighborhoods with missing
        // start or end postcodes
        disableForeignKeyChecks(datasource);

        try (Connection connection = datasource.getConnection();
                PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, neighbourhood.getId());
            pstmt.setString(2, neighbourhood.getName());
            pstmt.setInt(3, neighbourhood.getDistrictKey());
            pstmt.setString(4, neighbourhood.getStart());
            pstmt.setString(5, neighbourhood.getEnd());
            pstmt.executeUpdate();
        }

        // Re-enable foreign key checks
        enableForeignKeyChecks(datasource);
    }

    /**
     * Reads the details of a postcode from the database.
     *
     * @param dataSource  the data source
     * @param postcodeKey the postcode key
     * @return the details of the postcode
     * @throws SQLException if an SQL exception occurs
     */
    public static PostCode readPostCode(HikariDataSource dataSource, String postcodeKey)
            throws SQLException, PostcodeNotFoundException {
        String sql = "SELECT " +
                "p.key AS postcode_key, " +
                "p.number, " +
                "p.longitude, " +
                "p.latitude, " +
                "IFNULL(d.key, -1) AS district_key, " +
                "n.key AS neighborhood_key " +
                "FROM postcodes p " +
                "LEFT JOIN neighborhood n ON p.key BETWEEN n.start_postcode AND n.end_postcode " +
                "LEFT JOIN district d ON n.district_key = d.key " +
                "WHERE p.key = ?;";

        try (Connection conn = dataSource.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, postcodeKey);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    String postalCode = rs.getString("postcode_key");
                    int postalCodeNumber = rs.getInt("number");
                    double longitude = rs.getDouble("longitude");
                    double latitude = rs.getDouble("latitude");
                    Coordinate coordinate = new Coordinate(latitude, longitude);

                    int districtKey = rs.getInt("district_key");
                    if (districtKey == -1) { // Check if district_key was NULL, which is replaced by -1
                        districtKey = 0; // Assuming 0 is not a valid district key and represents 'no district'
                    }

                    String neighborhoodKey = rs.getString("neighborhood_key");

                    return new PostCode(postalCode, postalCodeNumber, coordinate, districtKey, neighborhoodKey);
                }
            }
        }
        throw new PostcodeNotFoundException(
                String.format("Postcode not found in \"%s\" database: ", dataSource.getPoolName()) + postcodeKey);
    }

    /**
     * Reads all districts from the database.
     *
     * @param dataSource the data source
     * @return a list of districts
     * @throws SQLException if an SQL exception occurs
     */
    public static List<District> readDistricts(HikariDataSource dataSource) throws SQLException {
        Map<Integer, List<Integer>> districtPostalCodesMap = new HashMap<>();
        Map<Integer, String> districtNamesMap = new HashMap<>();
        String sql = "SELECT d.key AS district_key, d.name AS district_name, dp.postalcode " +
                "FROM district d " +
                "LEFT JOIN district_postalcodes dp ON d.key = dp.district_key " +
                "ORDER BY d.key, dp.postalcode;";

        try (Connection connection = dataSource.getConnection();
                PreparedStatement pstmt = connection.prepareStatement(sql);
                ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                int districtKey = rs.getInt("district_key");
                String districtName = rs.getString("district_name");
                int postalCode = rs.wasNull() ? -1 : rs.getInt("postalcode");

                districtNamesMap.putIfAbsent(districtKey, districtName);
                districtPostalCodesMap.computeIfAbsent(districtKey, k -> new ArrayList<>()).add(postalCode);
            }
        }

        List<District> districts = new ArrayList<>();
        for (Map.Entry<Integer, List<Integer>> entry : districtPostalCodesMap.entrySet()) {
            int key = entry.getKey();
            List<Integer> postalCodesList = entry.getValue();
            // Convert List<Integer> to int[], handling the potential placeholder for no
            // postal codes
            int[] postalCodes = postalCodesList.stream()
                    .filter(pc -> pc != -1)
                    .mapToInt(i -> i)
                    .toArray();

            String name = districtNamesMap.get(key);
            districts.add(new District(key, name, postalCodes));
        }
        return districts;
    }

    /**
     * Reads all postcodes from the database.
     *
     * @param dataSource the data source
     * @return a list of postcodes
     * @throws SQLException if an SQL exception occurs
     */
    public static List<PostCode> readPostcodes(HikariDataSource dataSource) throws SQLException {
        List<PostCode> postcodes = new ArrayList<>();
        String sql = "SELECT * FROM postcodes;";

        try (Connection connection = dataSource.getConnection();
                PreparedStatement pstmt = connection.prepareStatement(sql);
                ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                postcodes.add(new PostCode(
                        rs.getString("key"),
                        (rs.getInt("number")), new Coordinate(
                                (rs.getDouble("latitude")),
                                (rs.getDouble("longitude")))));
            }
        }
        return postcodes;
    }

    public static Map<Integer, Trip> readTrips(HikariDataSource dataSource) throws SQLException {
        Map<Integer, Trip> trips = new HashMap<>();
        String sql = "SELECT t.* FROM stoptimes s JOIN stops s2 ON s.stop_id = s2.stop_id " +
                "JOIN trips t ON t.trip_id = s.trip_id  WHERE " +
               // "s2.stop_name LIKE \"Maastricht%\"";
               "s2.stop_lat <= " + MAX_LAT + " AND s2.stop_lat >= " + MIN_LAT + " AND s2.stop_lon <=" + MAX_LON + " AND s2.stop_lon >= " + MIN_LON + ";";

        try (Connection connection = dataSource.getConnection();
                PreparedStatement pstmt = connection.prepareStatement(sql);
                ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                Trip trip = new Trip(
                        rs.getInt("route_id"),
                        rs.getInt("service_id"),
                        rs.getInt("trip_id"),
                        rs.getString("realtime_trip_id"),
                        rs.getString("trip_headsign"),
                        rs.getString("trip_short_name"),
                        rs.getString("trip_long_name"),
                        rs.getInt("direction_id"),
                        rs.getString("block_id"),
                        rs.getInt("shape_id"),
                        rs.getInt("wheelchair_accessible"),
                        rs.getInt("bikes_allowed"));
                trips.put(trip.getTripId(), trip);
            }
        }
        return trips;
    }

    public static Map<String, Stop> readStops(HikariDataSource dataSource) throws SQLException {
        Map<String, Stop> stops = new HashMap<>();
        String sql = "SELECT * FROM stops s WHERE " +
        //        "s.stop_name LIKE \"Maastricht%\"";
         "s.stop_lat <= " + MAX_LAT + " AND s.stop_lat >= " + MIN_LAT + " AND s.stop_lon <=" + MAX_LON + " AND s.stop_lon >= " + MIN_LON + ";";

        try (Connection connection = dataSource.getConnection();
                PreparedStatement pstmt = connection.prepareStatement(sql);
                ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                Stop stop = new Stop(
                        rs.getString("stop_id"),
                        rs.getInt("stop_code"),
                        rs.getString("stop_name"),
                        rs.getDouble("stop_lat"),
                        rs.getDouble("stop_lon"),
                        rs.getInt("location_type"),
                        rs.getString("parent_station"),
                        rs.getString("stop_timezone"),
                        rs.getInt("wheelchair_boarding"),
                        rs.getString("platform_code"),
                        rs.getString("zone_id"));
                stops.put(stop.getStopId(), stop);
            }
        }
        return stops;
    }

    public static Map<Integer, StopTime> readStopTimes(HikariDataSource dataSource) throws SQLException {
        Map<Integer, StopTime> stopTimes = new HashMap<>();
        String sql = "SELECT s.* FROM stoptimes s JOIN stops s2 ON s.stop_id = s2.stop_id " +
                //"WHERE s2.stop_name LIKE \"Maastricht%\"";
         "WHERE stop_lat <= " + MAX_LAT + " AND stop_lat >= " + MIN_LAT + " AND " +
         "stop_lon <= " + MAX_LON + " AND stop_lon >= " + MIN_LON + ";";

        try (Connection connection = dataSource.getConnection();
                PreparedStatement pstmt = connection.prepareStatement(sql);
                ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                StopTime stopTime = new StopTime(
                        rs.getInt("trip_id"),
                        rs.getInt("stop_sequence"),
                        rs.getString("stop_id"),
                        rs.getString("stop_headsign"),
                        rs.getString("arrival_time"),
                        rs.getString("departure_time"),
                        rs.getInt("pickup_type"),
                        rs.getInt("drop_off_type"),
                        rs.getInt("timepoint"),
                        rs.getDouble("shape_dist_traveled"),
                        rs.getDouble("fare_units_traveled"));

                int compositeKey = Objects.hash(stopTime.getTripId(), stopTime.getStopSequence());
                stopTimes.put(compositeKey, stopTime);

            }
        }
        return stopTimes;
    }

    public static Map<Integer, BusRoute> readBusRoutes(HikariDataSource dataSource) throws SQLException {
        Map<Integer, BusRoute> busRoutes = new HashMap<>();
        String sql = "SELECT * FROM busroutes;";

        try (Connection connection = dataSource.getConnection();
                PreparedStatement pstmt = connection.prepareStatement(sql);
                ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                BusRoute busRoute = new BusRoute(
                        rs.getInt("route_id"),
                        rs.getString("agency_id"),
                        rs.getString("route_short_name"),
                        rs.getString("route_long_name"),
                        rs.getString("route_desc"),
                        rs.getInt("route_type"),
                        rs.getString("route_color"),
                        rs.getString("route_text_color"),
                        rs.getString("route_url"));
                busRoutes.put(busRoute.getRouteId(), busRoute);
            }
        }
        return busRoutes;
    }

    public static BusRoute getBusRouteById(HikariDataSource dataSource, int routeId) throws SQLException {
        String sqlBusRoute = "SELECT route_id, agency_id, route_short_name, route_long_name, route_desc, "
                + "route_type, route_color, route_text_color, route_url "
                + "FROM busroutes WHERE route_id = ?";

        // Fetch the BusRoute details using the route_id
        try (Connection conn = dataSource.getConnection();
                PreparedStatement pstmtBusRoute = conn.prepareStatement(sqlBusRoute)) {
            pstmtBusRoute.setInt(1, routeId);
            ResultSet rsBusRoute = pstmtBusRoute.executeQuery();

            if (rsBusRoute.next()) {
                String routeDesc = rsBusRoute.getString("route_desc");
                if (routeDesc == null || routeDesc.isEmpty()) {
                    routeDesc = "No description available";
                }

                String routeColor = rsBusRoute.getString("route_color");
                if (routeColor == null || routeColor.isEmpty()) {
                    routeColor = Utils.getRandomColor();
                }

                String routeTextColor = rsBusRoute.getString("route_text_color");
                if (routeTextColor == null || routeTextColor.isEmpty()) {
                    routeTextColor = Utils.getRandomColor();
                }

                String routeUrl = rsBusRoute.getString("route_url");
                if (routeUrl == null || routeUrl.isEmpty()) {
                    routeUrl = "No URL available";
                }

                return new BusRoute(
                        rsBusRoute.getInt("route_id"),
                        rsBusRoute.getString("agency_id"),
                        rsBusRoute.getString("route_short_name"),
                        rsBusRoute.getString("route_long_name"),
                        routeDesc,
                        rsBusRoute.getInt("route_type"),
                        routeColor,
                        routeTextColor,
                        routeUrl);
            } else {
                throw new SQLException("No bus route found for route_id: " + routeId);
            }
        }
    }

    /**
     * Reads all neighborhoods from the database.
     *
     * @param dataSource the data source
     * @return a list of neighborhoods
     * @throws SQLException if an SQL exception occurs
     */
    public static List<Neighbourhood> readNeighborhoods(HikariDataSource dataSource) throws SQLException {
        List<Neighbourhood> neighborhoods = new ArrayList<>();
        String sql = "SELECT n.key, n.name, n.district_key, n.start_postcode, n.end_postcode, d.name AS district_name "
                +
                "FROM neighborhood n " +
                "JOIN district d ON n.district_key = d.key;";

        try (Connection connection = dataSource.getConnection();
                PreparedStatement pstmt = connection.prepareStatement(sql);
                ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                neighborhoods.add(new Neighbourhood(
                        rs.getString("key"),
                        rs.getString("name"),
                        rs.getString("start_postcode"),
                        rs.getString("end_postcode"),
                        rs.getInt("district_key")));
            }
        }
        return neighborhoods;
    }

    /**
     * Reads all postcodes for a neighborhood from the database.
     *
     * @param dataSource   the data source
     * @param neighborhood the neighborhood
     * @return a list of postcodes
     * @throws SQLException if an SQL exception occurs
     */
    public static List<PostCode> readPostcodesForNeighborhood(HikariDataSource dataSource, Neighbourhood neighborhood)
            throws SQLException {
        List<PostCode> postcodes = new ArrayList<>();
        String sql = "SELECT p.* FROM postcodes p " +
                "JOIN neighborhood n ON p.key = n.start_postcode OR p.key = n.end_postcode " +
                "WHERE n.key = ? " +
                "ORDER BY p.key;"; // Ordering by the postcode key

        try (Connection connection = dataSource.getConnection();
                PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, neighborhood.getId());
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    postcodes.add(new PostCode(
                            rs.getString("key"),
                            rs.getInt("number"),
                            new Coordinate(rs.getDouble("latitude"),
                                    rs.getDouble("longitude")),
                            neighborhood.getDistrictKey(),
                            neighborhood.getId()));
                }
            }
        }
        return postcodes;
    }

    /**
     * Reads all postcodes for a district from the database.
     *
     * @param dataSource the data source
     * @param district   the district
     * @return a list of postcodes
     * @throws SQLException if an SQL exception occurs
     */
    public static List<PostCode> readPostCodesForDistrict(HikariDataSource dataSource, District district)
            throws SQLException {
        List<PostCode> postCodes = new ArrayList<>();
        // SQL query to join district_postalcodes with postcodes to fetch postal code
        // details for a district
        String sql = "SELECT pc.key AS postalCode, pc.number AS postalCodeNumber, pc.longitude, pc.latitude, " +
                "n.key AS neighbourhoodKey " +
                "FROM district_postalcodes dp " +
                "JOIN postcodes pc ON dp.postalcode = pc.number " +
                "LEFT JOIN neighborhood n ON pc.key = n.start_postcode OR pc.key = n.end_postcode " +
                "WHERE dp.district_key = ?;";

        try (Connection connection = dataSource.getConnection();
                PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, district.getDistrictNumber()); // Use the district's number as the district_key
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                String postalCode = rs.getString("postalCode");
                int postalCodeNumber = rs.getInt("postalCodeNumber");
                // Assuming Coordinate is defined with a constructor that takes longitude and
                // latitude
                Coordinate coordinate = new Coordinate(rs.getDouble("latitude"), rs.getDouble("longitude"));
                int districtKey = district.getDistrictNumber(); // Use the district number from the District object
                String neighbourhoodKey = rs.getString("neighbourhoodKey");

                postCodes.add(new PostCode(postalCode, postalCodeNumber, coordinate, districtKey, neighbourhoodKey));
            }
        }
        return postCodes;
    }

    /**
     * Inserts multiple new agencies into the database with transaction management.
     *
     * @param dataSource The data source connection pool.
     * @param agencies   The list of agency objects containing the data to be
     *                   inserted.
     * @throws SQLException If there is any issue executing the insert operation or
     *                      if the transaction fails.
     */
    public static void insertAgencies(HikariDataSource dataSource, List<Agency> agencies) throws SQLException {
        String insertAgencySql = "INSERT OR IGNORE INTO agencies (agency_id, agency_name, agency_url, agency_timezone, agency_phone) VALUES (?, ?, ?, ?, ?);";

        try (Connection connection = dataSource.getConnection()) {
            // Start a transaction
            connection.setAutoCommit(false);

            try (PreparedStatement insertAgencyStmt = connection.prepareStatement(insertAgencySql)) {
                for (Agency agency : agencies) {
                    insertAgencyStmt.setString(1, agency.getAgencyId());
                    insertAgencyStmt.setString(2, agency.getAgencyName());
                    insertAgencyStmt.setString(3, agency.getAgencyUrl());
                    insertAgencyStmt.setString(4, agency.getAgencyTimezone());
                    insertAgencyStmt.setString(5, agency.getAgencyPhone());
                    insertAgencyStmt.addBatch(); // Add to batch
                }
                insertAgencyStmt.executeBatch(); // Execute all inserts as a single batch
            } catch (SQLException e) {
                connection.rollback(); // Rollback transaction if the agency insertion fails
                throw e;
            }

            // Commit the transaction
            connection.commit();
            // Restore the default behavior
            connection.setAutoCommit(true);
        }
    }

    /**
     * Inserts multiple new bus routes into the database with transaction
     * management.
     *
     * @param dataSource The data source connection pool.
     * @param busRoutes  The list of bus route objects containing the data to be
     *                   inserted.
     * @throws SQLException If there is any issue executing the insert operation or
     *                      if the transaction fails.
     */
    public static void insertBusRoutes(HikariDataSource dataSource, List<BusRoute> busRoutes) throws SQLException {
        String insertBusRouteSql = "INSERT OR IGNORE INTO busroutes (route_id, agency_id, route_short_name, route_long_name, route_desc, route_type, route_color, route_text_color, route_url) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?);";

        try (Connection connection = dataSource.getConnection()) {
            // Start a transaction
            connection.setAutoCommit(false);

            try (PreparedStatement insertBusRouteStmt = connection.prepareStatement(insertBusRouteSql)) {
                for (BusRoute busRoute : busRoutes) {
                    insertBusRouteStmt.setInt(1, busRoute.getRouteId());
                    insertBusRouteStmt.setString(2, busRoute.getAgencyId());
                    insertBusRouteStmt.setString(3, busRoute.getRouteShortName());
                    insertBusRouteStmt.setString(4, busRoute.getRouteLongName());
                    insertBusRouteStmt.setString(5, busRoute.getRouteDesc());
                    insertBusRouteStmt.setInt(6, busRoute.getRouteType());
                    insertBusRouteStmt.setString(7, busRoute.getRouteColor());
                    insertBusRouteStmt.setString(8, busRoute.getRouteTextColor());
                    insertBusRouteStmt.setString(9, busRoute.getRouteUrl());
                    insertBusRouteStmt.addBatch(); // Add to batch
                }
                insertBusRouteStmt.executeBatch(); // Execute all inserts as a single batch
            } catch (SQLException e) {
                connection.rollback(); // Rollback transaction if the bus route insertion fails
                throw e;
            }

            // Commit the transaction
            connection.commit();
            // Restore the default behavior
            connection.setAutoCommit(true);
        }
    }

    /**
     * Inserts a new shape into the 'shapes' table.
     *
     * @param dataSource The data source connection pool.
     * @param shape      The list of shape object containing the geographic data to
     *                   insert.
     * @throws SQLException If there is any issue executing the insert operation or
     *                      if the transaction fails.
     */
    public static void insertShapes(HikariDataSource dataSource, List<Shape> shapes) throws SQLException {
        String insertShapeSql = "INSERT OR IGNORE INTO shapes (shape_id) VALUES (?);";
        String insertShapePointSql = "INSERT OR IGNORE INTO shape_points (shape_id, shape_pt_sequence, shape_pt_lat, shape_pt_lon, shape_dist_traveled) VALUES (?, ?, ?, ?, ?);";

        Connection connection = dataSource.getConnection();
        try {
            connection.setAutoCommit(false); // Disable auto-commit

            PreparedStatement insertShapeStmt = connection.prepareStatement(insertShapeSql);
            PreparedStatement insertShapePointStmt = connection.prepareStatement(insertShapePointSql);

            // Using a set to track which shape_ids have already been inserted
            Set<Integer> insertedShapeIds = new HashSet<>();

            for (Shape shape : shapes) {
                // Insert shape_id into the shapes table if not already inserted
                if (!insertedShapeIds.contains(shape.getShapeId())) {
                    insertShapeStmt.setInt(1, shape.getShapeId());
                    insertShapeStmt.executeUpdate();
                    insertedShapeIds.add(shape.getShapeId());
                }

                // Insert shape point details into the shape_points table
                insertShapePointStmt.setInt(1, shape.getShapeId());
                insertShapePointStmt.setInt(2, shape.getShapePtSequence());
                insertShapePointStmt.setDouble(3, shape.getShapePtLat());
                insertShapePointStmt.setDouble(4, shape.getShapePtLon());
                insertShapePointStmt.setDouble(5, shape.getShapeDistTraveled());
                insertShapePointStmt.addBatch();
            }

            insertShapePointStmt.executeBatch(); // Execute all inserts as a single batch for shape points
            connection.commit(); // Commit the transaction
        } catch (SQLException e) {
            connection.rollback(); // Rollback transaction on error
            throw e;
        } finally {
            connection.setAutoCommit(true); // Restore auto-commit behavior
            connection.close();
        }
    }

    /**
     * Inserts multiple new stops into the database with transaction management.
     *
     * @param dataSource The data source connection pool.
     * @param stops      The list of stop objects containing the data to be
     *                   inserted.
     * @throws SQLException If there is any issue executing the insert operation or
     *                      if the transaction fails.
     */
    public static void insertStops(HikariDataSource dataSource, List<Stop> stops) throws SQLException {
        String insertStopSql = "INSERT OR IGNORE INTO stops (stop_id, stop_code, stop_name, stop_lat, stop_lon, location_type, parent_station, stop_timezone, wheelchair_boarding, platform_code, zone_id) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?);";

        try (Connection connection = dataSource.getConnection()) {
            connection.setAutoCommit(false);
            try (PreparedStatement insertStopStmt = connection.prepareStatement(insertStopSql)) {
                // Using a set to keep track of which stop_ids have already been processed or
                // checked
                Set<String> processedStopIds = new HashSet<>();

                for (Stop stop : stops) {
                    if (!processedStopIds.contains(stop.getStopId())) {
                        insertStopStmt.setString(1, stop.getStopId());
                        if (stop.getStopCode() != null) {
                            insertStopStmt.setInt(2, stop.getStopCode());
                        } else {
                            insertStopStmt.setNull(2, java.sql.Types.INTEGER);
                        }
                        insertStopStmt.setString(3, stop.getStopName());
                        insertStopStmt.setDouble(4, stop.getStopLat());
                        insertStopStmt.setDouble(5, stop.getStopLon());
                        if (stop.getLocationType() != null) {
                            insertStopStmt.setInt(6, stop.getLocationType());
                        } else {
                            insertStopStmt.setNull(6, java.sql.Types.INTEGER);
                        }
                        insertStopStmt.setString(7, stop.getParentStation());
                        insertStopStmt.setString(8, stop.getStopTimezone());
                        if (stop.getWheelchairBoarding() != null) {
                            insertStopStmt.setInt(9, stop.getWheelchairBoarding());
                        } else {
                            insertStopStmt.setNull(9, java.sql.Types.INTEGER);
                        }
                        insertStopStmt.setString(10, stop.getPlatformCode());
                        insertStopStmt.setString(11, stop.getZoneId());
                        insertStopStmt.addBatch();

                        // Mark this stop_id as processed
                        processedStopIds.add(stop.getStopId());
                    }
                }
                insertStopStmt.executeBatch(); // Execute all inserts as a single batch
                connection.commit(); // Commit the transaction
            } catch (SQLException e) {
                connection.rollback(); // Rollback transaction on error
                throw e;
            } finally {
                connection.setAutoCommit(true); // Restore auto-commit behavior
            }
        }
    }

    /**
     * Inserts multiple new stop times into the database with transaction
     * management.
     *
     * @param dataSource The data source connection pool.
     * @param stopTimes  The list of stop time objects containing the data to be
     *                   inserted.
     * @throws SQLException If there is any issue executing the insert operation or
     *                      if the transaction fails.
     */
    public static void insertStopTimes(HikariDataSource dataSource, List<StopTime> stopTimes) throws SQLException {
        String insertStopTimeSql = "INSERT OR IGNORE INTO stoptimes (trip_id, stop_sequence, stop_id, stop_headsign, arrival_time, departure_time, pickup_type, drop_off_type, timepoint, shape_dist_traveled, fare_units_traveled) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?);";
        String checkTripIdSql = "SELECT EXISTS (SELECT 1 FROM trips WHERE trip_id = ?);";
        String checkStopIdSql = "SELECT EXISTS (SELECT 1 FROM stops WHERE stop_id = ?);";

        try (Connection connection = dataSource.getConnection()) {
            connection.setAutoCommit(false);

            try (PreparedStatement insertStopTimeStmt = connection.prepareStatement(insertStopTimeSql);
                    PreparedStatement checkTripIdStmt = connection.prepareStatement(checkTripIdSql);
                    PreparedStatement checkStopIdStmt = connection.prepareStatement(checkStopIdSql)) {

                for (StopTime stopTime : stopTimes) {
                    // Check foreign key constraints
                    boolean tripIdExists = false;
                    checkTripIdStmt.setInt(1, stopTime.getTripId());
                    try (ResultSet rs = checkTripIdStmt.executeQuery()) {
                        tripIdExists = rs.next() && rs.getInt(1) == 1;
                    }

                    boolean stopIdExists = false;
                    checkStopIdStmt.setString(1, stopTime.getStopId());
                    try (ResultSet rs = checkStopIdStmt.executeQuery()) {
                        stopIdExists = rs.next() && rs.getInt(1) == 1;
                    }

                    if (!tripIdExists || !stopIdExists) {
                        // Skip this stop time if the trip_id or stop_id does not exist
                        if (!tripIdExists) {
                            Logger.warning("Foreign key constraint failed (tripId not found) for trip_id: "
                                    + stopTime.getTripId());
                        }
                        if (!stopIdExists) {
                            Logger.warning("Foreign key constraint failed (stopId not found) for stop_id:"
                                    + stopTime.getStopId());
                        }
                        throw new SQLException("Foreign key constraint failed for Trip ID: " +
                                stopTime.getTripId());
                    }

                    prepareAndExecuteStopTimeInsert(insertStopTimeStmt, stopTime);
                }
                insertStopTimeStmt.executeBatch(); // Execute all inserts as a single batch
                connection.commit();
            } catch (SQLException e) {
                connection.rollback();
                throw e;
            } finally {
                connection.setAutoCommit(true);
            }
        }
    }

    /**
     * Prepare and execute the insert statement for a stop time.
     *
     * @param stmt     The prepared statement to execute the insert operation.
     * @param stopTime The stop time object containing the data to be inserted.
     * @throws SQLException If there is any issue executing the insert operation.
     */
    private static void prepareAndExecuteStopTimeInsert(PreparedStatement stmt, StopTime stopTime) throws SQLException {
        stmt.setInt(1, stopTime.getTripId());
        stmt.setInt(2, stopTime.getStopSequence());
        stmt.setString(3, stopTime.getStopId());
        stmt.setString(4, stopTime.getStopHeadSign());
        stmt.setString(5, stopTime.getArrivalTime());
        stmt.setString(6, stopTime.getDepartureTime());
        setNullableInt(stmt, 7, stopTime.getPickupType());
        setNullableInt(stmt, 8, stopTime.getDropOffType());
        setNullableInt(stmt, 9, stopTime.getTimepoint());
        stmt.setObject(10, stopTime.getShapeDistTraveled(), java.sql.Types.DOUBLE);
        stmt.setObject(11, stopTime.getFareUnitsTraveled(), java.sql.Types.DOUBLE);
        stmt.addBatch();
    }

    /**
     * Inserts multiple new transfers into the database with transaction management.
     *
     * @param dataSource The data source connection pool.
     * @param transfers  The list of transfer objects containing the data to be
     *                   inserted.
     * @throws SQLException If there is any issue executing the insert operation or
     *                      if the transaction fails.
     */
    public static void insertTransfers(HikariDataSource dataSource, List<Transfer> transfers) throws SQLException {
        String insertTransferSql = "INSERT OR REPLACE INTO transfers (from_stop_id, to_stop_id, from_route_id, to_route_id, from_trip_id, to_trip_id, transfer_type) VALUES (?, ?, ?, ?, ?, ?, ?);";

        try (Connection connection = dataSource.getConnection()) {
            // Start a transaction
            connection.setAutoCommit(false);

            try (PreparedStatement insertTransferStmt = connection.prepareStatement(insertTransferSql)) {
                for (Transfer transfer : transfers) {
                    insertTransferStmt.setString(1, transfer.getFromStopId());
                    insertTransferStmt.setString(2, transfer.getToStopId());
                    setNullableInt(insertTransferStmt, 3, transfer.getFromRouteId());
                    setNullableInt(insertTransferStmt, 4, transfer.getToRouteId());
                    setNullableInt(insertTransferStmt, 5, transfer.getFromTripId());
                    setNullableInt(insertTransferStmt, 6, transfer.getToTripId());
                    setNullableInt(insertTransferStmt, 7, transfer.getTransferType());
                    insertTransferStmt.addBatch(); // Add to batch
                }
                insertTransferStmt.executeBatch(); // Execute all inserts as a single batch
            } catch (SQLException e) {
                connection.rollback(); // Rollback transaction if the transfer insertion fails
                throw e;
            }

            // Commit the transaction
            connection.commit();
            // Restore the default behavior
            connection.setAutoCommit(true);
        }
    }

    /**
     * Inserts multiple new trips into the database with transaction management.
     *
     * @param dataSource The data source connection pool.
     * @param trips      The list of trip objects containing the data to be
     *                   inserted.
     * @throws SQLException If there is any issue executing the insert operation or
     *                      if the transaction fails.
     */
    public static void insertTrips(HikariDataSource dataSource, List<Trip> trips) throws SQLException {
        String insertTripSql = "INSERT OR IGNORE INTO trips (trip_id, route_id, service_id, realtime_trip_id, trip_headsign, trip_short_name, trip_long_name, direction_id, block_id, shape_id, wheelchair_accessible, bikes_allowed) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?);";
        String checkShapeIdSql = "SELECT EXISTS (SELECT 1 FROM shapes WHERE shape_id = ?);";
        String checkRouteIdSql = "SELECT EXISTS (SELECT 1 FROM busroutes WHERE route_id = ?);";

        try (Connection connection = dataSource.getConnection()) {
            connection.setAutoCommit(false);
            try (PreparedStatement insertTripStmt = connection.prepareStatement(insertTripSql);
                    PreparedStatement checkShapeStmt = connection.prepareStatement(checkShapeIdSql);
                    PreparedStatement checkRouteStmt = connection.prepareStatement(checkRouteIdSql)) {
                for (Trip trip : trips) {
                    // if (trip.getShapeId() == null) {
                    // // No associated Shape
                    // Logger.warning("Trip ID " + trip.getTripId() + " has no associated shape.");
                    // }

                    // if (trip.getRouteId() == null) {
                    // // No associated Route
                    // Logger.warning("Trip ID " + trip.getTripId() + " has no associated route.");
                    // }

                    prepareAndExecuteTripInsert(insertTripStmt, trip);

                }
                insertTripStmt.executeBatch(); // Execute all inserts as a single batch
                connection.commit();
            } catch (SQLException e) {
                Logger.error("Error during trip insertion: " + e.getMessage());
                connection.rollback();
                throw e;
            } finally {
                connection.setAutoCommit(true);
            }
        }
    }

    /**
     * Prepare and execute the insert statement for a trip.
     *
     * @param dataSource The data source connection pool.
     * @param services   The list of service objects containing the data to be
     *                   inserted.
     * @throws SQLException If there is any issue executing the insert operation or
     *                      if the transaction fails.
     */
    private static void prepareAndExecuteTripInsert(PreparedStatement insertTripStmt, Trip trip) throws SQLException {
        insertTripStmt.setInt(1, trip.getTripId());
        setNullableInt(insertTripStmt, 2, trip.getRouteId());
        insertTripStmt.setInt(3, trip.getServiceId());
        insertTripStmt.setString(4, trip.getRealtimeTripId());
        insertTripStmt.setString(5, trip.getTripHeadsign());
        insertTripStmt.setString(6, trip.getTripShortName());
        insertTripStmt.setString(7, trip.getTripLongName());
        setNullableInt(insertTripStmt, 8, trip.getDirectionId());
        insertTripStmt.setString(9, trip.getBlockId());
        setNullableInt(insertTripStmt, 10, trip.getShapeId());
        setNullableInt(insertTripStmt, 11, trip.getWheelchairAccessible());
        setNullableInt(insertTripStmt, 12, trip.getBikesAllowed());
        insertTripStmt.addBatch();
    }

    /**
     * Util method to set a nullable integer value in a prepared statement.
     *
     * @param dataSource The data source connection pool.
     * @param services   The list of service objects containing the data to be
     *                   inserted.
     * @throws SQLException If there is any issue executing the insert operation or
     *                      if the transaction fails.
     */
    private static void setNullableInt(PreparedStatement stmt, int index, Integer value) throws SQLException {
        if (value == null) {
            stmt.setNull(index, java.sql.Types.INTEGER);
        } else {
            stmt.setInt(index, value);
        }
    }

    /**
     * Load a batch of bus connection with Connection Scan Algorithm
     *
     * @param dataSource the data source
     * @param service    the service
     * @throws SQLException if an SQL exception occurs
     */
    // public static List<BusConnection> getConnectionsBatch(int offset, int
    // batchSize, Time startTime,
    // List<Stop> startStops,
    // List<Stop> endStops, HikariDataSource dataSource) throws SQLException {
    // List<BusConnection> connections = new ArrayList<>();

    // List<String> startStopIds = new ArrayList<>();
    // List<String> endStopIds = new ArrayList<>();
    // for (Stop stop : startStops) {
    // startStopIds.add("'" + stop.getStopId() + "'");
    // }
    // for (Stop stop : endStops) {
    // endStopIds.add("'" + stop.getStopId() + "'");
    // }

    // // Convert java.sql.Time to LocalTime
    // LocalTime localTime = startTime.toLocalTime();

    // // Calculate the broader time range using LocalTime
    // LocalTime startLocalTime = localTime.minusHours(0); // 1 hour before
    // LocalTime endLocalTime = localTime.plusHours(1); // Up to 1 hour after

    // // Check if the end time crosses to the next day
    // if (endLocalTime.isBefore(localTime)) {
    // // Perform two separate queries for times on the same day and times on the
    // next
    // // day
    // connections.addAll(executeQuery(dataSource, startStopIds, endStopIds,
    // startLocalTime, LocalTime.MAX, offset,
    // batchSize, true));
    // connections.addAll(executeQuery(dataSource, startStopIds, endStopIds,
    // LocalTime.MIN, endLocalTime, offset,
    // batchSize, false));
    // } else {
    // // Perform a single query for times on the same day
    // connections.addAll(executeQuery(dataSource, startStopIds, endStopIds,
    // startLocalTime, endLocalTime, offset,
    // batchSize, true));
    // }

    // return connections;
    // }

    /**
     * Executes a query to find bus connections between two stops within a specified
     * time range.
     *
     * @param dataSource     the data source
     * @param startStopIds   the list of start stop IDs
     * @param endStopIds     the list of end stop IDs
     * @param startLocalTime the start time
     * @param endLocalTime   the end time
     * @param offset         the offset
     * @param batchSize      the batch size
     * @param isFirstQuery   whether this is the first query
     * @return a list of bus connections
     * @throws SQLException if an SQL exception occurs
     */
    // private static List<BusConnection> executeQuery(HikariDataSource dataSource,
    // List<String> startStopIds,
    // List<String> endStopIds,
    // LocalTime startLocalTime, LocalTime endLocalTime, int offset, int batchSize,
    // boolean isFirstQuery)
    // throws SQLException {
    // List<BusConnection> connections = new ArrayList<>();

    // String sql = "SELECT st1.trip_id, st1.departure_time, st2.arrival_time, "
    // + "st1.stop_id AS departure_stop_id, st2.stop_id AS arrival_stop_id, "
    // + "s1.stop_name AS departure_stop_name, s1.stop_lat AS departure_stop_lat,
    // s1.stop_lon AS departure_stop_lon, "
    // + "s2.stop_name AS arrival_stop_name, s2.stop_lat AS arrival_stop_lat,
    // s2.stop_lon AS arrival_stop_lon, "
    // + "sp.shape_pt_lat, sp.shape_pt_lon, sp.shape_dist_traveled, "
    // + "br.route_id, br.agency_id, br.route_short_name, br.route_long_name,
    // br.route_desc, "
    // + "br.route_type, br.route_color, br.route_text_color, br.route_url "
    // + "FROM stoptimes st1 "
    // + "JOIN stoptimes st2 ON st1.trip_id = st2.trip_id AND st1.stop_sequence =
    // st2.stop_sequence - 1 "
    // + "JOIN stops s1 ON st1.stop_id = s1.stop_id "
    // + "JOIN stops s2 ON st2.stop_id = s2.stop_id "
    // + "JOIN trips t ON st1.trip_id = t.trip_id "
    // + "JOIN busroutes br ON t.route_id = br.route_id "
    // + "JOIN shape_points sp ON t.shape_id = sp.shape_id "
    // + "WHERE st1.stop_id IN (" + String.join(", ", startStopIds) + ") "
    // + "AND st2.stop_id IN (" + String.join(", ", endStopIds) + ") "
    // + "AND TIME(st1.departure_time) BETWEEN TIME(?) AND TIME(?) "
    // + "ORDER BY TIME(st1.departure_time) ASC "
    // + "LIMIT ? OFFSET ?";

    // try (Connection conn = dataSource.getConnection();
    // PreparedStatement pstmt = conn.prepareStatement(sql,
    // ResultSet.TYPE_FORWARD_ONLY,
    // ResultSet.CONCUR_READ_ONLY)) {

    // // Convert LocalTime to String for SQL TIME comparison
    // String newStartTime = startLocalTime.toString();
    // String newEndTime = endLocalTime.toString();

    // pstmt.setString(1, newStartTime);
    // pstmt.setString(2, newEndTime);
    // pstmt.setInt(3, batchSize);
    // pstmt.setInt(4, offset);
    // pstmt.setFetchSize(batchSize); // Adjust fetch size as needed

    // ResultSet rs = pstmt.executeQuery();
    // while (rs.next()) {
    // int tripId = rs.getInt("trip_id");
    // String arrivalTimeString = rs.getString("arrival_time");
    // String departureTimeString = rs.getString("departure_time");

    // LocalTime arrivalTime = LocalTime.parse(arrivalTimeString);
    // LocalTime departureTime = LocalTime.parse(departureTimeString);

    // String departureStopId = rs.getString("departure_stop_id");
    // String arrivalStopId = rs.getString("arrival_stop_id");

    // // Departure stop details
    // String departureStopName = rs.getString("departure_stop_name");
    // double departureStopLat = rs.getDouble("departure_stop_lat");
    // double departureStopLon = rs.getDouble("departure_stop_lon");

    // Stop departureStop = new Stop(departureStopId, null, departureStopName,
    // departureStopLat,
    // departureStopLon, null, null, null, null, null, null);

    // // Arrival stop details
    // String arrivalStopName = rs.getString("arrival_stop_name");
    // double arrivalStopLat = rs.getDouble("arrival_stop_lat");
    // double arrivalStopLon = rs.getDouble("arrival_stop_lon");

    // Stop arrivalStop = new Stop(arrivalStopId, null, arrivalStopName,
    // arrivalStopLat, arrivalStopLon, null,
    // null, null, null, null, null);

    // // Shape details
    // double shapePtLat = rs.getDouble("shape_pt_lat");
    // double shapePtLon = rs.getDouble("shape_pt_lon");
    // double shapeDistTraveled = rs.getDouble("shape_dist_traveled");

    // // BusRoute details
    // int routeId = rs.getInt("route_id");
    // String agencyId = rs.getString("agency_id");
    // String routeShortName = rs.getString("route_short_name");
    // String routeLongName = rs.getString("route_long_name");
    // String routeDesc = rs.getString("route_desc");
    // int routeType = rs.getInt("route_type");
    // String routeColor = rs.getString("route_color");
    // String routeTextColor = rs.getString("route_text_color");
    // String routeUrl = rs.getString("route_url");

    // BusRoute route = new BusRoute(routeId, agencyId, routeShortName,
    // routeLongName, routeDesc, routeType,
    // routeColor, routeTextColor, routeUrl);

    // BusConnection connection = new BusConnection(tripId, departureStopId,
    // arrivalStopId,
    // Time.valueOf(arrivalTime), Time.valueOf(departureTime), arrivalStopLat,
    // arrivalStopLon,
    // shapePtLat,
    // shapePtLon, shapeDistTraveled, departureStop, arrivalStop, route);
    // connections.add(connection);
    // }

    // Logger.debug("Found " + connections.size() + " connections in this query with
    // parameters: "
    // + startLocalTime + " to " + endLocalTime + " and offset " + offset + " with
    // batch size " + batchSize
    // + " and isFirstQuery " + isFirstQuery + " and startStopIds " +
    // startStopIds.size()
    // + " and endStopIds " + endStopIds.size());
    // }

    // return connections;
    // }

    /**
     * Get all the bus stops within the specified radius.
     *
     * @param dataSource the data source
     * @param from       the starting coordinate
     * @param radius     the radius in kilometers
     *
     * @return a List of bus stops within the specified radius
     */
    public static List<BusConnection> getDirectConnections(HikariDataSource dataSource, List<Stop> startStops,
            List<Stop> endStops, LocalTime startTime) throws SQLException {
        List<BusConnection> connections = new ArrayList<>();

        // Prepare list of stop IDs for the SQL query
        List<String> startStopIds = new ArrayList<>();
        List<String> endStopIds = new ArrayList<>();
        for (Stop stop : startStops) {
            startStopIds.add("'" + stop.getStopId() + "'");
        }
        for (Stop stop : endStops) {
            endStopIds.add("'" + stop.getStopId() + "'");
        }

        // Split IDs into smaller batches
        final int batchSize = 100; // Adjust batch size as necessary
        List<List<String>> startStopIdBatches = getBatches(startStopIds, batchSize);
        List<List<String>> endStopIdBatches = getBatches(endStopIds, batchSize);

        String sql = "SELECT st1.trip_id, st1.departure_time, st2.arrival_time, "
                + "st1.stop_id AS departure_stop_id, st2.stop_id AS arrival_stop_id, "
                + "s1.stop_lat AS departure_stop_lat, s1.stop_lon AS departure_stop_lon, "
                + "s2.stop_lat AS arrival_stop_lat, s2.stop_lon AS arrival_stop_lon "
                + "FROM stoptimes st1 "
                + "JOIN stoptimes st2 ON st1.trip_id = st2.trip_id AND st1.stop_sequence < st2.stop_sequence "
                + "JOIN stops s1 ON st1.stop_id = s1.stop_id "
                + "JOIN stops s2 ON st2.stop_id = s2.stop_id "
                + "WHERE st1.stop_id IN (%s) "
                + "AND st2.stop_id IN (%s) "
                + "AND TIME(st1.departure_time) >= TIME(?) "
                + "ORDER BY TIME(st1.departure_time) ASC";

        try (Connection conn = dataSource.getConnection()) {
            for (List<String> startBatch : startStopIdBatches) {
                for (List<String> endBatch : endStopIdBatches) {
                    String formattedSql = String.format(sql, String.join(", ", startBatch),
                            String.join(", ", endBatch));
                    System.out.println("Executing SQL: " + formattedSql); // Debugging statement

                    try (PreparedStatement pstmt = conn.prepareStatement(formattedSql)) {
                        pstmt.setString(1, startTime.toString());

                        try (ResultSet rs = pstmt.executeQuery()) {
                            while (rs.next()) {
                                int tripId = rs.getInt("trip_id");
                                String departureTimeString = rs.getString("departure_time");
                                String arrivalTimeString = rs.getString("arrival_time");

                                LocalTime departureTime = parseTimeString(departureTimeString);
                                LocalTime arrivalTime = parseTimeString(arrivalTimeString);

                                String departureStopId = rs.getString("departure_stop_id");
                                String arrivalStopId = rs.getString("arrival_stop_id");

                                double departureStopLat = rs.getDouble("departure_stop_lat");
                                double departureStopLon = rs.getDouble("departure_stop_lon");
                                Coordinate departureCoord = new Coordinate(departureStopLat, departureStopLon);
                                double arrivalStopLat = rs.getDouble("arrival_stop_lat");
                                double arrivalStopLon = rs.getDouble("arrival_stop_lon");
                                Coordinate arrivalCoord = new Coordinate(arrivalStopLat, arrivalStopLon);

                                BusConnection connection = new BusConnection(tripId, departureStopId, arrivalStopId,
                                        Time.valueOf(arrivalTime), Time.valueOf(departureTime),
                                        departureCoord, arrivalCoord);
                                connections.add(connection);
                            }
                        }
                    }
                }
            }
        }

        System.out.println("Found connections: " + connections.size()); // Debugging statement
        return connections;
    }

    private static List<List<String>> getBatches(List<String> items, int batchSize) {
        List<List<String>> batches = new ArrayList<>();
        for (int i = 0; i < items.size(); i += batchSize) {
            int end = Math.min(items.size(), i + batchSize);
            batches.add(new ArrayList<>(items.subList(i, end))); // Use new ArrayList to avoid sublist issues
        }
        return batches;
    }

    private static LocalTime parseTimeString(String timeString) {
        // Split time string into hours, minutes, and seconds
        String[] parts = timeString.split(":");
        int hours = Integer.parseInt(parts[0]);
        int minutes = Integer.parseInt(parts[1]);
        int seconds = Integer.parseInt(parts[2]);

        // Handle special case when hour is 24
        if (hours == 24) {
            // Adjust the hour to 0 and return the time
            return LocalTime.of(0, minutes, seconds);
        } else {
            // Otherwise, construct and return the LocalTime object
            return LocalTime.of(hours, minutes, seconds);
        }
    }

    public static BusRoute getBusRoute(HikariDataSource dataSource, int tripId) throws SQLException {
        String sqlRouteId = "SELECT route_id FROM trips WHERE trip_id = ?";
        String sqlBusRoute = "SELECT route_id, agency_id, route_short_name, route_long_name, route_desc, "
                + "route_type, route_color, route_text_color, route_url "
                + "FROM busroutes WHERE route_id = ?";

        int routeId;

        try (Connection conn = dataSource.getConnection();
                PreparedStatement pstmtRouteId = conn.prepareStatement(sqlRouteId)) {
            // Fetch the route_id using trip_id
            pstmtRouteId.setInt(1, tripId);
            ResultSet rsRouteId = pstmtRouteId.executeQuery();

            if (rsRouteId.next()) {
                routeId = rsRouteId.getInt("route_id");
            } else {
                throw new SQLException("No route found for trip_id: " + tripId);
            }
        }

        // Fetch the BusRoute details using the route_id
        try (Connection conn = dataSource.getConnection();
                PreparedStatement pstmtBusRoute = conn.prepareStatement(sqlBusRoute)) {
            pstmtBusRoute.setInt(1, routeId);
            ResultSet rsBusRoute = pstmtBusRoute.executeQuery();

            if (rsBusRoute.next()) {
                String routeDesc = rsBusRoute.getString("route_desc");
                if (routeDesc == null || routeDesc.isEmpty()) {
                    routeDesc = "No description available";
                }

                String routeColor = rsBusRoute.getString("route_color");
                if (routeColor == null || routeColor.isEmpty()) {

                    routeColor = Utils.getRandomColor();
                }

                String routeTextColor = rsBusRoute.getString("route_text_color");
                if (routeTextColor == null || routeTextColor.isEmpty()) {
                    routeTextColor = Utils.getRandomColor();
                }

                String routeUrl = rsBusRoute.getString("route_url");
                if (routeUrl == null || routeUrl.isEmpty()) {
                    routeUrl = "No URL available";
                }

                return new BusRoute(
                        rsBusRoute.getInt("route_id"),
                        rsBusRoute.getString("agency_id"),
                        rsBusRoute.getString("route_short_name"),
                        rsBusRoute.getString("route_long_name"),
                        routeDesc,
                        rsBusRoute.getInt("route_type"),
                        routeColor,
                        routeTextColor,
                        routeUrl);
            } else {
                throw new SQLException("No bus route found for route_id: " + routeId);
            }
        }
    }

    public static Stop getStop(HikariDataSource dataSource, String stopId) throws SQLException {
        String sql = "SELECT stop_id, stop_code, stop_name, stop_lat, stop_lon, location_type, "
                + "parent_station, stop_timezone, wheelchair_boarding, platform_code, zone_id "
                + "FROM stops WHERE stop_id = ?";

        try (Connection conn = dataSource.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, stopId);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return new Stop(
                        rs.getString("stop_id"),
                        rs.getInt("stop_code"),
                        rs.getString("stop_name"),
                        rs.getDouble("stop_lat"),
                        rs.getDouble("stop_lon"),
                        rs.getInt("location_type"),
                        rs.getString("parent_station"),
                        rs.getString("stop_timezone"),
                        rs.getInt("wheelchair_boarding"),
                        rs.getString("platform_code"),
                        rs.getString("zone_id"));
            }
        }
        return null;
    }

    /**
     * Get all the bus stops within the specified radius.
     *
     * @param dataSource the data source
     * @param from       the starting coordinate
     * @param radius     the radius in kilometers
     *
     * @return a List of bus stops within the specified radius
     */
    public static List<Stop> getStopsWithinRadius(HikariDataSource dataSource, Coordinate from, int radius)
            throws SQLException {
        List<Stop> stops = new ArrayList<>();

        // Convert the radius from meters to degrees
        double radiusInKm = radius / 1000.0;

        String sql = "SELECT stop_id, stop_code, stop_name, stop_lat, stop_lon, location_type, parent_station, stop_timezone, wheelchair_boarding, platform_code, zone_id, "
                + "(6371 * acos(cos(radians(?)) * cos(radians(stop_lat)) * cos(radians(stop_lon) - radians(?)) + sin(radians(?)) * sin(radians(stop_lat)))) AS distance "
                + "FROM stops "
                + "WHERE (6371 * acos(cos(radians(?)) * cos(radians(stop_lat)) * cos(radians(stop_lon) - radians(?)) + sin(radians(?)) * sin(radians(stop_lat)))) < ? "
                + "ORDER BY distance";

        try (Connection conn = dataSource.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {

            // Set the parameters for the prepared statement
            pstmt.setDouble(1, from.getLatitude());
            pstmt.setDouble(2, from.getLongitude());
            pstmt.setDouble(3, from.getLatitude());
            pstmt.setDouble(4, from.getLatitude());
            pstmt.setDouble(5, from.getLongitude());
            pstmt.setDouble(6, from.getLatitude());
            pstmt.setDouble(7, radiusInKm); // Use kilometers directly for distance comparison

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    String stopId = rs.getString("stop_id");
                    Integer stopCode = rs.getInt("stop_code");
                    String stopName = rs.getString("stop_name");
                    double stopLat = rs.getDouble("stop_lat");
                    double stopLon = rs.getDouble("stop_lon");
                    Integer locationType = rs.getInt("location_type");
                    String parentStation = rs.getString("parent_station");
                    String stopTimezone = rs.getString("stop_timezone");
                    Integer wheelchairBoarding = rs.getInt("wheelchair_boarding");
                    String platformCode = rs.getString("platform_code");
                    String zoneId = rs.getString("zone_id");

                    Stop stop = new Stop(
                            stopId, stopCode, stopName, stopLat, stopLon, locationType,
                            parentStation, stopTimezone, wheelchairBoarding, platformCode, zoneId);
                    stops.add(stop);
                }
            }
        } catch (SQLException e) {
            throw e;
        }

        Logger.info("Found " + stops.size() + " stops within " + radius + " meters of " + from.toString() + ".");
        return stops;
    }

    public static LinkedList<Coordinate> getBusCoordinates(HikariDataSource dataSource, BusConnection connection)
            throws SQLException {
        LinkedList<Coordinate> coordinates = new LinkedList<>();

        String sql = "SELECT sp.shape_pt_lat, sp.shape_pt_lon "
                + "FROM shape_points sp "
                + "JOIN trips t ON sp.shape_id = t.shape_id "
                + "JOIN stoptimes st1 ON t.trip_id = st1.trip_id "
                + "JOIN stoptimes st2 ON t.trip_id = st2.trip_id "
                + "WHERE t.trip_id = ? "
                + "AND st1.stop_id = ? AND st2.stop_id = ? "
                + "AND sp.shape_dist_traveled BETWEEN st1.shape_dist_traveled AND st2.shape_dist_traveled "
                + "ORDER BY sp.shape_pt_sequence ASC";

        try (Connection conn = dataSource.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, connection.getTripId());
            pstmt.setString(2, connection.getDepartureStopId());
            pstmt.setString(3, connection.getArrivalStopId());

            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                double latitude = rs.getDouble("shape_pt_lat");
                double longitude = rs.getDouble("shape_pt_lon");
                coordinates.add(new Coordinate(latitude, longitude));
            }
        }

        return coordinates;
    }

    /**
     * Get the closest postcode to a given coordinate.
     *
     * @param dataSource the data source
     * @param coordinate the coordinate
     * @return the closest postcode
     * @throws SQLException if an SQL exception occurs
     */
    public static String getClosestPostcode(HikariDataSource dataSource, Coordinate coordinate) throws SQLException {
        String sql = "SELECT key, ("
           + "    abs((? - latitude) + (? - longitude))"
           + ") AS distance "
           + "FROM postcodes "
           + "ORDER BY distance "
           + "LIMIT 1";

        try (Connection conn = dataSource.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setDouble(1, coordinate.getLatitude());
            pstmt.setDouble(2, coordinate.getLongitude());

            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getString("key");
            }
        }
        return null;
    }
}
