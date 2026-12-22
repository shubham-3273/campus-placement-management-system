package com.placement.campus_placement_system.exception;

/**
 * Thrown when an operation conflicts with existing state (maps to HTTP 409 Conflict).
 */
public class ConflictException extends RuntimeException {

    public ConflictException(String message) {
        super(message);
    }
}
