package com.technova.promptreview.model;

import java.util.Objects;
import java.util.regex.Pattern;

/**
 * Production-grade immutable domain model representing a Student.
 * Implements strict fail-fast validation, clean encapsulation, and identity contracts.
 */
public final class Student {

    private static final Pattern EMAIL_PATTERN = Pattern.compile(
            "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$"
    );

    private final int studentId;
    private final String name;
    private final String email;
    private final double marks;

    /**
     * Canonical constructor enforcing strict domain boundary validation.
     *
     * @param studentId strictly positive integer (> 0)
     * @param name      non-null, non-blank student full name
     * @param email     valid RFC-compliant email address format
     * @param marks     academic score between 0.0 and 100.0 inclusive
     * @throws IllegalArgumentException if numeric or format invariants are violated
     * @throws NullPointerException     if name or email is null
     */
    public Student(int studentId, String name, String email, double marks) {
        if (studentId <= 0) {
            throw new IllegalArgumentException("Student ID must be strictly positive (> 0), received: " + studentId);
        }
        Objects.requireNonNull(name, "Student name cannot be null");
        if (name.trim().isEmpty()) {
            throw new IllegalArgumentException("Student name cannot be blank or whitespace-only");
        }
        Objects.requireNonNull(email, "Student email cannot be null");
        String trimmedEmail = email.trim();
        if (!EMAIL_PATTERN.matcher(trimmedEmail).matches()) {
            throw new IllegalArgumentException("Invalid email format for student: " + email);
        }
        if (Double.isNaN(marks) || marks < 0.0 || marks > 100.0) {
            throw new IllegalArgumentException("Marks must be between 0.0 and 100.0 inclusive, received: " + marks);
        }

        this.studentId = studentId;
        this.name = name.trim();
        this.email = trimmedEmail;
        this.marks = marks;
    }

    public int getStudentId() {
        return studentId;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public double getMarks() {
        return marks;
    }

    /**
     * Creates an updated copy of this Student with new marks, preserving immutability.
     *
     * @param newMarks new academic score (0.0 to 100.0)
     * @return a new Student instance with updated marks
     */
    public Student withMarks(double newMarks) {
        return new Student(this.studentId, this.name, this.email, newMarks);
    }

    /**
     * Masks the local part of the email to protect personal identifiable information (PII) in logs.
     */
    private String maskEmail(String rawEmail) {
        int atIndex = rawEmail.indexOf('@');
        if (atIndex <= 1) {
            return "***" + rawEmail.substring(Math.max(0, atIndex));
        }
        return rawEmail.charAt(0) + "***" + rawEmail.substring(atIndex);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Student student = (Student) o;
        return studentId == student.studentId;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(studentId);
    }

    @Override
    public String toString() {
        return String.format("Student[id=%d, name='%s', email='%s', marks=%.1f]",
                studentId, name, maskEmail(email), marks);
    }
}
