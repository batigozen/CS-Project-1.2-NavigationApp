package net.group6.transitor.backend.models.routing;

import java.util.LinkedList;

import lombok.Getter;
import lombok.Setter;
import net.group6.transitor.backend.models.bus.BusRoute;
import net.group6.transitor.backend.models.bus.Stop;
import net.group6.transitor.backend.models.routing.RouteConfig.TransportType;

public class BusPath extends Path {

    private BusRoute busRoute;
    @Getter @Setter
    private Stop stopFrom, stopTo;
    private String from, to;

    /**
     * Create a new Route instance
     * 
     * @param coordinates   The list of coordinates that make up the route
     * @param duration      The duration of the route
     * @param distance      The distance of the route
     * @param transportType The type of transport used for the route
     * @param busRoute      The bus route used for the route
     */
    public BusPath(LinkedList<Coordinate> coordinates, double duration, double distance, TransportType transportType, String from, String to, BusRoute busRoute) {
        super(coordinates, duration, distance, transportType, from, to);
        this.busRoute = busRoute;
        this.from = from;
        this.to = to;
    }

    public BusRoute getBusRoute() {
        return busRoute;
    }

    public String toString() {
        return from + " -> " + to + " on " + busRoute.getRouteShortName() + "\n";
    }

}
