package net.group6.transitor.backend.models;

public class Neighbourhood {
    private int id;
    private String name;
    private PostCode start;
    private PostCode end;

    public Neighbourhood(int id, String name, PostCode start, PostCode end) {
        this.id = id;
        this.name = name;
        this.start = start;
        this.end = end;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public PostCode getStart() {
        return start;
    }

    public PostCode getEnd() {
        return end;
    }
}
