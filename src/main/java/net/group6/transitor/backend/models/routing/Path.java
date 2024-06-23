package net.group6.transitor.backend.models.routing;

import java.util.LinkedList;

import lombok.Getter;
import lombok.Setter;
import net.group6.transitor.backend.models.routing.RouteConfig.TransportType;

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

    private TransportType transportType;
    @Getter @Setter
    private double duration;
    @Setter
    private double distance;
    private String from;
    private String to;

    /**
     * Create a new Route instance
     * 
     * @param from The starting point of the route
     * @param to   The ending point of the route
     */
    public Path(LinkedList<Coordinate> coordinates, double duration, double distance, TransportType transportType, String from, String to) {
        super();
        this.addAll(coordinates);
        this.duration = duration;
        this.distance = distance;
        this.transportType = transportType;
        this.from = from;
        this.to = to;
    }

    /**
     * Get the duration of the route
     * 
     * @return The duration
     */
    public double getDuration() {
        return duration;
    }

    /**
     * Get the distance of the route
     * 
     * @return The distance
     */
    public double getDistance() {
        return distance;
    }

    /**
     * Get the type of the route
     * 
     * @return The type
     */
    public TransportType getTransportType() {
        return transportType;
    }

    /**
     * Get the starting point of the path
     * 
     * @return The starting point
     */
    public Coordinate getStart() {
        return this.getFirst();
    }

    /**
     * Get the ending point of the path
     * 
     * @return The ending point
     */
    public Coordinate getEnd() {
        return this.getLast();
    }

    /**
     * Get the coordinates of the path
     * 
     * @return The coordinates
     */
    public LinkedList<Coordinate> getCoordinates() {
        return this;
    }

    public void setFrom(String from){
        this.from = from;
    }

    public void setTo(String to){
        this.to = to;
    }

    public String getFrom(){
        return from;
    }

    public String getTo(){
        return to;
    }
}
