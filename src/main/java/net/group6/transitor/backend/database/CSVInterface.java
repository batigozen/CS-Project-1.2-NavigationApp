package net.group6.transitor.backend.database;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import net.group6.transitor.backend.models.routing.Coordinate;
import net.group6.transitor.backend.models.socioeconomic.Demographic;
import net.group6.transitor.backend.models.postcode.*;
import net.group6.transitor.utils.Utils;

public class CSVInterface {
    private final static int REMOVE_HEADER_1 = 1;
    private final static int REMOVE_HEADER_3 = 3;
    
    /**
     * Read the demographics from the CSV file
     * 
     * @param filePath Path to the file that contains demographics
     * @return Return the list of demographics
     */
    public static List<Demographic> readDemographics(String filePath) throws IOException {
        List<Demographic> demographics = new ArrayList<>();
        String[][] data = openAndReadCSV(filePath, REMOVE_HEADER_3);

        for (String[] row : data) {
            String postCode = row[0];
            int total = Integer.valueOf(row[1]);
            int upTo15 = Integer.valueOf(row[4]);
            int from15To25 = Integer.valueOf(row[5]);
            int from25To45 = Integer.valueOf(row[6]);
            int from45To65 = Integer.valueOf(row[7]);
            int olderThan65 = Integer.valueOf(row[8]);
            Demographic demo = new Demographic(postCode, total, upTo15, from15To25, from25To45, from45To65, olderThan65);
            demographics.add(demo);
        }

        return demographics;
    }
    /**
     * Read the postal codes from the CSV file
     * 
     * @param filePath Path to the file that contains postal codes
     * @return Return the list of postal codes
     */
    public static List<PostCode> readPostcodes(String filePath) throws IOException {
        List<PostCode> postcodes = new ArrayList<>();
        String[][] data = openAndReadCSV(filePath, REMOVE_HEADER_1);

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
    public static List<District> readDistricts(String filePath) throws IOException {
        List<District> districts = new ArrayList<>();
        String[][] data = openAndReadCSV(filePath, REMOVE_HEADER_1);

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

    /**
     * Read the neighbourhoods from the CSV file
     * 
     * @param filePath       Path to the file that contains neighbourhoods
     * @param districtNumber The number of the district
     * 
     * @return Return the list of neighbourhoods
     */
    public static List<Neighbourhood> readDistrictNeighbourhoods(String filePath, int districtNumber)
            throws IOException {
        List<Neighbourhood> neighborhoods = new ArrayList<>();
        String[][] data = openAndReadCSV(filePath, REMOVE_HEADER_1);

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
    private static String[][] openAndReadCSV(String filePath, int headers) throws IOException {
        List<String[]> data = new ArrayList<>(); // Define the ArrayList

        // Read the file and add the columns to the ArrayList
        BufferedReader reader = new BufferedReader(new FileReader(filePath));
        String line;
        while ((line = reader.readLine()) != null) {
            String[] columns = line.split(";"); // Seperate the line with ";"
            data.add(columns);
        }

        reader.close();
        for (int i = 0; i < headers; i++) {
            data.remove(0);  // Remove the header row
        }
        if(headers > 1) data.remove(data.size() - 1); // Remove the last row (empty row)

        String[][] dataArray = data.toArray(new String[headers][]); // ArrayList to Array
        return dataArray;
    }
}
