    // @Test
    // void testCalcWalkingTime() {
    // // Test case 1: distance = 10 km
    // double distance1 = 10.0;
    // double expectedTime1 = 7200.0; // 2 hours in seconds
    // double actualTime1 = DistanceCalculator.calcWalkingTime(distance1);
    // assertEquals(expectedTime1, actualTime1);

    // // Test case 2: distance = 5.5 km
    // double distance2 = 5.5;
    // double expectedTime2 = 3960.0; // 1 hour and 6 minutes in seconds
    // double actualTime2 = DistanceCalculator.calcWalkingTime(distance2);
    // assertEquals(expectedTime2, actualTime2);

    // // Test case 3: distance = 0 km
    // double distance3 = 0.0;
    // double expectedTime3 = 0.0; // 0 seconds
    // double actualTime3 = DistanceCalculator.calcWalkingTime(distance3);
    // assertEquals(expectedTime3, actualTime3);
    // }

    // @Test
    // void testCalcCyclingTime() {
    // // Test case 1: distance = 10 km
    // double distance1 = 10.0;
    // double expectedTime1 = 1636.3636363636363; // 27 minutes and 16 seconds in
    // seconds
    // double actualTime1 = DistanceCalculator.calcCyclingTime(distance1);
    // assertEquals(expectedTime1, actualTime1);

    // // Test case 2: distance = 5.5 km
    // double distance2 = 5.5;
    // double expectedTime2 = 900.0; // 15 minutes in seconds
    // double actualTime2 = DistanceCalculator.calcCyclingTime(distance2);
    // assertEquals(expectedTime2, actualTime2);

    // // Test case 3: distance = 0 km
    // double distance3 = 0.0;
    // double expectedTime3 = 0.0; // 0 seconds
    // double actualTime3 = DistanceCalculator.calcCyclingTime(distance3);
    // assertEquals(expectedTime3, actualTime3);
    // }

package net.group6.transitor.backend.routing;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalTime;
import java.util.LinkedList;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import net.group6.transitor.backend.errors.NoRouteFoundException;
import net.group6.transitor.backend.models.postcode.PostCode;
import net.group6.transitor.backend.models.routing.Coordinate;
import net.group6.transitor.backend.models.routing.Path;
import net.group6.transitor.backend.models.routing.Route;
import net.group6.transitor.backend.models.routing.RouteConfig;
import net.group6.transitor.backend.models.routing.RouteConfig.DistanceType;
import net.group6.transitor.backend.models.routing.RouteConfig.RouteType;
import net.group6.transitor.backend.models.routing.RouteConfig.TransportType;

class DistanceCalculatorTest {

    private RouteConfig routeConfig;
    private DistanceCalculator distanceCalculator;

    public class RouteTest {
    private Route route;
    private LinkedList<Path> paths;
    private RouteConfig routeConfig;
    private LocalTime startTime;

    @BeforeEach
    public void setUp() {
        Coordinate coordinateFrom = new Coordinate(50.8364659399999, 5.71064692545454);
        Coordinate coordinateTo = new Coordinate(50.8334819642857, 5.70383815714285);
        PostCode from = new PostCode("6229EA", 6229, coordinateFrom);
        PostCode to = new PostCode("6229HS", 6229, coordinateTo);
        
        TransportType transportType = TransportType.WALK;
        DistanceType distanceType = DistanceType.ACTUAL;
        RouteType routeType = RouteType.DIRECT;

        LocalTime starTime = LocalTime.now();
        paths = new LinkedList<>();

        routeConfig = new RouteConfig(new PostCode("12345", 12345, null), new PostCode("67890", 67890, null),
                RouteConfig.TransportType.BUS, RouteConfig.DistanceType.ACTUAL, RouteConfig.RouteType.DIRECT, startTime);

        paths.add(new Path(new LinkedList<>(), 10.0, 20.0, RouteConfig.TransportType.BUS, "A", "B"));
        paths.add(new Path(new LinkedList<>(), 15.0, 25.0, RouteConfig.TransportType.BUS, "A", "B"));

        route = new Route(paths, routeConfig);

        distanceCalculator = new DistanceCalculator(routeConfig) {
            @Override
            public double getDistance(LinkedList<Coordinate> coordinates) {
                return 0;
            }

            @Override
            public LinkedList<Coordinate> getRoute(Coordinate coord1, Coordinate coord2) throws NoRouteFoundException {
                return null;
            }
        };

    };



    @Test
    void testGetDistance() {
        LinkedList<Coordinate> coordinates = new LinkedList<>();
        coordinates.add(new Coordinate(50.8364659399999, 5.71064692545454));
        coordinates.add(new Coordinate(50.8334819642857, 5.70383815714285));
        double expectedDistance = 157.225; // Expected distance in km
        double actualDistance = distanceCalculator.getDistance(coordinates);
        assertEquals(expectedDistance, actualDistance, 0.001);
    }

    @Test
    void testGetRoute() {
        Coordinate coord1 = new Coordinate(0, 0);
        Coordinate coord2 = new Coordinate(1, 1);
        assertThrows(NoRouteFoundException.class, () -> {
            distanceCalculator.getRoute(coord1, coord2);
        });
    }

    @Test
    void testHaversine() {
        double lat1 = 0;
        double lon1 = 0;
        double lat2 = 1;
        double lon2 = 1;
        double expectedDistance = 157.225; // Expected distance in km
        double actualDistance = distanceCalculator.haversine(lat1, lon1, lat2, lon2);
        assertEquals(expectedDistance, actualDistance, 0.001);
    }

    @Test
    void testCalcWalkingTime() {
        double distance = 10.0;
        double expectedTime = 7200.0; // Expected time in seconds
        double actualTime = distanceCalculator.calcWalkingTime(distance);
        assertEquals(expectedTime, actualTime, 0.001);
    }

    @Test
    void testCalcCyclingTime() {
        double distance = 10.0;
        double expectedTime = 1636.3636363636363; // Expected time in seconds
        double actualTime = distanceCalculator.calcCyclingTime(distance);
        assertEquals(expectedTime, actualTime, 0.001);
    }

    @Test
    void testCalcBusTime() {
        double distance = 10.0;
        double expectedTime = 1636.3636363636363; // Expected time in seconds
        double actualTime = distanceCalculator.calcBusTime(distance);
        assertEquals(expectedTime, actualTime, 0.001);
    }

    @Test
    void testConvertTimeSeconds() {
        double time = 3600.0;
        String expectedTime = "1hr 0 min"; // Expected time in hours and minutes
        String actualTime = DistanceCalculator.convertTimeSeconds(time);
        assertEquals(expectedTime, actualTime);
    }
}}

