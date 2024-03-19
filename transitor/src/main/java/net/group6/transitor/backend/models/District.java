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

    public void setDistrictNumber(String districtNumber) {
        this.districtNumber = districtNumber;
    }

    public String getDistrictName() {
        return districtName;
    }

    public void setDistrictName(String districtName) {
        this.districtName = districtName;
    }

    public int[] getPostalCodes() {
        return postalCodes;
    }

    public void setPostalCodes(int[] postalCodes) {
        this.postalCodes = postalCodes;
    }
}
