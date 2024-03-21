package net.group6.transitor.backend.errors;

public class RateLimitExcededException extends Exception {
    public RateLimitExcededException(String message) {
        super(message);
    }
}
