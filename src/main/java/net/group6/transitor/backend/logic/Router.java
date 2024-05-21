package net.group6.transitor.backend.logic;

import java.util.LinkedList;

import net.group6.transitor.backend.errors.NoRouteFoundException;
import net.group6.transitor.backend.models.routing.Coordinate;
import net.group6.transitor.backend.models.routing.Path;
import net.group6.transitor.backend.models.routing.Route;
import net.group6.transitor.backend.models.routing.RouteConfig;
import net.group6.transitor.backend.routing.ActualCalculator;
import net.group6.transitor.backend.routing.AerialCalculator;
import net.group6.transitor.backend.routing.DistanceCalculator;
import net.group6.transitor.utils.Logger;

public class Router {
    /**
     * Computes a route based on the given route configuration.
     * TODO: This needs to be fundamentally changed to implement bus routes
     * 
     * @param routeConfig The route configuration object containing the route
     *                    parameters.
     * @return A Route object containing the calculated route.
     * @throws NoRouteFoundException If no route is found between the given
     *                               coordinates.
     */
    public Route computeRoute(RouteConfig routeConfig) throws NoRouteFoundException {
        DistanceCalculator calculator;
        switch (routeConfig.distanceType) {
            case AERIAL:
                calculator = new AerialCalculator(routeConfig);
                break;
            case ACTUAL:
                calculator = new ActualCalculator(routeConfig);
                break;
            default:
                throw new IllegalArgumentException("Invalid distType");
        }

        // Calculate route. Add all coordinates to the route.
        LinkedList<Coordinate> coords = null;
        coords = calculator.getRoute(routeConfig.from.getCoordinate(),
                routeConfig.to.getCoordinate());

        // If route is null, throw exception
        if (coords == null) {
            throw new IllegalArgumentException("Invalid coordinates");
        }

        // Calculate distance in kilometers
        double distance = calculator.getDistance(coords);

        // Calculate duration based on type
        double duration = 0;
        switch (routeConfig.transportType) {
            case WALK:
                duration = calculator.calcWalkingTime(distance);
                break;
            case BIKE:
                duration = calculator.calcCyclingTime(distance);
                break;
            case BUS:
                duration = calculator.calcBusTime(distance);
                break;
            default:
                throw new IllegalArgumentException("Invalid type");
        }

        // Initialize Path and Paths
        Path path = new Path(coords, duration, distance, routeConfig.transportType,routeConfig.from.getPostalCode(), routeConfig.to.getPostalCode()); //Placeholder TODO refactor it for multiple paths
        LinkedList<Path> paths = new LinkedList<Path>();
        paths.add(path);

        // Initialize Route
        Route route = new Route(paths, routeConfig);
        Logger.info("Route created: " + this);
        return route;
    }
}
