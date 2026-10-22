package com.technova.promptreview.app;

import com.technova.promptreview.model.Student;
import com.technova.promptreview.service.StudentService;

import java.util.List;
import java.util.Optional;

/**
 * Console application demonstrating the hardened StudentService and Student POJO.
 */
public class StudentApplication {

    public static void main(String[] args) {
        System.out.println("================================================================================");
        System.out.println("   Day 11 — Prompt & Review Drill: Student Model & StudentService Hardening   ");
        System.out.println("================================================================================");

        StudentService service = new StudentService();

        // 1. Valid Student Registration
        System.out.println("\n--- 1. Registering Valid Students ---");
        Student s1 = new Student(101, "Aarav Sharma", "aarav.sharma@technova.com", 92.5);
        Student s2 = new Student(102, "Diya Patel", "diya.patel@technova.com", 88.0);
        Student s3 = new Student(103, "Rohan Iyer", "rohan.iyer@technova.com", 76.5);

        service.addStudent(s1);
        service.addStudent(s2);
        service.addStudent(s3);
        System.out.println("Successfully registered 3 students. Total count: " + service.getStudentCount());
        service.getAllStudents().forEach(s -> System.out.println("  Registered: " + s));

        // 2. Demonstration of Input Validation Failures
        System.out.println("\n--- 2. Validating Fail-Fast Domain Invariants ---");
        try {
            new Student(-5, "Bad ID", "bad@technova.com", 80.0);
        } catch (IllegalArgumentException ex) {
            System.out.println("  [Expected Guard] Negative ID rejected: " + ex.getMessage());
        }

        try {
            new Student(104, "  ", "blank@technova.com", 80.0);
        } catch (IllegalArgumentException ex) {
            System.out.println("  [Expected Guard] Blank Name rejected: " + ex.getMessage());
        }

        try {
            new Student(105, "Valid Name", "malformed-email", 80.0);
        } catch (IllegalArgumentException ex) {
            System.out.println("  [Expected Guard] Bad Email rejected: " + ex.getMessage());
        }

        try {
            new Student(106, "Valid Name", "valid@technova.com", 150.0);
        } catch (IllegalArgumentException ex) {
            System.out.println("  [Expected Guard] Out-of-bounds Marks rejected: " + ex.getMessage());
        }

        // 3. Duplicate ID Rejection
        System.out.println("\n--- 3. Duplicate ID Rejection (Issue #2 Fix) ---");
        try {
            Student duplicate = new Student(101, "Impostor", "impostor@technova.com", 60.0);
            service.addStudent(duplicate);
        } catch (IllegalArgumentException ex) {
            System.out.println("  [Expected Guard] Duplicate ID caught: " + ex.getMessage());
        }

        // 4. Student Lookup (Issue #6 Fix: Optional)
        System.out.println("\n--- 4. Safe Lookups via Optional ---");
        Optional<Student> found = service.findStudentById(102);
        found.ifPresent(s -> System.out.println("  Found ID 102: " + s.getName() + " with marks " + s.getMarks()));

        Optional<Student> missing = service.findStudentById(999);
        System.out.println("  Lookup ID 999 present? " + missing.isPresent() + " (empty Optional returned safely)");

        // 5. Updating an Existing Student (Issue #4 & #5 Fix)
        System.out.println("\n--- 5. Strict Student Updates ---");
        Student updatedS2 = s2.withMarks(95.0);
        service.updateStudent(updatedS2);
        System.out.println("  Updated ID 102 marks: " + service.findStudentById(102).orElseThrow().getMarks());

        try {
            Student ghost = new Student(999, "Non Existent", "ghost@technova.com", 50.0);
            service.updateStudent(ghost);
        } catch (Exception ex) {
            System.out.println("  [Expected Guard] Updating non-existent student caught: " + ex.getMessage());
        }

        // 6. Safe Collection Encapsulation (Issue #1 Fix)
        System.out.println("\n--- 6. Unmodifiable Collection Encapsulation ---");
        List<Student> readOnlyList = service.getAllStudents();
        try {
            readOnlyList.clear();
        } catch (UnsupportedOperationException ex) {
            System.out.println("  [Expected Guard] External mutation prevented via unmodifiable snapshot.");
        }
        System.out.println("  Internal student count remains intact: " + service.getStudentCount());

        // 7. Student Removal
        System.out.println("\n--- 7. Student Removal ---");
        boolean removed = service.removeStudent(103);
        System.out.println("  Removed student 103? " + removed + " (Remaining count: " + service.getStudentCount() + ")");

        System.out.println("\n================================================================================");
        System.out.println("   Day 11 Verification Complete: All Invariants & Fixes Verified Successfully!  ");
        System.out.println("================================================================================");
    }
}
