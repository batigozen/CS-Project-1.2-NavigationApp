package net.group6.transitor.utils;

import net.group6.transitor.backend.models.bus.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Method;

public class DataParserTest {

    @Test
    void testParseAgency() {
        String[] row = { "1", "Test Agency", "http://agency.test", "America/New_York", "123-456-7890" };
        Agency agency = DataParser.parseGeneral(row, Agency.class);

        assertNotNull(agency);
        assertEquals("1", agency.getAgencyId());
        assertEquals("Test Agency", agency.getAgencyName());
        assertEquals("http://agency.test", agency.getAgencyUrl());
        assertEquals("America/New_York", agency.getAgencyTimezone());
        assertEquals("123-456-7890", agency.getAgencyPhone());
    }

    @Test
    void testParseShape() {
        String[] row = { "1", "2", "3.0", "4.0", "5.0" };
        Shape shape = DataParser.parseGeneral(row, Shape.class);

        assertNotNull(shape);
        assertEquals(1, shape.getShapeId());
        assertEquals(2, shape.getShapePtSequence());
        assertEquals(3.0, shape.getShapePtLat());
        assertEquals(4.0, shape.getShapePtLon());
        assertEquals(5.0, shape.getShapeDistTraveled());
    }

    @Test
    void testParseStop() {
        String[] row = { "STOP1", "101", "Test Stop", "40.0", "-74.0", "0", "PARENT1", "America/New_York", "1",
                "Platform 1", "Zone1" };
        Stop stop = DataParser.parseGeneral(row, Stop.class);

        assertNotNull(stop);
        assertEquals("STOP1", stop.getStopId());
        assertEquals(101, stop.getStopCode());
        assertEquals("Test Stop", stop.getStopName());
        assertEquals(40.0, stop.getStopLat());
        assertEquals(-74.0, stop.getStopLon());
        assertEquals(0, stop.getLocationType());
        assertEquals("PARENT1", stop.getParentStation());
        assertEquals("America/New_York", stop.getStopTimezone());
        assertEquals(1, stop.getWheelchairBoarding());
        assertEquals("Platform 1", stop.getPlatformCode());
        assertEquals("Zone1", stop.getZoneId());
    }

    @Test
    void testParseStopTime() {
        String[] row = { "1", "2", "STOP1", "HeadSign", "08:00:00", "08:05:00", "1", "1", "1", "10.0", "15.0" };
        StopTime stopTime = DataParser.parseGeneral(row, StopTime.class);

        assertNotNull(stopTime);
        assertEquals(1, stopTime.getTripId());
        assertEquals(2, stopTime.getStopSequence());
        assertEquals("STOP1", stopTime.getStopId());
        assertEquals("HeadSign", stopTime.getStopHeadSign());
        assertEquals("08:00:00", stopTime.getArrivalTime());
        assertEquals("08:05:00", stopTime.getDepartureTime());
        assertEquals(1, stopTime.getPickupType());
        assertEquals(1, stopTime.getDropOffType());
        assertEquals(1, stopTime.getTimepoint());
        assertEquals(10.0, stopTime.getShapeDistTraveled());
        assertEquals(15.0, stopTime.getFareUnitsTraveled());
    }

    @Test
    void testParseTransfer() {
        String[] row = { "STOP1", "STOP2", "1", "2", "3", "4", "0" };
        Transfer transfer = DataParser.parseGeneral(row, Transfer.class);

        assertNotNull(transfer);
        assertEquals("STOP1", transfer.getFromStopId());
        assertEquals("STOP2", transfer.getToStopId());
        assertEquals(1, transfer.getFromRouteId());
        assertEquals(2, transfer.getToRouteId());
        assertEquals(3, transfer.getFromTripId());
        assertEquals(4, transfer.getToTripId());
        assertEquals(0, transfer.getTransferType());
    }

    @Test
    void testParseTrip() {
        String[] row = { "1", "2", "3", "RT1", "Headsign", "Short Name", "Long Name", "1", "Block1", "4", "1", "1" };
        Trip trip = DataParser.parseGeneral(row, Trip.class);

        assertNotNull(trip);
        assertEquals(1, trip.getRouteId());
        assertEquals(2, trip.getServiceId());
        assertEquals(3, trip.getTripId());
        assertEquals("RT1", trip.getRealtimeTripId());
        assertEquals("Headsign", trip.getTripHeadsign());
        assertEquals("Short Name", trip.getTripShortName());
        assertEquals("Long Name", trip.getTripLongName());
        assertEquals(1, trip.getDirectionId());
        assertEquals("Block1", trip.getBlockId());
        assertEquals(4, trip.getShapeId());
        assertEquals(1, trip.getWheelchairAccessible());
        assertEquals(1, trip.getBikesAllowed());
    }

    @Test
    void testParseGeneralInvalidType() {
        String[] row = { "1", "Test" };
        Exception exception = assertThrows(IllegalArgumentException.class, () -> {
            DataParser.parseGeneral(row, String.class);
        });

        String expectedMessage = "Invalid object type: String";
        String actualMessage = exception.getMessage();
        assertTrue(actualMessage.contains(expectedMessage));
    }

    @Test
    void testParseIntegerSafely() {
        assertEquals(Integer.valueOf(123), DataParser.parseIntegerSafely("123"));
        assertNull(DataParser.parseIntegerSafely("abc"));
        assertNull(DataParser.parseIntegerSafely(null));
    }

    @Test
    void testParseDoubleSafely() {
        try {
            Method method = DataParser.class.getDeclaredMethod("parseDoubleSafely", String.class);
            method.setAccessible(true);

            assertEquals(123.45, method.invoke(null, "123.45"));
            assertEquals(Double.NaN, method.invoke(null, "abc"));
            assertEquals(Double.NaN, method.invoke(null, (String) null));
        } catch (Exception e) {
            fail("Failed to access or invoke parseDoubleSafely method: " + e.getMessage());
        }
    }

    @Test
    void testParseAgencyEdgeCases() {
        assertThrows(AssertionError.class, () -> DataParser.parseGeneral(new String[] {}, Agency.class));
        assertThrows(AssertionError.class,
                () -> DataParser.parseGeneral(new String[] { "1", "Test Agency" }, Agency.class));
    }

    @Test
    void testParseBusRouteEdgeCases() {
        assertThrows(AssertionError.class, () -> DataParser.parseGeneral(new String[] {}, BusRoute.class));
        assertThrows(AssertionError.class,
                () -> DataParser.parseGeneral(new String[] { "1", "Test Route" }, BusRoute.class));
    }

}
