package net.group6.transitor.backend.logic;

import java.io.IOException;
import java.sql.SQLException;
import java.util.*;

import net.group6.transitor.backend.models.routing.*;
import net.group6.transitor.backend.models.routing.RouteConfig.TransportType;
import net.group6.transitor.backend.database.DataFacade;
import net.group6.transitor.backend.errors.NoRouteFoundException;
import net.group6.transitor.backend.routing.*;

public class Router {

    public Route computeRoute(RouteConfig routeConfig) throws NoRouteFoundException, IOException, SQLException {
        if (routeConfig.transportType == TransportType.BUS) {
            return computeBusRoute(routeConfig);
        } else {
            return computeOtherRoute(routeConfig);
        }
    }

    private Route computeBusRoute(RouteConfig routeConfig) throws IOException, SQLException, NoRouteFoundException {
        DataFacade database = new DataFacade();
        List<Connection> connections = database.getConnections();
        connections.sort(Comparator.comparing(Connection::getDepartureTime));

        Map<String, ArrivalTime> earliestArrivals = new HashMap<>();
        earliestArrivals.put(routeConfig.from.getPostalCode(),
                new ArrivalTime(routeConfig.startTime.toSecondOfDay(), null));

        for (Connection connection : connections) {
            if (canImproveArrival(connection, earliestArrivals)) {
                updateArrival(connection, earliestArrivals);
            }
        }

        return buildRouteFromArrivals(earliestArrivals, routeConfig);
    }

    private boolean canImproveArrival(Connection connection, Map<String, ArrivalTime> arrivals) {
        ArrivalTime currentArrival = arrivals.getOrDefault(connection.getStopId(),
                new ArrivalTime(Integer.MAX_VALUE, null));
        return connection.getArrivalTime().toLocalTime().toSecondOfDay() < currentArrival.getTime();
    }

    private void updateArrival(Connection connection, Map<String, ArrivalTime> arrivals) {
        ArrivalTime departureArrival = arrivals.get(connection.getStopId());
        if (departureArrival != null
                && departureArrival.getTime() <= connection.getDepartureTime().toLocalTime().toSecondOfDay()) {
            arrivals.put(connection.getStopId(),
                    new ArrivalTime(connection.getArrivalTime().toLocalTime().toSecondOfDay(), connection));
        }
    }

    private Route buildRouteFromArrivals(Map<String, ArrivalTime> arrivals, RouteConfig routeConfig)
            throws NoRouteFoundException {
        LinkedList<Path> paths = new LinkedList<>();
        ArrivalTime arrival = arrivals.get(routeConfig.to.getPostalCode());
        while (arrival != null && arrival.getConnection() != null) {
            Connection connection = arrival.getConnection();
            Path path = new Path(
                    new LinkedList<>(
                            Arrays.asList(new Coordinate(connection.getShapePtLat(), connection.getShapePtLon()))),
                    arrival.getTime(), connection.getShapeDistTraveled(), routeConfig.transportType,
                    routeConfig.from.getPostalCode(), routeConfig.to.getPostalCode());
            paths.addFirst(path);
            arrival = arrivals.get(connection.getStopId());
        }

        if (paths.isEmpty()) {
            throw new NoRouteFoundException("No route could be found using the provided criteria.");
        }

        return new Route(paths, routeConfig);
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
