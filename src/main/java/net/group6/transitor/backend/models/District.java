package net.group6.transitor.backend.models;

/**
 * District
 * 
 * A class that contains the information of a district (unused)
 * 
 * @attribute districtNumber The number of the district
 * @attribute districtName The name of the district
 * @attribute postalCodes The postal codes that are in the district
 */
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
