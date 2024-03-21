package net.group6.transitor.backend.calculators;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class DistanceCalculatorTest {
    @Test
    void testCalcWalkingTime() {
        // Test case 1: distance = 10 km
        double distance1 = 10.0;
        double expectedTime1 = 7200.0; // 2 hours in seconds
        double actualTime1 = DistanceCalculator.calcWalkingTime(distance1);
        assertEquals(expectedTime1, actualTime1);

        // Test case 2: distance = 5.5 km
        double distance2 = 5.5;
        double expectedTime2 = 3960.0; // 1 hour and 6 minutes in seconds
        double actualTime2 = DistanceCalculator.calcWalkingTime(distance2);
        assertEquals(expectedTime2, actualTime2);

        // Test case 3: distance = 0 km
        double distance3 = 0.0;
        double expectedTime3 = 0.0; // 0 seconds
        double actualTime3 = DistanceCalculator.calcWalkingTime(distance3);
        assertEquals(expectedTime3, actualTime3);
    }

    @Test
    void testCalcCyclingTime() {
        // Test case 1: distance = 10 km
        double distance1 = 10.0;
        double expectedTime1 = 1636.3636363636363; // 27 minutes and 16 seconds in seconds
        double actualTime1 = DistanceCalculator.calcCyclingTime(distance1);
        assertEquals(expectedTime1, actualTime1);

        // Test case 2: distance = 5.5 km
        double distance2 = 5.5;
        double expectedTime2 = 900.0; // 15 minutes in seconds
        double actualTime2 = DistanceCalculator.calcCyclingTime(distance2);
        assertEquals(expectedTime2, actualTime2);

        // Test case 3: distance = 0 km
        double distance3 = 0.0;
        double expectedTime3 = 0.0; // 0 seconds
        double actualTime3 = DistanceCalculator.calcCyclingTime(distance3);
        assertEquals(expectedTime3, actualTime3);
    }
}