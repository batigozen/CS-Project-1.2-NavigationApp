package net.group6.transitor.utils;

import java.util.Arrays;
import java.util.Optional;
import java.util.regex.Pattern;
import net.group6.transitor.backend.models.bus.*;

public class DataParser {

    public static <T> T parseGeneral(String[] row, Class<T> type) {
        if (type.equals(Agency.class)) {
            return type.cast(parseAgency(row));
        } else if (type.equals(BusRoute.class)) {
            return type.cast(parseBusRoute(row));
        } else if (type.equals(Shape.class)) {
            return type.cast(parseShape(row));
        } else if (type.equals(Stop.class)) {
            return type.cast(parseStop(row));
        } else if (type.equals(StopTime.class)) {
            return type.cast(parseStopTime(row));
        } else if (type.equals(Transfer.class)) {
            return type.cast(parseTransfer(row));
        } else if (type.equals(Trip.class)) {
            return type.cast(parseTrip(row));
        } else {
            throw new IllegalArgumentException("Invalid object type: " + type.getSimpleName());
        }
    }

    // Each parsing function now handles the full set of attributes for its
    // respective class
    private static Agency parseAgency(String[] row) {
        assert row.length == Agency.class.getDeclaredFields().length
                : String.format("Expected %d elements in the row for Stop parsing but got %d: %s",
                        Agency.class.getDeclaredFields().length, row.length, Arrays.deepToString(row));

        return new Agency(row[0], row[1], row[2], row[3], row[4]);
    }

    private static BusRoute parseBusRoute(String[] row) {
        assert row.length >= BusRoute.class.getDeclaredFields().length
                : String.format("Expected %d elements in the row for Stop parsing but got %d: %s",
                        BusRoute.class.getDeclaredFields().length, row.length, Arrays.deepToString(row));

        return new BusRoute(
                parseIntegerSafely(row[0]), row[1], row[2], row[3],
                row[4], parseIntegerSafely(row[5]), row[6], row[7], row[8]);
    }

    private static Shape parseShape(String[] row) {
        assert row.length == Shape.class.getDeclaredFields().length
                : String.format("Expected %d elements in the row for Stop parsing but got %d: %s",
                        Shape.class.getDeclaredFields().length, row.length, Arrays.deepToString(row));

        return new Shape(
                parseIntegerSafely(row[0]), parseIntegerSafely(row[1]),
                Double.parseDouble(row[2]), Double.parseDouble(row[3]), Double.parseDouble(row[4]));
    }

    private static Stop parseStop(String[] row) {
        assert row.length == Stop.class.getDeclaredFields().length
                : String.format("Expected %d elements in the row for Stop parsing but got %d: %s",
                        Stop.class.getDeclaredFields().length, row.length, Arrays.toString(row));

        String stopId = row[0];
        Integer stopCode = parseIntegerSafely(row[1]);
        String stopName = row[2];
        double stopLat = parseDoubleSafely(row[3]);
        double stopLon = parseDoubleSafely(row[4]);
        Integer locationType = parseIntegerSafely(row[5]);
        String parentStation = row[6];
        String stopTimezone = row[7];
        Integer wheelchairBoarding = parseIntegerSafely(row[8]);
        String platformCode = row[9];
        String zoneId = row[10];

        return new Stop(stopId, stopCode, stopName, stopLat, stopLon, locationType,
                parentStation, stopTimezone, wheelchairBoarding, platformCode, zoneId);
    }

    private static StopTime parseStopTime(String[] row) {
        assert row.length == StopTime.class.getDeclaredFields().length
                : String.format("Expected %d elements in the row for Stop parsing but got %d: %s",
                        StopTime.class.getDeclaredFields().length, row.length, Arrays.deepToString(row));

        return new StopTime(
                parseIntegerSafely(row[0]), // tripId
                parseIntegerSafely(row[1]), // stopSequence
                row[2], // stopId
                row[3], // stopHeadSign
                row[4], // arrivalTime
                row[5], // departureTime
                parseIntegerSafely(row[6]), // pickupType
                parseIntegerSafely(row[7]), // dropOffType
                parseIntegerSafely(row[8]), // timepoint
                parseDoubleSafely(row[9]), // shapeDistTraveled
                parseDoubleSafely(row[10]) // fareUnitsTraveled
        );
    }

    private static Transfer parseTransfer(String[] row) {
        assert row.length == Transfer.class.getDeclaredFields().length
                : String.format("Expected %d elements in the row for Stop parsing but got %d: %s",
                        Transfer.class.getDeclaredFields().length, row.length, Arrays.deepToString(row));

        String fromStopId = row[0];
        String toStopId = row[1];
        Integer fromRouteId = parseIntegerSafely(row[2]);
        Integer toRouteId = parseIntegerSafely(row[3]);
        Integer fromTripId = parseIntegerSafely(row[4]);
        Integer toTripId = parseIntegerSafely(row[5]);
        Integer transferType = parseIntegerSafely(row[6]);

        return new Transfer(fromStopId, toStopId, fromRouteId, toRouteId, fromTripId, toTripId, transferType);
    }

    private static Trip parseTrip(String[] row) {
        assert row.length >= Trip.class.getDeclaredFields().length
                : String.format("Expected %d elements in the row for Stop parsing but got %d: %s",
                        Trip.class.getDeclaredFields().length, row.length, Arrays.deepToString(row));

        Integer routeId = parseIntegerSafely(row[0]);
        Integer serviceId = parseIntegerSafely(row[1]);
        Integer tripId = parseIntegerSafely(row[2]);
        String realtimeTripId = row[3];
        String tripHeadsign = row[4];
        String tripShortName = row[5];
        String tripLongName = row[6];
        Integer directionId = parseIntegerSafely(row[7]);
        String blockId = row[8];
        Integer shapeId = parseIntegerSafely(row[9]);
        Integer wheelchairAccessible = parseIntegerSafely(row[10]);
        Integer bikesAllowed = parseIntegerSafely(row[11]);

        return new Trip(routeId, serviceId, tripId, realtimeTripId, tripHeadsign,
                tripShortName, tripLongName, directionId, blockId, shapeId,
                wheelchairAccessible, bikesAllowed);
    }

    /**
     * Safely parse a string to an integer.
     * Handles null and non-numeric input by returning a default value.
     *
     * @param str The string to parse.
     * @return The parsed integer, or null if the string is null or not a
     *         valid
     *         integer.
     */
    public static Integer parseIntegerSafely(String str) {
        return Optional.ofNullable(str)
                .filter(s -> Pattern.matches("\\d+", s))
                .map(Integer::parseInt)
                .orElse(null);
    }

    /**
     * Safely parse a string to a double.
     * Handles null and non-numeric input by returning a default value.
     *
     * @param str The string to parse.
     * @return The parsed double, or Double.NaN if the string is null or not a valid
     *         double.
     */
    private static double parseDoubleSafely(String str) {
        try {
            return Optional.ofNullable(str)
                    .map(Double::parseDouble)
                    .orElse(Double.NaN);
        } catch (NumberFormatException e) {
            return Double.NaN;
        }
    }
}
