package net.group6.transitor.backend.logic;

import net.group6.transitor.backend.models.bus.BusRoute;
import net.group6.transitor.backend.models.bus.Stop;
import net.group6.transitor.backend.models.postcode.PostCode;
import net.group6.transitor.backend.models.routing.*;
import net.group6.transitor.backend.routing.bus_connections.BusNetworkManager;
import net.group6.transitor.utils.Config;
import net.group6.transitor.backend.database.DataFacade;
import net.group6.transitor.backend.errors.NoRouteFoundException;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import java.io.IOException;
import java.sql.SQLException;
import java.sql.Time;
import java.time.LocalTime;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

public class RouterTest {

    @Mock
    private DataFacade dataFacade;

    @InjectMocks
    private Router router;
    
    @Mock
    private Config config;

    @Mock
    private BusNetworkManager bnm;

    @BeforeEach
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        router = new Router(dataFacade);
        bnm = new BusNetworkManager(dataFacade.getPostcodesDataSource());
    }

    @Test
    public void testComputeBusRoute_fromAtoB() throws IOException, SQLException, NoRouteFoundException {
        // Base setup
        Coordinate fromCoordinate = new Coordinate(50.8502617, 5.7324321); // Point A : 6226NB
        Coordinate toCoordinate = new Coordinate(50.8393, 5.7089); // Point B : 6229GT
        PostCode fromPostCode = new PostCode("6226NB", 6226, fromCoordinate);
        PostCode toPostCode = new PostCode("6229GT", 6229, toCoordinate);
        RouteConfig routeConfig = new RouteConfig(fromPostCode, toPostCode, RouteConfig.TransportType.BUS, RouteConfig.DistanceType.ACTUAL, RouteConfig.RouteType.DIRECT, LocalTime.now());

        Stop startStop = new Stop("1", 1, "StartStop1", 50.8502617, 5.7324321, null, null, null, null, null, null);
        Stop endStop = new Stop("2", 2, "EndStop1", 50.8393, 5.7089, null, null, null, null, null, null);

        List<Stop> startStops = Collections.singletonList(startStop);
        List<Stop> endStops = Collections.singletonList(endStop);

        BusConnection connection = new BusConnection(1, "1", "2", Time.valueOf(LocalTime.now().plusMinutes(30)), Time.valueOf(LocalTime.now()), fromCoordinate, toCoordinate);
        List<BusConnection> connections = Collections.singletonList(connection);

        // Mocking DataFacade methods
        when(dataFacade.getStopsWithinRadius(any(Coordinate.class), anyInt())).thenReturn(startStops).thenReturn(endStops);
        when(dataFacade.getDirectConnections(startStops, endStops, routeConfig.startTime)).thenReturn(connections);

        BusRoute mockedBusRoute = mock(BusRoute.class);
        when(dataFacade.getBusRoute(anyInt())).thenReturn(mockedBusRoute);

        when(dataFacade.getBusRouteCoordinates(any(BusConnection.class))).thenReturn(new LinkedList<>(Arrays.asList(
                fromCoordinate,
                toCoordinate
        )));

        when(dataFacade.getStop("1")).thenReturn(startStop);
        when(dataFacade.getStop("2")).thenReturn(endStop);

        // Calculate route
        Route route = router.computeRoute(routeConfig, bnm);

        // Check route
        assertNotNull(route);
        assertEquals(3, route.size()); // 3 means of transport

        // Check bus route
        Path busPath = route.get(1); // Bus path should be the second element
        assertTrue(busPath instanceof BusPath);
        BusPath computedBusPath = (BusPath) busPath;
        BusRoute computedBusRoute = computedBusPath.getBusRoute();
        assertEquals(mockedBusRoute, computedBusRoute);

        // Verify the route path coordinates
        List<Coordinate> routeCoordinates = computedBusPath.getCoordinates();
        assertEquals(2, routeCoordinates.size());
        assertEquals(fromCoordinate, routeCoordinates.get(0));
        assertEquals(toCoordinate, routeCoordinates.get(1));
    }
}










