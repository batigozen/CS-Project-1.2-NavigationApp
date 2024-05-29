package net.group6.transitor.backend.models.routing;

import java.util.List;

import net.group6.transitor.backend.models.bus.Stop;

public class RadiusResult {
    List<Stop> startStops;
    List<Stop> endStops;
    List<BusConnection> connections;
    int radius;

    public RadiusResult(List<Stop> startStops, List<Stop> endStops, List<BusConnection> connections, int radius) {
        this.startStops = startStops;
        this.endStops = endStops;
        this.connections = connections;
        this.radius = radius;
    }

    public List<Stop> getStartStops() {
        return startStops;
    }

    public List<Stop> getEndStops() {
        return endStops;
    }

    public List<BusConnection> getConnections() {
        return connections;
    }

    public int getRadius() {
        return radius;
    }
}
