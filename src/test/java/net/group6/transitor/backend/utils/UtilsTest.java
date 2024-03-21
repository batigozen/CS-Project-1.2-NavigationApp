package net.group6.transitor.backend.utils;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

class UtilsTest {
    @Test
    void getPostalCodeNumber() {
        assertEquals(1234, Utils.getPostalCodeNumber("1234AB"));
    }
}