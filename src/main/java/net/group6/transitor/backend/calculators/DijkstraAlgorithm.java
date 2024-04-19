package net.group6.transitor.backend.calculators;

import com.graphhopper.util.EdgeIterator;
import com.graphhopper.storage.Graph;

import java.util.List;
import java.util.ArrayList;
import java.util.Collections;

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

    /**
     * Retrieves the shortest path to a given target node.
     * 
     * @param target the index of the target node to find the path to
     * @return a list of node indices representing the path from the nearest found
     *         source to the target,
     *         or an empty list if no path is found.
     */
    public List<Integer> getPath(int target) {
        List<Integer> path = new ArrayList<>();
        if (distTo[target] == Double.POSITIVE_INFINITY) {
            return path; // Return empty path if target is unreachable
        }
        for (int at = target; at != source; at = edgeTo[at].getBaseNode()) {
            path.add(at);
        }
        path.add(source); // Add the source node explicitly at the end
        Collections.reverse(path);
        return path;
    }
}
