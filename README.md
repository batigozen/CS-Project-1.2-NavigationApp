# Transitor

This JavaFX application calculates and renders the distance between two postal codes in Maastricht.

## TODOs

- [x] Implement different heuristic functions for A\*
- [x] Implement bus routes
  - [x] Implement models for bus routes
  - [x] Update CSVInterface to read from Bus route text files
  - [x] Update SQLInterface to read/write to bus routes schemas
  - [x] Refactor Route model
- [x] Implement Java multi-threads
- [x] Begin Report draft
  - [x] Think about algorithm complexity
  - [x] Compare time and space complexities for different algorithms, heuristics
  - [x] Propose research question to Tutor
  - [x] Design and run experiments
- [x] UNIT TESTINNNNNN
- [x] Implement Settings Page
- [x] Code refactoring of UI (and proper javadocs)
- [x] Before submission: cleanup code, uniform documentation and README

## Overview

Transitor is a JavaFX application designed to calculate the distance between two postal codes in Maastricht and render it on a map interface. It provides a user-friendly interface for users to input the codes and visualize the distance between them, while being able to switch between transportation types (biking, walking).

## Table of contents

3. [Features](#features)
4. [Database](#database)
   - [Postal Codes Schema](#postal-codes-schema)
   - [Bus Routes Schema](#bus-routes-schema)
5. [Routing Algorithms](#routing-algorithms)
   - [Dijkstra's Algorithm](#dijkstras-algorithm)
     - [The `findRoute` Function](#the-findroute-function)
   - [The A\* Algorithm Implementation](#the-a-algorithm-implementation)
6. [Usage](#usage)
7. [Credits](#credits)

![UI Screenshot](img/UIScreenshot.png "UI Screenshot")

## Features

- Input two postal codes to calculate the distance between them.
- Visualize the calculated distance on a map interface.
- User-friendly JavaFX GUI for easy interaction.
- Create a route between multiple postal codes and render them at the same time.

## Database

![SQL Schema](out/diagrams/sqlSchemaDiagram/sqlSchemaDiagram.png "SQL Schema")

#### Postal Codes Schema

```sql
-- Creating the district table
CREATE TABLE IF NOT EXISTS district (
    key INTEGER PRIMARY KEY,
    name TEXT
);

-- Creating the district_postalcodes table
CREATE TABLE IF NOT EXISTS district_postalcodes (
    district_key INTEGER,
    postalcode INTEGER CHECK (postalcode >= 1000 AND postalcode <= 9999),
    PRIMARY KEY (district_key, postalcode),
    FOREIGN KEY (district_key) REFERENCES district(key)
);

-- Creating the postcodes table
CREATE TABLE IF NOT EXISTS postcodes (
    key TEXT PRIMARY KEY,
    number INTEGER,
    longitude REAL,
    latitude REAL
);

-- Creating the neighborhood table
CREATE TABLE IF NOT EXISTS neighborhood (
    key TEXT PRIMARY KEY,
    name TEXT,
    district_key INTEGER,
    start_postcode TEXT,
    end_postcode TEXT,
    FOREIGN KEY (district_key) REFERENCES district(key),
    FOREIGN KEY (start_postcode) REFERENCES postcodes(key),
    FOREIGN KEY (end_postcode) REFERENCES postcodes(key)
);
```

#### Bus routes Schema

```sql
-- Create the 'agencies' table
CREATE TABLE IF NOT EXISTS agencies (
    agency_id TEXT PRIMARY KEY,
    agency_name TEXT NOT NULL,
    agency_url TEXT NOT NULL,
    agency_timezone TEXT NOT NULL,
    agency_phone TEXT
);

-- Create the 'busroutes' table
CREATE TABLE IF NOT EXISTS  busroutes (
    route_id INTEGER PRIMARY KEY,
    agency_id TEXT NOT NULL,
    route_short_name TEXT,
    route_long_name TEXT,
    route_desc TEXT,
    route_type INTEGER,
    route_color TEXT,
    route_text_color TEXT,
    route_url TEXT,
    FOREIGN KEY (agency_id) REFERENCES agencies(agency_id)
);

-- Create the 'shapes' table
CREATE TABLE IF NOT EXISTS shapes (
    shape_id INTEGER PRIMARY KEY,
);

-- Create the 'shappe_points' table
CREATE TABLE IF NOT EXISTS shape_points (
    shape_id INTEGER,
    shape_pt_sequence INTEGER,
    shape_pt_lat REAL,
    shape_pt_lon REAL,
    shape_dist_traveled REAL,
    PRIMARY KEY (shape_id, shape_pt_sequence),
    FOREIGN KEY (shape_id) REFERENCES shapes(shape_id)
);

-- Create the 'stops' table
CREATE TABLE  IF NOT EXISTS stops (
    stop_id TEXT PRIMARY KEY,
    stop_code INTEGER,
    stop_name TEXT NOT NULL,
    stop_lat REAL,
    stop_lon REAL,
    location_type INTEGER,
    parent_station TEXT,
    stop_timezone TEXT,
    wheelchair_boarding INTEGER,
    platform_code TEXT,
    zone_id TEXT
);

-- Create the 'stoptimes' table
CREATE TABLE  IF NOT EXISTS stoptimes (
    trip_id INTEGER,
    stop_sequence INTEGER,
    stop_id TEXT,
    stop_headsign TEXT,
    arrival_time TEXT,
    departure_time TEXT,
    pickup_type INTEGER,
    drop_off_type INTEGER,
    timepoint INTEGER,
    shape_dist_traveled REAL,
    fare_units_traveled REAL,
    PRIMARY KEY (trip_id, stop_id, stop_sequence),
    FOREIGN KEY (trip_id) REFERENCES trips(trip_id) DEFERRABLE INITIALLY DEFERRED,
    FOREIGN KEY (stop_id) REFERENCES stops(stop_id) DEFERRABLE INITIALLY DEFERRED
);

-- from_stop_id,to_stop_id,from_route_id,to_route_id,from_trip_id,to_trip_id,transfer_type
-- Create the 'transfers' table
CREATE TABLE  IF NOT EXISTS transfers (
    from_stop_id TEXT,
    to_stop_id TEXT,
    from_route_id INTEGER,
    to_route_id INTEGER,
    from_trip_id INTEGER,
    to_trip_id INTEGER,
    transfer_type INTEGER,
    PRIMARY KEY (from_stop_id, to_stop_id, from_trip_id, to_trip_id),
    FOREIGN KEY (from_stop_id) REFERENCES stops(stop_id),
    FOREIGN KEY (to_stop_id) REFERENCES stops(stop_id),
    FOREIGN KEY (from_route_id) REFERENCES busroutes(route_id),
    FOREIGN KEY (to_route_id) REFERENCES busroutes(route_id),
    FOREIGN KEY (from_trip_id) REFERENCES trips(trip_id),
    FOREIGN KEY (to_trip_id) REFERENCES trips(trip_id)
);

-- Create the 'trips' table
CREATE TABLE  IF NOT EXISTS trips (
    trip_id INTEGER PRIMARY KEY,
    route_id INTEGER NOT NULL,
    service_id INTEGER,
    realtime_trip_id TEXT,
    trip_headsign TEXT,
    trip_short_name TEXT,
    trip_long_name TEXT,
    direction_id INTEGER,
    block_id TEXT,
    shape_id INTEGER,
    wheelchair_accessible INTEGER,
    bikes_allowed INTEGER,
    FOREIGN KEY (route_id) REFERENCES busroutes(route_id),
    FOREIGN KEY (shape_id) REFERENCES shapes(shape_id) DEFERRABLE INITIALLY DEFERRED
);

-- Indexes on the 'stops' table for proximity searches
CREATE INDEX IF NOT EXISTS idx_stops_lat_lon ON stops(stop_lat, stop_lon);

-- Indexes on foreign keys in 'busroutes' to improve join performance with 'agencies'
CREATE INDEX IF NOT EXISTS idx_busroutes_agency_id ON busroutes(agency_id);

-- Indexes on foreign keys in 'stoptimes' to improve join performance with 'trips' and 'stops'
CREATE INDEX IF NOT EXISTS idx_stoptimes_trip_id ON stoptimes(trip_id);
CREATE INDEX IF NOT EXISTS idx_stoptimes_stop_id ON stoptimes(stop_id);

-- Indexes on foreign keys in 'transfers' for quick look-up of stop and route connections
CREATE INDEX IF NOT EXISTS idx_transfers_from_stop_id ON transfers(from_stop_id);
CREATE INDEX IF NOT EXISTS idx_transfers_to_stop_id ON transfers(to_stop_id);
CREATE INDEX IF NOT EXISTS idx_transfers_from_route_id ON transfers(from_route_id);
CREATE INDEX IF NOT EXISTS idx_transfers_to_route_id ON transfers(to_route_id);
CREATE INDEX IF NOT EXISTS idx_transfers_from_trip_id ON transfers(from_trip_id);
CREATE INDEX IF NOT EXISTS idx_transfers_to_trip_id ON transfers(to_trip_id);

-- Indexes on 'trips' to improve joins on 'busroutes' and 'shapes'
CREATE INDEX IF NOT EXISTS idx_trips_route_id ON trips(route_id);
CREATE INDEX IF NOT EXISTS idx_trips_shape_id ON trips(shape_id);

-- More indexes for bus routes
CREATE INDEX IF NOT EXISTS idx_stoptimes_departure_time ON stoptimes(departure_time);
CREATE INDEX IF NOT EXISTS idx_stops_stop_id ON stops(stop_id);
CREATE INDEX IF NOT EXISTS idx_trips_trip_id ON trips(trip_id);
CREATE INDEX IF NOT EXISTS idx_shape_points_shape_id ON shape_points(shape_id);
```

## Routing Algorithms

### Dijkstra's Algorithm

The code is divided into two main functions: `findRoute` and `getPath`.

#### The `findRoute` Function

###### Purpose

The `findRoute` function executes Dijkstra's algorithm to find the shortest path from a source node to all other nodes in a graph. This is particularly useful for applications like GPS where you need to find the shortest route from one point to another.

###### Parameters

- `source`: the index of the node where the search starts.
- `target`: the index of the node where the search ends.

###### Code Explanation

1. **Initialization**:

   ```java
   this.source = source; // Store the source index
   distTo[source] = 0.0;
   pq.add(new Vertex(source, 0.0));
   ```

   - `this.source` stores the source node index for use in the entire object.
   - `distTo[source] = 0.0` sets the initial distance to the source node to zero.
   - `pq.add(new Vertex(source, 0.0))` adds the source node to a priority queue (`pq`). The priority queue is used to process nodes in the order of their current shortest distance from the source.

2. **Processing Nodes**:

   ```java
   while (!pq.isEmpty()) {
       Vertex v = pq.poll();
       int vId = v.id;
       ...
   }
   ```

   - The loop continues until there are no more nodes to process in `pq`.
   - `Vertex v = pq.poll()` retrieves and removes the node with the shortest distance from the queue.
   - `int vId = v.id` gets the node's index.

3. **Relaxing Edges**:
   ```java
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
   ```
   - The edges outgoing from node `v` are processed using an `EdgeIterator`.
   - For each edge, `iter.next()` iterates over each adjacency. `w` is the adjacent node and `weight` is the distance to that node.
   - The `if` condition checks if the current known distance to `w` is greater than the distance to `v` plus the weight of the edge connecting them. If true, it means a shorter path to `w` has been found:
     - `distTo[w]` is updated to this new shorter distance.
     - `edgeTo[w]` stores the edge leading to `w` which forms part of the shortest path found so far.
     - `pq.add(new Vertex(w, distTo[w]))` adds the updated node to the priority queue for further processing.

##### Summary

This implementation effectively uses a priority queue to always process the closest node first, and it tracks the shortest paths using two arrays: `distTo` for distances and `edgeTo` for backtracking the path. This setup ensures efficient pathfinding and easy path reconstruction.

### The `getPath` Function

This function is common to both the Dijkstra Algorithm implementationa and the A\* Algorithm implementation.

###### Purpose

The `getPath` function retrieves the shortest path from the source to a specified target node.

###### Parameters

- `target`: the index of the target node for which to find the path.

###### Code Explanation

1. **Initial Checks and Setup**:

   ```java
   List<Integer> path = new ArrayList<>();
   if (distTo[target] == Double.POSITIVE_INFINITY) {
       return path; // Return empty path if target is unreachable
   }
   ```

   - Starts by creating an empty list to store the path.
   - Checks if the target is unreachable (`distTo[target] == Double.POSITIVE_INFINITY`). If so, it returns an empty list.

2. **Reconstructing the Path**:
   ```java
   for (int at = target; at != source; at = edgeTo[at].getBaseNode()) {
       path.add(at);
   }
   path.add(source); // Add the source node explicitly at the end
   Collections.reverse(path);
   return path;
   ```
   - Starting from the target node, it traces back through each node's predecessor using `edgeTo`, adding each node to the path list.
   - Finally, the source node is added, and the path is reversed to present it from source to target.
   - The path is then returned.

### The A\* Algorithm Implementation

The A\* algorithm is an extension of Dijkstra's algorithm that includes a heuristic to estimate the distance from any node to the target. This helps prioritize paths that are more likely to lead to the target quickly.

#### Class Definition

```java
public class AStarAlgorithm extends RoutingAlgorithm {
```

- The `AStarAlgorithm` class extends a `RoutingAlgorithm`, indicating it inherits properties and methods from a base class that is set up for routing on graphs.

#### Constructor

```java
public AStarAlgorithm(Graph graph) {
    super(graph);
}
```

- The constructor initializes the `AStarAlgorithm` instance with a specific graph, calling the constructor of the base class (`RoutingAlgorithm`) to handle the initialization.

#### Heuristic Method

```java
private double heuristic(int v) {
    return Math.abs(graph.getNodeAccess().getLat(v) - graph.getNodeAccess().getLat(target))
            + Math.abs(graph.getNodeAccess().getLon(v) - graph.getNodeAccess().getLon(target));
}
```

- The `heuristic` method calculates an estimated cost from a vertex `v` to the target using the Manhattan distance formula. This formula is particularly useful in grid-like pathfinding problems where you can only move in orthogonal directions (like on streets aligned in a grid).
- `graph.getNodeAccess().getLat(v)` and `graph.getNodeAccess().getLon(v)` are presumably methods to access the latitude and longitude of a node, helping to estimate the geometric distance to the target. This heuristic is crucial for A\* performance as it influences the order in which nodes are explored.

#### The `findRoute` Method

##### Purpose

- `findRoute` implements the A\* algorithm to find the shortest path from a `source` node to a `target` node, guided by both path costs and heuristic estimates.

###### Code Explanation

1. **Initialization**:

   ```java
   this.source = source;
   this.target = target;
   distTo[source] = 0.0;
   pq.add(new Vertex(source, heuristic(source)));
   ```

   - The method sets the source and target nodes.
   - Initializes the distance to the source node as 0 and adds the source node to a priority queue (`pq`), with priority determined by the heuristic value from the source to the target.

2. **Main Loop**:

   ```java
   while (!pq.isEmpty()) {
       Vertex v = pq.poll();
       int vId = v.id;
       if (vId == target)
           break; // Stop if the target is reached
       ...
   }
   ```

   - Continuously processes nodes from the priority queue until it is empty or the target is reached.
   - Nodes are prioritized based on their total estimated cost to the target, combining actual path cost so far and the heuristic estimate.

3. **Edge Relaxation**:
   ```java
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
   ```
   - For each node `v` processed, the algorithm explores all adjacent nodes (`w`).
   - If a shorter path to an adjacent node is found, update the shortest known distance (`distTo[w]`), store the path via the edge leading to `w` (`edgeTo[w]`), and enqueue `w` into the priority queue with its new priority, calculated as the sum of the known shortest path and the heuristic from `w` to the target.

###### Summary

This A* implementation efficiently guides the search towards the target using the heuristic, which predicts the remaining distance to the target, thereby exploring paths that are both cost-effective and likely closer to the goal. This dual consideration (actual cost and estimated cost) typically allows A* to find the shortest path faster than algorithms like Dijkstra's, which do not use heuristics.

## Project Structure

You can generate the project structure overview with this command:

```
tree -a -I '.git|target|build|.gradle|gradle|out' > project_structure.txt
```

The resulting project structure can be found in [project_structure.txt](/project_structure.txt)

## Usage

- Clone or download the repository to your local machine.
- Compile the project by executing the Gradle task `application/run`.
- Follow the on-screen instructions to input two postal codes and view the distance on the map.

## Credits

This project was developed by Group 6, consisting of the following members:

- Ahmed Mukhtar
- Alexandru-Ionuț Cioc
- Anton Haarmann
- Bati Gozen
- Botond Istvan Moksony
- David Henry Francis Wicker
- Vilmos Udvari
