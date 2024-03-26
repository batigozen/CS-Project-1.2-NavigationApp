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

import javax.sql.DataSource;

import net.group6.transitor.backend.models.District;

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
    public static void createTables(DataSource datasource) {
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
                + " key INTEGER PRIMARY KEY,\n"
                + " name TEXT,\n"
                + " district_key INTEGER,\n"
                + " start_postcode TEXT,\n"
                + " end_postcode TEXT,\n"
                + " FOREIGN KEY (district_key) REFERENCES district(key),\n"
                + " FOREIGN KEY (start_postcode) REFERENCES postcodes(key),\n"
                + " FOREIGN KEY (end_postcode) REFERENCES postcodes(key)\n"
                + ");";

        try (Connection connection = datasource.getConnection()) {
            // Use the connection for your operation
            Statement stmt = connection.createStatement();
            // Create tables
            stmt.execute(sqlDistrict);
            stmt.execute(sqlDistrictPostalCodes);
            stmt.execute(sqlPostcodes);
            stmt.execute(sqlNeighborhood);
            System.out.println("Tables have been created.");
        } catch (Exception e) {
            // Handle the exception
            System.out.println(e.getMessage());
        }
    }

    /**
     * Inserts a district into the database.
     *
     * @param datasource the data source
     * @param key        the key
     * @param name       the name
     * @throws SQLException if an SQL exception occurs
     */
    public static void insertDistrict(DataSource dataSource, String districtName,
            List<Integer> postalCodes) throws SQLException {
        String insertDistrictSql = "INSERT INTO district (name) VALUES (?);";
        String insertPostalCodeSql = "INSERT INTO district_postalcodes (district_key, postalcode) VALUES (?, ?);";

        try (Connection connection = dataSource.getConnection()) {
            // Disable auto-commit for transactional integrity
            connection.setAutoCommit(false);

            try (PreparedStatement insertDistrictStmt = connection.prepareStatement(insertDistrictSql,
                    Statement.RETURN_GENERATED_KEYS)) {
                insertDistrictStmt.setString(1, districtName);
                int affectedRows = insertDistrictStmt.executeUpdate();

                if (affectedRows == 0) {
                    throw new SQLException("Creating district failed, no rows affected.");
                }

                try (ResultSet generatedKeys = insertDistrictStmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        int districtKey = generatedKeys.getInt(1);

                        try (PreparedStatement insertPostalCodeStmt = connection
                                .prepareStatement(insertPostalCodeSql)) {
                            for (Integer postalCode : postalCodes) {
                                insertPostalCodeStmt.setInt(1, districtKey);
                                insertPostalCodeStmt.setInt(2, postalCode);
                                insertPostalCodeStmt.addBatch();
                            }
                            insertPostalCodeStmt.executeBatch();
                        }
                    } else {
                        throw new SQLException("Creating district failed, no ID obtained.");
                    }
                }

                // Commit transaction
                connection.commit();
            } catch (SQLException ex) {
                connection.rollback();
                throw ex;
            } finally {
                connection.setAutoCommit(true);
            }
        }
    }

    /**
     * Inserts a postcode into the database.
     *
     * @param datasource the data source
     * @param key        the key
     * @param number     the number
     * @param longitude  the longitude
     * @param latitude   the latitude
     * @throws SQLException if an SQL exception occurs
     */
    public static void insertPostcode(DataSource datasource, String key, int number, double longitude, double latitude)
            throws SQLException {
        String sql = "INSERT INTO postcodes(key, number, longitude, latitude) VALUES(?, ?, ?, ?);";

        try (Connection connection = datasource.getConnection();
                PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, key);
            pstmt.setInt(2, number);
            pstmt.setDouble(3, longitude);
            pstmt.setDouble(4, latitude);
            pstmt.executeUpdate();
        }
    }

    /**
     * Inserts a neighborhood into the database.
     *
     * @param datasource    the data source
     * @param key           the key
     * @param name          the name
     * @param districtKey   the district key
     * @param startPostcode the start postcode
     * @param endPostcode   the end postcode
     * @throws SQLException if an SQL exception occurs
     */
    public static void insertNeighborhood(DataSource datasource, int key, String name, int districtKey,
            String startPostcode,
            String endPostcode) throws SQLException {
        String sql = "INSERT INTO neighborhood(key, name, district_key, start_postcode, end_postcode) VALUES(?, ?, ?, ?, ?);";

        try (Connection connection = datasource.getConnection();
                PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, key);
            pstmt.setString(2, name);
            pstmt.setInt(3, districtKey);
            pstmt.setString(4, startPostcode);
            pstmt.setString(5, endPostcode);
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
    public static String[] readPostcode(DataSource dataSource, String postcodeKey) throws SQLException {
        String[] postcodeDetails = null;
        String sql = "SELECT p.key AS postcode_key, p.number, p.longitude, p.latitude, " +
                "n.key AS neighborhood_key, n.name AS neighborhood_name, " +
                "d.key AS district_key, d.name AS district_name " +
                "FROM postcodes p " +
                "JOIN neighborhood n ON p.key = n.start_postcode OR p.key = n.end_postcode " +
                "JOIN district d ON n.district_key = d.key " +
                "WHERE p.key = ?;";

        try (Connection connection = dataSource.getConnection();
                PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, postcodeKey);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    postcodeDetails = new String[] {
                            rs.getString("postcode_key"),
                            String.valueOf(rs.getInt("number")),
                            String.valueOf(rs.getDouble("longitude")),
                            String.valueOf(rs.getDouble("latitude")),
                            String.valueOf(rs.getInt("neighborhood_key")),
                            rs.getString("neighborhood_name"),
                            String.valueOf(rs.getInt("district_key")),
                            rs.getString("district_name")
                    };
                }
            }
        }
        return postcodeDetails;
    }

    /**
     * Reads all districts from the database.
     *
     * @param datasource the data source
     * @throws SQLException if an SQL exception occurs
     */
    public static Map<String, List<Integer>> readDistricts(DataSource dataSource) throws SQLException {
        Map<String, List<Integer>> districtPostalCodes = new HashMap<>();
        String sql = "SELECT d.name AS district_name, dp.postalcode " +
                "FROM district d " +
                "LEFT JOIN district_postalcodes dp ON d.key = dp.district_key " +
                "ORDER BY d.name, dp.postalcode;";

        try (Connection connection = dataSource.getConnection();
                PreparedStatement pstmt = connection.prepareStatement(sql);
                ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                String districtName = rs.getString("district_name");
                int postalCode = rs.getInt("postalcode");
                if (postalCode == 0 && rs.wasNull()) {
                    // Handle case where district might have no postal codes
                    postalCode = -1; // or use another placeholder to indicate no postal codes
                }

                districtPostalCodes.computeIfAbsent(districtName, k -> new ArrayList<>()).add(postalCode);
            }
        }
        return districtPostalCodes;
    }

    /**
     * Reads all postcodes from the database.
     *
     * @param dataSource the data source
     * @return a list of postcodes
     * @throws SQLException if an SQL exception occurs
     */
    public static List<String[]> readPostcodes(DataSource dataSource) throws SQLException {
        List<String[]> postcodes = new ArrayList<>();
        String sql = "SELECT * FROM postcodes;";

        try (Connection connection = dataSource.getConnection();
                PreparedStatement pstmt = connection.prepareStatement(sql);
                ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                postcodes.add(new String[] {
                        rs.getString("key"),
                        String.valueOf(rs.getInt("number")),
                        String.valueOf(rs.getDouble("longitude")),
                        String.valueOf(rs.getDouble("latitude"))
                });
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
    public static List<String[]> readNeighborhoods(DataSource dataSource) throws SQLException {
        List<String[]> neighborhoods = new ArrayList<>();
        String sql = "SELECT n.key, n.name, n.district_key, n.start_postcode, n.end_postcode, d.name AS district_name "
                +
                "FROM neighborhood n " +
                "JOIN district d ON n.district_key = d.key;";

        try (Connection connection = dataSource.getConnection();
                PreparedStatement pstmt = connection.prepareStatement(sql);
                ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                neighborhoods.add(new String[] {
                        String.valueOf(rs.getInt("key")),
                        rs.getString("name"),
                        String.valueOf(rs.getInt("district_key")),
                        rs.getString("start_postcode"),
                        rs.getString("end_postcode"),
                        rs.getString("district_name")
                });
            }
        }
        return neighborhoods;
    }

    /**
     * Reads all postcodes for a neighborhood from the database.
     *
     * @param dataSource       the data source
     * @param neighborhoodName the neighborhood name
     * @return a list of postcodes
     * @throws SQLException if an SQL exception occurs
     */
    public static List<String[]> readPostcodesForNeighborhood(DataSource dataSource, String neighborhoodName)
            throws SQLException {
        List<String[]> postcodes = new ArrayList<>();
        String sql = "SELECT p.* FROM postcodes p " +
                "JOIN neighborhood n ON p.key = n.start_postcode OR p.key = n.end_postcode " +
                "WHERE n.name = ? " +
                "ORDER BY p.key;"; // Ordering by the postcode key

        try (Connection connection = dataSource.getConnection();
                PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, neighborhoodName);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    postcodes.add(new String[] {
                            rs.getString("key"),
                            String.valueOf(rs.getInt("number")),
                            String.valueOf(rs.getDouble("longitude")),
                            String.valueOf(rs.getDouble("latitude"))
                    });
                }
            }
        }
        return postcodes;
    }

    /**
     * Reads all postcodes for a district from the database.
     *
     * @param dataSource   the data source
     * @param districtName the district name
     * @return a list of postcodes
     * @throws SQLException if an SQL exception occurs
     */
    public static List<String[]> readPostcodesForDistrict(DataSource dataSource, String districtName)
            throws SQLException {
        List<String[]> postcodes = new ArrayList<>();
        // SQL query to select postcodes from a specific district, ordered by postcode
        // key.
        // Assumes a relationship between postcodes and districts through the
        // neighborhood table.
        String sql = "SELECT p.* FROM postcodes p " +
                "JOIN neighborhood n ON p.key = n.start_postcode OR p.key = n.end_postcode " +
                "JOIN district d ON n.district_key = d.key " +
                "WHERE d.name = ? " +
                "ORDER BY p.key;";

        try (Connection connection = dataSource.getConnection();
                PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, districtName);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    postcodes.add(new String[] {
                            rs.getString("key"),
                            String.valueOf(rs.getInt("number")),
                            String.valueOf(rs.getDouble("longitude")),
                            String.valueOf(rs.getDouble("latitude"))
                    });
                }
            }
        }
        return postcodes;
    }

    // Insert data into SQL Tables

    // Retrieve data from SQL Tables
}
