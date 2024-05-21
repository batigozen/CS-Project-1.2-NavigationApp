package net.group6.transitor.backend.models.routing;
import net.group6.transitor.backend.models.postcode.PostCode;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.LinkedList;
import static org.junit.jupiter.api.Assertions.*;

public class RouteTest {
    private Route route;
    private LinkedList<Path> paths;
    private RouteConfig routeConfig;

    @BeforeEach
    public void setUp() {
        // Initialize paths and routeConfig
        paths = new LinkedList<>();
        routeConfig = new RouteConfig(new PostCode("12345", 12345, null), new PostCode("67890", 67890, null),
                RouteConfig.TransportType.BUS, RouteConfig.DistanceType.ACTUAL, RouteConfig.RouteType.DIRECT);

        // Add paths to the list
        paths.add(new Path(new LinkedList<>(), 10.0, 20.0, RouteConfig.TransportType.BUS, "A", "B"));
        paths.add(new Path(new LinkedList<>(), 15.0, 25.0, RouteConfig.TransportType.BUS, "A", "B"));

        route = new Route(paths, routeConfig);
    }

    @Test
    public void testConstructorWithNullPaths() {
        assertThrows(NullPointerException.class, () -> new Route(null, routeConfig));
    }

    @Test
    public void testGetDistance() {
        double expectedDistance = 45.0; // Total distance is the sum of path distances (20 + 25)
        assertEquals(expectedDistance, route.getDistance());
    }

    @Test
    public void testGetDuration() {
        double expectedDuration = 25.0; // Total duration is the sum of path durations (10 + 15)
        assertEquals(expectedDuration, route.getDuration());
    }

    @Test
    public void testGetRouteId() {
        int routeId = route.getRouteId();
        assertTrue(routeId >= 0); 
    }

    @Test
    public void testGetTransportType() {
        assertEquals(RouteConfig.TransportType.BUS, route.getTransportType()); // Ensure correct transport type
    }

    @Test
    public void testGetDistanceType() {
        assertEquals(RouteConfig.DistanceType.ACTUAL, route.getDistanceType()); 
    }

    @Test
    public void testGetRouteType() {
        assertEquals(RouteConfig.RouteType.DIRECT, route.getRouteType()); 
    }

    @Test
    public void testGetRouteConfig() {
        assertEquals(routeConfig, route.getRouteConfig()); // Ensure correct route configuration
    }

    @Test
    public void testEquals() {
        // Create an identical route for comparison
        Route anotherRoute = new Route(paths, routeConfig);

        assertTrue(route.equals(anotherRoute)); // Routes should be equal if configurations and paths match
    }
}
