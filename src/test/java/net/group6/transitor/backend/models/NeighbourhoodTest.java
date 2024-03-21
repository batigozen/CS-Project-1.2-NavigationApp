package test.java.net.group6.transitor.backend.utils;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import net.group6.transitor.backend.models.Neighbourhood;
import net.group6.transitor.backend.models.PostCode;

class NeighbourhoodTest {
    @Test
    void testGetId() {
        int expectedId = 1;
        String name = "Neighbourhood 1";
        PostCode start = new PostCode("1000");
        PostCode end = new PostCode("2000");
        Neighbourhood neighbourhood = new Neighbourhood(expectedId, name, start, end);
        int actualId = neighbourhood.getId();
        assertEquals(expectedId, actualId);
    }

    @Test
    void testGetName() {
        int id = 1;
        String expectedName = "Neighbourhood 1";
        PostCode start = new PostCode("1000");
        PostCode end = new PostCode("2000");
        Neighbourhood neighbourhood = new Neighbourhood(id, expectedName, start, end);
        String actualName = neighbourhood.getName();
        assertEquals(expectedName, actualName);
    }

    @Test
    void testGetStart() {
        int id = 1;
        String name = "Neighbourhood 1";
        PostCode expectedStart = new PostCode("1000");
        PostCode end = new PostCode("2000");
        Neighbourhood neighbourhood = new Neighbourhood(id, name, expectedStart, end);
        PostCode actualStart = neighbourhood.getStart();
        assertEquals(expectedStart, actualStart);
    }

    @Test
    void testGetEnd() {
        int id = 1;
        String name = "Neighbourhood 1";
        PostCode start = new PostCode("1000");
        PostCode expectedEnd = new PostCode("2000");
        Neighbourhood neighbourhood = new Neighbourhood(id, name, start, expectedEnd);
        PostCode actualEnd = neighbourhood.getEnd();
        assertEquals(expectedEnd, actualEnd);
    }
}