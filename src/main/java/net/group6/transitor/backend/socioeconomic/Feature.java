package net.group6.transitor.backend.socioeconomic;

public class Feature {
    private String name;
    private String postCode;
    private int weight;

    public Feature(String name, String postCode) {
        this.name = name;
        this.postCode = postCode;
    }

    public Feature(String name, String postCode, int weight) {
        this.name = name;
        this.postCode = postCode;
        this.weight = weight;
    }

    public String getName() {
        return name;
    }   

    public void setName(String name) {
        this.name = name;
    }

    public String getPostCode() {
        return postCode;
    }

    public void setPostCode(String postCode) {
        this.postCode = postCode;
    }

    public int getWeight() {
        return weight;
    }

    public void setWeight(int weight) {
        this.weight = weight;
    }
}
