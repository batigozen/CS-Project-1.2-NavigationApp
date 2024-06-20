package net.group6.transitor.backend.logic.bus_connections;

import java.util.HashSet;
import java.util.Set;

import lombok.Getter;
import lombok.Setter;

public class Edge {
    private String destinationStopId;

    @Setter
    private Set<Integer> routeIds;

    @Getter @Setter
    private double distance;

    public Edge(String destinationStopId) {
        this.destinationStopId = destinationStopId;
        this.routeIds = new HashSet<>();
    }

    public String getDestinationStopId() {
        return destinationStopId;
    }

    public Set<Integer> getRouteIds() {
        return routeIds;
    }

    public void addRouteId(Integer routeId) {
        this.routeIds.add(routeId);
    }

    public boolean isByBus() {
        return routeIds != null;
    }

    @Override
    public String toString() {
        return "Edge{" +
                "destinationStopId='" + destinationStopId + '\'' +
                ", routeIds=" + routeIds +
                '}';
    }
}

