package net.group6.transitor.backend.logic;

import java.io.IOException;
import java.sql.SQLException;
import java.util.*;

import net.group6.transitor.backend.models.bus.BusRoute;
import net.group6.transitor.backend.models.bus.Stop;
import net.group6.transitor.backend.models.routing.*;
import net.group6.transitor.backend.models.routing.RouteConfig.RouteType;
import net.group6.transitor.backend.models.routing.RouteConfig.TransportType;
import net.group6.transitor.backend.database.DataFacade;
import net.group6.transitor.backend.errors.NoRouteFoundException;
import net.group6.transitor.backend.routing.*;
import net.group6.transitor.utils.Config;
import net.group6.transitor.utils.Logger;

public class Router {
    protected DataFacade data;
    protected Config config = ConfigController.getConfig();

    public Router(DataFacade data) {
        this.data = data;
    }

    public Route computeRoute(RouteConfig routeConfig) throws NoRouteFoundException, IOException, SQLException {
        if (routeConfig.transportType == TransportType.BUS) {
            if(routeConfig.routeType == RouteType.DIRECT)
                return computeBusRoute(routeConfig);
            else return computeIndirectBusRoute(routeConfig);
        } else {
            return computeOtherRoute(routeConfig);
        }
    }



    private Route computeIndirectBusRoute(RouteConfig routeConfig) throws IOException, SQLException, NoRouteFoundException {
        return null;
        // Logger.error("COMPUTING INDIRECT BUS ROUTE");

        // int maxRadius = (int) (config.calculator.busStopRadius * 1000); // Maximum radius in meters
        // int radiusIncrement = 200; // Radius increment in meters

        // List<Stop> startStops;
        // List<Stop> endStops;

        // int currentRadius = maxRadius;

        // while (currentRadius <= maxRadius) {
        //     Logger.info("Finding stops within radius: " + currentRadius + " meters");

        //     // Find nearby start and end stops within the current radius
        //     startStops = data.getStopsWithinRadius(routeConfig.from.getCoordinate(), currentRadius);
        //     endStops = data.getStopsWithinRadius(routeConfig.to.getCoordinate(), currentRadius);

        //     if (!startStops.isEmpty() && !endStops.isEmpty()) {
        //         // Fetch direct connections
        //         List<BusConnection> connections = data.getIndirectConnections(startStops, endStops,
        //                 routeConfig.startTime);

        //         if (!connections.isEmpty()) {
        //             // Sort connections by departure time to find the earliest one
        //             connections.sort(Comparator.comparing(BusConnection::getDepartureTime));

        //             BusConnection bestConnection = connections.get(0);

        //             return buildDirectRoute(bestConnection, routeConfig);
        //         }
        //     }

        //     // Increase the radius and try again if no valid route has been found
        //     currentRadius += radiusIncrement;
        // }

        // throw new NoRouteFoundException("No direct bus routes found within the maximum radius.");
    }


    // private Route computeBusTransfersRoute(RouteConfig routeConfig) throws IOException, SQLException, NoRouteFoundException {

    // }

    /**
     * Computes the bus route using direct connections between start and end stops.
     * 
     * @param routeConfig The route configuration
     * @return The computed route
     * @throws IOException           If an I/O error occurs
     * @throws SQLException          If a database access error occurs
     * @throws NoRouteFoundException If no route could be found
     */
    private Route computeBusRoute(RouteConfig routeConfig) throws IOException, SQLException, NoRouteFoundException {
        Logger.error("COMPUTING BUS ROUTE");

        int maxRadius = (int) (config.calculator.busStopRadius * 1000); // Maximum radius in meters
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
                List<BusConnection> connections = data.getDirectConnections(startStops, endStops,
                        routeConfig.startTime);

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

    /**
     * Builds the direct bus route using the given connection.
     * 
     * @param connection  The bus connection
     * @param routeConfig The route configuration
     * @return The built route
     * @throws NoRouteFoundException If no route could be found
     */
    private Route buildDirectRoute(BusConnection connection, RouteConfig routeConfig)
            throws NoRouteFoundException, SQLException {
        LinkedList<Path> paths = new LinkedList<>();

        double duration = connection.getArrivalTime().toLocalTime().toSecondOfDay()
                - connection.getDepartureTime().toLocalTime().toSecondOfDay();

        Coordinate firstStopCoordinate = connection.getDepartureCoord();
        Coordinate lastStopCoordinate = connection.getArrivalCoord();

        // Get actual bus route coordinates
        LinkedList<Coordinate> busRouteCoordinates = data.getBusRouteCoordinates(connection);

        // Calculate distance of the bus route
        double busDistance = calculateDistance(busRouteCoordinates);

        // Get bus station names
        Stop departureStop = data.getStop(connection.getDepartureStopId());
        String departureStationName = departureStop.getStopName();
        Logger.warning("Departure station: " + departureStop);

        Stop arrivalStation = data.getStop(connection.getArrivalStopId());
        String arrivalStationName = arrivalStation.getStopName();
        Logger.warning("Arrival station: " + arrivalStation);

        // Get Route Information
        BusRoute route = data.getBusRoute(connection.getTripId());

        BusPath busPath = new BusPath(
                busRouteCoordinates, duration, busDistance, routeConfig.transportType, departureStationName,
                arrivalStationName, route);

        // Calculate walk paths to and from bus route using the RouteConfig
        DistanceCalculator calculator = new ActualCalculator();
        Path fromWalk = computeOtherPath(calculator, routeConfig.from.getCoordinate(), firstStopCoordinate,
                RouteConfig.TransportType.WALK, routeConfig.from.getPostalCode(), departureStationName);

        Path toWalk = computeOtherPath(calculator, lastStopCoordinate, routeConfig.to.getCoordinate(),
                RouteConfig.TransportType.WALK, arrivalStationName, routeConfig.to.getPostalCode());

        // Add all the paths
        paths.addFirst(fromWalk);
        paths.add(busPath);
        paths.addLast(toWalk);

        // Build the route
        Route completeRoute = new Route(paths, routeConfig);
        Logger.info("Built direct bus route: " + completeRoute);
        return completeRoute;
    }

    /**
     * Calculates the total distance of a bus route given a list of coordinates.
     *
     * @param busRouteCoordinates a linked list of Coordinate objects representing
     *                            the bus route
     * @return the total distance of the bus route in kilometers
     */
    private double calculateDistance(LinkedList<Coordinate> busRouteCoordinates) {
        if (busRouteCoordinates == null || busRouteCoordinates.size() < 2) {
            return 0.0; // No distance to calculate if less than 2 points
        }

        double totalDistance = 0.0;
        Coordinate previousCoordinate = busRouteCoordinates.getFirst();

        for (int i = 1; i < busRouteCoordinates.size(); i++) {
            Coordinate currentCoordinate = busRouteCoordinates.get(i);
            double distance = DistanceCalculator.haversine(
                    previousCoordinate.getLatitude(), previousCoordinate.getLongitude(),
                    currentCoordinate.getLatitude(), currentCoordinate.getLongitude());
            totalDistance += distance;
            previousCoordinate = currentCoordinate;
        }

        return totalDistance;
    }

    /**
     * Computes the route using the given route configuration.
     * 
     * @param routeConfig The route configuration
     * @return The computed route
     * @throws NoRouteFoundException If no route could be found
     */
    private Route computeOtherRoute(RouteConfig routeConfig) throws NoRouteFoundException {
        DistanceCalculator calculator;
        switch (routeConfig.distanceType) {
            case AERIAL:
                calculator = new AerialCalculator();
                break;
            case ACTUAL:
                calculator = new ActualCalculator();
                break;
            default:
                throw new IllegalArgumentException("Invalid distance type");
        }

        Path path = computeOtherPath(calculator, routeConfig.from.getCoordinate(), routeConfig.to.getCoordinate(),
                routeConfig.transportType, routeConfig.from.getPostalCode(), routeConfig.to.getPostalCode());

        // Turn into linkedList
        LinkedList<Path> paths = new LinkedList<>();
        paths.add(path);

        return new Route(paths, routeConfig);
    }

    private Path computeOtherPath(DistanceCalculator calculator, Coordinate from, Coordinate to,
            RouteConfig.TransportType transportType, String fromName, String toName) throws NoRouteFoundException {
        LinkedList<Coordinate> coords = calculator.getRoute(from, to);

        if (coords == null || coords.isEmpty()) {
            throw new NoRouteFoundException("Invalid coordinates or no path found.");
        }

        double distance = calculator.getDistance(coords);
        double duration = calculateDuration(calculator, distance, transportType);

        Path path = new Path(coords, duration, distance, transportType, fromName,
                toName);

        return path;
    }

    /**
     * Calculates the duration of the route based on the given distance and
     * transport
     * type.
     * 
     * @param calculator    The distance calculator
     * @param distance      The distance in meters
     * @param transportType The transport type
     * @return The duration in seconds
     */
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
