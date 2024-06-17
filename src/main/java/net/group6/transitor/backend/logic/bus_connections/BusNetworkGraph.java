package net.group6.transitor.backend.logic.bus_connections;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.sql.SQLException;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ForkJoinPool;
import java.util.concurrent.RecursiveAction;
import java.util.function.Function;
import java.util.stream.Collectors;

import javax.imageio.ImageIO;
import javax.swing.JComponent;
import javax.swing.JFrame;

import org.jgrapht.Graph;
import org.jgrapht.graph.DefaultWeightedEdge;
import org.jgrapht.graph.SimpleWeightedGraph;
import org.jgrapht.graph.WeightedPseudograph;
import org.jungrapht.visualization.VisualizationViewer;
import org.jungrapht.visualization.renderers.VertexLabelRenderer;

import com.carrotsearch.hppc.Generated;
import com.zaxxer.hikari.HikariDataSource;

import lombok.Getter;
import lombok.Setter;

import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.FileWriter;

import net.group6.transitor.backend.database.SQLInterface;
import net.group6.transitor.backend.models.bus.*;
import net.group6.transitor.backend.routing.DistanceCalculator;
import net.group6.transitor.utils.*;

public class BusNetworkGraph {

    private Map<Integer, Trip> trips;
    private Map<Integer, StopTime> stopTimes;
    private Map<String, Stop> stops;
    private Map<Integer, BusRoute> routes;
    private HikariDataSource ds;
    private File dataFile;

    @Getter
    @Setter
    private boolean cached = false;

    private final Map<String, List<Edge>> adjacencyList = new ConcurrentHashMap<>();

    public BusNetworkGraph(HikariDataSource ds) {
        dataFile = new File("src/main/java/net/group6/transitor/backend/logic/bus_connections/stations_graph.txt");

        if (dataFile.exists()) {
            cached = true;
        }

        this.ds = ds;
    }

    public void init(Map<Integer, Trip> trips, Map<Integer, StopTime> stopTimes, Map<String, Stop> stops,
            Map<Integer, BusRoute> routes) {
        this.trips = trips;
        this.stopTimes = stopTimes;
        this.stops = stops;
        this.routes = routes;

        buildGraph();
        try {
            saveGraphToFile();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void load() {
        try {
            loadGraphFromFile();
        } catch (IOException e) {}

    }

    private void saveGraphToFile() throws IOException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(dataFile))) {
            for (Map.Entry<String, List<Edge>> entry : adjacencyList.entrySet()) {
                String source = entry.getKey();
                for (Edge edge : entry.getValue()) {
                    StringBuilder routeIdsBuilder = new StringBuilder();
                    for (Integer routeId : edge.getRouteIds()) {
                        routeIdsBuilder.append(routeId).append(",");
                    }
                    // Remove the trailing comma
                    if (routeIdsBuilder.length() > 0) {
                        routeIdsBuilder.setLength(routeIdsBuilder.length() - 1);
                    }
                    writer.write(String.format(
                            "%s,%s,%f,%s%n", source, edge.getDestinationStopId(), edge.getDistance(),
                            routeIdsBuilder.toString()));
                }
            }
        }
    }

    private void loadGraphFromFile() throws IOException {
        adjacencyList.clear(); // Clear the current adjacency list before loading from file

        // Temporary map to store edges until all vertices are added
        Map<String, List<Edge>> tempEdges = new HashMap<>();

        try (BufferedReader reader = new BufferedReader(new FileReader(dataFile))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",", 4);
                String source = parts[0];
                String destination = parts[1];
                double distance = Double.parseDouble(parts[2]);
                Set<Integer> routeIds = Arrays.stream(parts[3].split(","))
                        .map(String::trim).map(Integer::parseInt).collect(Collectors.toSet());

                Edge edge = new Edge(destination);
                edge.setDistance(distance);
                edge.setRouteIds(routeIds);

                tempEdges.putIfAbsent(source, new ArrayList<>());
                tempEdges.get(source).add(edge);

                // Ensure both source and destination vertices are added to the adjacency list
                adjacencyList.putIfAbsent(source, Collections.synchronizedList(new ArrayList<>()));
                adjacencyList.putIfAbsent(destination, Collections.synchronizedList(new ArrayList<>()));
            }

            // Now that all vertices are added, add the edges
            for (Map.Entry<String, List<Edge>> entry : tempEdges.entrySet()) {
                String source = entry.getKey();
                List<Edge> edges = entry.getValue();
                adjacencyList.get(source).addAll(edges);
            }
        }
    }

    // Add nodes (stops) to the graph
    public void addStop(Stop stop) {
        adjacencyList.putIfAbsent(stop.getStopId(), Collections.synchronizedList(new ArrayList<>()));
    }

    // Add edges between stops based on routes
    public void addEdge(String sourceStopId, String destinationStopId, Integer routeId) {
        Stop sourceStop = stops.get(sourceStopId);
        Stop destinationStop = stops.get(destinationStopId);

        if (sourceStop == null || destinationStop == null) {
            throw new IllegalArgumentException("Source or destination stop not found");
        }

        double distance = DistanceCalculator.haversine(
                sourceStop.getStopLat(), sourceStop.getStopLon(),
                destinationStop.getStopLat(), destinationStop.getStopLon());

        Edge edge = getEdge(sourceStopId, destinationStopId);
        if (edge == null) {
            edge = new Edge(destinationStopId);
            adjacencyList.get(sourceStopId).add(edge);
        }
        edge.setDistance(distance);
        edge.addRouteId(routeId);
    }

    // Retrieve an edge between two stops, if it exists
    private Edge getEdge(String sourceStopId, String destinationStopId) {
        List<Edge> edges = adjacencyList.get(sourceStopId);
        if (edges != null) {
            for (Edge edge : edges) {
                if (edge.getDestinationStopId().equals(destinationStopId)) {
                    return edge;
                }
            }
        }
        return null;
    }

    // Build the graph using trips and stop times
    public void buildGraph() {
        // Add all stops as nodes using parallel stream for efficiency
        stops.values().parallelStream().forEach(this::addStop);

        // Map trips to their stop sequences
        Map<Integer, List<StopTime>> tripStopTimes = stopTimes.values().parallelStream()
                .collect(Collectors.groupingByConcurrent(StopTime::getTripId));

        // Map routes to trips
        Map<Integer, List<Trip>> routeTrips = trips.values().parallelStream()
                .collect(Collectors.groupingByConcurrent(Trip::getRouteId));

        // Add edges based on routes using parallel processing
        ForkJoinPool.commonPool().invoke(new AddEdgesTask(routes.values(), routeTrips, tripStopTimes));
    }

    // Recursive task to add edges concurrently
    private class AddEdgesTask extends RecursiveAction {
        private final Collection<BusRoute> routes;
        private final Map<Integer, List<Trip>> routeTrips;
        private final Map<Integer, List<StopTime>> tripStopTimes;

        public AddEdgesTask(Collection<BusRoute> routes, Map<Integer, List<Trip>> routeTrips,
                Map<Integer, List<StopTime>> tripStopTimes) {
            this.routes = routes;
            this.routeTrips = routeTrips;
            this.tripStopTimes = tripStopTimes;
        }

        @Override
        protected void compute() {
            List<AddEdgesTask> subtasks = new ArrayList<>();
            for (BusRoute route : routes) {
                List<Trip> tripsForRoute = routeTrips.get(route.getRouteId());
                if (tripsForRoute != null) {
                    for (Trip trip : tripsForRoute) {
                        List<StopTime> stopTimesForTrip = tripStopTimes.get(trip.getTripId());
                        if (stopTimesForTrip != null) {
                            stopTimesForTrip.sort(Comparator.comparingInt(StopTime::getStopSequence));
                            for (int i = 0; i < stopTimesForTrip.size() - 1; i++) {
                                String sourceStopId = stopTimesForTrip.get(i).getStopId();
                                String destinationStopId = stopTimesForTrip.get(i + 1).getStopId();

                                if (stops.containsKey(sourceStopId) && stops.containsKey(destinationStopId))
                                    addEdge(sourceStopId, destinationStopId, trip.getRouteId());
                            }
                        }
                    }
                }
            }
            invokeAll(subtasks);
        }

    }

    // Print the graph
    public void printGraph() {
        adjacencyList.forEach((stopId, edges) -> {
            Logger.info("Stop " + stopId + ":");
            edges.forEach(edge -> Logger.info(" -> " + edge));
        });
    }

    public void exportGraphToPNG(String filename) throws IOException {
        Logger.info("Rendering graph");

        // Create a JGraphT graph
        Graph<String, DefaultWeightedEdge> jGraphTGraph = new WeightedPseudograph<>(DefaultWeightedEdge.class);

        // Add vertices
        adjacencyList.keySet().forEach(jGraphTGraph::addVertex);

        HashMap<DefaultWeightedEdge, Set<Integer>> labels = new HashMap<>();

        // Add edges
        adjacencyList.forEach((source, edges) -> {
            for (Edge edge : edges) {
                DefaultWeightedEdge jGraphTEdge = jGraphTGraph.addEdge(source, edge.getDestinationStopId());

                if (jGraphTEdge != null) {
                    jGraphTGraph.setEdgeWeight(jGraphTEdge, edge.getDistance());

                    labels.put(jGraphTEdge, edge.getRouteIds());
                }
            }
        });

        // Visualization with Jungrapht
        VisualizationViewer<String, DefaultWeightedEdge> vv = VisualizationViewer.builder(jGraphTGraph)
                .layoutAlgorithm(new org.jungrapht.visualization.layout.algorithms.EiglspergerLayoutAlgorithm<>())
                .viewSize(new Dimension(1920, 1080))
                .build();

        vv.getRenderContext().setVertexLabelFunction(id -> {
            try {
                return SQLInterface.getStop(ds, id).getStopName();
            } catch (SQLException e) {
                e.printStackTrace();
            }
            return id;
        });
        vv.getRenderContext().setEdgeLabelFunction(edge -> {
            String toReturn = "";

            for (int busrouteId : labels.get(edge)) {
                try {
                    toReturn = toReturn + SQLInterface.getBusRouteById(ds, busrouteId).getRouteShortName() + " | ";
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }

            return toReturn;
        });

        // Create a JFrame for visualization
        JFrame frame = new JFrame("Bus Network Graph");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.getContentPane().add(vv.getComponent());
        frame.pack();
        frame.setVisible(true);
    }

}
