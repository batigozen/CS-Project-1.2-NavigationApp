package net.group6.transitor.backend.models.routing;

import java.util.LinkedList;

import net.group6.transitor.backend.models.postcode.PostCode;
import net.group6.transitor.backend.models.routing.RouteConfig.DistanceType;
import net.group6.transitor.backend.models.routing.RouteConfig.RouteType;
import net.group6.transitor.backend.models.routing.RouteConfig.TransportType;

public class Route extends LinkedList<Path> {
    private static final long serialVersionUID = 1L;

    private double duration;
    private double distance;

    private int routeId;
    private static int routeIdCount = 0;

    private RouteConfig routeConfig;

    public Route(LinkedList<Path> paths, RouteConfig routeConfig) {
        super();
        this.routeConfig = routeConfig;

        // Add paths to the route
        this.addAll(paths);

        // Calculate total distance and duration
        for (Path path : paths) {
            this.distance += path.getDistance();
            this.duration += path.getDuration();
        }

        routeId = routeIdCount;
        routeIdCount++;
    }

    @Override
    public boolean equals(Object object) {
        if (!(object instanceof Route))
            return false;
        Route route = (Route) object;

        return this.routeConfig.routeType.equals(route.getRouteType()) && this.duration == route.getDuration()
                && this.distance == route.getDistance();
    }

    public double getDistance() {
        return distance;
    }

    public double getDuration() {
        return duration;
    }

    public int getRouteId() {
        return routeId;
    }

    public TransportType getTransportType() {
        return routeConfig.transportType;
    }

    public DistanceType getDistanceType() {
        return routeConfig.distanceType;
    }

    public RouteType getRouteType() {
        return routeConfig.routeType;
    }

    public PostCode getToCode() {
        return this.routeConfig.to;
    }

    public PostCode getFromCode() {
        return this.routeConfig.from;
    }

    public RouteConfig getRouteConfig() {
        return routeConfig;
    }

    @Override
    public String toString() {
        return "Route{" + "duration=" + duration + ", distance=" + distance + ", routeId=" + routeId + ", routeConfig="
                + routeConfig + ", numPaths=" + this.size() + '}';
    }

}
