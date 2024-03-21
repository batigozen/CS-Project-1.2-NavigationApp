package test.java.net.group6.transitor.backend.utils;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import net.group6.transitor.backend.database.PointValues;
import net.group6.transitor.backend.database.PostCode;
import net.group6.transitor.backend.utils.Coordinate;
import net.group6.transitor.backend.utils.Point;

class PointValuesTest {

    private PointValues pointValues;
    private List<PostCode> codes;

    @BeforeEach
    void setUp() {
        codes = new ArrayList<>();
        codes.add(new PostCode("12345", new Coordinate(52.379189, 4.899431)));
        codes.add(new PostCode("67890", new Coordinate(51.5074, -0.1278)));
        // Add more test data if needed

        pointValues = new PointValues(codes);
    }

    @Test
    void testGetPoint() {
        PostCode postalCode = codes.get(0);
        Point expectedPoint = Point.of(0, 0); // Update with the expected point coordinates
        Point actualPoint = PointValues.getPoint(postalCode);
        assertEquals(expectedPoint, actualPoint);
    }

}