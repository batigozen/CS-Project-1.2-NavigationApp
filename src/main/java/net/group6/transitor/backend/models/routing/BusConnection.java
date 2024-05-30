package net.group6.transitor.backend.models.routing;

import java.sql.Time;

import net.group6.transitor.backend.models.bus.BusRoute;
import net.group6.transitor.backend.models.bus.Stop;

public class BusConnection {
    private final int tripId;
    private final String departureStopId;
    private final String arrivalStopId;
    private final Time arrivalTime;
    private final Time departureTime;
    private final BusRoute route;
    private final Stop departureStop;
    private final Stop arrivalStop;
    private final double stopLat;
    private final double stopLon;
    private final double shapePtLat;
    private final double shapePtLon;
    private final double shapeDistTraveled;

    public BusConnection(int tripId, String departureStopId, String arrivalStopId, Time arrivalTime, Time departureTime,
            double stopLat, double stopLon, double shapePtLat, double shapePtLon,
            double shapeDistTraveled, Stop departureStop, Stop arrivalStop, BusRoute route) {
        this.tripId = tripId;
        this.departureStopId = departureStopId;
        this.arrivalStopId = arrivalStopId;
        this.arrivalTime = arrivalTime;
        this.departureTime = departureTime;
        this.stopLat = stopLat;
        this.stopLon = stopLon;
        this.shapePtLat = shapePtLat;
        this.shapePtLon = shapePtLon;
        this.shapeDistTraveled = shapeDistTraveled;
        this.departureStop = departureStop;
        this.arrivalStop = arrivalStop;
        this.route = route;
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

    public Stop getDepartureStop() {
        return departureStop;
    }

    public Stop getArrivalStop() {
        return arrivalStop;
    }

    public BusRoute getRoute() {
        return route;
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
