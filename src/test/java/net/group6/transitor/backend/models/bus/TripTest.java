package net.group6.transitor.backend.models.bus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class TripTest {
    private Trip trip;

    @BeforeEach
    public void setUp() {
        trip = new Trip(1, 2, 101, "realtime101", "Trip Headsign", "ShortName", "LongName", 1, "block123", 123, 1, 0);
    }

    @Test
    public void testConstructorInitialization() {
        assertEquals(1, trip.getRouteId());
        assertEquals(2, trip.getServiceId());
        assertEquals(101, trip.getTripId());
        assertEquals("realtime101", trip.getRealtimeTripId());
        assertEquals("Trip Headsign", trip.getTripHeadsign());
        assertEquals("ShortName", trip.getTripShortName());
        assertEquals("LongName", trip.getTripLongName());
        assertEquals(1, trip.getDirectionId());
        assertEquals("block123", trip.getBlockId());
        assertEquals(123, trip.getShapeId());
        assertEquals(1, trip.getWheelchairAccessible());
        assertEquals(0, trip.getBikesAllowed());
    }

    @Test
    public void testGettersAndSetters() {
        trip.setRouteId(3);
        assertEquals(3, trip.getRouteId());

        trip.setServiceId(4);
        assertEquals(4, trip.getServiceId());

        trip.setTripId(102);
        assertEquals(102, trip.getTripId());

        trip.setRealtimeTripId("realtime102");
        assertEquals("realtime102", trip.getRealtimeTripId());

        trip.setTripHeadsign("New Trip Headsign");
        assertEquals("New Trip Headsign", trip.getTripHeadsign());

        trip.setTripShortName("New ShortName");
        assertEquals("New ShortName", trip.getTripShortName());

        trip.setTripLongName("New LongName");
        assertEquals("New LongName", trip.getTripLongName());

        trip.setDirectionId(2);
        assertEquals(2, trip.getDirectionId());

        trip.setBlockId("block456");
        assertEquals("block456", trip.getBlockId());

        trip.setShapeId(456);
        assertEquals(456, trip.getShapeId());

        trip.setWheelchairAccessible(0);
        assertEquals(0, trip.getWheelchairAccessible());

        trip.setBikesAllowed(1);
        assertEquals(1, trip.getBikesAllowed());
    }

    @Test
    public void testToString() {
        String expected = "Trip{" +
                "tripId=" + 101 +
                ", routeId=" + 1 +
                ", serviceId=" + 2 +
                ", realtimeTripId='" + "realtime101" + '\'' +
                ", tripHeadsign='" + "Trip Headsign" + '\'' +
                ", tripShortName='" + "ShortName" + '\'' +
                ", tripLongName='" + "LongName" + '\'' +
                ", directionId=" + 1 +
                ", blockId='" + "block123" + '\'' +
                ", shapeId='" + 123 + '\'' +
                ", wheelchairAccessible=" + 1 +
                ", bikesAllowed=" + 0 +
                '}';
        assertEquals(expected, trip.toString());
    }

    @Test
    public void testNullFields() {
        trip.setRealtimeTripId(null);
        assertNull(trip.getRealtimeTripId());

        trip.setTripHeadsign(null);
        assertNull(trip.getTripHeadsign());

        trip.setTripShortName(null);
        assertNull(trip.getTripShortName());

        trip.setTripLongName(null);
        assertNull(trip.getTripLongName());

        trip.setBlockId(null);
        assertNull(trip.getBlockId());
    }
}
