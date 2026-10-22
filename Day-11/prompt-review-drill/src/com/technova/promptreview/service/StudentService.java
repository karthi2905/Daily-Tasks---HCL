package com.technova.promptreview.service;

import com.technova.promptreview.model.Student;

import java.util.*;

/**
 * Service managing student registration, lookups, updates, and removals.
 * Hardened following a formal 6-issue code review drill.
 */
public class StudentService {

    private final Map<Integer, Student> studentRepository;

    public StudentService() {
        this.studentRepository = new HashMap<>();
    }

    /**
     * Registers a new student.
     * Rejects null arguments and duplicate IDs.
     *
     * @param student valid student instance
     * @return the newly registered student
     * @throws NullPointerException     if student is null (Fix for Issue #3)
     * @throws IllegalArgumentException if ID already registered (Fix for Issue #2)
     */
    public Student addStudent(Student student) {
        Objects.requireNonNull(student, "Student cannot be null");
        if (studentRepository.containsKey(student.getStudentId())) {
            throw new IllegalArgumentException("Duplicate student ID: " + student.getStudentId() + " is already registered");
        }
        studentRepository.put(student.getStudentId(), student);
        return student;
    }

    /**
     * Looks up a student by unique ID.
     * Returns an Optional to eliminate caller NullPointerExceptions. (Fix for Issue #6)
     *
     * @param studentId ID to search
     * @return Optional containing the student if found, or empty Optional
     */
    public Optional<Student> findStudentById(int studentId) {
        if (studentId <= 0) {
            return Optional.empty();
        }
        return Optional.ofNullable(studentRepository.get(studentId));
    }

    /**
     * Returns a safe, unmodifiable snapshot of all registered students.
     * Prevents external callers from mutating internal repository state. (Fix for Issue #1)
     *
     * @return unmodifiable List of students
     */
    public List<Student> getAllStudents() {
        return Collections.unmodifiableList(new ArrayList<>(studentRepository.values()));
    }

    /**
     * Updates an existing student record.
     * Strict update semantics: Fails fast if the student does not exist. (Fix for Issues #4 and #5)
     *
     * @param student updated student instance with matching ID
     * @return the updated student
     * @throws NullPointerException   if student is null
     * @throws NoSuchElementException if student ID does not exist in repository
     */
    public Student updateStudent(Student student) {
        Objects.requireNonNull(student, "Student to update cannot be null");
        int id = student.getStudentId();
        if (!studentRepository.containsKey(id)) {
            throw new NoSuchElementException("Cannot update student: ID " + id + " does not exist in repository");
        }
        studentRepository.put(id, student);
        return student;
    }

    /**
     * Removes a student by ID.
     *
     * @param studentId ID of student to remove
     * @return true if removed, false if student was not found
     */
    public boolean removeStudent(int studentId) {
        if (studentId <= 0) {
            return false;
        }
        return studentRepository.remove(studentId) != null;
    }

    /**
     * Returns the total count of registered students.
     */
    public int getStudentCount() {
        return studentRepository.size();
    }

    /**
     * Clears all students (primarily for test resets).
     */
    public void clear() {
        studentRepository.clear();
    }
}
