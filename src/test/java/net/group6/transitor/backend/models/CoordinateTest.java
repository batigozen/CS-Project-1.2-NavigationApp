package test.java.net.group6.transitor.backend.utils;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import net.group6.transitor.backend.models.Coordinate;

class CoordinateTest {
    @Test
    void testGetLongitude() {
        double longitude = 4.899431;
        Coordinate coordinate = new Coordinate(longitude, 52.379189);
        assertEquals(longitude, coordinate.getLongitude());
    }

    @Test
    void testGetLatitude() {
        double latitude = 52.379189;
        Coordinate coordinate = new Coordinate(4.899431, latitude);
        assertEquals(latitude, coordinate.getLatitude());
    }
}