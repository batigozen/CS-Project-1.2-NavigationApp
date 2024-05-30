package net.group6.transitor.backend.routing;

import com.graphhopper.util.EdgeIterator;
import com.graphhopper.util.EdgeIteratorState;

import net.group6.transitor.backend.logic.ConfigController;
import net.group6.transitor.utils.Config;
import net.group6.transitor.utils.Logger;

import java.util.LinkedList;
import java.util.List;
import java.util.PriorityQueue;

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
    // Additional data structures for the reverse search from the target
    protected double[] distToTarget;
    protected EdgeIteratorState[] edgeToTarget;
    protected PriorityQueue<Vertex> pqTarget;
    protected Config config = ConfigController.getConfig();

    /**
     * Initializes a new instance of the AStarAlgorithm.
     * 
     * @param graph The graph on which to run the algorithm.
     */
    public AStarAlgorithm(Graph graph) {
        super(graph);
        distToTarget = new double[graph.getNodes()];
        edgeToTarget = new EdgeIteratorState[graph.getNodes()];
        pqTarget = new PriorityQueue<>();
        for (int i = 0; i < graph.getNodes(); i++) {
            distToTarget[i] = Double.POSITIVE_INFINITY;
        }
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
    private double basicHeuristic(int v) {
        // Assuming a method to estimate geographic distance; implement accordingly.
        // TODO change his to Harvesine formula
        return Math.abs(graph.getNodeAccess().getLat(v) - graph.getNodeAccess().getLat(target))
                + Math.abs(graph.getNodeAccess().getLon(v) - graph.getNodeAccess().getLon(target));
    }

    /**
     * Estimates the heuristic cost from a vertex to the target using Euclidean
     * distance.
     *
     * @param v The vertex index for which to estimate the heuristic.
     * @return The estimated cost to reach the target from vertex v using Euclidean
     *         distance.
     */

    private double euclideanHeuristic(int v) {
        double dx = graph.getNodeAccess().getLon(v) - graph.getNodeAccess().getLon(target);
        double dy = graph.getNodeAccess().getLat(v) - graph.getNodeAccess().getLat(target);
        return Math.sqrt(dx * dx + dy * dy);
    }

    /**
     * Estimates the heuristic cost from a vertex to the target using Chebyshev
     * distance formula.
     * 
     * @param v The vertex index for which to estimate the heuristic.
     * @return The estimated cost to reach the target from vertex v using Chebyshev
     *         distance.
     */
    private double chebyshevHeuristic(int v) {
        double dx = Math.abs(graph.getNodeAccess().getLon(v) - graph.getNodeAccess().getLon(target));
        double dy = Math.abs(graph.getNodeAccess().getLat(v) - graph.getNodeAccess().getLat(target));
        return Math.max(dx, dy);
    }

    /**
     * Executes bidirectional A* from the specified source and target nodes.
     * 
     * To use it, basically change the calls to the findRoute with
     * findBiDirectionalRoute
     * 
     * @param source The index of the source node.
     * @param target The index of the target node.
     */
    public void findBiDirectionalRoute(int source, int target) {
        this.source = source;
        this.target = target;

        // Initialize source and target in their respective priority queues
        pq.add(new Vertex(source, basicHeuristic(source)));
        pqTarget.add(new Vertex(target, basicHeuristic(target)));

        distTo[source] = 0.0;
        distToTarget[target] = 0.0;

        while (!pq.isEmpty() && !pqTarget.isEmpty()) {
            if (step(pq, true) && step(pqTarget, false)) {
                break; // Stop if paths meet
            }
        }
        // Retrieve the complete path by connecting the two halves
    }

    private boolean step(PriorityQueue<Vertex> pq, boolean searchFromSource) {
        Vertex current = pq.poll();
        int currentId = current.id;

        EdgeIterator iter = graph.createEdgeExplorer().setBaseNode(currentId);
        while (iter.next()) {
            int adjNode = iter.getAdjNode();
            double weight = iter.getDistance();
            double[] distTo = searchFromSource ? this.distTo : this.distToTarget;
            double newDist = distTo[currentId] + weight;

            if (newDist < distTo[adjNode]) {
                distTo[adjNode] = newDist;
                (searchFromSource ? edgeTo : edgeToTarget)[adjNode] = iter;
                double heuristic = searchFromSource ? basicHeuristic(adjNode) : basicHeuristic(adjNode);
                pq.add(new Vertex(adjNode, newDist + heuristic));

                // Check if paths have met
                if (searchFromSource && distToTarget[adjNode] != Double.POSITIVE_INFINITY ||
                        !searchFromSource && distTo[adjNode] != Double.POSITIVE_INFINITY) {
                    return false; // Paths have met
                }
            }
        }
        return true;
    }

    /**
     * Executes the Fringe Search algorithm from the specified source node to the
     * specified target node.
     * 
     * To use it, basically change the calls to the findRoute with
     * findFringeRoute
     *
     * @param source The index of the source node.
     * @param target The index of the target node.
     */
    public void findFringeRoute(int source, int target) {
        this.source = source;
        this.target = target;
        List<Integer> fringe = new LinkedList<>();
        List<Integer> nextFringe = new LinkedList<>();
        double[] fLimit = new double[] { chebyshevHeuristic(source) };
        double[] minCost = new double[] { Double.POSITIVE_INFINITY };

        distTo[source] = 0.0;
        fringe.add(source);

        while (!fringe.isEmpty()) {
            double fMin = exploreFringe(fringe, nextFringe, fLimit, minCost);
            if (fMin == -1) { // Path found
                return;
            }
            fringe = new LinkedList<>(nextFringe);
            nextFringe.clear();
            fLimit[0] = fMin;
        }
    }

    private double exploreFringe(List<Integer> fringe, List<Integer> nextFringe, double[] fLimit, double[] minCost) {
        double fMin = Double.POSITIVE_INFINITY;

        for (int node : fringe) {
            if (distTo[node] + basicHeuristic(node) > fLimit[0]) {
                fMin = Math.min(fMin, distTo[node] + basicHeuristic(node));
                continue;
            }

            if (node == target) {
                return -1; // Found the target
            }

            EdgeIterator iter = graph.createEdgeExplorer().setBaseNode(node);
            while (iter.next()) {
                int adjNode = iter.getAdjNode();
                double weight = iter.getDistance();
                double tentativeG = distTo[node] + weight;

                if (tentativeG < distTo[adjNode]) {
                    distTo[adjNode] = tentativeG;
                    edgeTo[adjNode] = iter;
                    if (!nextFringe.contains(adjNode)) {
                        nextFringe.add(adjNode);
                    }
                }
            }
        }
        return fMin;
    }

    /**
     * Executes the A* algorithm from the specified source node to the specified
     * target node.
     * 
     * To change the current heuristic, adjust the lines 80,97
     * 
     * @param source The index of the source node.
     * @param target The index of the target node.
     */
    public void findRoute(int source, int target) {
        this.source = source;
        this.target = target;
        distTo[source] = 0.0;

        switch (config.calculator.algorithm) {
            case "manhattan":
                Logger.info("Using Manhattan heuristic for route calculation.");
                pq.add(new Vertex(source, basicHeuristic(source)));
                break;
            case "chebyshev":
                Logger.info("Using Chebyshev heuristic for route calculation.");
                pq.add(new Vertex(source, chebyshevHeuristic(source)));
                break;
            case "euclidean":
                Logger.info("Using Euclidean heuristic for route calculation.");
                pq.add(new Vertex(source, euclideanHeuristic(source)));
                break;
            default:
                Logger.info("Using Chebyshev heuristic for route calculation.");
                pq.add(new Vertex(source, basicHeuristic(source)));
                break;
        }

        while (!pq.isEmpty()) {
            Vertex current = pq.poll();
            int currentId = current.id;
            if (currentId == target)
                break; // Stop if the target is reached

            // Explore all adjacent vertices
            EdgeIterator iter = graph.createEdgeExplorer().setBaseNode(currentId);
            while (iter.next()) {
                int adjNode = iter.getAdjNode();
                double weight = iter.getDistance();
                double costThroughCurrent = distTo[currentId] + weight;
                if (distTo[adjNode] > costThroughCurrent) {
                    distTo[adjNode] = costThroughCurrent;
                    edgeTo[adjNode] = iter;
                    double estimatedTotalCost = costThroughCurrent + chebyshevHeuristic(adjNode);
                    pq.add(new Vertex(adjNode, estimatedTotalCost));
                }
            }
        }
    }
}
