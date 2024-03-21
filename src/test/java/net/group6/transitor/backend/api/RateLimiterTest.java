package test.java.net.group6.transitor.backend.utils;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import net.group6.transitor.backend.api.RateLimiter;

class RateLimiterTest {
    private RateLimiter rateLimiter;

    @BeforeEach
    void setUp() {
        rateLimiter = new RateLimiter(100, 10);
    }

    @Test
    void testAllowRequest_EnoughTokens() {
        assertTrue(rateLimiter.allowRequest(50));
    }

    @Test
    void testAllowRequest_NotEnoughTokens() {
        assertFalse(rateLimiter.allowRequest(150));
    }
}