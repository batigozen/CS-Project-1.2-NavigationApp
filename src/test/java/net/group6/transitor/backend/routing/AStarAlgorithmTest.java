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

public class AStarAlgorithmTest {
    private Graph graph;
    private AStarAlgorithm algorithm;

    @BeforeEach
    public void setUp() {
        graph = Mockito.mock(Graph.class);
        algorithm = new AStarAlgorithm(graph);
        
    }

    @Test
    public void testFindRoute() {
        // Mock the Graph methods
        when(graph.getNodes()).thenReturn(3);
    EdgeIterator edgeIterator = Mockito.mock(EdgeIterator.class);
    EdgeExplorer edgeExplorer = Mockito.mock(EdgeExplorer.class);
    when(graph.createEdgeExplorer()).thenReturn(edgeExplorer);
    when(edgeExplorer.setBaseNode(anyInt())).thenReturn(edgeIterator);
    when(edgeIterator.next()).thenReturn(true, true, false);
        EdgeIteratorState edgeState = Mockito.mock(EdgeIteratorState.class);
        when(edgeIterator.detach(false)).thenReturn(edgeState);

        // Run the findRoute method
        algorithm.findRoute(0, 2);

        // Check that the distTo and edgeTo arrays were updated correctly
        assertEquals(1.0, algorithm.distTo[1]);
        assertEquals(3.0, algorithm.distTo[2]);
        assertEquals(edgeState, algorithm.edgeTo[1]);
        assertEquals(edgeState, algorithm.edgeTo[2]);
    }

    @Test
    public void testFindRoute_NoPath() {
        // Mock the Graph methods
        when(graph.getNodes()).thenReturn(3);
        EdgeIterator edgeIterator = Mockito.mock(EdgeIterator.class);
        EdgeExplorer edgeExplorer = Mockito.mock(EdgeExplorer.class);
        when(graph.createEdgeExplorer()).thenReturn(edgeExplorer);
        when(edgeExplorer.setBaseNode(anyInt())).thenReturn(edgeIterator);
        when(edgeIterator.next()).thenReturn(false);
    
        // Run the findRoute method
        algorithm.findRoute(0, 2);
    
        // Check that the distTo and edgeTo arrays were not updated
        assertEquals(Double.POSITIVE_INFINITY, algorithm.distTo[1]);
        assertEquals(Double.POSITIVE_INFINITY, algorithm.distTo[2]);
        assertEquals(null, algorithm.edgeTo[1]);
        assertEquals(null, algorithm.edgeTo[2]);
    }

    @Test
    public void testFindRoute_SelfLoop() {
        // Mock the Graph methods
        when(graph.getNodes()).thenReturn(1);
        EdgeIterator edgeIterator = Mockito.mock(EdgeIterator.class);
        EdgeExplorer edgeExplorer = Mockito.mock(EdgeExplorer.class);
        when(graph.createEdgeExplorer()).thenReturn(edgeExplorer);
        when(edgeExplorer.setBaseNode(anyInt())).thenReturn(edgeIterator);
        when(edgeIterator.next()).thenReturn(true, false);
        when(edgeIterator.getAdjNode()).thenReturn(0);
        when(edgeIterator.getDistance()).thenReturn(0.0);
        EdgeIteratorState edgeState = Mockito.mock(EdgeIteratorState.class);
        when(edgeIterator.detach(false)).thenReturn(edgeState);
    
        // Run the findRoute method
        algorithm.findRoute(0, 0);
    
        // Check that the distTo and edgeTo arrays were updated correctly
        assertEquals(0.0, algorithm.distTo[0]);
        assertEquals(edgeState, algorithm.edgeTo[0]);
    }
}
