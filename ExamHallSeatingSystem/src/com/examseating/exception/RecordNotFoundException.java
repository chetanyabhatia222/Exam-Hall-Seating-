package com.examseating.exception;

/**
 * Thrown when a requested student or hall record cannot be found.
 */
public class RecordNotFoundException extends Exception {
    public RecordNotFoundException(String message) {
        super(message);
    }
}
