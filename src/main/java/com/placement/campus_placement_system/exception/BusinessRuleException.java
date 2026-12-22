package com.placement.campus_placement_system.exception;

/**
 * Thrown when a business rule validation fails (maps to HTTP 400 Bad Request).
 */
public class BusinessRuleException extends RuntimeException {

    public BusinessRuleException(String message) {
        super(message);
    }
}
