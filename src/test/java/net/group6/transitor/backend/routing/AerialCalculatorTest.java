package net.group6.transitor.backend.routing;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;

import java.time.LocalTime;
import java.util.LinkedList;

import org.junit.Before;
import org.junit.Test;
import net.group6.transitor.backend.errors.NoRouteFoundException;
import net.group6.transitor.backend.models.postcode.PostCode;
import net.group6.transitor.backend.models.routing.Coordinate;
import net.group6.transitor.backend.models.routing.RouteConfig;
import net.group6.transitor.backend.models.routing.RouteConfig.DistanceType;
import net.group6.transitor.backend.models.routing.RouteConfig.RouteType;
import net.group6.transitor.backend.models.routing.RouteConfig.TransportType;

public class AerialCalculatorTest {

    private AerialCalculator calculator;
    private RouteConfig routeConfig;

    @Before
    public void setUp() {
        Coordinate coordinateFrom = new Coordinate(50.8364659399999,5.71064692545454);
        Coordinate coordinateTo = new Coordinate(50.8334819642857,5.70383815714285); 
        PostCode from = new PostCode("6229EA",6229,coordinateFrom); 
        PostCode to = new PostCode("6229HS",6229,coordinateTo);    
        TransportType transportType = TransportType.WALK;  
        DistanceType distanceType = DistanceType.AERIAL;   
        RouteType routeType = RouteType.DIRECT;        
        LocalTime startTime = LocalTime.now();    

        routeConfig = new RouteConfig(from, to, transportType, distanceType, routeType, startTime);
        calculator = new AerialCalculator(routeConfig);
    }

    @Test
    public void testGetDistance() {
        LinkedList<Coordinate> coordinates = new LinkedList<>();
        coordinates.add(new Coordinate(0.0, 0.0)); 
        coordinates.add(new Coordinate(10.0, 10.0));  
        double result = calculator.getDistance(coordinates);
        assertEquals("The calculated aerial distance should match expected value.", 1568.50, result, 0.1);
    }

    @Test
    public void testGetRoute() {
        Coordinate start = new Coordinate(0.0, 0.0);
        Coordinate end = new Coordinate(10.0, 10.0);
        LinkedList<Coordinate> route = calculator.getRoute(start, end);
        assertEquals("Route should contain exactly two points.", 2, route.size());
        assertEquals("First point should match start coordinate.", start, route.getFirst());
        assertEquals("Second point should match end coordinate.", end, route.getLast());
    }
}
