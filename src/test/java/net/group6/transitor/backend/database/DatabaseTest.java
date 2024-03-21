package net.group6.transitor.backend.database;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import net.group6.transitor.backend.models.Coordinate;
import net.group6.transitor.backend.models.PostCode;
import net.group6.transitor.backend.models.PostalCodeMap;

class DatabaseTest {
    private Database database;

    @BeforeEach
    void setUp() {
        database = new Database();
    }

    @Test
    void testLoad() {
        PostalCodeMap postalCodeMap = database.load();
        assertNotNull(postalCodeMap);
        assertEquals(3, postalCodeMap.size()); // Update the expected size based on your dataset
    }

    @Test
    void testGetPostalCodeMap() {
        PostalCodeMap postalCodeMap = database.getPostalCodeMap();
        assertNotNull(postalCodeMap);
        assertEquals(3, postalCodeMap.size()); // Update the expected size based on your dataset
    }

    @Test
    void testCoordinates() {
        PostalCodeMap postalCodeMap = database.getPostalCodeMap();
        assertNotNull(postalCodeMap);

        PostCode postCode = postalCodeMap.get("12345"); // Replace "12345" with an actual zip code from your dataset
        assertNotNull(postCode);

        Coordinate coordinate = postCode.getCoordinate();
        assertNotNull(coordinate);

        assertEquals(52.379189, coordinate.getLatitude(), 0.0001);
        assertEquals(4.899431, coordinate.getLongitude(), 0.0001);
    }
}