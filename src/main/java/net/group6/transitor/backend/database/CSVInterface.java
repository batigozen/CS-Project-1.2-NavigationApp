package net.group6.transitor.backend.database;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import net.group6.transitor.backend.models.Coordinate;
import net.group6.transitor.backend.models.District;
import net.group6.transitor.backend.models.Neighbourhood;
import net.group6.transitor.backend.models.PostCode;
import net.group6.transitor.backend.utils.Utils;

public class CSVInterface {
    /**
     * Read the postal codes from the CSV file
     * 
     * @param filePath Path to the file that contains postal codes
     * @return Return the list of postal codes
     */
    public static List<PostCode> readPostcodes(String filePath) {
        List<PostCode> postcodes = new ArrayList<>();
        String[][] data = openAndReadCSV(filePath);

        for (String[] row : data) {
            postcodes.add(new PostCode(row[0], Utils.getPostalCodeNumber(row[0]),
                    new Coordinate(Double.valueOf(row[1].replace(',', '.')),
                            Double.valueOf(row[2].replace(',', '.')))));
        }

        return postcodes;
    }

    /**
     * Read the districts from the CSV file
     * 
     * @param filePath Path to the file that contains districts
     * @return Return the list of districts
     */
    public static List<District> readDistricts(String filePath) {
        List<District> districts = new ArrayList<>();
        String[][] data = openAndReadCSV(filePath);

        for (String[] row : data) {
            // Parse district number
            String numberString = row[0].substring(6, 7);
            int number = Integer.valueOf(numberString);

            // Prase district name
            String name = row[0].substring(8);

            // Parse postal code range
            String[] range = row[1].replace(" ", "").split(",");
            int[] intRange = Arrays.stream(range)
                    .mapToInt(Integer::parseInt)
                    .toArray();

            // Add district
            districts.add(new District(number, name, intRange));
        }

        return districts;
    }

    // Read neighbourhoods per district
    public static List<Neighbourhood> readDistrictNeighbourhoods(String filePath, int districtNumber) {
        List<Neighbourhood> neighborhoods = new ArrayList<>();
        String[][] data = openAndReadCSV(filePath);

        for (String[] row : data) {
            // Parse neighborhood name
            String name = row[0];

            // Parse postal code start
            String start = row[1].replace(" ", "");

            // Parse postal code end
            String end = row[2].replace(" ", "");

            // Add district
            neighborhoods.add(
                    new Neighbourhood(String.format("%d-%s", districtNumber, name), name, start, end, districtNumber));
        }

        return neighborhoods;
    }

    /**
     * Load data from a csv file.
     * Consider the first row to be a header row (and ignore it).
     * 
     * @param filePath Path to the file that contains zip codes
     * @return Return the array that contains all lines of zip code file
     */
    private static String[][] openAndReadCSV(String filePath) {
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
        } catch (Exception e) {
            System.out.println("Issue reading CSV file");
        }

        data.remove(0);
        String[][] dataArray = data.toArray(new String[0][]); // ArrayList to Array
        return dataArray;
    }
}
