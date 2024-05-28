package net.group6.transitor.backend.routing;

import com.graphhopper.storage.Graph;
import com.graphhopper.util.EdgeExplorer;
import com.graphhopper.util.EdgeIterator;
import com.graphhopper.util.EdgeIteratorState;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.when;

import java.util.Arrays;

public class DijkstraAlgorithmTest {
    private DijkstraAlgorithm algorithm;
    private Graph graph;
    private EdgeIteratorState edgeState; 

 @BeforeEach
public void setUp() {
    graph = Mockito.mock(Graph.class);
    algorithm = new DijkstraAlgorithm(graph);

    // Initialize the edgeTo array
    int numNodes = 3; // Change this to the number of nodes in your graph
    algorithm.edgeTo = new EdgeIteratorState[numNodes];
    Arrays.fill(algorithm.edgeTo, null);
}

    @Test
    public void testFindRoute() {
        // Mock the Graph methods
        when(graph.createEdgeExplorer()).thenReturn(Mockito.mock(EdgeExplorer.class));
        edgeState = Mockito.mock(EdgeIteratorState.class); // Assign a value to edgeState
        assertEquals(edgeState, algorithm.edgeTo[1]);
        assertEquals(edgeState, algorithm.edgeTo[2]);
    }
}
