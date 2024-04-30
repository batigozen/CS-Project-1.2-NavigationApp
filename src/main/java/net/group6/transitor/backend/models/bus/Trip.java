package net.group6.transitor.backend.models.bus;

public class Trip {
    private int tripId;
    private int routeId;
    private int serviceId;
    private String tripHeadsign;
    private int directionId;

    public Trip(int tripId, int routeId, int serviceId, String tripHeadsign, int directionId) {
        this.tripId = tripId;
        this.routeId = routeId;
        this.serviceId = serviceId;
        this.tripHeadsign = tripHeadsign;
        this.directionId = directionId;
    }

    // Getters and setters
    public int getTripId() {
        return tripId;
    }

    public void setTripId(int tripId) {
        this.tripId = tripId;
    }

    public int getRouteId() {
        return routeId;
    }

    public void setRouteId(int routeId) {
        this.routeId = routeId;
    }

    public int getServiceId() {
        return serviceId;
    }

    public void setServiceId(int serviceId) {
        this.serviceId = serviceId;
    }

    public String getTripHeadsign() {
        return tripHeadsign;
    }

    public void setTripHeadsign(String tripHeadsign) {
        this.tripHeadsign = tripHeadsign;
    }

    public int getDirectionId() {
        return directionId;
    }

    public void setDirectionId(int directionId) {
        this.directionId = directionId;
    }

    @Override
    public String toString() {
        return "Trip{" +
                "tripId=" + tripId +
                ", routeId=" + routeId +
                ", serviceId=" + serviceId +
                ", tripHeadsign='" + tripHeadsign + '\'' +
                ", directionId=" + directionId +
                '}';
    }
}
