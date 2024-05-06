package net.group6.transitor.backend.models.postcode;

/**
 * Neighbourhood
 * 
 * A class that contains the information of a neighbourhood
 * 
 * @attribute id The id of the neighbourhood
 * @attribute name The name of the neighbourhood
 * @attribute start The start postcode of the neighbourhood
 * @attribute end The end postcode of the neighbourhood
 */
public class Neighbourhood {
    private String id; // This is in the form 0-DistrictName, where "00" is the district id
    private String name;
    private String start;
    private String end;
    private int districtKey;

    public Neighbourhood(String id, String name, String start, String end, int districtKey) {
        this.id = id;
        this.name = name;
        this.start = start;
        this.end = end;
        this.districtKey = districtKey;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getStart() {
        return start;
    }

    public String getEnd() {
        return end;
    }

    public int getDistrictKey() {
        return districtKey;
    }

    @Override
    public String toString() {
        return "Neighbourhood [id=" + id + ", name=" + name + ", start=" + start + ", end=" + end + ", districtKey="
                + districtKey + "]";
    }
}
