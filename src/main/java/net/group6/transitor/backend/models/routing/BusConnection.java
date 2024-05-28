package net.group6.transitor.backend.models.routing;

import java.sql.Time;

public class BusConnection {
    private final int tripId;
    private final String stopId;
    private final Time arrivalTime;
    private final Time departureTime;
    private final double stopLat;
    private final double stopLon;
    private final double shapePtLat;
    private final double shapePtLon;
    private final double shapeDistTraveled;

    public BusConnection(int tripId, String stopId, Time arrivalTime, Time departureTime,
            double stopLat, double stopLon, double shapePtLat, double shapePtLon,
            double shapeDistTraveled) {
        this.tripId = tripId;
        this.stopId = stopId;
        this.arrivalTime = arrivalTime;
        this.departureTime = departureTime;
        this.stopLat = stopLat;
        this.stopLon = stopLon;
        this.shapePtLat = shapePtLat;
        this.shapePtLon = shapePtLon;
        this.shapeDistTraveled = shapeDistTraveled;
    }

    // Getters
    public int getTripId() {
        return tripId;
    }

    public String getStopId() {
        return stopId;
    }

    public Time getArrivalTime() {
        return arrivalTime;
    }

    public Time getDepartureTime() {
        return departureTime;
    }

    public double getStopLat() {
        return stopLat;
    }

    public double getStopLon() {
        return stopLon;
    }

    public double getShapePtLat() {
        return shapePtLat;
    }

    public double getShapePtLon() {
        return shapePtLon;
    }

    public double getShapeDistTraveled() {
        return shapeDistTraveled;
    }
}
