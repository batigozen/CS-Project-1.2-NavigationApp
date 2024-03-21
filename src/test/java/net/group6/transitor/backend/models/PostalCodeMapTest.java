package test.java.net.group6.transitor.backend.utils;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import net.group6.transitor.backend.models.PostCode;
import net.group6.transitor.backend.models.PostalCodeMap;

class PostalCodeMapTest {
    private PostalCodeMap postalCodeMap;

    @BeforeEach
    void setUp() {
        postalCodeMap = new PostalCodeMap();
    }

    @Test
    void testAddPostCode() {
        PostCode postCode = new PostCode("12345", "City");
        postalCodeMap.addPostCode(postCode);
        assertTrue(postalCodeMap.containsPostCode("12345"));
        assertEquals(postCode, postalCodeMap.getPostCode("12345"));
    }

    @Test
    void testRemovePostCode() {
        PostCode postCode = new PostCode("12345", "City");
        postalCodeMap.addPostCode(postCode);
        postalCodeMap.removePostCode("12345");
        assertFalse(postalCodeMap.containsPostCode("12345"));
        assertNull(postalCodeMap.getPostCode("12345"));
    }

    @Test
    void testIsEmpty() {
        assertTrue(postalCodeMap.isEmpty());
        PostCode postCode = new PostCode("12345", "City");
        postalCodeMap.addPostCode(postCode);
        assertFalse(postalCodeMap.isEmpty());
    }

    @Test
    void testClear() {
        PostCode postCode = new PostCode("12345", "City");
        postalCodeMap.addPostCode(postCode);
        postalCodeMap.clear();
        assertTrue(postalCodeMap.isEmpty());
    }

    @Test
    void testGetPostCodes() {
        PostCode postCode1 = new PostCode("12345", "City1");
        PostCode postCode2 = new PostCode("67890", "City2");
        postalCodeMap.addPostCode(postCode1);
        postalCodeMap.addPostCode(postCode2);
        String[] expectedPostCodes = { "12345", "67890" };
        assertArrayEquals(expectedPostCodes, postalCodeMap.getPostCodes());
    }

    @Test
    void testGetPostCodeArray() {
        PostCode postCode1 = new PostCode("12345", "City1");
        PostCode postCode2 = new PostCode("67890", "City2");
        postalCodeMap.addPostCode(postCode1);
        postalCodeMap.addPostCode(postCode2);
        PostCode[] expectedPostCodeArray = { postCode1, postCode2 };
        assertArrayEquals(expectedPostCodeArray, postalCodeMap.getPostCodeArray());
    }

    @Test
    void testToString() {
        PostCode postCode1 = new PostCode("12345", "City1");
        PostCode postCode2 = new PostCode("67890", "City2");
        postalCodeMap.addPostCode(postCode1);
        postalCodeMap.addPostCode(postCode2);
        String expectedToString = postCode1.toString() + "\n" + postCode2.toString() + "\n";
        assertEquals(expectedToString, postalCodeMap.toString());
    }

    @Test
    void testEquals() {
        PostalCodeMap otherMap = new PostalCodeMap();
        PostCode postCode1 = new PostCode("12345", "City1");
        PostCode postCode2 = new PostCode("67890", "City2");
        postalCodeMap.addPostCode(postCode1);
        postalCodeMap.addPostCode(postCode2);
        otherMap.addPostCode(postCode1);
        otherMap.addPostCode(postCode2);
        assertTrue(postalCodeMap.equals(otherMap));
    }
}