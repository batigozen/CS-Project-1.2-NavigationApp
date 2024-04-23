package net.group6.transitor.backend.calculators;

import com.graphhopper.util.EdgeIterator;
import com.graphhopper.storage.Graph;

/**
 * Dijkstra's algorithm implementation for finding the shortest path in a graph.
 * This class extends {@link RoutingAlgorithm} and provides methods to compute
 * the shortest path from a source node to a target node using Dijkstra's
 * algorithm.
 * 
 * Properties:
 * - {@code graph}: An instance of {@code Graph} representing the graph on which
 * the algorithm operates.
 * - {@code nodeAccess}: Provides access to the nodes' geographical data.
 * - {@code distTo}: An array of doubles holding the shortest known distance
 * from the source node to each other node.
 * - {@code edgeTo}: An array storing the last edge on the shortest path to each
 * node.
 * - {@code pq}: A priority queue used to select the next node to visit based on
 * the shortest distance.
 */
public class DijkstraAlgorithm extends RoutingAlgorithm {
    /**
     * Initializes a new instance of Dijkstra's algorithm using a given graph.
     * 
     * @param graph the graph on which to run the algorithm
     */
    public DijkstraAlgorithm(Graph graph) {
        super(graph);
    }

    /**
     * Executes Dijkstra's algorithm from a source node.
     * 
     * @param source the index of the source node
     * @param target the index of the target node
     */
    public void findRoute(int source, int target) {
        this.source = source; // Store the source index
        distTo[source] = 0.0;
        pq.add(new Vertex(source, 0.0));

        // Process nodes in priority order
        while (!pq.isEmpty()) {
            Vertex v = pq.poll();
            int vId = v.id;

            // Relax edges outgoing from v
            EdgeIterator iter = graph.createEdgeExplorer().setBaseNode(vId);
            while (iter.next()) {
                int w = iter.getAdjNode();
                double weight = iter.getDistance();
                if (distTo[w] > distTo[vId] + weight) {
                    distTo[w] = distTo[vId] + weight;
                    edgeTo[w] = iter;
                    pq.add(new Vertex(w, distTo[w]));
                }
            }
        }
    }
}
