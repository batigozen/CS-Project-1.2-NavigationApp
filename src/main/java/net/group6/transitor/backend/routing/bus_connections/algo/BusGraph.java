package net.group6.transitor.backend.routing.bus_connections.algo;

import java.util.*;

public class BusGraph {
    private final Map<String, List<DynamicRoute>> adjacencyList = new HashMap<>();

    public void addVertex(String vertex) {
        adjacencyList.putIfAbsent(vertex, new ArrayList<>());
    }

    public void addEdge(DynamicRoute edge) {
        adjacencyList.computeIfAbsent(edge.getFromId(), k -> new ArrayList<>()).add(edge);
    }

    public List<DynamicRoute> getEdges(String vertex) {
        return adjacencyList.getOrDefault(vertex, new ArrayList<>());
    }
}

