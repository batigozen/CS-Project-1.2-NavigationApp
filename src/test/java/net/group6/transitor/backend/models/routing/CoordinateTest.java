package net.group6.transitor.backend.models.routing;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.Test;
import net.group6.transitor.backend.models.routing.Coordinate;

class CoordinateTest {
    @Test
    void testGetLongitude() {

        Coordinate coord1 = new Coordinate(52.379189, 4.899431); // Amsterdam
        Coordinate coord2 = new Coordinate(50.8552328455939, 5.69223719348659); // 6211AL
        Coordinate coord3 = new Coordinate(50.848480789855, 5.70215864057971); // 6221BL
        Coordinate coord4 = new Coordinate(50.8256207, 5.73442435); // 6228XV

        assertEquals(4.899431, coord1.getLongitude());
        assertEquals(5.69223719348659, coord2.getLongitude());
        assertEquals(5.70215864057971, coord3.getLongitude());
        assertEquals(5.73442435, coord4.getLongitude());
    }

    @Test
    void testGetLatitude() {

        Coordinate coord1 = new Coordinate(52.379189, 4.899431); // Amsterdam
        Coordinate coord2 = new Coordinate(50.8552328455939, 5.69223719348659); // 6211AL
        Coordinate coord3 = new Coordinate(50.848480789855, 5.70215864057971); // 6221BL
        Coordinate coord4 = new Coordinate(50.8256207, 5.73442435); // 6228XV

        assertEquals(52.379189, coord1.getLatitude());
        assertEquals(50.8552328455939, coord2.getLatitude());
        assertEquals(50.848480789855, coord3.getLatitude());
        assertEquals(50.8256207, coord4.getLatitude());
    }

    // Edge case: Test with extreme values
    @Test
    void testExtremeValues() {
        Coordinate coord1 = new Coordinate(90.0, 180.0); // maximum valid values
        Coordinate coord2 = new Coordinate(-90.0, -180.0); // minimum valid values

        assertEquals(90.0, coord1.getLatitude());
        assertEquals(180.0, coord1.getLongitude());

        assertEquals(-90.0, coord2.getLatitude());
        assertEquals(-180.0, coord2.getLongitude());
    }
}
