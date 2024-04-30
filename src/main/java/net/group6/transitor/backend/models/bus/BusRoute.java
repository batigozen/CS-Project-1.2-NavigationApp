package net.group6.transitor.backend.models.bus;

public class BusRoute {
    private int routeId;
    private String agencyId; // This remains unchanged but now it should be clear it corresponds to an
                             // Agency.
    private String routeShortName;
    private String routeLongName;
    private int routeType;

    public BusRoute(int routeId, String agencyId, String routeShortName, String routeLongName, int routeType) {
        this.routeId = routeId;
        this.agencyId = agencyId;
        this.routeShortName = routeShortName;
        this.routeLongName = routeLongName;
        this.routeType = routeType;
    }

    // Getters and setters
    public int getRouteId() {
        return routeId;
    }

    public void setRouteId(int routeId) {
        this.routeId = routeId;
    }

    public String getAgencyId() {
        return agencyId;
    }

    public void setAgencyId(String agencyId) {
        this.agencyId = agencyId;
    }

    public String getRouteShortName() {
        return routeShortName;
    }

    public void setRouteShortName(String routeShortName) {
        this.routeShortName = routeShortName;
    }

    public String getRouteLongName() {
        return routeLongName;
    }

    public void setRouteLongName(String routeLongName) {
        this.routeLongName = routeLongName;
    }

    public int getRouteType() {
        return routeType;
    }

    public void setRouteType(int routeType) {
        this.routeType = routeType;
    }

    @Override
    public String toString() {
        return "BusRoute{" + "routeId=" + routeId + ", agencyId='" + agencyId + '\'' + ", routeShortName='"
                + routeShortName + '\'' + ", routeLongName='" + routeLongName + '\'' + ", routeType=" + routeType + '}';
    }
}
