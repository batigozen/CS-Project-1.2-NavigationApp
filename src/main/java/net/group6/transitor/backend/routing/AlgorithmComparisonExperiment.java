// package net.group6.transitor.backend.routing;

// import java.util.ArrayList;
// import java.util.List;
// import java.util.Random;

// import com.graphhopper.GraphHopper;
// import com.graphhopper.reader.osm.Pair;
// import com.graphhopper.routing.util.EdgeFilter;
// import com.graphhopper.storage.BaseGraph;
// import com.graphhopper.storage.index.LocationIndex;
// import com.graphhopper.storage.index.Snap;

// import net.group6.transitor.backend.logic.ConfigController;
// import net.group6.transitor.backend.logic.HopperController;
// import net.group6.transitor.backend.models.routing.Coordinate;

// public class AlgorithmComparisonExperiment {

//     private final int tests;

//     public AlgorithmComparisonExperiment(int tests) {
//         this.tests = tests;
//     }

//     public void runExperiment() {
//         GraphHopper hopper = HopperController.getHopper(ConfigController.getConfig());
//         BaseGraph graph = hopper.getBaseGraph();

//         List<Pair<Snap, Snap>> list = new ArrayList<>();

//         double maxLat = graph.getBounds().maxLat - 0.01;
//         double minLat = graph.getBounds().minLat + 0.01;

//         double maxLon = graph.getBounds().maxLon - 0.01;
//         double minLon = graph.getBounds().minLon + 0.01;

//         Random random = new Random();
//         LocationIndex index = hopper.getLocationIndex();
//         for (int i = 1; i <= tests; i++) {
//             Coordinate start = new Coordinate(random.nextDouble(minLat, maxLat), random.nextDouble(minLon, maxLon));
//             Coordinate end = new Coordinate(random.nextDouble(minLat, maxLat), random.nextDouble(minLon, maxLon));

//             Snap snapStart = index.findClosest(start.getLatitude(), start.getLongitude(), EdgeFilter.ALL_EDGES);
//             Snap snapEnd = index.findClosest(end.getLatitude(), end.getLongitude(), EdgeFilter.ALL_EDGES);

//             System.out.println(snapStart + " " + snapEnd);

//             list.add(new Pair<Snap, Snap>(snapStart, snapEnd));
//         }

//         long dijkstraTime = runAlgorithm("dijkstra", graph, list);
//         long aStarManhattanTime = runAlgorithm("astar_manhattan", graph, list);
//         long aStarEuclideanTime = runAlgorithm("astar_euclidean", graph, list);

//         System.out.println("Dijkstra's Algorithm: Time = " + dijkstraTime + "ms");
//         System.out.println("A* Manhattan: Time = " + aStarManhattanTime + "ms");
//         System.out.println("A* Euclidean: Time = " + aStarEuclideanTime + "ms");
//     }

//     private long runAlgorithm(String algoString, BaseGraph graph, List<Pair<Snap, Snap>> list) {
//         RoutingAlgorithm algorithm = null;

//         //TODO: run the algorithm with a specific heuristic.
//         switch (algoString) {
//             case "dijkstra":
//                 algorithm = new DijkstraAlgorithm(graph);
//                 break;
//             case "astar_manhattan":
//                 algorithm = new AStarAlgorithm(graph, new ManhattanHeuristic());
//                 break;
//             case "astar_euclidean":
//                 algorithm = new AStarAlgorithm(graph, new EuclideanHeuristic());
//                 break;
//             default:
//                 throw new IllegalArgumentException("Unknown algorithm: " + algoString);
//         }

//         long startTime = System.currentTimeMillis();

//         for (Pair<Snap, Snap> pair : list) {
//             algorithm.findRoute(pair.first.getClosestNode(), pair.second.getClosestNode());
//             algorithm.getPath(pair.second.getClosestNode());
//         }

//         return System.currentTimeMillis() - startTime;
//     }

//     public static void main(String[] args) {
//         AlgorithmComparisonExperiment experiment = new AlgorithmComparisonExperiment(5); // Specify the number of tests
//         experiment.runExperiment();
//     }
// }
