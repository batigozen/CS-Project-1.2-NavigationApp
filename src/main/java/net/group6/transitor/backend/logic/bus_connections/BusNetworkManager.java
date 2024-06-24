package net.group6.transitor.backend.logic.bus_connections;

import java.awt.Dimension;
import java.io.*;
import java.sql.SQLException;
import java.time.LocalTime;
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

import javafx.util.Pair;
import lombok.Getter;
import lombok.Setter;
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
import net.group6.transitor.backend.logic.bus_connections.algo.SimpleStopTime;
import net.group6.transitor.backend.models.bus.*;
import net.group6.transitor.backend.models.postcode.PostCode;
import net.group6.transitor.backend.models.routing.Coordinate;
import net.group6.transitor.backend.routing.ActualCalculator;
import net.group6.transitor.backend.routing.AerialCalculator;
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
        this.cached = dataFile.exists();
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
            e.printStackTrace();
        }
    }

    private void populateGraph() {
        busGraph = new DefaultDirectedWeightedGraph<>(DynamicRoute.class);

        for (String stopId : adjacencyList.keySet())
            busGraph.addVertex(stopId);

        adjacencyList.forEach((source, dynamicRoutes) -> {
            dynamicRoutes.forEach(route -> busGraph.addEdge(route.getFromId(), route.getToId(), route));
        });
    }

    public List<DynamicRoute> determineRoute(DataFacade facade, PostCode p1, PostCode p2) {
        try {
            BusGraph busGraph = new BusGraph();

            adjacencyList.keySet().forEach(busGraph::addVertex);
            adjacencyList.forEach((source, dynamicRoutes) -> {
                for (DynamicRoute route : dynamicRoutes) {
                    busGraph.addEdge(route);
                }
            });

            int currentRadius = 600;

            List<Pair<List<DynamicRoute>, LocalTime>> results = new ArrayList<>();

            Logger.info("Finding stops within radius: " + currentRadius + " meters");

            long millis = System.currentTimeMillis();

            List<Stop> startStops = facade.getStopsWithinRadius(p1.getCoordinate(), currentRadius);
            List<Stop> endStops = facade.getStopsWithinRadius(p2.getCoordinate(), currentRadius);

            if (endStops.isEmpty() || startStops.isEmpty()) {
                return null;
            }

            for (Stop start : startStops) {
                for (Stop end : endStops) {
                    MultipleFinder multipleFinder = new MultipleFinder(ds, busGraph);
                    AerialCalculator calculator = new AerialCalculator();
                    LinkedList<Coordinate> coords = new LinkedList<>();
                    try{
                        coords = calculator.getRoute(p1.getCoordinate(), start.getCoordinate());
                    } catch (Exception ex) {
                        coords.add(p1.getCoordinate());
                        coords.add(start.getCoordinate());
                    }

                    Pair<List<DynamicRoute>, LocalTime> connection = multipleFinder
                            .findOptimalRoute(
                                (long)calculator.calcWalkingTime(calculator.getDistance(coords)), start.getStopId(), end.getStopId());

                    if (multipleFinder.isFound()) {
                        results.add(connection);
                    }
                }
            }

            results.sort(new Comparator<Pair<List<DynamicRoute>, LocalTime>>() {
                @Override
                public int compare(Pair<List<DynamicRoute>, LocalTime> p1, Pair<List<DynamicRoute>, LocalTime> p2) {
                    return p1.getValue().compareTo(p2.getValue());
                }
            });


            Logger.info(startStops.size() * endStops.size() + " in " + (System.currentTimeMillis() - millis));

            for (Pair<List<DynamicRoute>, LocalTime> pair : results) {
                if (pair.getKey().size() > 0)
                    return pair.getKey();
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        return null;
    }

    public void addStop(String stopId) {
        adjacencyList.computeIfAbsent(stopId, k -> Collections.synchronizedList(new ArrayList<>()));
    }

    int edgeCount = 0;

    public void addEdge(String sourceStopId, String destinationStopId, Integer routeId, Integer tripId, StopTime time) {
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
                coordinates = calculator.getRoute(sourceStop.getCoordinate(), destinationStop.getCoordinate());
                distance = calculator.calcBusTime(calculator.getDistance(coordinates));
            } catch (NoRouteFoundException e) {
                Logger.error("Couldn't determine dist between " + sourceStopId + " and " + destinationStopId);
            }

            edge = new DynamicRoute(ds, new HashSet<>(), sourceStopId, destinationStopId, distance);
            adjacencyList.get(sourceStopId).add(edge);
        }

        edge.addRouteId(routeId);
        edge.addStopTimes(routeId, tripId, time);
    }

    private DynamicRoute getEdge(String sourceStopId, String destinationStopId) {
        return adjacencyList.getOrDefault(sourceStopId, Collections.emptyList()).stream()
                .filter(edge -> edge.getToId().equals(destinationStopId))
                .findFirst().orElse(null);
    }

    public void buildGraph() {
        stops.keySet().parallelStream().forEach(this::addStop);

        Map<Integer, List<StopTime>> tripStopTimes = stopTimes.values().parallelStream()
                .collect(Collectors.groupingByConcurrent(StopTime::getTripId));

        Map<Integer, List<Trip>> routeTrips = trips.values().parallelStream()
                .collect(Collectors.groupingByConcurrent(Trip::getRouteId));

        ForkJoinPool.commonPool().invoke(new AddEdgesTask(routes.values(), routeTrips, tripStopTimes));
    }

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
            List<RecursiveAction> tasks = routes.stream()
                    .map(AddEdgesTaskForRoute::new)
                    .collect(Collectors.toList());
            invokeAll(tasks);
        }

        private class AddEdgesTaskForRoute extends RecursiveAction {
            private final BusRoute route;

            public AddEdgesTaskForRoute(BusRoute route) {
                this.route = route;
            }

            @Override
            protected void compute() {
                List<Trip> tripsForRoute = routeTrips.get(route.getRouteId());
                if (tripsForRoute != null) {
                    tripsForRoute.forEach(trip -> {
                        List<StopTime> stopTimesForTrip = tripStopTimes.get(trip.getTripId());
                        if (stopTimesForTrip != null) {
                            stopTimesForTrip.sort(Comparator.comparingInt(StopTime::getStopSequence));
                            for (int i = 0; i < stopTimesForTrip.size() - 1; i++) {
                                String sourceStopId = stopTimesForTrip.get(i).getStopId();
                                String destinationStopId = stopTimesForTrip.get(i + 1).getStopId();

                                if (!(stops.containsKey(sourceStopId) && stops.containsKey(destinationStopId)))
                                    continue;

                                addEdge(
                                        sourceStopId,
                                        destinationStopId,
                                        trip.getRouteId(),
                                        trip.getTripId(),
                                        stopTimesForTrip.get(i));
                            }
                        }
                    });
                }
            }
        }
    }

    public void printGraph() {
        adjacencyList.forEach((stopId, edges) -> {
            Logger.info("Stop " + stopId + ":");
            edges.forEach(edge -> Logger.info(" -> " + edge));
        });
    }

    private void saveGraphToFile() throws IOException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(dataFile))) {
            for (Map.Entry<String, List<DynamicRoute>> entry : adjacencyList.entrySet()) {
                writer.write(entry.getKey() + "?");
                for (DynamicRoute edge : entry.getValue()) {
                    writer.write(edge.serialize() + "*");
                }
                writer.newLine();
            }
        }
    }

    private void loadGraphFromFile() throws IOException {
        adjacencyList.clear();
        try (BufferedReader reader = new BufferedReader(new FileReader(dataFile))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split("\\?");

                if (parts.length == 1)
                    adjacencyList.put(parts[0], new ArrayList<>());

                else
                    for (String part : parts[1].split("\\*")) {
                        DynamicRoute route = DynamicRoute.deserialize(part, ds);
                        adjacencyList.computeIfAbsent(parts[0], k -> new ArrayList<>()).add(route);
                    }
            }
        }
    }

    public void exportGraphToPNG(String filename) throws IOException {
        Logger.info("Rendering graph");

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
                    toReturn += SQLInterface.getBusRouteById(ds, busrouteId).getRouteShortName() + " | ";
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
            return toReturn;
        });

        JFrame frame = new JFrame("Bus Network Graph");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.getContentPane().add(vv.getComponent());
        frame.pack();
        frame.setVisible(true);
    }
}
