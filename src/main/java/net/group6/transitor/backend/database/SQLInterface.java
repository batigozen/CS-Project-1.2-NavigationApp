package net.group6.transitor.backend.database;

import java.io.File;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.zaxxer.hikari.HikariDataSource;

import net.group6.transitor.backend.errors.PostcodeNotFoundException;
import net.group6.transitor.backend.models.bus.*;
import net.group6.transitor.backend.models.postcode.*;
import net.group6.transitor.backend.models.routing.*;
import net.group6.transitor.utils.Logger;

/**
 * The SQLInterface interface provides methods for interacting with an SQL
 * database.
 */
public class SQLInterface {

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
        // SQL statement for creating the district table
        String sqlDistrict = "CREATE TABLE IF NOT EXISTS district (\n"
                + " key INTEGER PRIMARY KEY,\n"
                + " name TEXT\n"
                + ");";

        String sqlDistrictPostalCodes = "CREATE TABLE IF NOT EXISTS district_postalcodes (" +
                "district_key INTEGER, " +
                "postalcode INTEGER CHECK (postalcode >= 1000 AND postalcode <= 9999), " +
                "PRIMARY KEY (district_key, postalcode), " +
                "FOREIGN KEY (district_key) REFERENCES district(key) " +
                ");";

        // SQL statement for creating the postcodes table
        String sqlPostcodes = "CREATE TABLE IF NOT EXISTS postcodes (\n"
                + " key TEXT PRIMARY KEY,\n"
                + " number INTEGER,\n"
                + " longitude REAL,\n"
                + " latitude REAL\n"
                + ");";

        // SQL statement for creating the neighborhood table
        String sqlNeighborhood = "CREATE TABLE IF NOT EXISTS neighborhood (\n"
                + " key TEXT PRIMARY KEY,\n"
                + " name TEXT,\n"
                + " district_key INTEGER,\n"
                + " start_postcode TEXT,\n"
                + " end_postcode TEXT,\n"
                + " FOREIGN KEY (district_key) REFERENCES district(key),\n"
                + " FOREIGN KEY (start_postcode) REFERENCES postcodes(key),\n"
                + " FOREIGN KEY (end_postcode) REFERENCES postcodes(key)\n"
                + ");";

        // SQL statement for creating the agencies table
        String sqlAgencies = "CREATE TABLE IF NOT EXISTS agencies (\n"
                + " agency_id TEXT PRIMARY KEY,\n"
                + " agency_name TEXT NOT NULL,\n"
                + " agency_url TEXT NOT NULL,\n"
                + " agency_timezone TEXT NOT NULL,\n"
                + " agency_phone TEXT\n"
                + ");";

        // SQL statement for creating the busroutes table
        String sqlBusroutes = "CREATE TABLE IF NOT EXISTS busroutes (\n"
                + " route_id INTEGER PRIMARY KEY,\n"
                + " agency_id TEXT NOT NULL,\n"
                + " route_short_name TEXT,\n"
                + " route_long_name TEXT,\n"
                + " route_desc TEXT,\n"
                + " route_type INTEGER,\n"
                + " route_color TEXT,\n"
                + " route_text_color TEXT,\n"
                + " route_url TEXT,\n"
                + " FOREIGN KEY (agency_id) REFERENCES agencies(agency_id)\n"
                + ");";

        // SQL statement for creating the shapes table
        String sqlShapes = "CREATE TABLE IF NOT EXISTS shapes (\n"
                + " shape_id INTEGER,\n"
                + " shape_pt_sequence INTEGER,\n"
                + " shape_pt_lat REAL,\n"
                + " shape_pt_lon REAL,\n"
                + " shape_dist_traveled REAL,\n"
                + " PRIMARY KEY (shape_id, shape_pt_sequence)\n"
                + ");";

        // SQL statement for creating the stops table
        String sqlStops = "CREATE TABLE IF NOT EXISTS stops (\n"
                + " stop_id TEXT PRIMARY KEY,\n"
                + " stop_code INTEGER,\n"
                + " stop_name TEXT NOT NULL,\n"
                + " stop_lat REAL,\n"
                + " stop_lon REAL,\n"
                + " location_type INTEGER,\n"
                + " parent_station TEXT,\n"
                + " stop_timezone TEXT,\n"
                + " wheelchair_boarding INTEGER,\n"
                + " platform_code TEXT,\n"
                + " zone_id TEXT\n"
                + ");";

        // SQL statement for creating the stoptimes table
        String sqlStoptimes = "CREATE TABLE IF NOT EXISTS stoptimes (\n"
                + " trip_id INTEGER,\n"
                + " stop_id TEXT,\n"
                + " arrival_time TEXT,\n"
                + " departure_time TEXT,\n"
                + " stop_sequence INTEGER,\n"
                + " pickup_type INTEGER,\n"
                + " drop_off_type INTEGER,\n"
                + " timepoint INTEGER,\n"
                + " shape_dist_traveled REAL,\n"
                + " fare_units_traveled REAL,\n"
                + " PRIMARY KEY (trip_id, stop_id, stop_sequence),\n"
                + " FOREIGN KEY (trip_id) REFERENCES trips(trip_id),\n"
                + " FOREIGN KEY (stop_id) REFERENCES stops(stop_id)\n"
                + ");";

        // SQL statement for creating the transfers table
        String sqlTransfers = "CREATE TABLE IF NOT EXISTS transfers (\n"
                + " from_stop_id TEXT,\n"
                + " to_stop_id TEXT,\n"
                + " from_route_id INTEGER,\n"
                + " to_route_id INTEGER,\n"
                + " from_trip_id INTEGER,\n"
                + " to_trip_id INTEGER,\n"
                + " transfer_type INTEGER,\n"
                + " min_transfer_time INTEGER,\n"
                + " PRIMARY KEY (from_stop_id, to_stop_id, transfer_type),\n"
                + " FOREIGN KEY (from_stop_id) REFERENCES stops(stop_id),\n"
                + " FOREIGN KEY (to_stop_id) REFERENCES stops(stop_id),\n"
                + " FOREIGN KEY (from_route_id) REFERENCES busroutes(route_id),\n"
                + " FOREIGN KEY (to_route_id) REFERENCES busroutes(route_id),\n"
                + " FOREIGN KEY (from_trip_id) REFERENCES trips(trip_id),\n"
                + " FOREIGN KEY (to_trip_id) REFERENCES trips(trip_id)\n"
                + ");";

        // SQL statement for creating the trips table
        String sqlTrips = "CREATE TABLE IF NOT EXISTS trips (\n"
                + " trip_id INTEGER PRIMARY KEY,\n"
                + " route_id INTEGER NOT NULL,\n"
                + " service_id INTEGER,\n"
                + " realtime_trip_id TEXT,\n"
                + " trip_headsign TEXT,\n"
                + " trip_short_name TEXT,\n"
                + " trip_long_name TEXT,\n"
                + " direction_id INTEGER,\n"
                + " block_id TEXT,\n"
                + " shape_id INTEGER,\n"
                + " wheelchair_accessible INTEGER,\n"
                + " bikes_allowed INTEGER,\n"
                + " FOREIGN KEY (route_id) REFERENCES busroutes(route_id),\n"
                + " FOREIGN KEY (shape_id) REFERENCES shapes(shape_id)\n"
                + ");";

        // SQL statements for creating indexes for the bus routes tables
        String sqlIndexes = """
                -- Indexes on the 'stops' table for proximity searches
                CREATE INDEX IF NOT EXISTS idx_stops_lat_lon ON stops(stop_lat, stop_lon);

                -- Indexes on foreign keys in 'busroutes' to improve join performance with 'agencies'
                CREATE INDEX IF NOT EXISTS idx_busroutes_agency_id ON busroutes(agency_id);

                -- Indexes on foreign keys in 'stoptimes' to improve join performance with 'trips' and 'stops'
                CREATE INDEX IF NOT EXISTS idx_stoptimes_trip_id ON stoptimes(trip_id);
                CREATE INDEX IF NOT EXISTS idx_stoptimes_stop_id ON stoptimes(stop_id);

                -- Indexes on foreign keys in 'transfers' for quick look-up of stop and route connections
                CREATE INDEX IF NOT EXISTS idx_transfers_from_stop_id ON transfers(from_stop_id);
                CREATE INDEX IF NOT EXISTS idx_transfers_to_stop_id ON transfers(to_stop_id);
                CREATE INDEX IF NOT EXISTS idx_transfers_from_route_id ON transfers(from_route_id);
                CREATE INDEX IF NOT EXISTS idx_transfers_to_route_id ON transfers(to_route_id);
                CREATE INDEX IF NOT EXISTS idx_transfers_from_trip_id ON transfers(from_trip_id);
                CREATE INDEX IF NOT EXISTS idx_transfers_to_trip_id ON transfers(to_trip_id);

                -- Indexes on 'trips' to improve joins on 'busroutes' and 'shapes'
                CREATE INDEX IF NOT EXISTS idx_trips_route_id ON trips(route_id);
                CREATE INDEX IF NOT EXISTS idx_trips_shape_id ON trips(shape_id);
                """;

        try (Connection connection = datasource.getConnection()) {
            // Use the connection for your operation
            Statement stmt = connection.createStatement();
            // Create tables
            stmt.execute(sqlDistrict);
            stmt.execute(sqlDistrictPostalCodes);
            stmt.execute(sqlPostcodes);
            stmt.execute(sqlNeighborhood);
            stmt.execute(sqlAgencies);
            stmt.execute(sqlBusroutes);
            stmt.execute(sqlShapes);
            stmt.execute(sqlStops);
            stmt.execute(sqlStoptimes);
            stmt.execute(sqlTransfers);
            stmt.execute(sqlTrips);
            stmt.execute(sqlIndexes);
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
        String sql = "SELECT COUNT(*) FROM shapes;";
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
        String insertDistrictSql = "INSERT OR REPLACE INTO district (key, name) VALUES (?, ?);";
        String insertPostalCodeSql = "INSERT OR REPLACE INTO district_postalcodes (district_key, postalcode) VALUES (?, ?);";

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
        String sql = "INSERT OR REPLACE INTO postcodes(key, number, longitude, latitude) VALUES(?, ?, ?, ?);";

        try (Connection connection = datasource.getConnection();
                PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, postcode.getPostalCode());
            pstmt.setInt(2, postcode.getPostalCodeNumber());
            pstmt.setDouble(3, postcode.getCoordinate().getLongitude());
            pstmt.setDouble(4, postcode.getCoordinate().getLatitude());
            pstmt.executeUpdate();
        }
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
        String sql = "INSERT OR REPLACE INTO neighborhood(key, name, district_key, start_postcode, end_postcode) VALUES(?, ?, ?, ?, ?)";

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
        String insertAgencySql = "INSERT OR REPLACE INTO agencies (agency_id, agency_name, agency_url, agency_timezone, agency_phone) VALUES (?, ?, ?, ?, ?);";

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
        String insertBusRouteSql = "INSERT OR REPLACE INTO busroutes (route_id, agency_id, route_short_name, route_long_name, route_desc, route_type, route_color, route_text_color, route_url) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?);";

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
        String insertShapeSql = "INSERT OR REPLACE INTO shapes (shape_id, shape_pt_sequence, shape_pt_lat, shape_pt_lon, shape_dist_traveled) VALUES (?, ?, ?, ?, ?);";

        Connection connection = dataSource.getConnection();
        try {
            connection.setAutoCommit(false); // Disable auto-commit

            PreparedStatement insertShapeStmt = connection.prepareStatement(insertShapeSql);

            for (Shape shape : shapes) {
                insertShapeStmt.setInt(1, shape.getShapeId());
                insertShapeStmt.setInt(2, shape.getShapePtSequence());
                insertShapeStmt.setDouble(3, shape.getShapePtLat());
                insertShapeStmt.setDouble(4, shape.getShapePtLon());
                insertShapeStmt.setDouble(5, shape.getShapeDistTraveled());
                insertShapeStmt.addBatch(); // Add to batch
            }

            insertShapeStmt.executeBatch(); // Execute all inserts as a single batch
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
        String insertStopSql = "INSERT OR REPLACE INTO stops (stop_id, stop_code, stop_name, stop_lat, stop_lon, location_type, parent_station, stop_timezone, wheelchair_boarding, platform_code, zone_id) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?);";

        try (Connection connection = dataSource.getConnection()) {
            // Start a transaction
            connection.setAutoCommit(false);

            try (PreparedStatement insertStopStmt = connection.prepareStatement(insertStopSql)) {
                for (Stop stop : stops) {
                    insertStopStmt.setString(1, stop.getStopId());
                    if (stop.getStopCode() != null) {
                        insertStopStmt.setInt(2, stop.getStopCode());
                    } else {
                        insertStopStmt.setNull(2, java.sql.Types.INTEGER);
                    }
                    insertStopStmt.setString(3, stop.getStopName());
                    insertStopStmt.setDouble(4, stop.getStopLat());
                    insertStopStmt.setDouble(5, stop.getStopLon());
                    if (stop.getLocationType() == null) {
                        insertStopStmt.setNull(6, java.sql.Types.INTEGER);
                    } else {
                        insertStopStmt.setInt(6, stop.getLocationType());
                    }
                    insertStopStmt.setString(7, stop.getParentStation());
                    insertStopStmt.setString(8, stop.getStopTimezone());
                    if (stop.getWheelchairBoarding() == null) {
                        insertStopStmt.setNull(9, java.sql.Types.INTEGER);
                    } else {
                        insertStopStmt.setInt(9, stop.getWheelchairBoarding());
                    }
                    insertStopStmt.setString(10, stop.getPlatformCode());
                    insertStopStmt.setString(11, stop.getZoneId());
                    insertStopStmt.addBatch(); // Add to batch
                }
                insertStopStmt.executeBatch(); // Execute all inserts as a single batch
            } catch (SQLException e) {
                connection.rollback(); // Rollback transaction if the stop insertion fails
                throw e;
            }

            // Commit the transaction
            connection.commit();
            // Restore the default behavior
            connection.setAutoCommit(true);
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
        String insertStopTimeSql = "INSERT OR REPLACE INTO stoptimes (trip_id, stop_sequence, stop_id, stop_headsign, arrival_time, departure_time, pickup_type, drop_off_type, timepoint, shape_dist_traveled, fare_units_traveled) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?);";

        try (Connection connection = dataSource.getConnection()) {
            // Start a transaction
            connection.setAutoCommit(false);

            try (PreparedStatement insertStopTimeStmt = connection.prepareStatement(insertStopTimeSql)) {
                for (StopTime stopTime : stopTimes) {
                    insertStopTimeStmt.setInt(1, stopTime.getTripId());
                    insertStopTimeStmt.setInt(2, stopTime.getStopSequence());
                    insertStopTimeStmt.setString(3, stopTime.getStopId());
                    insertStopTimeStmt.setString(4, stopTime.getStopHeadSign());
                    insertStopTimeStmt.setString(5, stopTime.getArrivalTime());
                    insertStopTimeStmt.setString(6, stopTime.getDepartureTime());

                    // Check if the value is null before setting it, or setNull for nullable
                    // integers
                    if (stopTime.getPickupType() != null) {
                        insertStopTimeStmt.setInt(7, stopTime.getPickupType());
                    } else {
                        insertStopTimeStmt.setNull(7, java.sql.Types.INTEGER);
                    }

                    if (stopTime.getDropOffType() != null) {
                        insertStopTimeStmt.setInt(8, stopTime.getDropOffType());
                    } else {
                        insertStopTimeStmt.setNull(8, java.sql.Types.INTEGER);
                    }

                    if (stopTime.getTimepoint() != null) {
                        insertStopTimeStmt.setInt(9, stopTime.getTimepoint());
                    } else {
                        insertStopTimeStmt.setNull(9, java.sql.Types.INTEGER);
                    }

                    // Handling doubles which can accept nulls directly since JDBC handles null for
                    // Double correctly
                    insertStopTimeStmt.setObject(10, stopTime.getShapeDistTraveled(), java.sql.Types.DOUBLE);
                    insertStopTimeStmt.setObject(11, stopTime.getFareUnitsTraveled(), java.sql.Types.DOUBLE);

                    insertStopTimeStmt.addBatch(); // Add to batch
                }
                insertStopTimeStmt.executeBatch(); // Execute all inserts as a single batch
            } catch (SQLException e) {
                connection.rollback(); // Rollback transaction if the stop time insertion fails
                throw e;
            }

            // Commit the transaction
            connection.commit();
            // Restore the default behavior
            connection.setAutoCommit(true);
        }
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
                    insertTransferStmt.setInt(3, transfer.getFromRouteId());
                    insertTransferStmt.setInt(4, transfer.getToRouteId());
                    insertTransferStmt.setInt(5, transfer.getFromTripId());
                    insertTransferStmt.setInt(6, transfer.getToTripId());

                    if (transfer.getTransferType() == null) {
                        insertTransferStmt.setNull(7, java.sql.Types.INTEGER);
                    } else {
                        insertTransferStmt.setInt(7, transfer.getTransferType());
                    }

                    if (transfer.getMinTransferTime() == null) {
                        insertTransferStmt.setNull(8, java.sql.Types.INTEGER);
                    } else {
                        insertTransferStmt.setInt(8, transfer.getMinTransferTime());
                    }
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
        String insertTripSql = "INSERT OR REPLACE INTO trips (trip_id, route_id, service_id, realtime_trip_id, trip_headsign, trip_short_name, trip_long_name, direction_id, block_id, shape_id, wheelchair_accessible, bikes_allowed) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?);";

        try (Connection connection = dataSource.getConnection()) {
            // Start a transaction
            connection.setAutoCommit(false);

            try (PreparedStatement insertTripStmt = connection.prepareStatement(insertTripSql)) {
                for (Trip trip : trips) {
                    insertTripStmt.setInt(1, trip.getTripId());
                    insertTripStmt.setInt(2, trip.getRouteId());
                    insertTripStmt.setInt(3, trip.getServiceId());
                    insertTripStmt.setString(4, trip.getRealtimeTripId());
                    insertTripStmt.setString(5, trip.getTripHeadsign());
                    insertTripStmt.setString(6, trip.getTripShortName());
                    insertTripStmt.setString(7, trip.getTripLongName());
                    if (trip.getDirectionId() == null) {
                        insertTripStmt.setNull(8, java.sql.Types.INTEGER);
                    } else {
                        insertTripStmt.setInt(8, trip.getDirectionId());
                    }
                    insertTripStmt.setString(9, trip.getBlockId());
                    insertTripStmt.setString(10, trip.getShapeId());

                    if (trip.getWheelchairAccessible() == null) {
                        insertTripStmt.setNull(11, java.sql.Types.INTEGER);
                    } else {
                        insertTripStmt.setInt(11, trip.getWheelchairAccessible());
                    }

                    if (trip.getBikesAllowed() == null) {
                        insertTripStmt.setNull(12, java.sql.Types.INTEGER);
                    } else {
                        insertTripStmt.setInt(12, trip.getBikesAllowed());
                    }
                    insertTripStmt.addBatch(); // Add to batch
                }
                insertTripStmt.executeBatch(); // Execute all inserts as a single batch
            } catch (SQLException e) {
                connection.rollback(); // Rollback transaction if the trip insertion fails
                throw e;
            }

            // Commit the transaction
            connection.commit();
            // Restore the default behavior
            connection.setAutoCommit(true);
        }
    }
}
