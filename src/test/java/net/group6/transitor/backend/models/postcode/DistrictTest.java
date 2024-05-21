package net.group6.transitor.backend.models.postcode;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
import net.group6.transitor.backend.models.postcode.District;

class DistrictTest {
    @Test
    void testDistrictInitialization() {
        // Data for District 00 Centrum
        int number00 = 0;
        String name00 = "Wijk 00 Centrum";
        int[] postalCodes00 = { 6211, 6214, 6221 };
        District district00 = new District(number00, name00, postalCodes00);

        // Data for District 01 Buitenwijk Zuidwest
        int number01 = 1;
        String name01 = "Wijk 01 Buitenwijk Zuidwest";
        int[] postalCodes01 = { 6212, 6213, 6215 };
        District district01 = new District(number01, name01, postalCodes01);

        // Data for District 02 Buitenwijk West
        int number02 = 2;
        String name02 = "Wijk 02 Buitenwijk West";
        int[] postalCodes02 = { 6214, 6215, 6216, 6217, 6218 };
        District district02 = new District(number02, name02, postalCodes02);

        // Data for District 03 Buitenwijk Noordwest
        int number03 = 3;
        String name03 = "Wijk 03 Buitenwijk Noordwest";
        int[] postalCodes03 = { 6211, 6217, 6218, 6219 };
        District district03 = new District(number03, name03, postalCodes03);

        // Data for District 04 Buitenwijk Oost
        int number04 = 4;
        String name04 = "Wijk 04 Buitenwijk Oost";
        int[] postalCodes04 = { 6221, 6222, 6224, 6225, 6226, 6227 };
        District district04 = new District(number04, name04, postalCodes04);

        // Data for District 05 Buitenwijk Noordoost
        int number05 = 5;
        String name05 = "Wijk 05 Buitenwijk Noordoost";
        int[] postalCodes05 = { 6222, 6223 };
        District district05 = new District(number05, name05, postalCodes05);

        // Data for District 06 Buitenwijk Zuidoost
        int number06 = 6;
        String name06 = "Wijk 06 Buitenwijk Zuidoost";
        int[] postalCodes06 = { 6227, 6228, 6229 };
        District district06 = new District(number06, name06, postalCodes06);

        // Test assertions
        assertEquals(number00, district00.getDistrictNumber());
        assertEquals(name00, district00.getDistrictName());
        assertArrayEquals(postalCodes00, district00.getPostalCodes());

        assertEquals(number01, district01.getDistrictNumber());
        assertEquals(name01, district01.getDistrictName());
        assertArrayEquals(postalCodes01, district01.getPostalCodes());

        assertEquals(number02, district02.getDistrictNumber());
        assertEquals(name02, district02.getDistrictName());
        assertArrayEquals(postalCodes02, district02.getPostalCodes());

        assertEquals(number03, district03.getDistrictNumber());
        assertEquals(name03, district03.getDistrictName());
        assertArrayEquals(postalCodes03, district03.getPostalCodes());

        assertEquals(number04, district04.getDistrictNumber());
        assertEquals(name04, district04.getDistrictName());
        assertArrayEquals(postalCodes04, district04.getPostalCodes());

        assertEquals(number05, district05.getDistrictNumber());
        assertEquals(name05, district05.getDistrictName());
        assertArrayEquals(postalCodes05, district05.getPostalCodes());

        assertEquals(number06, district06.getDistrictNumber());
        assertEquals(name06, district06.getDistrictName());
        assertArrayEquals(postalCodes06, district06.getPostalCodes());
    }

    @Test
    void testInvalidDistrictData() {
        // Test with negative district number
        int negativeNumber = -1;
        String name = "Invalid District";
        int[] postalCodes = { 1000, 1001, 1002 };
        District invalidDistrict = new District(negativeNumber, name, postalCodes);

        // Assert that the district number is still accessible despite being negative
        assertEquals(negativeNumber, invalidDistrict.getDistrictNumber());

        // Test with null district name
        String nullName = null;
        District nullNameDistrict = new District(1, nullName, postalCodes);

        // Assert that the district name is null
        assertNull(nullNameDistrict.getDistrictName());

        // Test with null postal codes array
        int[] nullPostalCodes = null;
        District nullPostalCodesDistrict = new District(1, "Null Postal Codes", nullPostalCodes);

        // Assert that the postal codes array is null
        assertNull(nullPostalCodesDistrict.getPostalCodes());
    }

}
