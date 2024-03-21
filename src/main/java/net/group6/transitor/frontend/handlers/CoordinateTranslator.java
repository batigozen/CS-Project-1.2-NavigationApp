package net.group6.transitor.frontend.handlers;

import net.group6.transitor.backend.models.Coordinate;
import net.group6.transitor.frontend.uielements.MapView;

/**
 * CoordinateTranslator
 * 
 * Translate coordinates to pixel positions on the map
 * 
 * @attribute mapWidth The width of the map
 * @attribute mapHeight The height of the map
 * @attribute latConstant The constant for latitude
 * @attribute longConstant The constant for longitude
 * 
 * @see MapView
 */
public class CoordinateTranslator {
    private double mapWidth;
    private double mapHeight;

    private static final double START_LONGITUDE = 5.5426;
    private static final double END_LONGITUDE = 5.8475;
    private static final double START_LATITUDE = 50.9333;
    private static final double END_LATITUDE = 50.7682;

    private double latConstant;
    private double longConstant;

    /**
     * Create a new CoordinateTranslator instance
     * 
     * @param map The map to translate coordinates for
     */
    public CoordinateTranslator(MapView map) {
        this.mapWidth = map.getRealWidth();
        this.mapHeight = map.getRealHeight();

        double longDistance = END_LONGITUDE - START_LONGITUDE;
        this.longConstant = longDistance / mapWidth;

        double latDistance = END_LATITUDE - START_LATITUDE;
        this.latConstant = latDistance / mapHeight;
        System.out.println(map.getRealHeight());
        System.out.println(latConstant);
    }

    /**
     * Get the x position of a coordinate
     * 
     * @param coordiante The coordinate to translate
     * @return The x position
     */
    public double getXPosition(Coordinate coordiante) {
        System.out.println(coordiante.getLongitude() - START_LONGITUDE);
        System.out.println((coordiante.getLongitude() - START_LONGITUDE) / longConstant);
        return (coordiante.getLongitude() - START_LONGITUDE) / longConstant;
    }

    /**
     * Get the y position of a coordinate
     * 
     * @param coordiante The coordinate to translate
     * @return The y position
     */
    public double getYPosition(Coordinate coordiante) {
        return (coordiante.getLatitude() - START_LATITUDE) / latConstant;
    }
}
