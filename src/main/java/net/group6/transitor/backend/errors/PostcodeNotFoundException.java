package net.group6.transitor.backend.errors;

/**
 * PostcodeNotFoundException
 * 
 * PostcodeNotFoundException is an exception that is thrown when a postcode is
 * not found in the database or in the API.
 * It is different from `InvalidPostcodeException` because it is thrown when a
 * postcode is synthaxicaly correct, but it is not found.
 */
public class PostcodeNotFoundException extends Exception {
    public PostcodeNotFoundException(String message) {
        super(message);
    }
}