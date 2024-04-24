package net.group6.transitor.backend.models;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

import net.group6.transitor.backend.models.postcode.Neighbourhood;

public class NeighbourhoodTest {
    @Test
    void testBinnenstad() {
        // Test data for Binnenstad neighbourhood
        String id = "00-Binnenstad";
        String name = "Binnenstad";
        String start = "6211 CH";
        String end = "6211 TG";
        int districtKey = 0;

        Neighbourhood binnenstad = new Neighbourhood(id, name, start, end, districtKey);

        assertEquals(id, binnenstad.getId());
        assertEquals(name, binnenstad.getName());
        assertEquals(start, binnenstad.getStart());
        assertEquals(end, binnenstad.getEnd());
        assertEquals(districtKey, binnenstad.getDistrictKey());
    }

    @Test
    void testJekerkwartier() {
        // Test data for Jekerkwartier neighbourhood
        String id = "00-Jekerkwartier";
        String name = "Jekerkwartier";
        String start = "6211 HG";
        String end = "6211 ME";
        int districtKey = 0;

        Neighbourhood jekerkwartier = new Neighbourhood(id, name, start, end, districtKey);

        assertEquals(id, jekerkwartier.getId());
        assertEquals(name, jekerkwartier.getName());
        assertEquals(start, jekerkwartier.getStart());
        assertEquals(end, jekerkwartier.getEnd());
        assertEquals(districtKey, jekerkwartier.getDistrictKey());
    }

    @Test
    void testEmptyValues() {
        Neighbourhood neighbourhood = new Neighbourhood("", "", "", "", 0); // all fields empty

        assertEquals("", neighbourhood.getId());
        assertEquals("", neighbourhood.getName());
        assertEquals("", neighbourhood.getStart());
        assertEquals("", neighbourhood.getEnd());
        assertEquals(0, neighbourhood.getDistrictKey());
    }

    @Test
    void testDistrictKeyBounds() {
        // Test upper and lower bounds for districtKey
        Neighbourhood lowerBound = new Neighbourhood("01-Lower", "Lower District", "6211 AA", "6211 BB",
                Integer.MIN_VALUE);
        Neighbourhood upperBound = new Neighbourhood("02-Upper", "Upper District", "6211 CC", "6211 DD",
                Integer.MAX_VALUE);

        assertEquals(Integer.MIN_VALUE, lowerBound.getDistrictKey());
        assertEquals(Integer.MAX_VALUE, upperBound.getDistrictKey());
    }

}
