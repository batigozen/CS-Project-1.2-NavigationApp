package net.group6.transitor.backend.models.routing;

import java.util.LinkedList;

import net.group6.transitor.backend.calculators.ActualCalculator;
import net.group6.transitor.backend.calculators.AerialCalculator;
import net.group6.transitor.backend.calculators.DistanceCalculator;
import net.group6.transitor.backend.errors.NoRouteFoundException;
import net.group6.transitor.backend.models.postcode.PostCode;
import net.group6.transitor.backend.models.routing.RouteConfig.DistType;
import net.group6.transitor.backend.models.routing.RouteConfig.RouteType;
import net.group6.transitor.backend.models.routing.RouteConfig.TransportationType;
import net.group6.transitor.utils.Config;
import net.group6.transitor.utils.Logger;

/**
 * Route
 * 
 * A route is a list of coordinates that represent a path on the map
 * The route object also retains the information about the type, duration and
 * distance of the route
 * 
 * @attribute type The type of the route
 * @attribute duration The duration of the route in seconds
 * @attribute distance The distance of the route in kilometers
 * 
 * @see Coordinate
 */
public class Path extends LinkedList<Coordinate> {
    private static final long serialVersionUID = 1L;

    private RouteConfig routeConfig;

    private double duration;
    private double distance;

    private int id;
    private static int idCount = 0;

    /**
     * Create a new Route instance
     * 
     * @param from The starting point of the route
     * @param to   The ending point of the route
     */
    public Path(RouteConfig routeConfig, Config config)
            throws IllegalArgumentException, NoRouteFoundException {
        super();
        this.routeConfig = routeConfig;

        id = idCount;
        idCount++;

        DistanceCalculator calculator;
        switch (routeConfig.distType) {
            case AERIAL:
                calculator = new AerialCalculator(routeConfig, config);
                break;
            case ACTUAL:
                calculator = new ActualCalculator(routeConfig, config);
                break;
            default:
                throw new IllegalArgumentException("Invalid distType");
        }

        // Calculate distance. Add all coordinates to the route.
        LinkedList<Coordinate> coords = null;
        coords = calculator.getRoute(routeConfig.from.getCoordinate(),
                routeConfig.to.getCoordinate());

        // If route is null, throw exception
        if (coords == null) {
            throw new IllegalArgumentException("Invalid coordinates");
        }

        this.addAll(coords);
        this.distance = calculator.getDistance(this);

        // Calculate duration based on type
        // TODO Move this logic within the calculator class
        switch (this.routeConfig.type) {
            case WALK:
                this.duration = calculator.calcWalkingTime(this.distance);
                break;
            case BIKE:
                this.duration = calculator.calcCyclingTime(this.distance);
                break;
            case BUS:
                this.duration = calculator.calcBusTime(this.distance);
                break;
            default:
                throw new IllegalArgumentException("Invalid type");
        }

        Logger.info("Route created: " + this);
    }

    public TransportationType getType() {
        return this.routeConfig.type;
    }

    public DistType getDistType() {
        return this.routeConfig.distType;
    }

    public double getDuration() {
        return duration;
    }

    public String getFormattedDuration() {
        return DistanceCalculator.convertTimeSeconds(duration);
    }

    public double getDistance() {
        return distance;
    }

    public int getId() {
        return id;
    }

    public PostCode getFromCode() {
        return this.routeConfig.from;
    }

    public PostCode getToCode() {
        return this.routeConfig.to;
    }

    public RouteType getRouteType() {
        return this.routeConfig.routeType;
    }

    public void setFromCode(PostCode from) {
        this.routeConfig.from = from;
    }

    public void setToCode(PostCode to) {
        this.routeConfig.to = to;
    }

    public void setRouteType(RouteType routeType) {
        this.routeConfig.routeType = routeType;
    }

    public void setType(TransportationType type) {
        this.routeConfig.type = type;
    }

    public void setDuration(double duration) {
        this.duration = duration;
    }

    public void setDistance(double distance) {
        this.distance = distance;
    }

    public void setId(int id) {
        this.id = id;
    }

    public void addCoordinate(Coordinate coord) {
        this.add(coord);
    }

    public void removeCoordinate(Coordinate coord) {
        this.remove(coord);
    }

    public void clearRoute() {
        this.clear();
    }

    public void setRoute(Path route) {
        this.clear();
        this.addAll(route);
    }

    @Override
    public String toString() {
        return String.format("Route [Type: %s, Duration: %.2f seconds, Distance: %.2f km]",
                routeConfig.type, duration, distance);
    }

    @Override
    public boolean equals(Object object) {
        if (!(object instanceof Path))
            return false;
        Path route = (Path) object;

        return this.routeConfig.type.equals(route.getType()) && this.duration == route.getDuration()
                && this.distance == route.getDistance();
    }
}
