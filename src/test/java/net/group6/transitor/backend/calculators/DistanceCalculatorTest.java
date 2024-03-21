package test.java.net.group6.transitor.backend.utils;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import net.group6.transitor.backend.utils.Coordinate;

class DistanceCalculatorTest {
    @Test
    void testCalcWalkingTime() {
        double distance = 10.0; // Assuming a distance of 10.0 km
        String expectedTime = "1hr 57min"; // Expected walking time for 10.0 km
        String actualTime = DistanceCalculator.calcWalkingTime(distance);
        assertEquals(expectedTime, actualTime);
    }

    @Test
    void testCalcCyclingTime() {
        double distance = 20.0; // Assuming a distance of 20.0 km
        String expectedTime = "54min"; // Expected cycling time for 20.0 km
        String actualTime = DistanceCalculator.calcCyclingTime(distance);
        assertEquals(expectedTime, actualTime);
    }
}