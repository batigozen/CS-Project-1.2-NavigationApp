package net.group6.transitor.backend.logic.bus_connections.algo;

import java.io.IOException;

import java.net.URISyntaxException;
import java.sql.SQLException;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ForkJoinPool;
import java.util.concurrent.RecursiveAction;

import java.util.stream.Collectors;

import javax.swing.JFrame;

import org.jgrapht.GraphPath;
import org.jgrapht.alg.shortestpath.DijkstraShortestPath;
import org.jgrapht.graph.DefaultDirectedWeightedGraph;
import org.jgrapht.graph.DefaultWeightedEdge;
import org.jungrapht.visualization.VisualizationViewer;

import com.zaxxer.hikari.HikariDataSource;

import lombok.Getter;
import lombok.Setter;

import java.awt.Dimension;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;

import java.io.FileReader;
import java.io.FileWriter;

import net.group6.transitor.backend.database.DataFacade;
import net.group6.transitor.backend.database.SQLInterface;
import net.group6.transitor.backend.errors.InvalidPostCodeException;
import net.group6.transitor.backend.errors.PostcodeNotFoundException;
import net.group6.transitor.backend.errors.RateLimitExcededException;
import net.group6.transitor.backend.errors.ServiceDownException;
//import net.group6.transitor.backend.logic.bus_connections.BusNetworkManager;
import net.group6.transitor.backend.logic.bus_connections.Edge;
import net.group6.transitor.backend.models.bus.*;
import net.group6.transitor.backend.models.postcode.PostCode;
import net.group6.transitor.backend.models.routing.Route;
import net.group6.transitor.backend.routing.DistanceCalculator;
import net.group6.transitor.utils.*;

public class MultipleFinder {

    private BusGraph graph;
    private HikariDataSource ds;

    private static final double LINE_CHANGE_PENALTY = 5.0; // Penalty for changing bus lines

    @Getter
    private boolean found = false;

    public MultipleFinder(HikariDataSource ds, BusGraph graph) {
        this.graph = graph;
        this.ds = ds;
    }

    public List<DynamicRoute> findOptimalRoute(String start, String end) {
        PriorityQueue<PathState> queue = new PriorityQueue<>();
        Map<String, Double> weights = new HashMap<>();
        Map<String, DynamicRoute> previousEdges = new HashMap<>();
        Set<String> visited = new HashSet<>();

        queue.add(new PathState(start, 0, new ArrayList<>(), new HashSet<>()));
        weights.put(start, 0.0);

        while (!queue.isEmpty()) {
            PathState currentState = queue.poll();
            String currentVertex = currentState.getVertex();

            if (visited.contains(currentVertex)) {
                continue;
            }
            visited.add(currentVertex);

            if (currentVertex.equals(end)) {
                found = true;
                return reconstructPath(previousEdges, end);
            }

            for (DynamicRoute edge : graph.getEdges(currentVertex)) {
                String neighbor = edge.getToId();
                if (visited.contains(neighbor)) {
                    continue;
                }

                double newWeight = currentState.getWeight() + edge.getWeight();

                if (!currentState.getCurrentRoutes().isEmpty() && Collections.disjoint(currentState.getCurrentRoutes(), edge.getRouteIds())) {
                    newWeight += LINE_CHANGE_PENALTY;
                }

                if (newWeight < weights.getOrDefault(neighbor, Double.MAX_VALUE)) {
                    weights.put(neighbor, newWeight);
                    previousEdges.put(neighbor, edge);
                    List<DynamicRoute> newPath = new ArrayList<>(currentState.getPath());
                    newPath.add(edge);
                    Set<Integer> newCurrentRoutes = new HashSet<>(currentState.getCurrentRoutes());
                    newCurrentRoutes.retainAll(edge.getRouteIds());
                    queue.add(new PathState(neighbor, newWeight, newPath, newCurrentRoutes.isEmpty() ? new HashSet<>(edge.getRouteIds()) : newCurrentRoutes));
                }
            }

            if (queue.isEmpty()) {
                found = false;
            }
        }

        return null;
    }

    private List<DynamicRoute> reconstructPath(Map<String, DynamicRoute> previousEdges, String end) {
        List<DynamicRoute> path = new ArrayList<>();
        List<DynamicRoute> stack = new ArrayList<>();
        Set<Integer> commonRoutes = new HashSet<>();

        DynamicRoute currentRoute = previousEdges.get(end);
        if (currentRoute != null) {
            stack.add(currentRoute);
            commonRoutes.addAll(currentRoute.getRouteIds());
            end = currentRoute.getFromId();

            while (previousEdges.containsKey(end)) {
                DynamicRoute nextRoute = previousEdges.get(end);
                commonRoutes.retainAll(nextRoute.getRouteIds());

                if (commonRoutes.isEmpty()) {
                    commonRoutes.addAll(nextRoute.getRouteIds());
                    for (DynamicRoute route : stack) {
                        route.setRouteIds(new HashSet<>(commonRoutes));
                        path.add(route);
                    }
                    stack.clear();
                }

                stack.add(nextRoute);
                end = nextRoute.getFromId();
            }

            for (DynamicRoute route : stack) {
                route.setRouteIds(new HashSet<>(commonRoutes));
                path.add(route);
            }
        }

        Collections.reverse(path);
        return path;
    }

}
