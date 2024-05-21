package net.group6.transitor.backend.models.routing;
import net.group6.transitor.backend.models.routing.RouteConfig.TransportType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.util.LinkedList;

public class PathTest {
    private Path path;
    private LinkedList<Coordinate> coordinates;

    @BeforeEach
    public void setUp() {
        coordinates = new LinkedList<>();
        coordinates.add(new Coordinate(50.8503, 4.3517)); // Brussels
        coordinates.add(new Coordinate(51.5074, -0.1278)); // London
        path = new Path(coordinates, 120.0, 370.0, TransportType.BUS, "6227XB", "6227CD");
    }

    @Test
    public void testConstructorInitialization() {
        assertEquals(120.0, path.getDuration());
        assertEquals(370.0, path.getDistance());
        assertEquals(TransportType.BUS, path.getTransportType());
        assertEquals(coordinates.getFirst(), path.getStart());
        assertEquals(coordinates.getLast(), path.getEnd());
        assertEquals(coordinates, path.getCoordinates());
    }
}
