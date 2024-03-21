package net.group6.transitor.frontend.handlers;

import net.group6.transitor.backend.models.Coordinate;
import net.group6.transitor.frontend.uielements.MapView;

public class CoordinateTranslator {
    private double mapWidth;
    private double mapHeight;

    private static final double START_LONGITUDE = 5.5426;
    private static final double END_LONGITUDE = 5.8475;
    private static final double START_LATITUDE = 50.9333;
    private static final double END_LATITUDE = 50.7682;

    private double latConstant;
    private double longConstant;



    public CoordinateTranslator(MapView map) {
        this.mapWidth = map.getRealWidth();
        this.mapHeight = map.getRealHeight();

        double longDistance = END_LONGITUDE - START_LONGITUDE;
        this.longConstant = longDistance/mapWidth;

        double latDistance = END_LATITUDE - START_LATITUDE;
        this.latConstant = latDistance/mapHeight;
        System.out.println(map.getRealHeight());
        System.out.println(latConstant);
    }

    public double getXPosition(Coordinate coordiante){
        System.out.println(coordiante.getLongitude()-START_LONGITUDE);
        System.out.println( (coordiante.getLongitude()-START_LONGITUDE)/longConstant);
        return (coordiante.getLongitude()-START_LONGITUDE)/longConstant;
    }

    public double getYPosition(Coordinate coordiante){
        return (coordiante.getLatitude()-START_LATITUDE)/latConstant;
    }
}
