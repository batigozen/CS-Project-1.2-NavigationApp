package net.group6.transitor.backend.calculators;

import com.graphhopper.util.EdgeIterator;
import com.graphhopper.util.EdgeIteratorState;
import com.graphhopper.storage.Graph;
import java.util.PriorityQueue;
import java.util.List;
import java.util.ArrayList;
import java.util.Collections;

/**
 * Implementation of A* algorithm for finding the shortest path in a graph using
 * a heuristic.
 * The A* algorithm is a more efficient and effective extension of Dijkstra's
 * algorithm.
 * It employs a heuristic to estimate the distance to the target which helps in
 * guiding the search.
 *
 * @property graph The graph on which the pathfinding will be performed.
 * @property distTo Array storing the shortest known distance from the source
 *           node to each other node.
 * @property edgeTo Array storing the last edge used to reach each node on the
 *           shortest path.
 * @property pq Priority queue used for determining the next node to process
 *           based on estimated total cost.
 * @property source Index of the source node from which to start the
 *           pathfinding.
 * @property target Index of the target node to which the path needs to be
 *           found.
 */
public class AStarAlgorithm {

    private Graph graph;
    private double[] distTo;
    private EdgeIteratorState[] edgeTo;
    private PriorityQueue<Vertex> pq;
    private int source;
    private int target;

    /**
     * Helper class that represents vertices in the graph with their associated
     * costs in the priority queue.
     */
    private static class Vertex implements Comparable<Vertex> {
        private int id;
        private double cost;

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
     * Initializes a new instance of the AStarAlgorithm.
     * 
     * @param graph The graph on which to run the algorithm.
     */
    public AStarAlgorithm(Graph graph) {
        this.graph = graph;
        int numNodes = graph.getNodes();
        distTo = new double[numNodes];
        edgeTo = new EdgeIteratorState[numNodes];
        pq = new PriorityQueue<>();

        // Initialize all distances to infinity, indicating that they are initially
        // unreachable
        for (int i = 0; i < numNodes; i++) {
            distTo[i] = Double.POSITIVE_INFINITY;
        }
    }

    /**
     * Estimates the heuristic cost from a vertex to the target using a simple
     * Manhattan distance formula.
     * 
     * @param v The vertex index for which to estimate the heuristic.
     * @return The estimated cost to reach the target from vertex v.
     */
    private double heuristic(int v) {
        // Assuming a method to estimate geographic distance; implement accordingly.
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

    /**
     * Retrieves the shortest path from the source to the specified target node as a
     * list of node indices.
     * 
     * @param target The target node index.
     * @return A list of node indices representing the path from the source to the
     *         target, or an empty list if no path is found.
     */
    public List<Integer> getPath(int target) {
        List<Integer> path = new ArrayList<>();
        if (distTo[target] == Double.POSITIVE_INFINITY) {
            return path; // Return an empty path if the target is unreachable
        }
        for (int at = target; at != source; at = edgeTo[at].getBaseNode()) {
            path.add(at);
        }
        path.add(source); // Include the source node in the path
        Collections.reverse(path); // Reverse the path to start from the source
        return path;
    }
}
