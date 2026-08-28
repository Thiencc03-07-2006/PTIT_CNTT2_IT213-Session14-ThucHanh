package com.rikkei.th.exception;

/**
 * Thrown when incoming request data fails business validation rules.
 */
public class ValidationException extends RuntimeException {

    public ValidationException(String message) {
        super(message);
    }
}
