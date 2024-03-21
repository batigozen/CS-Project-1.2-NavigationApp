package net.group6.transitor.backend.models;

import java.util.LinkedList;

public class Route extends LinkedList<Coordinate> {
    private static final long serialVersionUID = 1L;
    private String type;
    private double duration;
    private double distance;
    private int id;
    private static int idCount = 0;

    public Route(double distance, double duration, String type) {
        super();
        this.id = id;
        id++;
        this.duration = duration;
        this.distance = distance;
        this.type = type;
    }
}
