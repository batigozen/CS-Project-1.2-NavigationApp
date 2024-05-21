package net.group6.transitor.backend.models.bus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class StopTimeTest {
    private StopTime stopTime;

    @BeforeEach
    public void setUp() {
        stopTime = new StopTime(1, 10, "stop1", "Headsign1", "08:00:00", "08:10:00", 0, 0, 1, 10.5, 5.0);
    }

    @Test
    public void testConstructorInitialization() {
        assertEquals(1, stopTime.getTripId());
        assertEquals(10, stopTime.getStopSequence());
        assertEquals("stop1", stopTime.getStopId());
        assertEquals("Headsign1", stopTime.getStopHeadSign());
        assertEquals("08:00:00", stopTime.getArrivalTime());
        assertEquals("08:10:00", stopTime.getDepartureTime());
        assertEquals(0, stopTime.getPickupType());
        assertEquals(0, stopTime.getDropOffType());
        assertEquals(1, stopTime.getTimepoint());
        assertEquals(10.5, stopTime.getShapeDistTraveled());
        assertEquals(5.0, stopTime.getFareUnitsTraveled());
    }

    @Test
    public void testGettersAndSetters() {
        stopTime.setTripId(2);
        assertEquals(2, stopTime.getTripId());

        stopTime.setStopSequence(20);
        assertEquals(20, stopTime.getStopSequence());

        stopTime.setStopId("stop2");
        assertEquals("stop2", stopTime.getStopId());

        stopTime.setStopHeadSign("Headsign2");
        assertEquals("Headsign2", stopTime.getStopHeadSign());

        stopTime.setArrivalTime("09:00:00");
        assertEquals("09:00:00", stopTime.getArrivalTime());

        stopTime.setDepartureTime("09:10:00");
        assertEquals("09:10:00", stopTime.getDepartureTime());

        stopTime.setPickupType(1);
        assertEquals(1, stopTime.getPickupType());

        stopTime.setDropOffType(1);
        assertEquals(1, stopTime.getDropOffType());

        stopTime.setTimepoint(2);
        assertEquals(2, stopTime.getTimepoint());

        stopTime.setShapeDistTraveled(15.0);
        assertEquals(15.0, stopTime.getShapeDistTraveled());

        stopTime.setFareUnitsTraveled(7.0);
        assertEquals(7.0, stopTime.getFareUnitsTraveled());
    }

    @Test
    public void testToString() {
        String expected = "StopTime{tripId=1, stopId=stop1, arrivalTime='08:00:00', departureTime='08:10:00', stopSequence=10, pickupType=0, dropOffType=0, timepoint=1, shapeDistTraveled=10.5, fareUnitsTraveled=5.0}";
        assertEquals(expected, stopTime.toString());
    }

    @Test
    public void testEdgeCases() {
        stopTime.setShapeDistTraveled(0.0);
        assertEquals(0.0, stopTime.getShapeDistTraveled());

        stopTime.setFareUnitsTraveled(0.0);
        assertEquals(0.0, stopTime.getFareUnitsTraveled());

        stopTime.setShapeDistTraveled(-5.0);
        assertEquals(-5.0, stopTime.getShapeDistTraveled());

        stopTime.setFareUnitsTraveled(-3.0);
        assertEquals(-3.0, stopTime.getFareUnitsTraveled());
    }

    @Test
    public void testNullFields() {
        stopTime.setStopId(null);
        assertNull(stopTime.getStopId());

        stopTime.setStopHeadSign(null);
        assertNull(stopTime.getStopHeadSign());

        stopTime.setArrivalTime(null);
        assertNull(stopTime.getArrivalTime());

        stopTime.setDepartureTime(null);
        assertNull(stopTime.getDepartureTime());
    }

    @Test
    public void testInvalidTimes() {
        // Check if an invalid time format causes issues
        stopTime.setArrivalTime("25:00:00");
        assertEquals("25:00:00", stopTime.getArrivalTime());

        stopTime.setDepartureTime("99:99:99");
        assertEquals("99:99:99", stopTime.getDepartureTime());
    }
}
