package net.group6.transitor.backend.models.bus;

public class Shape {
    private Integer shapeId;
    private Integer shapePtSequence;
    private double shapePtLat;
    private double shapePtLon;
    private double shapeDistTraveled;

    public Shape(Integer shapeId, Integer shapePtSequence, double shapePtLat, double shapePtLon,
            double shapeDistTraveled) {
        this.shapeId = shapeId;
        this.shapePtSequence = shapePtSequence;
        this.shapePtLat = shapePtLat;
        this.shapePtLon = shapePtLon;
        this.shapeDistTraveled = shapeDistTraveled;
    }

    // Getters and setters
    public Integer getShapeId() {
        return shapeId;
    }

    public void setShapeId(Integer shapeId) {
        this.shapeId = shapeId;
    }

    public Integer getShapePtSequence() {
        return shapePtSequence;
    }

    public void setShapePtSequence(Integer shapePtSequence) {
        this.shapePtSequence = shapePtSequence;
    }

    public double getShapePtLat() {
        return shapePtLat;
    }

    // public void setShapePtLat(double shapePtLat) {
    // this.shapePtLat = shapePtLat;
    // }
    public void setShapePtLat(double shapePtLat) {
        if (shapePtLat < -90 || shapePtLat > 90) {
            throw new IllegalArgumentException("Latitude must be between -90 and 90.");
        }
        this.shapePtLat = shapePtLat;
    }

    public double getShapePtLon() {
        return shapePtLon;
    }

    // public void setShapePtLon(double shapePtLon) {
    // this.shapePtLon = shapePtLon;
    // }
    public void setShapePtLon(double shapePtLon) {
        if (shapePtLon < -180 || shapePtLon > 180) {
            throw new IllegalArgumentException("Longitude must be between -180 and 180.");
        }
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