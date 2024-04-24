package net.group6.transitor.backend.models;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

import net.group6.transitor.backend.models.postcode.PostCode;
import net.group6.transitor.backend.models.routing.Coordinate;

class PostalCodeMapTest {

    @Test
    void testAddPostCode() {
        Coordinate coordinate = new Coordinate(52.379189, 4.899431);
        PostCode postCode = new PostCode("1234AB", 1234, coordinate);
        PostalCodeMap postalCodeMap = new PostalCodeMap();

        postalCodeMap.addPostCode(postCode);

        assertTrue(postalCodeMap.containsPostCode("1234AB"));
    }

    @Test
    void testGetPostCode() {
        Coordinate coordinate = new Coordinate(52.379189, 4.899431);
        PostCode postCode = new PostCode("1234AB", 1234, coordinate);
        PostalCodeMap postalCodeMap = new PostalCodeMap();
        postalCodeMap.addPostCode(postCode);

        assertEquals(postCode, postalCodeMap.getPostCode("1234AB"));
    }

    @Test
    void testContainsPostCode() {
        Coordinate coordinate = new Coordinate(52.379189, 4.899431);
        PostCode postCode = new PostCode("1234AB", 1234, coordinate);
        PostalCodeMap postalCodeMap = new PostalCodeMap();
        postalCodeMap.addPostCode(postCode);

        assertTrue(postalCodeMap.containsPostCode("1234AB"));
    }

    @Test
    void testRemovePostCode() {
        Coordinate coordinate = new Coordinate(52.379189, 4.899431);
        PostCode postCode = new PostCode("1234AB", 1234, coordinate);
        PostalCodeMap postalCodeMap = new PostalCodeMap();
        postalCodeMap.addPostCode(postCode);

        postalCodeMap.removePostCode("1234AB");

        assertFalse(postalCodeMap.containsPostCode("1234AB"));
    }

    @Test
    void testIsEmpty() {
        PostalCodeMap postalCodeMap = new PostalCodeMap();

        assertTrue(postalCodeMap.isEmpty()); // Test when empty

        Coordinate coordinate = new Coordinate(52.379189, 4.899431);
        PostCode postCode = new PostCode("1234AB", 1234, coordinate);
        postalCodeMap.addPostCode(postCode);

        assertFalse(postalCodeMap.isEmpty()); // Test when not empty
    }

    @Test
    void testGetPostCodes() {
        Coordinate coordinate = new Coordinate(52.379189, 4.899431);
        PostCode postCode1 = new PostCode("1234AB", 1234, coordinate);
        PostCode postCode2 = new PostCode("5678CD", 5678, coordinate);

        PostalCodeMap postalCodeMap = new PostalCodeMap();
        postalCodeMap.addPostCode(postCode1);
        postalCodeMap.addPostCode(postCode2);

        Set<String> expectedPostCodes = Set.of("1234AB", "5678CD");
        assertEquals(expectedPostCodes, Set.of(postalCodeMap.getPostCodes())); // Using Set to compare unordered results
    }

    @Test
    void testGetPostCodeArray() {
        Coordinate coordinate = new Coordinate(52.379189, 4.899431);
        PostCode postCode1 = new PostCode("1234AB", 1234, coordinate);
        PostCode postCode2 = new PostCode("5678CD", 5678, coordinate);

        PostalCodeMap postalCodeMap = new PostalCodeMap();
        postalCodeMap.addPostCode(postCode1);
        postalCodeMap.addPostCode(postCode2);

        PostCode[] expectedPostCodes = { postCode1, postCode2 };

        assertArrayEquals(expectedPostCodes, postalCodeMap.getPostCodeArray());
    }

    @Test
    void testToString() {
        Coordinate coordinate = new Coordinate(52.379189, 4.899431);
        PostCode postCode1 = new PostCode("1234AB", 1234, coordinate);
        PostCode postCode2 = new PostCode("5678CD", 5678, coordinate);

        PostalCodeMap postalCodeMap = new PostalCodeMap();
        postalCodeMap.addPostCode(postCode1);
        postalCodeMap.addPostCode(postCode2);

        String expectedToString = postCode1.toString() + "\n" + postCode2.toString() + "\n";

        assertEquals(expectedToString, postalCodeMap.toString());
    }

}
