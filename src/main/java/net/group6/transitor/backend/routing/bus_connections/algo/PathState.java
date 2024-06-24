package net.group6.transitor.backend.routing.bus_connections.algo;

import lombok.Getter;

import java.time.LocalTime;
import java.util.*;

@Getter
class PathState implements Comparable<PathState> {
    private final String vertex;
    private final double weight;
    private final List<DynamicRoute> path;
    private final Set<Integer> currentRoutes;
    private final LocalTime currentTime;

    public PathState(String vertex, double weight, List<DynamicRoute> path, Set<Integer> currentRoutes, LocalTime currentTime) {
        this.vertex = vertex;
        this.weight = weight;
        this.path = new ArrayList<>(path);
        this.currentRoutes = new HashSet<>(currentRoutes);
        this.currentTime = currentTime;
    }

    @Override
    public int compareTo(PathState other) {
        return Double.compare(this.weight, other.weight);
    }

    @Override
    public String toString() {
        return "PathState{" +
                "vertex='" + vertex + '\'' +
                ", weight=" + weight +
                ", path=" + path +
                ", currentRoutes=" + currentRoutes +
                ", currtime=" + currentTime +
                '}';
    }
}
