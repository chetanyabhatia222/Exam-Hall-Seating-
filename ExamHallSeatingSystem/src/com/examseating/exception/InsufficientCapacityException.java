package com.examseating.exception;

/**
 * Thrown when total registered students exceed available hall capacity.
 */
public class InsufficientCapacityException extends Exception {
    public InsufficientCapacityException(String message) {
        super(message);
    }
}
