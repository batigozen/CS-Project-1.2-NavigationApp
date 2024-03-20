package net.group6.transitor.backend.models;

import java.util.LinkedList;

public class Route extends LinkedList<Coordinate> {
    private static final long serialVersionUID = 1L;
    private String type;
    private double duration;
    private double distance;
    private static int id = 0;

    public Route() {
        super();
    }
}
