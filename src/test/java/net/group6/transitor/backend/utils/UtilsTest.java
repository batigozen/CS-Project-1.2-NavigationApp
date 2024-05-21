package net.group6.transitor.backend.utils;

import net.group6.transitor.utils.*;
import net.group6.transitor.utils.Utils;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class UtilsTest {
    @Test
    public void testGetPostalCodeNumber() {
        assertEquals(6200, Utils.getPostalCodeNumber("6200AB"));
        assertEquals(6299, Utils.getPostalCodeNumber("6299ZZ"));
        assertThrows(NumberFormatException.class, () -> Utils.getPostalCodeNumber("AB6200"));
    }
}
