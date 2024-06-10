package net.group6.transitor.backend.socioeconomic;

import net.group6.transitor.backend.models.postcode.PostCode;
import net.group6.transitor.backend.models.routing.Coordinate;

public class SocioEconomicArea {
    private PostCode postCode;
    private Coordinate coordinate;
    private double score;
    private double rank;

    public SocioEconomicArea(PostCode postCode, Coordinate coordinate, double score, double rank) {
        this.postCode = postCode;
        this.coordinate = coordinate;
        this.score = score;
        this.rank = rank;
    }

    public PostCode getPostCode() {
        return postCode;
    }

    public Coordinate getCoordinate() {
        return coordinate;
    }

    public double getScore() {
        return score;
    }

    public double getRank() {
        return rank;
    }
}
