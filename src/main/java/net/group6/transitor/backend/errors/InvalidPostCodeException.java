package net.group6.transitor.backend.errors;

/**
 * InvalidPostCodeException
 * 
 * A class that contains the exception for when the rate limit is exceeded
 */
public class InvalidPostCodeException extends Exception {
    public InvalidPostCodeException(String message) {
        super(message);
    }
}
