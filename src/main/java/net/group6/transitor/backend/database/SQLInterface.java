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
                + " stop_id INTEGER PRIMARY KEY,\n"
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
                + " stop_id INTEGER,\n"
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
                + " from_stop_id INTEGER,\n"
                + " to_stop_id INTEGER,\n"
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
            Logger.info("Tables have been created.");
        } catch (Exception e) {
            // Handle the exception
            Logger.error(e.getMessage());
            throw e;
        }
    }

    /**
     * Return the number of postcodes in the database.
     *
     * @param conn the database connection
     */
    public static int getPostCodeCount(HikariDataSource datasource)
            throws SQLException {
        String sql = "SELECT COUNT(*) FROM postcodes;";
        int count = 0;
        try (Connection connection = datasource.getConnection();
                PreparedStatement pstmt = connection.prepareStatement(sql)) {
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    count = rs.getInt(1);
                }
            }
        }
        return count;
    }

    /**
     * Return the number of districts in the database.
     *
     * @param conn the database connection
     */
    public static int getDistrictCount(HikariDataSource datasource)
            throws SQLException {
        String sql = "SELECT COUNT(*) FROM district;";
        int count = 0;
        try (Connection connection = datasource.getConnection();
                PreparedStatement pstmt = connection.prepareStatement(sql)) {
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    count = rs.getInt(1);
                }
            }
        }
        return count;
    }

    /**
     * Return the number of neighborhoods in the database.
     *
     * @param conn the database connection
     */
    public static int getNeighborhoodCount(HikariDataSource datasource)
            throws SQLException {
        String sql = "SELECT COUNT(*) FROM neighborhood;";
        int count = 0;
        try (Connection connection = datasource.getConnection();
                PreparedStatement pstmt = connection.prepareStatement(sql)) {
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    count = rs.getInt(1);
                }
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

        try (Connection connection = datasource.getConnection();
                PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, neighbourhood.getId());
            pstmt.setString(2, neighbourhood.getName());
            pstmt.setInt(3, neighbourhood.getDistrictKey());
            pstmt.setString(4, neighbourhood.getStart());
            pstmt.setString(5, neighbourhood.getEnd());
            pstmt.executeUpdate();
        }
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

    public static void insertAgency(HikariDataSource dataSource, Agency agency) throws SQLException {
        return;
    }

    public static void insertBusRoute(HikariDataSource dataSource, BusRoute busRoute) throws SQLException {
        return;
    }

    public static void insertShape(HikariDataSource dataSource, Shape shape) throws SQLException {
        return;
    }

    public static void insertStop(HikariDataSource dataSource, Stop stop) throws SQLException {
        return;
    }

    public static void insertStopTime(HikariDataSource dataSource, StopTime stopTime) throws SQLException {
        return;
    }

    public static void insertTransfer(HikariDataSource dataSource, Transfer transfer) throws SQLException {
        return;
    }

    public static void insertTrip(HikariDataSource dataSource, Trip trip) throws SQLException {
        return;
    }
}
