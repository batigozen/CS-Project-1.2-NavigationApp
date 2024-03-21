package test.java.net.group6.transitor.backend.utils;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import net.group6.transitor.backend.models.Coordinate;
import net.group6.transitor.backend.models.Route;

class RouteTest {
    private Route route;

    @BeforeEach
    void setUp() {
        route = new Route(10.5, 100.0, "Type A");
    }

    @Test
    void testGetType() {
        assertEquals("Type A", route.getType());
    }

    @Test
    void testGetDuration() {
        assertEquals(10.5, route.getDuration());
    }

    @Test
    void testGetDistance() {
        assertEquals(100.0, route.getDistance());
    }

    @Test
    void testGetId() {
        assertEquals(1, route.getId());
    }

    @Test
    void testSetType() {
        route.setType("Type B");
        assertEquals("Type B", route.getType());
    }

    @Test
    void testSetDuration() {
        route.setDuration(15.0);
        assertEquals(15.0, route.getDuration());
    }

    @Test
    void testSetDistance() {
        route.setDistance(200.0);
        assertEquals(200.0, route.getDistance());
    }

    @Test
    void testAddCoordinate() {
        Coordinate coordinate = new Coordinate(52.379189, 4.899431);
        route.addCoordinate(coordinate);
        assertTrue(route.contains(coordinate));
    }

    @Test
    void testRemoveCoordinate() {
        Coordinate coordinate = new Coordinate(52.379189, 4.899431);
        route.addCoordinate(coordinate);
        route.removeCoordinate(coordinate);
        assertFalse(route.contains(coordinate));
    }

    @Test
    void testClearRoute() {
        Coordinate coordinate = new Coordinate(52.379189, 4.899431);
        route.addCoordinate(coordinate);
        route.clearRoute();
        assertTrue(route.isEmpty());
    }

    @Test
    void testSetRoute() {
        Route newRoute = new Route(20.0, 200.0, "Type B");
        Coordinate coordinate1 = new Coordinate(52.379189, 4.899431);
        Coordinate coordinate2 = new Coordinate(51.5074, -0.1278);
        newRoute.addCoordinate(coordinate1);
        newRoute.addCoordinate(coordinate2);
        route.setRoute(newRoute);
        assertEquals(newRoute, route);
    }

    @Test
    void testToString() {
        String expectedString = "Route [type=Type A, duration=10.5, distance=100.0]";
        assertEquals(expectedString, route.toString());
    }

    @Test
    void testEquals() {
        Route route1 = new Route(10.5, 100.0, "Type A");
        Route route2 = new Route(10.5, 100.0, "Type A");
        Route route3 = new Route(15.0, 200.0, "Type B");

        assertTrue(route1.equals(route2));
        assertFalse(route1.equals(route3));
    }
}