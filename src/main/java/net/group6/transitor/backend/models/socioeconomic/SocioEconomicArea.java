package net.group6.transitor.backend.models.socioeconomic;

import net.group6.transitor.backend.models.postcode.PostCode;

public class SocioEconomicArea {
    private PostCode postCode;
    private double score;

    public SocioEconomicArea(PostCode postCode, double score) {
        this.postCode = postCode;
        this.score = score;
    }

    public PostCode getPostCode() {
        return postCode;
    }

    public double getScore() {
        return score;
    }
}
