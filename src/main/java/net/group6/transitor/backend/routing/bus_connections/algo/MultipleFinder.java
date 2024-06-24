package net.group6.transitor.backend.routing.bus_connections.algo;

import java.sql.SQLException;
import java.time.LocalTime;
import java.util.*;

import com.zaxxer.hikari.HikariDataSource;

import javafx.util.Pair;
import lombok.Getter;
import net.group6.transitor.utils.Logger;

@Getter
public class MultipleFinder {

    private BusGraph graph;
    private HikariDataSource ds;
    private boolean found = false;
    private static final double LINE_CHANGE_PENALTY = 60;

    public MultipleFinder(HikariDataSource ds, BusGraph graph) {
        this.graph = graph;
        this.ds = ds;
    }

    public Pair<List<DynamicRoute>, LocalTime> findOptimalRoute(long secondsToStation, String start, String end) throws SQLException {
        PriorityQueue<PathState> queue = new PriorityQueue<>();
        Map<String, Double> weights = new HashMap<>();
        Map<String, DynamicRoute> previousEdges = new HashMap<>();
        Map<String, LocalTime> arrivalTimes = new HashMap<>();
        Set<String> visited = new HashSet<>();
    
        LocalTime initialTime = LocalTime.now().plusSeconds(secondsToStation);
        arrivalTimes.put(start, initialTime);
        queue.add(new PathState(start, 0, new ArrayList<>(), new HashSet<>(), initialTime));
        weights.put(start, 0.0);
    
        while (!queue.isEmpty()) {
            PathState currentState = queue.poll();
            String currentVertex = currentState.getVertex();
            LocalTime currentTime = currentState.getCurrentTime();
    
            if (visited.contains(currentVertex)) {
                continue;
            }
            visited.add(currentVertex);
    
            if (currentVertex.equals(end)) {
                found = true;
                return new Pair<>(reconstructPath(previousEdges, end), currentState.getCurrentTime());
            }
    
            for (DynamicRoute edge : graph.getEdges(currentVertex)) {
                String neighbor = edge.getToId();
                if (visited.contains(neighbor)) {
                    continue;
                }
    
                Map<Integer, String> soonestStopTimes = edge.getSoonestStopTimes(currentTime);
                for (Map.Entry<Integer, String> entry : soonestStopTimes.entrySet()) {
                    int routeId = entry.getKey();
                    LocalTime departureTime = LocalTime.parse(entry.getValue().split("-")[0]);
                    int tripId = Integer.valueOf(entry.getValue().split("-")[1]);
                
                    LocalTime arrivalTime = departureTime.plusSeconds((long)edge.getWeight());
                    double newWeight = currentState.getWeight() + arrivalTime.minusSeconds(currentTime.toSecondOfDay()).toSecondOfDay();
    
                    if (!currentState.getCurrentRoutes().isEmpty() && !currentState.getCurrentRoutes().contains(edge.getChosenRouteId())) {
                        newWeight += LINE_CHANGE_PENALTY;
                        //arrivalTime.plusSeconds((long) LINE_CHANGE_PENALTY);
                    }
    
                    if (newWeight < weights.getOrDefault(neighbor, Double.MAX_VALUE)) {
                        weights.put(neighbor, newWeight);
                        previousEdges.put(neighbor, edge);
                        edge.setChosenRouteId(routeId); // Store the chosen route ID
                        edge.setChosenStopTime(departureTime); // Store the chosen stop time
                        edge.setChosenTravelledTime(arrivalTime);
                        edge.setChosenTripId(tripId);
                        List<DynamicRoute> newPath = new ArrayList<>(currentState.getPath());
                        newPath.add(edge);
                        Set<Integer> newCurrentRoutes = new HashSet<>(currentState.getCurrentRoutes());
                        newCurrentRoutes.add(routeId);
                        queue.add(new PathState(neighbor, newWeight, newPath, newCurrentRoutes, arrivalTime));
                        arrivalTimes.put(neighbor, arrivalTime);
                    }
                }
            }
        }
    
        found = false;
        return null;
    }
    

    private List<DynamicRoute> reconstructPath(Map<String, DynamicRoute> previousEdges, String end) {
        List<DynamicRoute> path = new ArrayList<>();
        for (DynamicRoute at = previousEdges.get(end); at != null; at = previousEdges.get(at.getFromId())) {
            path.add(at);
        }
        Collections.reverse(path);

        
        return path;
    }
}
