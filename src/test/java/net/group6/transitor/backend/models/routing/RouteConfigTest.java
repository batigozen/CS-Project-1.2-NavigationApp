/**package net.group6.transitor.backend.models.routing;
import net.group6.transitor.backend.models.postcode.PostCode;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class RouteConfigTest {
    private RouteConfig routeConfig;

    @BeforeEach
    public void setUp() {
        routeConfig = new RouteConfig(new PostCode("12345", 12345, null), new PostCode("67890", 67890, null),
                RouteConfig.TransportType.BUS, RouteConfig.DistanceType.ACTUAL, RouteConfig.RouteType.DIRECT);
    }

    @Test
    public void testGetTransportType() {
        assertEquals(RouteConfig.TransportType.BUS, routeConfig.transportType);
    }

    @Test
    public void testGetDistanceType() {
        assertEquals(RouteConfig.DistanceType.ACTUAL, routeConfig.distanceType);
    }

    @Test
    public void testGetRouteType() {
        assertEquals(RouteConfig.RouteType.DIRECT, routeConfig.routeType);
    }
}
**/