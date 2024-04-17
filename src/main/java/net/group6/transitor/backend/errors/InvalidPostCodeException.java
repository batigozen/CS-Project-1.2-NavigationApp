package net.group6.transitor.backend.errors;

/**
 * InvalidPostCodeException
 * 
 * InvalidPostCodeException is an exception that is thrown when a postcode is
 * not valid.
 */
public class InvalidPostCodeException extends Exception {
    public InvalidPostCodeException(String message) {
        super(message);
    }
}
