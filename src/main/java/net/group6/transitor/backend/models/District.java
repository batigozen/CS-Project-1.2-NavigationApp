package net.group6.transitor.backend.models;

public class District {
    private String districtNumber;
    private String districtName;
    private int[] postalCodes;

    public District(String districtNumber, String districtName, int[] postalCodes) {
        this.districtNumber = districtNumber;
        this.districtName = districtName;
        this.postalCodes = postalCodes;
    }

    public String getDistrictNumber() {
        return districtNumber;
    }

    public String getDistrictName() {
        return districtName;
    }

    public int[] getPostalCodes() {
        return postalCodes;
    }
}
