package com.placement.campus_placement_system.exception;

/**
 * Thrown when attempting to assign a roll number that is already associated with another student.
 */
public class DuplicateRollNumberException extends RuntimeException {

    public DuplicateRollNumberException(String message) {
        super(message);
    }
}
