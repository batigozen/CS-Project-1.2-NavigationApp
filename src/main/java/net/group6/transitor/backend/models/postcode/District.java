package net.group6.transitor.backend.models.postcode;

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
    private int number;
    private String name;
    private int[] postalCodes;

    public District(int number, String name, int[] postalCodes) {
        this.number = number;
        this.name = name;
        this.postalCodes = postalCodes;
    }

    public int getDistrictNumber() {
        return number;
    }

    public String getDistrictName() {
        return name;
    }

    public int[] getPostalCodes() {
        return postalCodes;
    }
}
