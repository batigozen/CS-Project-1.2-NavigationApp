package net.group6.transitor.backend.models.socioeconomic;

import net.group6.transitor.backend.models.postcode.PostCode;
import net.group6.transitor.backend.models.routing.Coordinate;

public class Feature {
    private String name;
    private PostCode postCode;
    private double weight = 0.5;

    
    public Feature(String name, PostCode postCode) {
        this.name = name;
        this.postCode = postCode;
    }

    public Feature(String name, PostCode postCode, double weight) {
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

    public Feature(String name, String postCode){
        this.postCode = new PostCode(postCode, 0, new Coordinate(0,0));
    }

    public PostCode getPostCode() {
        return postCode;
    }

    public void setPostCode(PostCode postCode) {
        this.postCode = postCode;
    }

    public double getWeight() {
        return weight;
    }

    public void setWeight(double weight) {
        this.weight = weight;
    }
}
