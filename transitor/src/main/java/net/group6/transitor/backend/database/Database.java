package net.group6.transitor.backend.database;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;

public class Database {
    // Open CSV file and read
    public void openAndReadCSV(String filePath) {
        try {
            BufferedReader reader = new BufferedReader(new FileReader(filePath));
            String line;
            while ((line = reader.readLine()) != null) {
                String[] columns = line.split(",");
                // Process the columns as needed
            }
            reader.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // Write to CSV file

    // Read from API (Phase 1)

    // Read from database (Phase 2)

    // Write into database (Phase 2)

    // Load HashMap

}
