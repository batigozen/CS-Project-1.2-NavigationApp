package net.group6.transitor.backend.errors;

/**
 * RateLimitExcededException
 * 
 * A class that contains the exception for when the rate limit is exceeded
 */
public class RateLimitExcededException extends Exception {
    public RateLimitExcededException(String message) {
        super(message);
    }
}
