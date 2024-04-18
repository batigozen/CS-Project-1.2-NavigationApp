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
import net.group6.transitor.utils.Config;
import net.group6.transitor.utils.Logger;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;

/**
 * Provides calculation methods for distances and routes using Dijkstra's
 * algorithm.
 * This class extends {@link DistanceCalculator}, specializing its methods for
 * actual route and distance calculations.
 */
public class ActualCalculator extends DistanceCalculator {

    public ActualCalculator(Config config) {
        super(config);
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
        double distance = 0;
        for (int i = 0; i < coordinates.size() - 1; i++) {
            Coordinate point1 = coordinates.get(i);
            Coordinate point2 = coordinates.get(i + 1);
            distance += Math.sqrt(Math.pow(point1.getLatitude() - point2.getLatitude(), 2)
                    + Math.pow(point1.getLongitude() - point2.getLongitude(), 2));
        }
        return distance;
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
        return coordinates;
    }

    /**
     * Creates and configures a GraphHopper instance with data from a specified OSM
     * file.
     *
     * @param osmFile The path to the OpenStreetMap (.osm) file.
     * @return A configured {@link GraphHopper} instance ready for routing.
     */
    static GraphHopper createGraphHopperInstance(String osmFile) {
        GraphHopper hopper = new GraphHopper();
        hopper.setOSMFile(osmFile);
        hopper.setGraphHopperLocation("target/routing-graph-cache");

        // Create a new custom model
        CustomModel customModel = new CustomModel();
        // // Set speed modifications: Reduce the speed limit on "residential" roads
        // customModel.addToSpeed(If("road_class == RESIDENTIAL", MULTIPLY, "0.8"));
        // // Set priority modifications: Decrease priority for "destination" access
        // roads
        // customModel.addToPriority(If("road_access == DESTINATION", MULTIPLY, "0.5"));

        // TODO Define the profile using the custom model. Make it dynamic between
        // bike/foot/bus
        Profile profile = new Profile("car")
                .setVehicle("car")
                .setWeighting("custom")
                .setCustomModel(customModel);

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
    static List<GHPoint> getRouteWithDijkstra(GraphHopper hopper, Coordinate start, Coordinate end) {
        LocationIndex locationIndex = hopper.getLocationIndex();
        Snap snapStart = locationIndex.findClosest(start.getLatitude(), start.getLongitude(), EdgeFilter.ALL_EDGES);
        Snap snapEnd = locationIndex.findClosest(end.getLatitude(), end.getLongitude(), EdgeFilter.ALL_EDGES);

        BaseGraph graph = hopper.getBaseGraph();

        DijkstraAlgorithm dijkstra = new DijkstraAlgorithm(graph);
        dijkstra.findRoute(snapStart.getClosestNode());
        List<Integer> nodePath = dijkstra.getPath(snapEnd.getClosestNode());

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
