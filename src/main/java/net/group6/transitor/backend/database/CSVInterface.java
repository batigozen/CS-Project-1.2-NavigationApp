package net.group6.transitor.backend.database;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class CSVInterface {
    /**
     * Take the zip code file and turn it into an array. Note: The first columns
     * refers to zip, second latitude, and third longitude
     * 
     * @param filePath Path to the file that contains zip codes
     * @return Return the array that contains all lines of zip code file
     */
    public static String[][] openAndReadCSV(String filePath) {
        List<String[]> data = new ArrayList<>(); // Define the ArrayList

        // Read the file and add the columns to the ArrayList
        try {
            BufferedReader reader = new BufferedReader(new FileReader(filePath));
            String line;
            while ((line = reader.readLine()) != null) {
                String[] columns = line.split(";"); // Seperate the line with ";"
                data.add(columns);

            }
            reader.close();
        } catch (IOException e) {
            System.err.println("ZIP CSV file not found");
        }

        String[][] dataArray = data.toArray(new String[0][]); // ArrayList to Array

        return dataArray;
    }

    /**
     * Open and write the CSV file
     * 
     * @param filePath The path to the file that will be written
     */
    public static void openAndWriteCSV(String filePath, String[][] dataArray) {
        try {
            BufferedWriter writer = new BufferedWriter(new FileWriter(filePath));

            // Write initial row with "Zip;Latitude;Longitude"
            writer.write("Zip;Latitude;Longitude");

            for (String[] row : dataArray) {
                writer.write(row[0] + ";" + row[1] + ";" + row[2]);
                writer.newLine();
            }
            writer.close();
        } catch (IOException e) {
            System.err.println("Error writing to CSV file");
        }
    }
}
