package net.group6.transitor.frontend.handlers;

import net.group6.transitor.backend.logic.ConfigController;
import net.group6.transitor.backend.models.routing.Coordinate;
import net.group6.transitor.frontend.uielements.MapView;
import net.group6.transitor.utils.Config;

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

    private double START_LONGITUDE;
    private double END_LONGITUDE;
    private double START_LATITUDE;
    private double END_LATITUDE;

    private double latConstant;
    private double longConstant;

    /**
     * Create a new CoordinateTranslator instance
     * 
     * @param map The map to translate coordinates for
     */
    public CoordinateTranslator(MapView map) {
        Config config = ConfigController.getConfig();
        this.mapWidth = map.getRealWidth();
        this.mapHeight = map.getRealHeight();

        this.START_LONGITUDE = config.map.coordinates.start.longitude;
        this.END_LONGITUDE = config.map.coordinates.end.longitude;
        this.START_LATITUDE = config.map.coordinates.start.latitude;
        this.END_LATITUDE = config.map.coordinates.end.latitude;

        double longDistance = END_LONGITUDE - START_LONGITUDE;
        this.longConstant = longDistance / mapWidth;

        double latDistance = END_LATITUDE - START_LATITUDE;
        this.latConstant = latDistance / mapHeight;
    }

    /**
     * Get the x position of a coordinate
     * 
     * @param coordiante The coordinate to translate
     * @return The x position
     */
    public double getXPosition(Coordinate coordiante) {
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
