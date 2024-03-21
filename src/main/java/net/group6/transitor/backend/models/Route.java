package net.group6.transitor.backend.models;

import java.util.LinkedList;

import net.group6.transitor.backend.calculators.ActualCalculator;
import net.group6.transitor.backend.calculators.AerialCalculator;
import net.group6.transitor.backend.calculators.DistanceCalculator;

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
public class Route extends LinkedList<Coordinate> {
    private static final long serialVersionUID = 1L;

    private String type;
    private DistType distType;
    private double duration;
    private double distance;

    private int id;
    private static int idCount = 0;

    /**
     * Create a new Route instance
     * FOR TESTING PURPOSES ONLY
     * 
     * @param duration The duration of the route
     * @param distance The distance of the route
     * @param type     The type of means of transport (e.g. bike, walk, car)
     * 
     */
    public Route(double duration, double distance, String type, DistType distType) {
        super();
        this.duration = duration;
        this.distance = distance;
        this.type = type;
        this.distType = distType;

        id = idCount;
        idCount++;
    }

    /**
     * Create a new Route instance
     * 
     * @param from The starting point of the route
     * @param to   The ending point of the route
     */
    public Route(PostCode from, PostCode to, String type, DistType distType) throws IllegalArgumentException {
        super();
        this.type = type;
        this.distType = distType;
        id = idCount;
        idCount++;

        DistanceCalculator calculator;
        switch (distType) {
            case AERIAL:
                calculator = new AerialCalculator();
                break;
            case ACTUAL:
                calculator = new ActualCalculator();
                break;
            default:
                throw new IllegalArgumentException("Invalid distType");
        }

        // Calculate distance
        this.distance = calculator.distance(from.getCoordinate(), to.getCoordinate());

        this.addFirst(from.getCoordinate());
        this.addLast(to.getCoordinate());

        // Calculate duration based on type
        switch (type) {
            case "walk":
                this.duration = DistanceCalculator.calcWalkingTime(this.distance);
                break;
            case "bike":
                this.duration = DistanceCalculator.calcCyclingTime(this.distance);
                break;
            default:
                throw new IllegalArgumentException("Invalid type");
        }

        System.out.println("Route created: " + this);
    }

    public String getType() {
        return type;
    }

    public DistType getDistType() {
        return distType;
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

    public void setType(String type) {
        this.type = type;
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

    public void setRoute(Route route) {
        this.clear();
        this.addAll(route);
    }

    public String toString() {
        return "Route [type=" + type + ", duration=" + duration + ", distance=" + distance + "]";
    }

    public boolean equals(Route route) {
        return this.type.equals(route.getType()) && this.duration == route.getDuration()
                && this.distance == route.getDistance();
    }

    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null) {
            return false;
        }
        if (getClass() != obj.getClass()) {
            return false;
        }
        Route other = (Route) obj;
        if (distance != other.distance) {
            return false;
        }
        if (Double.doubleToLongBits(duration) != Double.doubleToLongBits(other.duration)) {
            return false;
        }
        if (id != other.id) {
            return false;
        }
        if (type == null) {
            if (other.type != null) {
                return false;
            }
        } else if (!type.equals(other.type)) {
            return false;
        }
        return true;
    }
}
