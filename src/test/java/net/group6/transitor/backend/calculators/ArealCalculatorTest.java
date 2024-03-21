package test.java.net.group6.transitor.backend.utils;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import net.group6.transitor.backend.calculators.ArealCalculator;
import net.group6.transitor.backend.utils.Coordinate;

class ArealCalculatorTest {
    @Test
    void testDistance() {
        Coordinate coord1 = new Coordinate(52.379189, 4.899431); // Amsterdam coordinates
        Coordinate coord2 = new Coordinate(51.5074, -0.1278); // London coordinates
        double expectedDistance = 369.0; // Expected distance between Amsterdam and London in kilometers
        double actualDistance = new ArealCalculator().distance(coord1, coord2);
        assertEquals(expectedDistance, actualDistance);
    }
}