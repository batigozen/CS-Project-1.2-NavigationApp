package net.group6.transitor.backend.errors;

/**
 * ServiceDownException
 * 
 * A class that contains the exception for when the rate limit is exceeded
 */
public class ServiceDownException extends Exception {
    public ServiceDownException(String message) {
        super(message);
    }
}
