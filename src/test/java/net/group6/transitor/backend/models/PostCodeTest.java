package test.java.net.group6.transitor.backend.utils;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import net.group6.transitor.backend.models.PostCode;
import net.group6.transitor.backend.utils.Coordinate;

class PostCodeTest {
    private PostCode postCode;

    @BeforeEach
    void setUp() {
        Coordinate coordinate = new Coordinate(52.379189, 4.899431);
        postCode = new PostCode("12345", 12345, coordinate);
    }

    @Test
    void testGetPostalCode() {
        assertEquals("12345", postCode.getPostalCode());
    }

    @Test
    void testGetPostalCodeNumber() {
        assertEquals(12345, postCode.getPostalCodeNumber());
    }

    @Test
    void testGetCoordinate() {
        Coordinate expectedCoordinate = new Coordinate(52.379189, 4.899431);
        assertEquals(expectedCoordinate, postCode.getCoordinate());
    }

    @Test
    void testSetPostalCode() {
        postCode.setPostalCode("54321");
        assertEquals("54321", postCode.getPostalCode());
    }

    @Test
    void testSetPostalCodeNumber() {
        postCode.setPostalCodeNumber(54321);
        assertEquals(54321, postCode.getPostalCodeNumber());
    }

    @Test
    void testSetCoordinate() {
        Coordinate newCoordinate = new Coordinate(51.5074, -0.1278);
        postCode.setCoordinate(newCoordinate);
        assertEquals(newCoordinate, postCode.getCoordinate());
    }

    @Test
    void testToString() {
        String expectedString = "Postal Code: 12345 (4.899431, 52.379189)";
        assertEquals(expectedString, postCode.toString());
    }
}