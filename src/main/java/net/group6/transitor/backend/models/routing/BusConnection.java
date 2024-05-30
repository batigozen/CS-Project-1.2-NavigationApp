package net.group6.transitor.backend.models.routing;

import java.sql.Time;

public class BusConnection {
    private final int tripId;
    private final String departureStopId;
    private final String arrivalStopId;
    private final Time arrivalTime;
    private final Time departureTime;
    private Coordinate arrivalCoord;
    private Coordinate departureCoord;

    public BusConnection(int tripId, String departureStopId, String arrivalStopId, Time arrivalTime, Time departureTime,
            Coordinate departureCoord, Coordinate arrivalCoord) {
        this.tripId = tripId;
        this.departureStopId = departureStopId;
        this.arrivalStopId = arrivalStopId;
        this.arrivalTime = arrivalTime;
        this.departureTime = departureTime;
        this.departureCoord = departureCoord;
        this.arrivalCoord = arrivalCoord;

    }

    // Getters
    public int getTripId() {
        return tripId;
    }

    public String getDepartureStopId() {
        return departureStopId;
    }

    public String getArrivalStopId() {
        return arrivalStopId;
    }

    public Time getArrivalTime() {
        return arrivalTime;
    }

    public Time getDepartureTime() {
        return departureTime;
    }

    public Coordinate getArrivalCoord() {
        return arrivalCoord;
    }

    public Coordinate getDepartureCoord() {
        return departureCoord;
    }

    @Override
    public String toString() {
        return "BusConnection{" +
                "tripId=" + tripId +
                ", departureStopId='" + departureStopId + '\'' +
                ", arrivalStopId='" + arrivalStopId + '\'' +
                ", arrivalTime=" + arrivalTime +
                ", departureTime=" + departureTime +
                '}';
    }
}
