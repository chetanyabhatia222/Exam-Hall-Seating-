package com.examseating.exception;

/**
 * Thrown when user enters invalid values such as negative numbers or bad capacity.
 */
public class InvalidInputException extends Exception {
    public InvalidInputException(String message) {
        super(message);
    }
}
