package net.group6.transitor.backend.logic.bus_connections;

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
import net.group6.transitor.backend.errors.NoRouteFoundException;
import net.group6.transitor.backend.errors.PostcodeNotFoundException;
import net.group6.transitor.backend.errors.RateLimitExcededException;
import net.group6.transitor.backend.errors.ServiceDownException;
import net.group6.transitor.backend.logic.bus_connections.algo.BusGraph;
import net.group6.transitor.backend.logic.bus_connections.algo.DynamicRoute;
import net.group6.transitor.backend.logic.bus_connections.algo.MultipleFinder;
import net.group6.transitor.backend.models.bus.*;
import net.group6.transitor.backend.models.postcode.PostCode;
import net.group6.transitor.backend.models.routing.Coordinate;
import net.group6.transitor.backend.models.routing.RouteConfig;
import net.group6.transitor.backend.routing.ActualCalculator;
import net.group6.transitor.backend.routing.DistanceCalculator;
import net.group6.transitor.utils.*;

public class BusNetworkManager {

    private Map<Integer, Trip> trips;
    private Map<Integer, StopTime> stopTimes;
    private Map<String, Stop> stops;
    private Map<Integer, BusRoute> routes;
    private HikariDataSource ds;
    private File dataFile;

    @Getter
    @Setter
    private boolean cached = false;

    private final Map<String, List<DynamicRoute>> adjacencyList = new ConcurrentHashMap<>();

    private DefaultDirectedWeightedGraph<String, DynamicRoute> busGraph;

    public BusNetworkManager(HikariDataSource ds) {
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
            populateGraph();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void load() {
        try {
            loadGraphFromFile();
            populateGraph();
        } catch (IOException e) {
        }

    }

    public void populateGraph() {
        busGraph = new DefaultDirectedWeightedGraph<>(DynamicRoute.class);

        // Add vertices
        adjacencyList.keySet().forEach(busGraph::addVertex);

        // Add edges
        adjacencyList.forEach((source, dynamicRoutes) -> {
            for (DynamicRoute route : dynamicRoutes) {
                busGraph.addEdge(route.getFromId(), route.getToId(), route);
            }

        });
    }

    public void demo(DataFacade facade) {
        try {

            BusGraph busGraph = new BusGraph();
            
            adjacencyList.keySet().forEach(busGraph::addVertex);
            adjacencyList.forEach((source, dynamicRoutes) -> {
                for (DynamicRoute route : dynamicRoutes) {
                    busGraph.addEdge(route);
                }
    
            });

            

            PostCode p1 = facade.retrievePostalCode("6229PB");
            PostCode p2 = facade.retrievePostalCode("6217CD");

            int maxRadius = (int) (1 * 400); // Maximum radius in meters
            int radiusIncrement = 200; // Radius increment in meters

            List<Stop> startStops;
            List<Stop> endStops;

            int currentRadius = 100;
            
            MultipleFinder multipleFinder = new MultipleFinder(ds, busGraph);

            while (currentRadius < maxRadius) {
                Logger.info("Finding stops within radius: " + currentRadius + " meters");

                // Find nearby start and end stops within the current radius
                startStops = facade.getStopsWithinRadius(p1.getCoordinate(), currentRadius);
                endStops = facade.getStopsWithinRadius(p2.getCoordinate(), currentRadius);

                if(endStops.isEmpty() || startStops.isEmpty()){
                    currentRadius += radiusIncrement;
                } else {
                    for(Stop start : startStops)
                        for(Stop end : endStops) {
                            
                            List<DynamicRoute> conection = multipleFinder.findOptimalRoute(start.getStopId(), end.getStopId());
                            if(!multipleFinder.isFound()) continue;

                                Logger.info(conection.toString());
                                Logger.info("@@@@@@@@@@@@@@@@@@@@@@@@@@@");
                                return;

                        
                        }

                            
                    }
                } 

                // List<BusConnection> connections = data.getDirectConnections(startStops,
                // endStops,
                // routeConfig.startTime);

                // if (!connections.isEmpty()) {
                // // Sort connections by departure time to find the earliest one
                // connections.sort(Comparator.comparing(BusConnection::getDepartureTime));

                // BusConnection bestConnection = connections.get(0);

                // return buildDirectRoute(bestConnection, routeConfig);
                // }
                


            // Increase the radius and try again if no valid route has been found
            
        } catch (Exception ex) {
        }

        // } catch (RateLimitExcededException e) {
        // // TODO Auto-generated catch block
        // e.printStackTrace();
        // } catch (ServiceDownException e) {
        // // TODO Auto-generated catch block
        // e.printStackTrace();
        // } catch (PostcodeNotFoundException e) {
        // // TODO Auto-generated catch block
        // e.printStackTrace();
        // } catch (InvalidPostCodeException e) {
        // // TODO Auto-generated catch block
        // e.printStackTrace();
        // } catch (SQLException e) {
        // // TODO Auto-generated catch block
        // e.printStackTrace();
        // } catch (IOException e) {
        // // TODO Auto-generated catch block
        // e.printStackTrace();
        // } catch (URISyntaxException e) {
        // // TODO Auto-generated catch block
        // e.printStackTrace();
        // }
    }

    // public List<Object> route()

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

        DynamicRoute edge = getEdge(sourceStopId, destinationStopId);

        if (edge == null) {
            ActualCalculator calculator = new ActualCalculator();
            LinkedList<Coordinate> coordinates;

            double distance = 1;

            try {
                coordinates = calculator.getRoute(sourceStop.getCoordinate(),
                        destinationStop.getCoordinate());

                distance = calculator.getDistance(coordinates);
            } catch (NoRouteFoundException e) {
                // TODO Auto-generated catch block
                e.printStackTrace();
            }
            
            edge = new DynamicRoute(
                    ds,
                    new HashSet<>(),
                    sourceStopId,
                    destinationStopId,
                    calculator.calcBusTime(distance));
            adjacencyList.get(sourceStopId).add(edge);
        }

        edge.addRouteId(routeId);

    }

    // Retrieve an edge between two stops, if it exists
    private DynamicRoute getEdge(String sourceStopId, String destinationStopId) {
        List<DynamicRoute> edges = adjacencyList.get(sourceStopId);
        if (edges != null) {
            for (DynamicRoute edge : edges) {
                if (edge.getToId().equals(destinationStopId)) {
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

                                addEdge(sourceStopId, destinationStopId, trip.getRouteId());
                            }
                        }
                    }
                }

            }
        }

    }

    // Print the graph
    public void printGraph() {
        adjacencyList.forEach((stopId, edges) -> {
            Logger.info("Stop " + stopId + ":");
            edges.forEach(edge -> Logger.info(" -> " + edge));
        });
    }

    private void saveGraphToFile() throws IOException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(dataFile))) {
            for (Map.Entry<String, List<DynamicRoute>> entry : adjacencyList.entrySet()) {
                String source = entry.getKey();
                for (DynamicRoute edge : entry.getValue()) {
                    StringBuilder routeIdsBuilder = new StringBuilder();
                    for (Integer routeId : edge.getRouteIds()) {
                        routeIdsBuilder.append(routeId).append(",");
                    }
                    // Remove the trailing comma
                    if (routeIdsBuilder.length() > 0) {
                        routeIdsBuilder.setLength(routeIdsBuilder.length() - 1);
                    }
                    writer.write(String.format(
                            "%s,%s,%f,%s%n", source, edge.getToId(), edge.getWeight(),
                            routeIdsBuilder.toString()));
                }
            }
        }
    }

    private void loadGraphFromFile() throws IOException {
        adjacencyList.clear(); // Clear the current adjacency list before loading from file

        // Temporary map to store edges until all vertices are added
        Map<String, List<DynamicRoute>> tempEdges = new HashMap<>();

        try (BufferedReader reader = new BufferedReader(new FileReader(dataFile))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",", 4);
                String source = parts[0];
                String destination = parts[1];
                double distance = Double.parseDouble(parts[2]);

                Set<Integer> routeIds = null;

                if (parts[3].split(",")[0].length() > 0) {
                    routeIds = Arrays.stream(parts[3].split(","))
                            .map(String::trim).map(Integer::parseInt).collect(Collectors.toSet());
                }

                DynamicRoute edge = new DynamicRoute(ds, routeIds, source, destination, distance);

                tempEdges.putIfAbsent(source, new ArrayList<>());
                tempEdges.get(source).add(edge);

                // Ensure both source and destination vertices are added to the adjacency list
                adjacencyList.putIfAbsent(source, Collections.synchronizedList(new ArrayList<>()));
                adjacencyList.putIfAbsent(destination, Collections.synchronizedList(new ArrayList<>()));
            }

            // Now that all vertices are added, add the edges
            for (Map.Entry<String, List<DynamicRoute>> entry : tempEdges.entrySet()) {
                String source = entry.getKey();
                List<DynamicRoute> edges = entry.getValue();
                adjacencyList.get(source).addAll(edges);
            }
        }
    }

    public void exportGraphToPNG(String filename) throws IOException {
        Logger.info("Rendering graph");

        // Visualization with Jungrapht
        VisualizationViewer<String, DynamicRoute> vv = VisualizationViewer.builder(busGraph)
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
        vv.getRenderContext().setEdgeLabelFunction(dynamicRoute -> {
            String toReturn = "";

            for (int busrouteId : dynamicRoute.getRouteIds()) {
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
