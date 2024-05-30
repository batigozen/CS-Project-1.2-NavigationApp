package net.group6.transitor.backend.logic;

import java.io.IOException;
import java.sql.SQLException;
import java.sql.Time;
import java.util.*;

import com.zaxxer.hikari.HikariDataSource;

import net.group6.transitor.backend.models.bus.Stop;
import net.group6.transitor.backend.models.postcode.PostCode;
import net.group6.transitor.backend.models.routing.*;
import net.group6.transitor.backend.models.routing.RouteConfig.TransportType;
import net.group6.transitor.backend.database.DataFacade;
import net.group6.transitor.backend.errors.NoRouteFoundException;
import net.group6.transitor.backend.routing.*;
import net.group6.transitor.utils.Logger;

public class Router {
    protected DataFacade data;

    public Router(DataFacade data) {
        this.data = data;
    }

    public Route computeRoute(RouteConfig routeConfig) throws NoRouteFoundException, IOException, SQLException {
        if (routeConfig.transportType == TransportType.BUS) {
            return computeBusRoute(routeConfig);
        } else {
            return computeOtherRoute(routeConfig);
        }
    }

    // Main method to compute the bus route
    // private Route computeBusRoute(RouteConfig routeConfig) throws IOException, SQLException, NoRouteFoundException {
    //     Logger.error("COMPUTING BUS ROUTE");

    //     int maxRadius = 1000; // Maximum radius in meters
    //     int initialRadius = 1000; // Initial radius in meters
    //     int radiusIncrement = 200; // Radius increment in meters
    //     int batchSize = 1000;

    //     Map<String, ArrivalTime> earliestArrivals = new HashMap<>();
    //     List<Stop> startStops = new ArrayList<>();
    //     List<Stop> endStops = new ArrayList<>();
    //     List<BusConnection> connections = new ArrayList<>();

    //     boolean moreData = true;
    //     int currentRadius = initialRadius;
    //     int offset = 0;

    //     while (currentRadius <= maxRadius) {
    //         Logger.info("Finding stops and connections within radius: " + currentRadius + " meters");
    //         // Find nearby start and end stops within the current radius
    //         startStops = data.getStopsWithinRadius(routeConfig.from.getCoordinate(), currentRadius);
    //         for (Stop stop : startStops) {
    //             System.out.println(stop.getStopName());
    //         }

    //         endStops = data.getStopsWithinRadius(routeConfig.to.getCoordinate(), currentRadius);

    //         for (Stop stop : endStops) {
    //             System.out.println(stop.getStopName());
    //         }

    //         if (!startStops.isEmpty() && !endStops.isEmpty()) {
    //             // Initialize earliest arrivals map with the found nearby stops
    //             for (Stop stop : startStops) {
    //                 if (!earliestArrivals.containsKey(stop.getStopId())) {
    //                     earliestArrivals.put(stop.getStopId(),
    //                             new ArrivalTime(routeConfig.startTime.toSecondOfDay(), null));
    //                 }
    //             }

    //             // Fetch connections in batches and process them
    //             moreData = true; // Reset for the new radius
    //             offset = 0; // Reset offset for the new radius
    //             while (moreData) {
    //                 connections = data.getConnectionsBatch(offset, batchSize, Time.valueOf(routeConfig.startTime),
    //                         startStops, endStops);
    //                 Logger.debug("Returned connections batch: " + connections.size() + " items");

    //                 if (connections.isEmpty()) {
    //                     Logger.warning("No more connections found in the current radius.");
    //                     moreData = false;
    //                 } else {
    //                     connections.sort(Comparator.comparing(BusConnection::getDepartureTime));

    //                     Logger.debug("Checking connections...");
    //                     for (BusConnection connection : connections) {
    //                         if (canImproveArrival(connection, earliestArrivals)) {
    //                             Logger.warning("Updating arrival for connection: " + connection);
    //                             updateArrival(connection, earliestArrivals);
    //                         }
    //                     }
    //                     offset += batchSize;

    //                     // Try to build the route after processing the batch
    //                     try {
    //                         return buildRouteFromArrivals(earliestArrivals, routeConfig, endStops);
    //                     } catch (NoRouteFoundException e) {
    //                         Logger.error(
    //                                 "No route could be built with the current stops and connections at radius "
    //                                         + currentRadius
    //                                         + " meters.");
    //                         // Continue to fetch more connections if route can't be built
    //                     }
    //                 }
    //             }
    //         }

    //         // Increase the radius and try again if no valid route has been found
    //         currentRadius += radiusIncrement;
    //     }

    //     throw new NoRouteFoundException("No stops or connections found within the maximum radius.");
    // }

    // // Checks if the given connection can improve the arrival time at its
    // // destination stop
    // private boolean canImproveArrival(BusConnection connection, Map<String, ArrivalTime> arrivals) {
    //     ArrivalTime departureArrival = arrivals.get(connection.getDepartureStopId());
    //     if (departureArrival == null) {
    //         Logger.debug("Departure arrival is null for stop: " + connection.getDepartureStopId());
    //         return false;
    //     }

    //     int currentArrivalTime = arrivals.getOrDefault(connection.getArrivalStopId(),
    //             new ArrivalTime(Integer.MAX_VALUE, null)).getTime();

    //     int newArrivalTime = connection.getArrivalTime().toLocalTime().toSecondOfDay();
    //     return newArrivalTime < currentArrivalTime &&
    //             departureArrival.getTime() <= connection.getDepartureTime().toLocalTime().toSecondOfDay();
    // }

    // // Updates the earliest arrival time for a stop based on the given connection
    // private void updateArrival(BusConnection connection, Map<String, ArrivalTime> arrivals) {
    //     ArrivalTime departureArrival = arrivals.get(connection.getDepartureStopId());
    //     if (departureArrival != null
    //             && departureArrival.getTime() <= connection.getDepartureTime().toLocalTime().toSecondOfDay()) {
    //         Logger.debug("Updating arrival time for stop: " + connection.getArrivalStopId() +
    //                 " with connection: " + connection);
    //         arrivals.put(connection.getArrivalStopId(),
    //                 new ArrivalTime(connection.getArrivalTime().toLocalTime().toSecondOfDay(), connection));
    //     } else {
    //         Logger.debug("Skipping update for arrival time for stop: " + connection.getArrivalStopId() +
    //                 " because departureArrival is: " + departureArrival);
    //     }
    // }

    // // Builds the route from arrivals using a list of potential end stops
    // private Route buildRouteFromArrivals(Map<String, ArrivalTime> arrivals, RouteConfig routeConfig,
    //         List<Stop> endStops)
    //         throws NoRouteFoundException {
    //     LinkedList<Path> paths = new LinkedList<>();

    //     Logger.info("Attempting to build route from arrivals...");

    //     // Iterate through end stops to find the best route
    //     for (Stop endStop : endStops) {
    //         ArrivalTime arrival = arrivals.get(endStop.getStopId());
    //         while (arrival != null && arrival.getConnection() != null) {
    //             Logger.debug("Current arrival: " + arrival);
    //             BusConnection connection = arrival.getConnection();

    //             double duration = connection.getArrivalTime().toLocalTime().toSecondOfDay()
    //                     - connection.getDepartureTime().toLocalTime().toSecondOfDay();
    //             double distance = connection.getShapeDistTraveled();

    //             Coordinate from = new Coordinate(connection.getShapePtLat(), connection.getShapePtLon());
    //             Coordinate to = new Coordinate(endStop.getStopLat(), endStop.getStopLon());

    //             // Get actual bus route coordinates
    //             List<Coordinate> busRouteCoordinates = getBusRouteCoordinates(connection);
    //             LinkedList<Coordinate> coords = new LinkedList<>(busRouteCoordinates);
    //             coords.addFirst(from);
    //             coords.addLast(to);

    //             // Get bus station names
    //             String departureStationName = getBusStationName(connection.getDepartureStopId());
    //             String arrivalStationName = getBusStationName(connection.getArrivalStopId());

    //             Path path = new Path(
    //                     coords,
    //                     duration, distance, routeConfig.transportType,
    //                     departureStationName, arrivalStationName);
    //             paths.addFirst(path);
    //             arrival = arrivals.get(connection.getDepartureStopId());
    //         }

    //         if (!paths.isEmpty()) {
    //             // // Calculate walk paths between bus routes using computeOtherRoute
    //             // List<Path> walkPaths =
    //             // computeOtherRoute(paths.getFirst().getCoordinates().getFirst(),
    //             // routeConfig.to.getCoordinate());
    //             // paths.addAll(0, walkPaths);

    //             Logger.info("Built bus route");
    //             return new Route(paths, routeConfig);
    //         }
    //     }

    //     throw new NoRouteFoundException("No route could be found using the provided criteria.");
    // }

    private Route computeBusRoute(RouteConfig routeConfig) throws IOException, SQLException, NoRouteFoundException {
        Logger.error("COMPUTING BUS ROUTE");
    
        int maxRadius = 1000; // Maximum radius in meters
        int radiusIncrement = 200; // Radius increment in meters
    
        List<Stop> startStops;
        List<Stop> endStops;
    
        int currentRadius = maxRadius;
    
        while (currentRadius <= maxRadius) {
            Logger.info("Finding stops within radius: " + currentRadius + " meters");
    
            // Find nearby start and end stops within the current radius
            startStops = data.getStopsWithinRadius(routeConfig.from.getCoordinate(), currentRadius);
            endStops = data.getStopsWithinRadius(routeConfig.to.getCoordinate(), currentRadius);
    
            if (!startStops.isEmpty() && !endStops.isEmpty()) {
                // Fetch direct connections
                List<BusConnection> connections = data.getDirectConnections(startStops, endStops, routeConfig.startTime);
    
                if (!connections.isEmpty()) {
                    // Sort connections by departure time to find the earliest one
                    connections.sort(Comparator.comparing(BusConnection::getDepartureTime));
                    
                    BusConnection bestConnection = connections.get(0);
    
                    return buildDirectRoute(bestConnection, routeConfig);
                }
            }
    
            // Increase the radius and try again if no valid route has been found
            currentRadius += radiusIncrement;
        }
    
        throw new NoRouteFoundException("No direct bus routes found within the maximum radius.");
    }

    private Route buildDirectRoute(BusConnection connection, RouteConfig routeConfig) throws NoRouteFoundException {
        LinkedList<Path> paths = new LinkedList<>();
    
        double duration = connection.getArrivalTime().toLocalTime().toSecondOfDay() - connection.getDepartureTime().toLocalTime().toSecondOfDay();
        double distance = connection.getShapeDistTraveled();
    
        Coordinate from = new Coordinate(connection.getShapePtLat(), connection.getShapePtLon());
        Coordinate to = new Coordinate(connection.getStopLat(), connection.getStopLon());
    
        // Get actual bus route coordinates
        List<Coordinate> busRouteCoordinates = getBusRouteCoordinates(connection);
        LinkedList<Coordinate> coords = new LinkedList<>(busRouteCoordinates);
        coords.addFirst(from);
        coords.addLast(to);
    
        // Get bus station names
        String departureStationName = getBusStationName(connection.getDepartureStopId());
        String arrivalStationName = getBusStationName(connection.getArrivalStopId());
    
        Path path = new Path(coords, duration, distance, routeConfig.transportType, departureStationName, arrivalStationName);
        paths.addFirst(path);
    
        // Calculate walk paths to and from bus route using the RouteConfig
        PostCode fromPostCode = new PostCode("", 0, from);
        PostCode toPostCode = new PostCode("", 0, to);
    
        RouteConfig walkConfigFrom = new RouteConfig(routeConfig.from, fromPostCode, RouteConfig.TransportType.WALK, RouteConfig.DistanceType.ACTUAL, RouteConfig.RouteType.DIRECT, routeConfig.startTime);
        RouteConfig walkConfigTo = new RouteConfig(toPostCode, routeConfig.to, RouteConfig.TransportType.WALK, RouteConfig.DistanceType.ACTUAL, RouteConfig.RouteType.DIRECT, routeConfig.startTime.plusMinutes((long) (duration / 60))); // Adjust start time
    
        List<Path> walkPathsFrom = computeOtherRoute(walkConfigFrom);
        List<Path> walkPathsTo = computeOtherRoute(walkConfigTo);
        
        paths.addAll(0, walkPathsFrom);
        paths.addAll(walkPathsTo);
    
        Logger.info("Built direct bus route");
        return new Route(paths, routeConfig);
    }
    

    
    

    // Placeholder method to get actual bus route coordinates
    private List<Coordinate> getBusRouteCoordinates(BusConnection connection) {
        // Implement logic to fetch bus route coordinates
        return new ArrayList<>();
    }

    // Placeholder method to get bus station names
    private String getBusStationName(String stopId) {
        // Implement logic to fetch bus station name by stopId
        return "Station " + stopId;
    }

    private Route computeOtherRoute(RouteConfig routeConfig) throws NoRouteFoundException {
        DistanceCalculator calculator;
        switch (routeConfig.distanceType) {
            case AERIAL:
                calculator = new AerialCalculator(routeConfig);
                break;
            case ACTUAL:
                calculator = new ActualCalculator(routeConfig);
                break;
            default:
                throw new IllegalArgumentException("Invalid distance type");
        }

        LinkedList<Coordinate> coords = calculator.getRoute(routeConfig.from.getCoordinate(),
                routeConfig.to.getCoordinate());

        if (coords == null) {
            throw new NoRouteFoundException("Invalid coordinates or no path found.");
        }

        double distance = calculator.getDistance(coords);
        double duration = calculateDuration(calculator, distance, routeConfig.transportType);

        Path path = new Path(coords, duration, distance, routeConfig.transportType, routeConfig.from.getPostalCode(),
                routeConfig.to.getPostalCode());
        LinkedList<Path> paths = new LinkedList<>();
        paths.add(path);

        return new Route(paths, routeConfig);
    }

    private double calculateDuration(DistanceCalculator calculator, double distance, TransportType transportType) {
        switch (transportType) {
            case WALK:
                return calculator.calcWalkingTime(distance);
            case BIKE:
                return calculator.calcCyclingTime(distance);
            default:
                return calculator.calcBusTime(distance);
        }
    }
}
