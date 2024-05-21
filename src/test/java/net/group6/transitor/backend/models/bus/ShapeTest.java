package net.group6.transitor.backend.models.bus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class ShapeTest {
    private Shape shape;

    @BeforeEach
    public void setUp() {
        shape = new Shape(1, 1, 50.8503, 4.3517, 100.0);
    }

    @Test
    public void testConstructorInitialization() {
        assertEquals(1, shape.getShapeId());
        assertEquals(1, shape.getShapePtSequence());
        assertEquals(50.8503, shape.getShapePtLat());
        assertEquals(4.3517, shape.getShapePtLon());
        assertEquals(100.0, shape.getShapeDistTraveled());
    }

    @Test
    public void testShapeId() {
        assertEquals(1, shape.getShapeId());
        shape.setShapeId(2);
        assertEquals(2, shape.getShapeId());
        // Edge case: setting null 
        shape.setShapeId(null);
        assertNull(shape.getShapeId());
    }

    @Test
    public void testShapePtSequence() {
        assertEquals(1, shape.getShapePtSequence());
        shape.setShapePtSequence(2);
        assertEquals(2, shape.getShapePtSequence());
        // Edge case: setting null (if changed to Integer)
        shape.setShapePtSequence(null);
        assertNull(shape.getShapePtSequence());
    }

    @Test
    public void testShapePtLat() {
        assertEquals(50.8503, shape.getShapePtLat());
        shape.setShapePtLat(51.5074);
        assertEquals(51.5074, shape.getShapePtLat());
    }

    @Test
    public void testShapePtLon() {
        assertEquals(4.3517, shape.getShapePtLon());
        shape.setShapePtLon(-0.1278);
        assertEquals(-0.1278, shape.getShapePtLon());
    }

    @Test
    public void testShapeDistTraveled() {
        assertEquals(100.0, shape.getShapeDistTraveled());
        shape.setShapeDistTraveled(200.0);
        assertEquals(200.0, shape.getShapeDistTraveled());
    }

    @Test
    public void testToString() {
        String expected = "Shape{shapeId=1, shapePtSequence=1, shapePtLat=50.8503, shapePtLon=4.3517, shapeDistTraveled=100.0}";
        assertEquals(expected, shape.toString());
    }

    // Edge Cases
    @Test
    public void testInvalidLatLon() {
        // Invalid latitude
        assertThrows(IllegalArgumentException.class, () -> {
            shape.setShapePtLat(-91.0);
        });
        assertThrows(IllegalArgumentException.class, () -> {
            shape.setShapePtLat(91.0);
        });

        // Invalid longitude
        assertThrows(IllegalArgumentException.class, () -> {
            shape.setShapePtLon(-181.0);
        });
        assertThrows(IllegalArgumentException.class, () -> {
            shape.setShapePtLon(181.0);
        });
    }
}
