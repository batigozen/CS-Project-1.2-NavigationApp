package net.group6.transitor.backend.models.routing;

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
    public enum DistType {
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
    public enum TransportationType {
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
    public TransportationType type;
    public DistType distType;
    public RouteType routeType;

    public RouteConfig(PostCode from, PostCode to, TransportationType type, DistType distType, RouteType routeType) {
        this.type = type;
        this.distType = distType;
        this.from = from;
        this.to = to;
        this.routeType = routeType;
    }
}
