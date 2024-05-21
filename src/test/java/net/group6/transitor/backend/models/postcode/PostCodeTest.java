package net.group6.transitor.backend.models.postcode;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
import net.group6.transitor.backend.models.postcode.PostCode;
import net.group6.transitor.backend.models.routing.Coordinate;

class PostCodeTest {

    @Test
    void testGettersAndSetters() {
        Coordinate coordinate = new Coordinate(52.379189, 4.899431);
        PostCode postCode = new PostCode("1234AB", 1234, coordinate);

        assertEquals("1234AB", postCode.getPostalCode());
        assertEquals(1234, postCode.getPostalCodeNumber());
        assertEquals(coordinate, postCode.getCoordinate());

        Coordinate newCoordinate = new Coordinate(50.8552328455939, 5.69223719348659);
        postCode.setCoordinate(newCoordinate);

        assertEquals(newCoordinate, postCode.getCoordinate());

        postCode.setPostalCode("5678CD");
        postCode.setPostalCodeNumber(5678);

        assertEquals("5678CD", postCode.getPostalCode());
        assertEquals(5678, postCode.getPostalCodeNumber());
    }

    @Test
    void testGetDataArray() {
        Coordinate coordinate = new Coordinate(52.379189, 4.899431);
        PostCode postCode = new PostCode("1234AB", 1234, coordinate);

        String[] expectedArray = { "1234AB", "52.379189", "4.899431" };
        assertArrayEquals(expectedArray, postCode.getDataArray());
    }

    @Test
    void testToString() {
        Coordinate coordinate = new Coordinate(52.379189, 4.899431);
        PostCode postCode = new PostCode("1234AB", 1234, coordinate);

        String expectedString = "Postal Code: 1234AB (4.899431, 52.379189)";
        assertEquals(expectedString, postCode.toString());
    }
}
