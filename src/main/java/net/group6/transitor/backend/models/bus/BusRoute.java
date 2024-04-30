package net.group6.transitor.backend.models.bus;

public class BusRoute {
    private int routeId;
    private String agencyId; // This remains unchanged but now it should be clear it corresponds to an
                             // Agency.
    private String routeShortName;
    private String routeLongName;
    private int routeType;
    private Agency agency; // Add a reference to the Agency object for richer OOP.

    public BusRoute(int routeId, String agencyId, String routeShortName, String routeLongName, int routeType,
            Agency agency) {
        this.routeId = routeId;
        this.agencyId = agencyId;
        this.routeShortName = routeShortName;
        this.routeLongName = routeLongName;
        this.routeType = routeType;
        this.agency = agency;
    }

    // Additional getter and setter for the agency
    public Agency getAgency() {
        return agency;
    }

    public void setAgency(Agency agency) {
        this.agency = agency;
    }

    // Existing getters and setters remain unchanged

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
}
