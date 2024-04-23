package net.group6.transitor.backend.calculators;

import com.graphhopper.util.EdgeIterator;
import com.graphhopper.storage.Graph;

/**
 * A* algorithm implementation for finding the shortest path in a graph.
 * This class extends {@link RoutingAlgorithm} and provides methods to compute
 * the
 * shortest path from a source node to a target node using the A* algorithm.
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
public class AStarAlgorithm extends RoutingAlgorithm {
    /**
     * Initializes a new instance of the AStarAlgorithm.
     * 
     * @param graph The graph on which to run the algorithm.
     */
    public AStarAlgorithm(Graph graph) {
        super(graph);
    }

    // TODO -> choose admissible heuristic of A* algorithm. Heuristic never has to
    // overestimate the true cost. Analyze difference between different heuristics
    // -> REPORT
    // True cost would be the actual shortest distance from the current node to the
    // target node.

    /**
     * Estimates the heuristic cost from a vertex to the target using a simple
     * Manhattan distance formula.
     * 
     * @param v The vertex index for which to estimate the heuristic.
     * @return The estimated cost to reach the target from vertex v.
     */
    private double heuristic(int v) {
        // Assuming a method to estimate geographic distance; implement accordingly.
        // TODO change his to Harvesine formula
        return Math.abs(graph.getNodeAccess().getLat(v) - graph.getNodeAccess().getLat(target))
                + Math.abs(graph.getNodeAccess().getLon(v) - graph.getNodeAccess().getLon(target));
    }

    /**
     * Executes the A* algorithm from the specified source node to the specified
     * target node.
     * 
     * @param source The index of the source node.
     * @param target The index of the target node.
     */
    public void findRoute(int source, int target) {
        this.source = source;
        this.target = target;
        distTo[source] = 0.0;
        pq.add(new Vertex(source, heuristic(source)));

        while (!pq.isEmpty()) {
            Vertex v = pq.poll();
            int vId = v.id;
            if (vId == target)
                break; // Stop if the target is reached

            // Explore all adjacent vertices
            EdgeIterator iter = graph.createEdgeExplorer().setBaseNode(vId);
            while (iter.next()) {
                int w = iter.getAdjNode();
                double weight = iter.getDistance();
                double costThroughV = distTo[vId] + weight;
                if (distTo[w] > costThroughV) {
                    distTo[w] = costThroughV;
                    edgeTo[w] = iter;
                    double estimatedTotalCost = costThroughV + heuristic(w);
                    pq.add(new Vertex(w, estimatedTotalCost));
                }
            }
        }
    }
}
