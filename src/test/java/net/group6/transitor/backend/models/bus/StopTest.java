package net.group6.transitor.backend.models.bus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class StopTest {
    private Stop stop;

    @BeforeEach
    public void setUp() {
        stop = new Stop("1", 100, "Main Street", 50.8503, 4.3517, 1, "ParentStation1", "Europe/Brussels", 1, "Platform1", "ZoneA");
    }

    @Test
    public void testStopId() {
        assertEquals("1", stop.getStopId());
        stop.setStopId("2");
        assertEquals("2", stop.getStopId());
    }

    @Test
    public void testStopCode() {
        assertEquals(100, stop.getStopCode());
        stop.setStopCode(200);
        assertEquals(200, stop.getStopCode());
    }

    @Test
    public void testStopName() {
        assertEquals("Main Street", stop.getStopName());
        stop.setStopName("Broadway");
        assertEquals("Broadway", stop.getStopName());
    }

    @Test
    public void testStopLat() {
        assertEquals(50.8503, stop.getStopLat());
        stop.setStopLat(51.5074);
        assertEquals(51.5074, stop.getStopLat());
    }

    @Test
    public void testStopLon() {
        assertEquals(4.3517, stop.getStopLon());
        stop.setStopLon(-0.1278);
        assertEquals(-0.1278, stop.getStopLon());
    }

    @Test
    public void testLocationType() {
        assertEquals(1, stop.getLocationType());
        stop.setLocationType(2);
        assertEquals(2, stop.getLocationType());
    }

    @Test
    public void testParentStation() {
        assertEquals("ParentStation1", stop.getParentStation());
        stop.setParentStation("ParentStation2");
        assertEquals("ParentStation2", stop.getParentStation());
    }

    @Test
    public void testStopTimezone() {
        assertEquals("Europe/Brussels", stop.getStopTimezone());
        stop.setStopTimezone("Europe/London");
        assertEquals("Europe/London", stop.getStopTimezone());
    }

    @Test
    public void testWheelchairBoarding() {
        assertEquals(1, stop.getWheelchairBoarding());
        stop.setWheelchairBoarding(0);
        assertEquals(0, stop.getWheelchairBoarding());
    }

    @Test
    public void testPlatformCode() {
        assertEquals("Platform1", stop.getPlatformCode());
        stop.setPlatformCode("Platform2");
        assertEquals("Platform2", stop.getPlatformCode());
    }

    @Test
    public void testZoneId() {
        assertEquals("ZoneA", stop.getZoneId());
        stop.setZoneId("ZoneB");
        assertEquals("ZoneB", stop.getZoneId());
    }

    @Test
    public void testToString() {
        String expected = "Stop{stopId=1}";
        assertEquals(expected, stop.toString());
    }

    // Edge Cases
    @Test
    public void testInvalidLatLon() {
        assertThrows(IllegalArgumentException.class, () -> {
            new Stop("1", 100, "Main Street", -91.0, 0.0, 1, "ParentStation1", "Europe/Brussels", 1, "Platform1", "ZoneA");
        });
        assertThrows(IllegalArgumentException.class, () -> {
            new Stop("1", 100, "Main Street", 0.0, -181.0, 1, "ParentStation1", "Europe/Brussels", 1, "Platform1", "ZoneA");
        });
    }

    @Test
    public void testNullFields() {
        stop.setStopId(null);
        assertNull(stop.getStopId());

        stop.setStopName(null);
        assertNull(stop.getStopName());

        stop.setParentStation(null);
        assertNull(stop.getParentStation());

        stop.setStopTimezone(null);
        assertNull(stop.getStopTimezone());

        stop.setPlatformCode(null);
        assertNull(stop.getPlatformCode());

        stop.setZoneId(null);
        assertNull(stop.getZoneId());
    }
}
