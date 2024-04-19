package net.group6.transitor.backend.calculators;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.PriorityQueue;

import com.graphhopper.storage.Graph;
import com.graphhopper.util.EdgeIteratorState;

/**
 * Abstract routing algorihtm class for finding the shortest path in a graph.
 * This class provides methods to compute the shortest paths from a source node
 * to all other nodes in a graph and to retrieve a specific path from a source
 * to a target node.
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
public abstract class RoutingAlgorithm {

    protected Graph graph;
    protected double[] distTo;
    protected EdgeIteratorState[] edgeTo;
    protected PriorityQueue<Vertex> pq;
    protected int source;
    protected int target;

    /**
     * Helper class that represents vertices in the graph with their associated
     * costs in the priority queue.
     */
    protected static class Vertex implements Comparable<Vertex> {
        protected int id;
        protected double cost;

        /**
         * Constructs a Vertex with an identifier and a cost.
         * 
         * @param id   The unique identifier of the vertex within the graph.
         * @param cost The f(n) cost of the vertex as calculated by g(n) + h(n), where
         *             g(n) is the actual cost from the start to n, and h(n) is the
         *             heuristic estimated cost from n to the target.
         */
        public Vertex(int id, double cost) {
            this.id = id;
            this.cost = cost;
        }

        /**
         * Compares this vertex to another vertex based on their f(n) costs.
         * 
         * @param that The vertex to compare against.
         * @return A negative integer, zero, or a positive integer as this vertex's cost
         *         is less than, equal to, or greater than the specified vertex's cost.
         */
        @Override
        public int compareTo(Vertex that) {
            return Double.compare(this.cost, that.cost);
        }
    }

    /**
     * Initializes a new instance of the routing algorithm using a given graph.
     * 
     * @param graph the graph on which to run the algorithm
     */
    public RoutingAlgorithm(Graph graph) {
        this.graph = graph;
        int numNodes = graph.getNodes();
        distTo = new double[numNodes];
        edgeTo = new EdgeIteratorState[numNodes];
        pq = new PriorityQueue<>();

        // Initialize distances to infinity
        for (int i = 0; i < numNodes; i++) {
            distTo[i] = Double.POSITIVE_INFINITY;
        }
    }

    /**
     * Executes the algorithm from the specified source node to the specified
     * target node.
     * 
     * @param source The index of the source node.
     * @param target The index of the target node.
     */
    public abstract void findRoute(int source, int target);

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
