package net.group6.transitor.backend.database;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.File;

import org.junit.jupiter.api.Test;

public class SQLInterfaceTest {

    @Test
    void createNewDatabase() {
        SQLInterface sqlInterface = new SQLInterface() {
        };
        sqlInterface.createNewDatabase("test.db");

        // Check if the database was created
        File file = new File("database/test.db");
        assertTrue(file.exists());
    }
}
