package net.group6.transitor.backend.models.bus;

public class Trip {
    private Integer routeId;
    private Integer serviceId;
    private Integer tripId;
    private String realtimeTripId;
    private String tripHeadsign;
    private String tripShortName;
    private String tripLongName;
    private Integer directionId;
    private String blockId;
    private Integer shapeId;
    private Integer wheelchairAccessible;
    private Integer bikesAllowed;

    public Trip(Integer routeId, Integer serviceId, Integer tripId, String realtimeTripId, String tripHeadsign,
            String tripShortName, String tripLongName, Integer directionId, String blockId,
            Integer shapeId, Integer wheelchairAccessible, Integer bikesAllowed) {
        this.routeId = routeId;
        this.serviceId = serviceId;
        this.tripId = tripId;
        this.realtimeTripId = realtimeTripId;
        this.tripHeadsign = tripHeadsign;
        this.tripShortName = tripShortName;
        this.tripLongName = tripLongName;
        this.directionId = directionId;
        this.blockId = blockId;
        this.shapeId = shapeId;
        this.wheelchairAccessible = wheelchairAccessible;
        this.bikesAllowed = bikesAllowed;
    }

    // Getters and setters
    public Integer getTripId() {
        return tripId;
    }

    public void setTripId(Integer tripId) {
        this.tripId = tripId;
    }

    public Integer getRouteId() {
        return routeId;
    }

    public void setRouteId(Integer routeId) {
        this.routeId = routeId;
    }

    public Integer getServiceId() {
        return serviceId;
    }

    public void setServiceId(Integer serviceId) {
        this.serviceId = serviceId;
    }

    public String getRealtimeTripId() {
        return realtimeTripId;
    }

    public void setRealtimeTripId(String realtimeTripId) {
        this.realtimeTripId = realtimeTripId;
    }

    public String getTripHeadsign() {
        return tripHeadsign;
    }

    public void setTripHeadsign(String tripHeadsign) {
        this.tripHeadsign = tripHeadsign;
    }

    public String getTripShortName() {
        return tripShortName;
    }

    public void setTripShortName(String tripShortName) {
        this.tripShortName = tripShortName;
    }

    public String getTripLongName() {
        return tripLongName;
    }

    public void setTripLongName(String tripLongName) {
        this.tripLongName = tripLongName;
    }

    public Integer getDirectionId() {
        return directionId;
    }

    public void setDirectionId(Integer directionId) {
        this.directionId = directionId;
    }

    public String getBlockId() {
        return blockId;
    }

    public void setBlockId(String blockId) {
        this.blockId = blockId;
    }

    public Integer getShapeId() {
        return shapeId;
    }

    public void setShapeId(Integer shapeId) {
        this.shapeId = shapeId;
    }

    public Integer getWheelchairAccessible() {
        return wheelchairAccessible;
    }

    public void setWheelchairAccessible(Integer wheelchairAccessible) {
        this.wheelchairAccessible = wheelchairAccessible;
    }

    public Integer getBikesAllowed() {
        return bikesAllowed;
    }

    public void setBikesAllowed(Integer bikesAllowed) {
        this.bikesAllowed = bikesAllowed;
    }

    @Override
    public String toString() {
        return "Trip{" +
                "tripId=" + tripId +
                ", routeId=" + routeId +
                ", serviceId=" + serviceId +
                ", realtimeTripId='" + realtimeTripId + '\'' +
                ", tripHeadsign='" + tripHeadsign + '\'' +
                ", tripShortName='" + tripShortName + '\'' +
                ", tripLongName='" + tripLongName + '\'' +
                ", directionId=" + directionId +
                ", blockId='" + blockId + '\'' +
                ", shapeId='" + shapeId + '\'' +
                ", wheelchairAccessible=" + wheelchairAccessible +
                ", bikesAllowed=" + bikesAllowed +
                '}';
    }
}
