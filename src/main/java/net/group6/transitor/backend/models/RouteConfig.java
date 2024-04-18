package net.group6.transitor.backend.models;

public class RouteConfig {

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
