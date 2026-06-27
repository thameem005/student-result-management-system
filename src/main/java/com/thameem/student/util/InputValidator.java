package com.thameem.student.util;

import com.thameem.student.exception.ValidationException;

/**
 * Static validation utility class.
 * Demonstrates input validation before hitting the database.
 */
public class InputValidator {

    private InputValidator() {} // utility class — no instantiation

    public static void validateName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new ValidationException("Name cannot be empty");
        }
        if (name.trim().length() < 2 || name.trim().length() > 100) {
            throw new ValidationException("Name must be between 2 and 100 characters");
        }
        if (!name.matches("[a-zA-Z .'-]+")) {
            throw new ValidationException("Name can only contain letters, spaces, dots, apostrophes, and hyphens");
        }
    }

    public static void validateEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            throw new ValidationException("Email cannot be empty");
        }
        if (!email.matches("^[\\w._%+\\-]+@[\\w.\\-]+\\.[a-zA-Z]{2,}$")) {
            throw new ValidationException("Invalid email format: " + email);
        }
    }

    public static void validateRollNumber(String roll) {
        if (roll == null || roll.trim().isEmpty()) {
            throw new ValidationException("Roll number cannot be empty");
        }
        if (!roll.matches("[A-Za-z0-9/\\-]+")) {
            throw new ValidationException("Roll number contains invalid characters");
        }
    }

    public static void validateSemester(int semester) {
        if (semester < 1 || semester > 8) {
            throw new ValidationException("Semester must be between 1 and 8, got: " + semester);
        }
    }

    public static void validateMarks(int marks, int maxMarks) {
        if (maxMarks <= 0) {
            throw new ValidationException("Max marks must be greater than 0");
        }
        if (marks < 0) {
            throw new ValidationException("Marks obtained cannot be negative");
        }
        if (marks > maxMarks) {
            throw new ValidationException("Marks obtained (" + marks + ") cannot exceed max marks (" + maxMarks + ")");
        }
    }

    public static void validateCredits(int credits) {
        if (credits < 1 || credits > 6) {
            throw new ValidationException("Credits must be between 1 and 6");
        }
    }

    public static void validateNotEmpty(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new ValidationException(fieldName + " cannot be empty");
        }
    }

    public static void validatePositiveId(int id, String entityName) {
        if (id <= 0) {
            throw new ValidationException(entityName + " ID must be a positive number, got: " + id);
        }
    }
}
