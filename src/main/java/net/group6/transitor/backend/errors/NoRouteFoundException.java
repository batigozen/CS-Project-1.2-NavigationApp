package net.group6.transitor.backend.errors;

/**
 * NoRouteFoundException
 * 
 * A class that contains the exception for when no route is found by the
 * ActualCalculator
 */
public class NoRouteFoundException extends Exception {
    public NoRouteFoundException(String message) {
        super(message);
    }
}