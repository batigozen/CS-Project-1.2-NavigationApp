package net.group6.transitor.backend.database;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import java.io.File;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.ResultSet;
import java.sql.SQLException;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

public class SQLInterfaceTest {

    @BeforeAll
    static void setup() {
        // Create the database directory if it doesn't exist
        File directory = new File("database");
        if (!directory.exists()) {
            directory.mkdir();
        }
    }

    @AfterAll
    static void cleanup() {
        // Delete the database file if it exists
        File file = new File("database/test.db");
        if (file.exists()) {
            file.delete();
        }
    }

    @Test
    void testConnect() {

        SQLInterface.connect("test.db");

        // Check if the database was created
        File file = new File("database/test.db");
        assertTrue(file.exists());
    }

    @Test
    void testCreateTables() {
        // Get a connection to the database
        try (Connection conn = SQLInterface.connect("test.db")) {

            // Assuming createTables method doesn't throw any exception when successful
            assertDoesNotThrow(() -> SQLInterface.createTables(conn));
            // Check for the existence of each table
            DatabaseMetaData dbm = conn.getMetaData();
            ResultSet tables = dbm.getTables(null, null, "district", null);
            assertTrue(tables.next(), "Table 'district' should be created");

            tables = dbm.getTables(null, null, "postcodes", null);
            assertTrue(tables.next(), "Table 'postcodes' should be created");

            tables = dbm.getTables(null, null, "neighborhood", null);
            assertTrue(tables.next(), "Table 'neighborhood' should be created");

            // Optionally, you can extend this test to check for the existence of the
            // foreign keys
            ResultSet foreignKeys = dbm.getImportedKeys(null, null, "neighborhood");
            int fkCount = 0;
            while (foreignKeys.next()) {
                String fkTableName = foreignKeys.getString("PKTABLE_NAME");
                if ("district".equals(fkTableName) || "postcodes".equals(fkTableName)) {
                    fkCount++;
                }
            }
            assertEquals(3, fkCount, "There should be three foreign keys in 'neighborhood' table");

            // Close ResultSet
            foreignKeys.close();
        } catch (SQLException e) {
            fail("SQLException should not be thrown: " + e.getMessage());
        }
    }
}
