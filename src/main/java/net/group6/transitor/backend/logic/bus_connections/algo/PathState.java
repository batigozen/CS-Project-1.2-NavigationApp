package net.group6.transitor.backend.logic.bus_connections.algo;

import lombok.Getter;

import java.util.*;
import java.util.List;

@Getter
class PathState implements Comparable<PathState> {
    private final String vertex;
    private final double weight;
    private final List<DynamicRoute> path;
    private final Set<Integer> currentRoutes; // Track the current bus lines

    public PathState(String vertex, double weight, List<DynamicRoute> path, Set<Integer> currentRoutes) {
        this.vertex = vertex;
        this.weight = weight;
        this.path = new ArrayList<>(path);
        this.currentRoutes = new HashSet<>(currentRoutes);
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
                '}';
    }
}
