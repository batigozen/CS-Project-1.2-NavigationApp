package test.java.net.group6.transitor.backend.utils;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

import java.io.IOException;
import java.net.URISyntaxException;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import net.group6.transitor.backend.api.API;
import net.group6.transitor.backend.api.PostCode;
import net.group6.transitor.backend.utils.Coordinate;

class APITest {

    @BeforeEach
    void setUp() {
        // Set up any necessary test data or mock objects
    }

    @Test
    void testGetPostCode() throws IOException, URISyntaxException {
        // Arrange
        String postcode = "6211LX";
        String response = "{\"latitude\": 50.8514, \"longitude\": 5.6896, \"postcode\": \"6211LX\"}";
        API api = spy(API.class);
        doReturn(response).when(api).sendPostRequest(anyString(), anyString());

        // Act
        PostCode result = api.getPostCode(postcode);

        // Assert
        assertEquals(postcode, result.getPostalCode());
        assertEquals(50.8514, result.getCoordinate().getLatitude());
        assertEquals(5.6896, result.getCoordinate().getLongitude());
    }

    @Test
    void testGetPostCode_IOException() throws IOException, URISyntaxException {
        // Arrange
        String postcode = "6211LX";
        API api = spy(API.class);
        doThrow(IOException.class).when(api).sendPostRequest(anyString(), anyString());

        // Act & Assert
        assertThrows(IOException.class, () -> api.getPostCode(postcode));
    }

    @Test
    void testGetPostCode_URISyntaxException() throws IOException, URISyntaxException {
        // Arrange
        String postcode = "6211LX";
        API api = spy(API.class);
        doThrow(URISyntaxException.class).when(api).sendPostRequest(anyString(), anyString());

        // Act & Assert
        assertThrows(URISyntaxException.class, () -> api.getPostCode(postcode));
    }

}