package net.group6.transitor.backend.routing.bus_connections.algo;

import java.sql.SQLException;
import java.time.LocalTime;
import java.util.*;
import com.zaxxer.hikari.HikariDataSource;

import lombok.Getter;
import lombok.Setter;
import net.group6.transitor.backend.database.SQLInterface;
import net.group6.transitor.backend.models.bus.Stop;
import net.group6.transitor.backend.models.bus.StopTime;

import java.util.stream.Collectors;

public class DynamicRoute {
    private String fromId, toId;
    private double weight;
    private HikariDataSource ds;
    private Set<Integer> routeIds;
    private Map<Integer, List<SimpleStopTime>> stopTimes;

    @Getter @Setter
    private Integer chosenRouteId; // Field to store the chosen route ID
    @Getter @Setter
    private LocalTime chosenStopTime, chosenTravelledTime; // Field to store the chosen stop time
    @Getter @Setter
    private int chosenTripId;

    public DynamicRoute(HikariDataSource ds, Set<Integer> routeIds, String fromId, String toId, double weight) {
        this.fromId = fromId;
        this.toId = toId;
        this.weight = weight;
        this.ds = ds;
        this.routeIds = new HashSet<>(routeIds);
        this.stopTimes = new HashMap<>();
    }

    public void addRouteId(int routeId) {
        routeIds.add(routeId);
    }

    public void addStopTimes(int routeId, int tripId, StopTime time) {
        List<SimpleStopTime> individual = stopTimes.get(routeId);

        if(individual == null) {
            individual = new ArrayList<>();
        }

        individual.add(new SimpleStopTime(time.getStopId(), 
            tripId,
            LocalTime.parse(
                time.getDepartureTime().replace("24:", "00:").replace("25:", "01:"))));
        
        this.stopTimes.put(routeId, individual);
    }

    public Map<Integer, String> getSoonestStopTimes(LocalTime currentTime) {
        Map<Integer, String> soonestTimes = new HashMap<>();
        for (int routeId : routeIds) {
            List<SimpleStopTime> stopTimeList = stopTimes.get(routeId);
            if (stopTimeList != null && !stopTimeList.isEmpty()) {
                // Sort the stop times by departure time
                stopTimeList.sort(Comparator.comparing(SimpleStopTime::getDepartureTime));

                for (SimpleStopTime stopTime : stopTimeList) {
                    LocalTime departureTime = stopTime.getDepartureTime();
                    if (departureTime.isAfter(currentTime)) {
                        soonestTimes.put(routeId, departureTime.toString() + "-" + stopTime.getTripId());
                        break;
                    }
                }
            }
        }
        return soonestTimes;
    }
    
    

    public String getFromId() {
        return fromId;
    }

    public String getToId() {
        return toId;
    }

    public double getWeight() {
        return weight;
    }

    public Set<Integer> getRouteIds() {
        return routeIds;
    }

    public Map<Integer, List<SimpleStopTime>> getStopTimes() {
        return stopTimes;
    }

    @Override
    public String toString() {
        String fromName = getStopName(fromId);
        String toName = getStopName(toId);
        String routes = routeIds.stream()
                .map(routeId -> getRouteShortName(routeId))
                .collect(Collectors.joining(", "));

        return String.format("\n %s (%s) --> %s on: %s", fromName, getChosenStopTime().toString(), toName, getRouteShortName(chosenRouteId));
    }

    private String getStopName(String stopId) {
        try {
            Stop stop = SQLInterface.getStop(ds, stopId);
            return stop != null ? stop.getStopName() : stopId;
        } catch (SQLException e) {
            e.printStackTrace();
            return stopId;
        }
    }

    private String getRouteShortName(int routeId) {
        try {
            return SQLInterface.getBusRouteById(ds, routeId).getRouteShortName();
        } catch (SQLException e) {
            e.printStackTrace();
            return String.valueOf(routeId);
        }
    }

    public String serialize() {
        StringBuilder sb = new StringBuilder();
        sb.append(fromId).append("|").append(toId).append("|").append(weight).append("|");

        sb.append(routeIds.stream().map(String::valueOf).collect(Collectors.joining("$")));

        sb.append("|");

        stopTimes.forEach((routeId, times) -> {
            sb.append(routeId).append(":")
                    .append(times.stream().map(SimpleStopTime::toString).collect(Collectors.joining(","))).append(";");
        });

        return sb.toString();
    }

    // Deserialization method
    public static DynamicRoute deserialize(String s, HikariDataSource ds) {
        String[] parts = s.split("\\|");
        String fromId = parts[0];
        String toId = parts[1];
        double weight = Double.parseDouble(parts[2]);

        Set<Integer> routeIds = Arrays.stream(parts[3].split("\\$")).map(Integer::parseInt).collect(Collectors.toSet());

        Map<Integer, List<SimpleStopTime>> stopTimes = new HashMap<>();
        if (parts.length > 4 && !parts[4].isEmpty()) {
            String[] stopTimeEntries = parts[4].split(";");
            for (String entry : stopTimeEntries) {
                String[] entryParts = entry.split(":", 2);
                int routeId = Integer.parseInt(entryParts[0]);
                List<SimpleStopTime> times = Arrays.stream(entryParts[1].split(","))
                        .map(SimpleStopTime::fromString)
                        .collect(Collectors.toList());
                stopTimes.put(routeId, times);
            }
        }

        DynamicRoute route = new DynamicRoute(ds, routeIds, fromId, toId, weight);
        route.stopTimes = stopTimes;
        return route;
    }
}
