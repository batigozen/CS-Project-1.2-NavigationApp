package net.group6.transitor.backend.database;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import net.group6.transitor.backend.models.routing.Coordinate;
import net.group6.transitor.backend.models.postcode.*;
import net.group6.transitor.backend.models.bus.*;
import net.group6.transitor.utils.Logger;
import net.group6.transitor.utils.Utils;

public class CSVInterface {
    /**
     * Read the postal codes from the CSV file
     * 
     * @param filePath Path to the file that contains postal codes
     * @return Return the list of postal codes
     */
    public static List<PostCode> readPostcodes(String filePath) throws IOException {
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
    public static List<District> readDistricts(String filePath) throws IOException {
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

    public static List<Agency> readBusAgencies(String filePath) throws IOException {
        String[][] data = openAndReadTxt(filePath);
        List<Agency> agencies = new ArrayList<>();
        for (String[] row : data) {
            Agency agency = new Agency(row[0], row[1], row[2], row[3], row[4]);
            Logger.debug("Agency: %s".formatted(agency));
            agencies.add(agency);
        }
        return agencies;
    }

    public static List<BusRoute> readBusRoutes(String filePath) throws IOException {
        String[][] data = openAndReadTxt(filePath);
        List<BusRoute> routes = new ArrayList<>();
        for (String[] row : data) {
            BusRoute route = new BusRoute(Integer.parseInt(row[0]), row[1], row[2], row[3], Integer.parseInt(row[4]));
            Logger.debug("BusRoute: %s".formatted(route));
            routes.add(route);
        }
        return routes;
    }

    public static List<Shape> readShapes(String filePath) throws IOException {
        String[][] data = openAndReadTxt(filePath);
        List<Shape> shapes = new ArrayList<>();
        for (String[] row : data) {
            Shape shape = new Shape(Integer.parseInt(row[0]), Integer.parseInt(row[1]), Double.parseDouble(row[2]),
                    Double.parseDouble(row[3]), Double.parseDouble(row[4]));
            Logger.debug("Shape: %s".formatted(shape));
            shapes.add(shape);
        }
        return shapes;
    }

    public static List<Stop> readStops(String filePath) throws IOException {
        String[][] data = openAndReadTxt(filePath);
        List<Stop> stops = new ArrayList<>();
        for (String[] row : data) {
            Stop stop = new Stop(Integer.parseInt(row[0]), row[1], Double.parseDouble(row[2]),
                    Double.parseDouble(row[3]));
            Logger.debug("Stop: %s".formatted(stop));
            stops.add(stop);
        }
        return stops;
    }

    public static List<StopTime> readStopTimes(String filePath) throws IOException {
        String[][] data = openAndReadTxt(filePath);
        List<StopTime> stopTimes = new ArrayList<>();
        for (String[] row : data) {
            StopTime stopTime = new StopTime(
                    Integer.parseInt(row[0]), Integer.parseInt(row[1]), row[2], row[3],
                    Integer.parseInt(row[4]), Integer.parseInt(row[5]), Integer.parseInt(row[6]),
                    Integer.parseInt(row[7]), Double.parseDouble(row[8]), Double.parseDouble(row[9]));
            Logger.debug("StopTime: %s".formatted(stopTime));
            stopTimes.add(stopTime);
        }
        return stopTimes;
    }

    public static List<Transfer> readTransfers(String filePath) throws IOException {
        String[][] data = openAndReadTxt(filePath);
        List<Transfer> transfers = new ArrayList<>();
        for (String[] row : data) {
            Transfer transfer = new Transfer(Integer.parseInt(row[0]), Integer.parseInt(row[1]),
                    Integer.parseInt(row[2]), Integer.parseInt(row[3]));
            Logger.debug("Transfer: %s".formatted(transfer));
            transfers.add(transfer);
        }
        return transfers;
    }

    public static List<Trip> readTrips(String filePath) throws IOException {
        String[][] data = openAndReadTxt(filePath);
        List<Trip> trips = new ArrayList<>();
        for (String[] row : data) {
            Trip trip = new Trip(Integer.parseInt(row[0]), Integer.parseInt(row[1]), Integer.parseInt(row[2]), row[3],
                    Integer.parseInt(row[4]));
            Logger.debug("Trip: %s".formatted(trip));
            trips.add(trip);
        }
        return trips;
    }

    /**
     * Load data from a csv file.
     * Consider the first row to be a header row (and ignore it).
     * 
     * @param filePath Path to the file that contains zip codes
     * @return Return the array that contains all lines of zip code file
     */
    private static String[][] openAndReadCSV(String filePath) throws IOException {
        List<String[]> data = new ArrayList<>(); // Define the ArrayList

        // Read the file and add the columns to the ArrayList
        BufferedReader reader = new BufferedReader(new FileReader(filePath));
        String line;
        while ((line = reader.readLine()) != null) {
            String[] columns = line.split(";"); // Seperate the line with ";"
            data.add(columns);

        }
        reader.close();

        data.remove(0);
        String[][] dataArray = data.toArray(new String[0][]); // ArrayList to Array
        return dataArray;
    }

    /**
     * Load data from a txt file.
     * 
     * @param filePath Path to the file that contains zip codes
     * @return Return the array that contains all lines of zip code file
     */
    private static String[][] openAndReadTxt(String filePath) throws IOException {
        // Create a buffer to hold each line read from the file
        List<String[]> lines = new ArrayList<>();

        // Use try-with-resources to ensure that the resources are closed after the
        // program is finished
        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            String line;

            // Read each line until end of file
            while ((line = reader.readLine()) != null) {
                // Split the line by commas and add to list
                String[] splitData = line.split(",");
                lines.add(splitData);
            }
        }

        // Convert the List of String arrays to a 2D String array
        return lines.toArray(new String[lines.size()][]);
    }
}
