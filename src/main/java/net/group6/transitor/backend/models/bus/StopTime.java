package net.group6.transitor.backend.models.bus;

public class StopTime {
    private Integer tripId;
    private Integer stopSequence;
    private Integer stopId;
    private String stopHeadSign;
    private String arrivalTime;
    private String departureTime;
    private Integer pickupType;
    private Integer dropOffType;
    private Integer timepoint;
    private double shapeDistTraveled;
    private double fareUnitsTraveled;

    public StopTime(Integer tripId, Integer stopSequence, Integer stopId, String stopHeadSign, String arrivalTime,
            String departureTime,
            Integer pickupType,
            Integer dropOffType, Integer timepoint, double shapeDistTraveled, double fareUnitsTraveled) {
        this.tripId = tripId;
        this.stopId = stopId;
        this.stopHeadSign = stopHeadSign;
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
    public Integer getTripId() {
        return tripId;
    }

    public void setTripId(Integer tripId) {
        this.tripId = tripId;
    }

    public String getStopHeadSign() {
        return stopHeadSign;
    }

    public void setStopHeadSign(String stopHeadSign) {
        this.stopHeadSign = stopHeadSign;
    }

    public Integer getStopId() {
        return stopId;
    }

    public void setStopId(Integer stopId) {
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

    public Integer getStopSequence() {
        return stopSequence;
    }

    public void setStopSequence(Integer stopSequence) {
        this.stopSequence = stopSequence;
    }

    public Integer getPickupType() {
        return pickupType;
    }

    public void setPickupType(Integer pickupType) {
        this.pickupType = pickupType;
    }

    public Integer getDropOffType() {
        return dropOffType;
    }

    public void setDropOffType(Integer dropOffType) {
        this.dropOffType = dropOffType;
    }

    public Integer getTimepoint() {
        return timepoint;
    }

    public void setTimepoint(Integer timepoint) {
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