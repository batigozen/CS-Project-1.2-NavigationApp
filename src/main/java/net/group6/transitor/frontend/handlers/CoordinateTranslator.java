package net.group6.transitor.frontend.handlers;

import net.group6.transitor.frontend.uielements.MapView;

public class CoordinateTranslator {
    private double mapWidth;
    private double mapHeight;
    private double startLongitude;
    private double startLatitude;
    private double endLongitude;
    private double endLatitude;

    public CoordinateTranslator(MapView map, double startLongitude, double startLatitude, double endLongitude,
            double endLatitude) {
        this.startLongitude = startLongitude;
        this.startLatitude = startLatitude;
        this.endLongitude = endLongitude;
        this.endLatitude = endLatitude;
    }

<<<<<<< HEAD:transitor/src/main/java/net/group6/transitor/frontend/handlers/CoordinateTranslator.java
    // public double getXPosition(){
        
    // }

    // public double getYPosition(){

    // }
=======
    public double getXPosition() {
        return 0;
    }

    public double getYPosition() {
        return 0;
    }
>>>>>>> 618d4057a2b95248f793cef958930eac66718109:src/main/java/net/group6/transitor/frontend/handlers/CoordinateTranslator.java
}
