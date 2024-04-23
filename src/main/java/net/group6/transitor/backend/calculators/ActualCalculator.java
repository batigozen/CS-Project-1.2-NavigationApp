package net.group6.transitor.backend.calculators;

import com.graphhopper.GraphHopper;
import com.graphhopper.config.Profile;
import com.graphhopper.routing.util.EdgeFilter;
import com.graphhopper.storage.BaseGraph;
import com.graphhopper.storage.NodeAccess;
import com.graphhopper.storage.index.LocationIndex;
import com.graphhopper.storage.index.Snap;
import com.graphhopper.util.CustomModel;
import com.graphhopper.util.shapes.GHPoint;

import net.group6.transitor.backend.errors.NoRouteFoundException;
import net.group6.transitor.backend.models.Coordinate;
import net.group6.transitor.backend.models.RouteConfig;
import net.group6.transitor.utils.Config;
import net.group6.transitor.utils.Logger;

import java.io.File;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.UUID;

/**
 * Provides calculation methods for distances and routes using Dijkstra's
 * algorithm.
 * This class extends {@link DistanceCalculator}, specializing its methods for
 * actual route and distance calculations.
 */
public class ActualCalculator extends DistanceCalculator {

    public ActualCalculator(RouteConfig routeConfig, Config config) {
        super(routeConfig, config);
    }

    /**
     * Calculates the distance between a list of coordinates using a simple
     * Euclidean distance formula.
     * This is a straightforward implementation that does not consider road
     * connections or actual travel distance.
     *
     * @param coordinates A LinkedList of {@link Coordinate} objects representing
     *                    points between which distance is measured.
     * @return The summed distance in kilometers between each consecutive pair of
     *         coordinates in the list.
     */
    @Override
    public double getDistance(LinkedList<Coordinate> coordinates) {
        double totalDistance = 0.0;
        for (int i = 0; i < coordinates.size() - 1; i++) {
            totalDistance += haversine(
                    coordinates.get(i).getLatitude(), coordinates.get(i).getLongitude(),
                    coordinates.get(i + 1).getLatitude(), coordinates.get(i + 1).getLongitude());
        }
        return totalDistance;
    }

    /**
     * Calculates the route between two coordinates using Dijkstra's Algorithm.
     * This method utilizes GraphHopper configured with a car profile to compute the
     * route.
     * The route is returned as a LinkedList of Coordinate objects.
     *
     * @param coord1 The starting coordinate.
     * @param coord2 The destination coordinate.
     * @return A LinkedList of {@link Coordinate} representing the computed route.
     * @throws NoRouteFoundException If no route is found between the two points.
     * 
     */
    @Override
    public LinkedList<Coordinate> getRoute(Coordinate coord1, Coordinate coord2) throws NoRouteFoundException {
        GraphHopper hopper = createGraphHopperInstance(this.config.datasets.mapdata);
        List<GHPoint> route = getRouteWithDijkstra(hopper, coord1, coord2);
        Logger.debug("Route calculated: " + route);
        hopper.close();

        if (route.isEmpty()) {
            throw new NoRouteFoundException("No route found between the two points.");
        }

        LinkedList<Coordinate> coordinates = new LinkedList<>();
        for (GHPoint point : route) {
            coordinates.add(new Coordinate(point.getLat(), point.getLon()));
        }

        // Remove graphopper cache
        File graphFolder = new File(hopper.getGraphHopperLocation());
        if (graphFolder.exists()) {
            Logger.debug("Deleting old graph cache...");
            for (File file : graphFolder.listFiles()) {
                if (!file.isDirectory()) {
                    file.delete();
                }
            }
            graphFolder.delete();
        }
        return coordinates;
    }

    /**
     * Creates and configures a GraphHopper instance with data from a specified OSM
     * file.
     *
     * @param osmFile The path to the OpenStreetMap (.osm) file.
     * @return A configured {@link GraphHopper} instance ready for routing.
     */
    private GraphHopper createGraphHopperInstance(String osmFile) {

        String randomHexString = UUID.randomUUID().toString();
        GraphHopper hopper = new GraphHopper();
        hopper.setOSMFile(osmFile);
        hopper.setGraphHopperLocation("target/routing-graph-cache/" + randomHexString);

        // Create a new custom model
        CustomModel customModel = new CustomModel();

        Profile profile = null;
        switch (this.routeConfig.type) {
            case BIKE:
                profile = new Profile("foot")
                        .setVehicle("foot")
                        .setWeighting("custom")
                        .setCustomModel(customModel);
                break;
            case WALK:
                profile = new Profile("bike")
                        .setVehicle("bike")
                        .setWeighting("custom")
                        .setCustomModel(customModel);
                break;
            default:
                profile = new Profile("car")
                        .setVehicle("car")
                        .setWeighting("custom")
                        .setCustomModel(customModel);
                break;
        }

        hopper.setProfiles(profile);
        hopper.importOrLoad();
        return hopper;
    }

    /**
     * Uses Dijkstra's algorithm to find a route between two geographic points.
     *
     * @param hopper The GraphHopper instance initialized with graph data.
     * @param start  The starting {@link Coordinate}.
     * @param end    The ending {@link Coordinate}.
     * @return A list of {@link GHPoint} representing the route from start to end.
     */
    private List<GHPoint> getRouteWithDijkstra(GraphHopper hopper, Coordinate start, Coordinate end) {
        LocationIndex locationIndex = hopper.getLocationIndex();
        Snap snapStart = locationIndex.findClosest(start.getLatitude(), start.getLongitude(), EdgeFilter.ALL_EDGES);
        Snap snapEnd = locationIndex.findClosest(end.getLatitude(), end.getLongitude(), EdgeFilter.ALL_EDGES);

        BaseGraph graph = hopper.getBaseGraph();
        RoutingAlgorithm algorithm = null;

        // Choose the algorithm based on the configuration
        switch (config.calculator.algorithm) {
            case "dijkstra":
                Logger.info("Using Dijkstra's algorithm for route calculation.");
                algorithm = new DijkstraAlgorithm(graph);
                break;
            case "astar":
                Logger.info("Using A* algorithm for route calculation.");
                algorithm = new AStarAlgorithm(graph);
                break;
            default:
                Logger.info("Using Dijkstra's algorithm for route calculation.");
                algorithm = new DijkstraAlgorithm(graph);
                break;
        }

        // Run the algorithm and retrieve the path
        algorithm.findRoute(snapStart.getClosestNode(), snapEnd.getClosestNode());
        List<Integer> nodePath = algorithm.getPath(snapEnd.getClosestNode());

        List<GHPoint> points = new ArrayList<>();
        NodeAccess nodeAccess = graph.getNodeAccess();
        for (int node : nodePath) {
            double lat = nodeAccess.getLat(node);
            double lon = nodeAccess.getLon(node);
            points.add(new GHPoint(lat, lon));
        }

        return points;
    }
}
