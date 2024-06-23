package net.group6.transitor.backend.routing;

import com.graphhopper.storage.Graph;
import com.graphhopper.util.GHUtility;
import net.group6.transitor.backend.routing.AStarAlgorithm;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class AStarAlgorithmTest {

    private Graph graph;
    private AStarAlgorithm aStarAlgorithm;

    @BeforeEach
    public void setUp() {
        // // Create a simple in-memory graph
        // graph = new GraphHopperStorage(null, null, false).create(1000);

        // // Add nodes and edges to the graph
        // graph.getNodeAccess().setNode(0, 50.0, 8.0);
        // graph.getNodeAccess().setNode(1, 50.1, 8.1);
        // graph.getNodeAccess().setNode(2, 50.2, 8.2);

        // // Connect nodes with edges
        // GHUtility.setSpeed(60, 60, graph.edge(0, 1).setDistance(1.0));
        // GHUtility.setSpeed(60, 60, graph.edge(1, 2).setDistance(1.0));
        // GHUtility.setSpeed(60, 60, graph.edge(0, 2).setDistance(2.5)); // Direct but longer

        aStarAlgorithm = new AStarAlgorithm(graph);
    }

    @Test
    public void testFindRoute() {
        // Find route from node 0 to node 2
        aStarAlgorithm.findRoute(0, 2);

        // Verify the path
        Assertions.assertEquals(2.0, aStarAlgorithm.distTo[2], 0.01, "The shortest distance should be 2.0");
    }
}
