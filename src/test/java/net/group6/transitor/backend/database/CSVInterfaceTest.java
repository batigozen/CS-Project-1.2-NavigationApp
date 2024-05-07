package net.group6.transitor.backend.database;

import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import static org.mockito.Mockito.*;
import java.io.BufferedReader;
import java.io.StringReader;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CSVInterfaceTest {
    // @Test
    // void testReadPostcodes() throws Exception {
    // // Mock BufferedReader to simulate file reading
    // BufferedReader reader = mock(BufferedReader.class);
    // when(reader.readLine())
    // .thenReturn("75001,48.8625637,2.336443362")
    // .thenReturn(null);

    // // Stubbing new FileReader to return the mocked BufferedReader
    // CSVInterface spyInterface = spy(CSVInterface.class);
    // doReturn(reader).when(spyInterface).openAndReadCSV(anyString());

    // List<PostCode> result = spyInterface.readPostcodes("fakepath");
    // assertEquals(1, result.size());
    // assertEquals("75001", result.get(0).getCode());
    // assertEquals(75001, result.get(0).getNumber());
    // assertEquals(48.8625637, result.get(0).getCoordinate().getLatitude());
    // assertEquals(2.336443362, result.get(0).getCoordinate().getLongitude());
    // }

    // Repeat similar tests for other methods like readDistricts,
    // readDistrictNeighbourhoods, etc.
}