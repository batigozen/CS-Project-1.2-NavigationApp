package net.group6.transitor.backend.models.routing;

import java.time.LocalTime;

import net.group6.transitor.backend.models.postcode.PostCode;

public class RouteConfig {

    /**
     * DistType
     * 
     * An enum that contains the types of distances
     * 
     * @attribute AERIAL The aerial distance
     * @attribute ACTUAL The actual distance
     */
    public enum DistanceType {
        AERIAL, ACTUAL
    }

    /**
     * TransporationType
     * 
     * An enum that contains the types of transportation
     * 
     * @attribute BIKE The bicycle
     * @attribute WALK Walking
     * @attribute BUS Bus
     */
    public enum TransportType {
        BIKE, WALK, BUS
    }

    /**
     * RouteType
     * 
     * An enum that contains the types of routes
     * 
     * @attribute DIRECT Direct route
     * @attribute INDIRECT Indirect route
     */
    public enum RouteType {
        DIRECT, INDIRECT
    }

    public PostCode from;
    public PostCode to;
    public TransportType transportType;
    public DistanceType distanceType;
    public RouteType routeType;
    public LocalTime startTime;

    public RouteConfig(PostCode from, PostCode to, TransportType transportType, DistanceType distanceType,
            RouteType routeType, LocalTime startTime) {
        this.from = from;
        this.to = to;
        this.transportType = transportType;
        this.distanceType = distanceType;
        this.routeType = routeType;
        this.startTime = startTime;
    }
}
