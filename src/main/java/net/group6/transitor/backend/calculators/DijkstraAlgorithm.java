package net.group6.transitor.backend.calculators;

import com.graphhopper.util.EdgeIterator;
import com.graphhopper.util.EdgeIteratorState;
import com.graphhopper.storage.NodeAccess;
import com.graphhopper.storage.Graph;

import java.util.PriorityQueue;
import java.util.List;
import java.util.ArrayList;
import java.util.Collections;

/**
 * Implements Dijkstra's algorithm for finding the shortest path in a graph.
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
public class DijkstraAlgorithm {

    private Graph graph;
    private NodeAccess nodeAccess;
    private double[] distTo;
    private EdgeIteratorState[] edgeTo;
    private PriorityQueue<Vertex> pq;

    /**
     * Represents a vertex in the graph, encapsulating its identifier and the
     * distance from the source vertex.
     * This class is used within the priority queue to determine the next vertex to
     * process based on the shortest distance.
     */
    private static class Vertex implements Comparable<Vertex> {
        private int id;
        private double distance;

        /**
         * Constructs a new vertex instance.
         * 
         * @param id       the identifier of the vertex
         * @param distance the distance of this vertex from the source vertex
         */
        public Vertex(int id, double distance) {
            this.id = id;
            this.distance = distance;
        }

        /**
         * Compares this vertex with another vertex based on distance.
         * 
         * @param that the vertex to compare to
         * @return a negative integer, zero, or a positive integer as this vertex
         *         is less than, equal to, or greater than the specified vertex.
         */
        @Override
        public int compareTo(Vertex that) {
            return Double.compare(this.distance, that.distance);
        }
    }

    /**
     * Initializes a new instance of Dijkstra's algorithm using a given graph.
     * 
     * @param graph the graph on which to run the algorithm
     */
    public DijkstraAlgorithm(Graph graph) {
        this.graph = graph;
        this.nodeAccess = graph.getNodeAccess();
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
     * Executes Dijkstra's algorithm from a source node.
     * 
     * @param source the index of the source node
     */
    public void findRoute(int source) {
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
        if (distTo[target] < Double.POSITIVE_INFINITY) {
            // Reconstruct the path by moving backwards from the target
            for (EdgeIteratorState e = edgeTo[target]; e != null; e = edgeTo[e.getBaseNode()]) {
                path.add(e.getAdjNode());
            }
            Collections.reverse(path);
        }
        return path;
    }
}
