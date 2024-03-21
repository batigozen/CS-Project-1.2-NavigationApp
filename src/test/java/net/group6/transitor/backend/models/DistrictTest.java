package test.java.net.group6.transitor.backend.utils;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import net.group6.transitor.backend.models.District;

class DistrictTest {
    @Test
    void testGetDistrictNumber() {
        String districtNumber = "1";
        String districtName = "District 1";
        int[] postalCodes = { 1000, 1001, 1002 };
        District district = new District(districtNumber, districtName, postalCodes);
        assertEquals(districtNumber, district.getDistrictNumber());
    }

    @Test
    void testGetDistrictName() {
        String districtNumber = "1";
        String districtName = "District 1";
        int[] postalCodes = { 1000, 1001, 1002 };
        District district = new District(districtNumber, districtName, postalCodes);
        assertEquals(districtName, district.getDistrictName());
    }

    @Test
    void testGetPostalCodes() {
        String districtNumber = "1";
        String districtName = "District 1";
        int[] postalCodes = { 1000, 1001, 1002 };
        District district = new District(districtNumber, districtName, postalCodes);
        assertArrayEquals(postalCodes, district.getPostalCodes());
    }
}