package net.group6.transitor.backend.models.bus;

import net.group6.transitor.backend.models.routing.Coordinate;

public class Stop {
    private String stopId;
    private Integer stopCode;
    private String stopName;
    private double stopLat;
    private double stopLon;
    private Integer locationType;
    private String parentStation;
    private String stopTimezone;
    private Integer wheelchairBoarding;
    private String platformCode;
    private String zoneId;

    public Stop(String stopId, Integer stopCode, String stopName, double stopLat, double stopLon, Integer locationType,
            String parentStation, String stopTimezone, Integer wheelchairBoarding, String platformCode, String zoneId) {

        if (stopLat > 90.0 || stopLat < -90.0) {
            throw new IllegalArgumentException("latitude must be between -90 and 90 degrees");
        }
        if (stopLon > 180.0 || stopLon < -180.0) {
            throw new IllegalArgumentException("longitude must be between -180 and 180 degrees");
        }

        this.stopId = stopId;
        this.stopCode = stopCode;
        this.stopName = stopName;
        this.stopLat = stopLat;
        this.stopLon = stopLon;
        this.locationType = locationType;
        this.parentStation = parentStation;
        this.stopTimezone = stopTimezone;
        this.wheelchairBoarding = wheelchairBoarding;
        this.platformCode = platformCode;
        this.zoneId = zoneId;
    }

    // Getters and setters
    public String getStopId() {
        return stopId;
    }

    public void setStopId(String stopId) {
        this.stopId = stopId;
    }

    public Integer getStopCode() {
        return stopCode;
    }

    public void setStopCode(Integer stopCode) {
        this.stopCode = stopCode;
    }

    public String getStopName() {
        return stopName;
    }

    public void setStopName(String stopName) {
        this.stopName = stopName;
    }

    public double getStopLat() {
        return stopLat;
    }

    public void setStopLat(double stopLat) {
        if (stopLat > 90.0 || stopLat < -90.0) {
            throw new IllegalArgumentException("latitude must be between -90 and 90 degrees");
        }
        this.stopLat = stopLat;
    }

    public double getStopLon() {
        return stopLon;
    }

    public void setStopLon(double stopLon) {
        if (stopLon > 180.0 || stopLon < -180.0) {
            throw new IllegalArgumentException("longitude must be between -180 and 180 degrees");
        }
        this.stopLon = stopLon;
    }

    public Integer getLocationType() {
        return locationType;
    }

    public void setLocationType(Integer locationType) {
        this.locationType = locationType;
    }

    public String getParentStation() {
        return parentStation;
    }

    public void setParentStation(String parentStation) {
        this.parentStation = parentStation;
    }

    public String getStopTimezone() {
        return stopTimezone;
    }

    public void setStopTimezone(String stopTimezone) {
        this.stopTimezone = stopTimezone;
    }

    public Integer getWheelchairBoarding() {
        return wheelchairBoarding;
    }

    public void setWheelchairBoarding(Integer wheelchairBoarding) {
        this.wheelchairBoarding = wheelchairBoarding;
    }

    public String getPlatformCode() {
        return platformCode;
    }

    public void setPlatformCode(String platformCode) {
        this.platformCode = platformCode;
    }

    public String getZoneId() {
        return zoneId;
    }

    public void setZoneId(String zoneId) {
        this.zoneId = zoneId;
    }

    public Coordinate getCoordinate() {
        return new Coordinate(stopLat, stopLon);
    }

    @Override
    public String toString() {
        return "Stop{" +
                "stopId='" + stopId + '\'' +
                ", stopCode=" + stopCode +
                ", stopName='" + stopName + '\'' +
                ", stopLat=" + stopLat +
                ", stopLon=" + stopLon +
                ", locationType=" + locationType +
                ", parentStation='" + parentStation + '\'' +
                ", stopTimezone='" + stopTimezone + '\'' +
                ", wheelchairBoarding=" + wheelchairBoarding +
                ", platformCode='" + platformCode + '\'' +
                ", zoneId='" + zoneId + '\'' +
                '}';
    }
}