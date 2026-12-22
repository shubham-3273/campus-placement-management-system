package com.placement.campus_placement_system.exception;

/**
 * Thrown when an authenticated student attempts to create a student profile
 * when one already exists for their account.
 */
public class StudentProfileAlreadyExistsException extends RuntimeException {

    public StudentProfileAlreadyExistsException(String message) {
        super(message);
    }
}
