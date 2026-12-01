package com.examseating.exception;

/**
 * Thrown when attempting to register a hall ID or roll number that already exists.
 */
public class DuplicateRecordException extends Exception {
    public DuplicateRecordException(String message) {
        super(message);
    }
}
