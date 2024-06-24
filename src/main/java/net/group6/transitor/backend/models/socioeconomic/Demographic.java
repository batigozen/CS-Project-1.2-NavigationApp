package net.group6.transitor.backend.models.socioeconomic;

import net.group6.transitor.backend.models.postcode.PostCode;

public class Demographic {
    private String postCode;
    private int total;
    private int upTo15;
    private int from15To25;
    private int from25To45;
    private int from45To65;
    private int olderThan65;
    
    public Demographic(String postCode,int total, int upTo15, int from15To25, int from25To45, int from45To65, int olderThan65) {
        this.postCode = postCode;
        this.total = total;
        this.upTo15 = upTo15;
        this.from15To25 = from15To25;
        this.from25To45 = from25To45;
        this.from45To65 = from45To65;
        this.olderThan65 = olderThan65;
    }

    public String getPostCode() {
        return postCode;
    }

    public void setPostCode(String postCode) {
        this.postCode = postCode;
    }

    public int getTotal() {
        return total;
    }

    public void setTotal(int total) {
        this.total = total;
    }
    
    public int getUpTo15() {
        return upTo15;
    }

    public void setUpTo15(int upTo15) {
        this.upTo15 = upTo15;
    }

    public int getFrom15To25() {
        return from15To25;
    }

    public void setFrom15To25(int from15To25) {
        this.from15To25 = from15To25;
    }

    public int getFrom25To45() {
        return from25To45;
    }

    public void setFrom25To45(int from25To45) {
        this.from25To45 = from25To45;
    }

    public int getFrom45To65() {
        return from45To65;
    }

    public void setFrom45To65(int from45To65) {
        this.from45To65 = from45To65;
    }

    public int getOlderThan65() {
        return olderThan65;
    }

    public void setOlderThan65(int olderThan65) {
        this.olderThan65 = olderThan65;
    }
    
}
