package com.thameem.student.exception;

/**
 * Thrown when a requested entity does not exist in the database.
 */
public class StudentNotFoundException extends RuntimeException {
    public StudentNotFoundException(String message) {
        super(message);
    }
    public StudentNotFoundException(int id) {
        super("Student not found with id: " + id);
    }
}
