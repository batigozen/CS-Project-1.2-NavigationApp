package net.group6.transitor.backend.models.bus;

public class Shape {
    private int shapeId;
    private int shapePtSequence;
    private double shapePtLat;
    private double shapePtLon;
    private double shapeDistTraveled;

    public Shape(int shapeId, int shapePtSequence, double shapePtLat, double shapePtLon, double shapeDistTraveled) {
        this.shapeId = shapeId;
        this.shapePtSequence = shapePtSequence;
        this.shapePtLat = shapePtLat;
        this.shapePtLon = shapePtLon;
        this.shapeDistTraveled = shapeDistTraveled;
    }

    // Getters and setters
    public int getShapeId() {
        return shapeId;
    }

    public void setShapeId(int shapeId) {
        this.shapeId = shapeId;
    }

    public int getShapePtSequence() {
        return shapePtSequence;
    }

    public void setShapePtSequence(int shapePtSequence) {
        this.shapePtSequence = shapePtSequence;
    }

    public double getShapePtLat() {
        return shapePtLat;
    }

    public void setShapePtLat(double shapePtLat) {
        this.shapePtLat = shapePtLat;
    }

    public double getShapePtLon() {
        return shapePtLon;
    }

    public void setShapePtLon(double shapePtLon) {
        this.shapePtLon = shapePtLon;
    }

    public double getShapeDistTraveled() {
        return shapeDistTraveled;
    }

    public void setShapeDistTraveled(double shapeDistTraveled) {
        this.shapeDistTraveled = shapeDistTraveled;
    }

    @Override
    public String toString() {
        return "Shape{" +
                "shapeId=" + shapeId +
                ", shapePtSequence=" + shapePtSequence +
                ", shapePtLat=" + shapePtLat +
                ", shapePtLon=" + shapePtLon +
                ", shapeDistTraveled=" + shapeDistTraveled +
                '}';
    }
}