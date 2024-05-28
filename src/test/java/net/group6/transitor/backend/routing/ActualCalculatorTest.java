package net.group6.transitor.backend.routing;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;
import org.junit.Before;
import org.junit.Test;

import net.group6.transitor.backend.errors.NoRouteFoundException;
import net.group6.transitor.backend.models.postcode.PostCode;
import net.group6.transitor.backend.models.routing.Coordinate;
import net.group6.transitor.backend.models.routing.RouteConfig;
import net.group6.transitor.backend.models.routing.RouteConfig.DistanceType;
import net.group6.transitor.backend.models.routing.RouteConfig.RouteType;
import net.group6.transitor.backend.models.routing.RouteConfig.TransportType;


import static org.junit.Assert.*;
import org.junit.Before;
import org.junit.Test;
import java.util.LinkedList;


import static org.junit.Assert.*;
import org.junit.Before;
import org.junit.Test;
import java.util.LinkedList;

public class ActualCalculatorTest {

    private ActualCalculator calculator;
    private RouteConfig routeConfig;

    @Before
    public void setUp() {
        Coordinate coordinateFrom = new Coordinate(50.8364659399999, 5.71064692545454);
        Coordinate coordinateTo = new Coordinate(50.8334819642857, 5.70383815714285);
        PostCode from = new PostCode("6229EA", 6229, coordinateFrom);
        PostCode to = new PostCode("6229HS", 6229, coordinateTo);
        
        TransportType transportType = TransportType.WALK;
        DistanceType distanceType = DistanceType.ACTUAL;
        RouteType routeType = RouteType.DIRECT;

        routeConfig = new RouteConfig(from,to,TransportType.WALK,DistanceType.ACTUAL,RouteType.DIRECT,null);
        calculator = new ActualCalculator(routeConfig);
    }

    @Test
    public void testGetDistance_validInput() {
        LinkedList<Coordinate> coordinates = new LinkedList<>();
        coordinates.add(new Coordinate(0.0, 0.0));
        coordinates.add(new Coordinate(10.0, 10.0));
        double result = calculator.getDistance(coordinates);
        assertEquals("The calculated actual distance should match expected value.", 1568.50, result, 0.1);
    }

    @Test
    public void testGetRoute_validInput() throws NoRouteFoundException {
        Coordinate start = new Coordinate(50.8364659399999, 5.71064692545454);
        Coordinate end = new Coordinate(50.8334819642857, 5.70383815714285);
        LinkedList<Coordinate> route = calculator.getRoute(start, end);
        assertFalse("Route should not be empty when valid coordinates are provided.", route.isEmpty());
        assertEquals("First coordinate of the route should match the starting point.", start, route.getFirst());
        assertEquals("Last coordinate of the route should match the endpoint.", end, route.getLast());
    }

    @Test(expected = NoRouteFoundException.class)
    public void testGetRoute_noRouteFound() throws NoRouteFoundException {
        Coordinate start = new Coordinate(0.0, 0.0); // Assuming no routes are available from this coordinate
        Coordinate end = new Coordinate(0.1, 0.1);
        calculator.getRoute(start, end);
    }
}
