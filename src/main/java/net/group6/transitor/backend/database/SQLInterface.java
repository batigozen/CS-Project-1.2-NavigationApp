package net.group6.transitor.backend.database;

import java.io.File;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import javax.sql.DataSource;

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
    public static void insertDistrict(DataSource datasource, int key, String name) throws SQLException {
        String sql = "INSERT INTO district(key, name) VALUES(?, ?);";

        try (Connection connection = datasource.getConnection();
                PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, key);
            pstmt.setString(2, name);
            pstmt.executeUpdate();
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
     * Reads all districts from the database.
     *
     * @param datasource the data source
     * @throws SQLException if an SQL exception occurs
     */
    public static void readDistricts(DataSource datasource) throws SQLException {
        String sql = "SELECT * FROM district;";

        try (Connection connection = datasource.getConnection();
                PreparedStatement pstmt = connection.prepareStatement(sql);
                ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                System.out.println("District Key: " + rs.getInt("key") + " Name: " + rs.getString("name"));
            }
        }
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

    // Insert data into SQL Tables

    // Retrieve data from SQL Tables
}
