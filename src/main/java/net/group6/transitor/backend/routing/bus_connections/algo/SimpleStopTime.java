package net.group6.transitor.backend.routing.bus_connections.algo;

import java.time.LocalTime;

import lombok.Getter;

public class SimpleStopTime {
    @Getter
    private String stopId;
    @Getter
    private int tripId;
    @Getter
    private LocalTime departureTime;

    public SimpleStopTime(String stopId, int tripId, LocalTime departureTime) {
        this.stopId = stopId;
        this.departureTime = departureTime;
        this.tripId = tripId;
    }


    @Override
    public String toString() {
        return stopId + "#" + tripId + "#" + departureTime;
    }

    public static SimpleStopTime fromString(String s) {
        String[] parts = s.split("#");
        return new SimpleStopTime(parts[0], Integer.valueOf(parts[1]), LocalTime.parse(parts[2]));
    }
}
