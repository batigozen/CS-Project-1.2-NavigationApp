package net.group6.transitor.backend.logic;

import java.io.IOException;
import java.sql.SQLException;
import java.sql.Time;
import java.util.*;

import net.group6.transitor.backend.models.routing.*;
import net.group6.transitor.backend.models.routing.RouteConfig.TransportType;
import net.group6.transitor.backend.database.DataFacade;
import net.group6.transitor.backend.errors.NoRouteFoundException;
import net.group6.transitor.backend.routing.*;
import net.group6.transitor.utils.Logger;
import net.group6.transitor.utils.Utils;
import net.group6.transitor.backend.models.bus.Stop;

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

    private Route computeBusRoute(RouteConfig routeConfig) throws IOException, SQLException, NoRouteFoundException {
        Logger.info("Computing bus route");

        double radius = Utils.kilometersToDegrees(10); // TODO Add to Config

        List<Stop> startStops = data.getStopsNearLocation(
                routeConfig.from.getCoordinate().getLatitude(),
                routeConfig.from.getCoordinate().getLongitude(),
                radius);

        List<Stop> endStops = data.getStopsNearLocation(
                routeConfig.to.getCoordinate().getLatitude(),
                routeConfig.to.getCoordinate().getLongitude(),
                radius);

        if (startStops.isEmpty() || endStops.isEmpty()) {
            throw new NoRouteFoundException("No stops found near the provided coordinates.");
        }

        Map<String, ArrivalTime> earliestArrivals = new HashMap<>();
        earliestArrivals.put(routeConfig.from.getPostalCode(),
                new ArrivalTime(routeConfig.startTime.toSecondOfDay(), null));

        boolean moreData = true;
        int offset = 0;
        int batchSize = 1000;

        while (moreData) {
            List<BusConnection> connections = data.getConnectionsBatch(offset, batchSize, startStops, endStops,
                    Time.valueOf(routeConfig.startTime));
            if (connections.isEmpty()) {
                moreData = false;
            } else {
                connections.sort(Comparator.comparing(BusConnection::getDepartureTime));
                for (BusConnection connection : connections) {
                    if (canImproveArrival(connection, earliestArrivals)) {
                        updateArrival(connection, earliestArrivals);
                    }
                }
                offset += batchSize;
            }
        }

        Logger.debug("Found earliest arrivals");

        return buildRouteFromArrivals(earliestArrivals, routeConfig);
    }

    private boolean canImproveArrival(BusConnection connection, Map<String, ArrivalTime> arrivals) {
        ArrivalTime departureArrival = arrivals.get(connection.getDepartureStopId());
        if (departureArrival == null) {
            return false;
        }

        int currentArrivalTime = arrivals.getOrDefault(connection.getArrivalStopId(),
                new ArrivalTime(Integer.MAX_VALUE, null)).getTime();

        int newArrivalTime = connection.getArrivalTime().toLocalTime().toSecondOfDay();
        return newArrivalTime < currentArrivalTime &&
                departureArrival.getTime() <= connection.getDepartureTime().toLocalTime().toSecondOfDay();
    }

    private void updateArrival(BusConnection connection, Map<String, ArrivalTime> arrivals) {
        ArrivalTime departureArrival = arrivals.get(connection.getDepartureStopId());
        if (departureArrival != null
                && departureArrival.getTime() <= connection.getDepartureTime().toLocalTime().toSecondOfDay()) {
            arrivals.put(connection.getArrivalStopId(),
                    new ArrivalTime(connection.getArrivalTime().toLocalTime().toSecondOfDay(), connection));
        }
    }

    private Route buildRouteFromArrivals(Map<String, ArrivalTime> arrivals, RouteConfig routeConfig)
            throws NoRouteFoundException {
        LinkedList<Path> paths = new LinkedList<>();

        Logger.info("Attempting to build route from arrivals...");
        ArrivalTime arrival = arrivals.get(routeConfig.to.getPostalCode());
        while (arrival != null && arrival.getConnection() != null) {
            BusConnection connection = arrival.getConnection();
            Path path = new Path(
                    new LinkedList<>(
                            Arrays.asList(new Coordinate(connection.getShapePtLat(), connection.getShapePtLon()))),
                    arrival.getTime(), connection.getShapeDistTraveled(), routeConfig.transportType,
                    routeConfig.from.getPostalCode(), routeConfig.to.getPostalCode());
            paths.addFirst(path);
            arrival = arrivals.get(connection.getDepartureStopId());
        }

        if (paths.isEmpty()) {
            throw new NoRouteFoundException("No route could be found using the provided criteria.");
        }

        Logger.info("Built bus route");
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
