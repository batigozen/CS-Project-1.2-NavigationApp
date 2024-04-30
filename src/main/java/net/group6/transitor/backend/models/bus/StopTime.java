package net.group6.transitor.backend.models.bus;

public class StopTime {
    private int tripId;
    private int stopId;
    private String arrivalTime;
    private String departureTime;
    private int stopSequence;
    private int pickupType;
    private int dropOffType;
    private int timepoint;
    private double shapeDistTraveled;
    private double fareUnitsTraveled;

    public StopTime(int tripId, int stopId, String arrivalTime, String departureTime, int stopSequence, int pickupType,
            int dropOffType, int timepoint, double shapeDistTraveled, double fareUnitsTraveled) {
        this.tripId = tripId;
        this.stopId = stopId;
        this.arrivalTime = arrivalTime;
        this.departureTime = departureTime;
        this.stopSequence = stopSequence;
        this.pickupType = pickupType;
        this.dropOffType = dropOffType;
        this.timepoint = timepoint;
        this.shapeDistTraveled = shapeDistTraveled;
        this.fareUnitsTraveled = fareUnitsTraveled;
    }

    // Getters and setters
    public int getTripId() {
        return tripId;
    }

    public void setTripId(int tripId) {
        this.tripId = tripId;
    }

    public int getStopId() {
        return stopId;
    }

    public void setStopId(int stopId) {
        this.stopId = stopId;
    }

    public String getArrivalTime() {
        return arrivalTime;
    }

    public void setArrivalTime(String arrivalTime) {
        this.arrivalTime = arrivalTime;
    }

    public String getDepartureTime() {
        return departureTime;
    }

    public void setDepartureTime(String departureTime) {
        this.departureTime = departureTime;
    }

    public int getStopSequence() {
        return stopSequence;
    }

    public void setStopSequence(int stopSequence) {
        this.stopSequence = stopSequence;
    }

    public int getPickupType() {
        return pickupType;
    }

    public void setPickupType(int pickupType) {
        this.pickupType = pickupType;
    }

    public int getDropOffType() {
        return dropOffType;
    }

    public void setDropOffType(int dropOffType) {
        this.dropOffType = dropOffType;
    }

    public int getTimepoint() {
        return timepoint;
    }

    public void setTimepoint(int timepoint) {
        this.timepoint = timepoint;
    }

    public double getShapeDistTraveled() {
        return shapeDistTraveled;
    }

    public void setShapeDistTraveled(double shapeDistTraveled) {
        this.shapeDistTraveled = shapeDistTraveled;
    }

    public double getFareUnitsTraveled() {
        return fareUnitsTraveled;
    }

    public void setFareUnitsTraveled(double fareUnitsTraveled) {
        this.fareUnitsTraveled = fareUnitsTraveled;
    }

    @Override
    public String toString() {
        return "StopTime{" + "tripId=" + tripId + ", stopId=" + stopId + ", arrivalTime='" + arrivalTime + '\''
                + ", departureTime='" + departureTime + '\'' + ", stopSequence=" + stopSequence + ", pickupType="
                + pickupType + ", dropOffType=" + dropOffType + ", timepoint=" + timepoint + ", shapeDistTraveled="
                + shapeDistTraveled + ", fareUnitsTraveled=" + fareUnitsTraveled + '}';
    }

}