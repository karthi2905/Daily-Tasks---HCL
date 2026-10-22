package com.technova.promptreview;

import com.technova.promptreview.model.Student;
import com.technova.promptreview.service.StudentService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Day 11 — Student and StudentService Unit Tests")
class StudentServiceTest {

    private StudentService service;

    @BeforeEach
    void setUp() {
        service = new StudentService();
    }

    @Test
    @DisplayName("Should create student successfully with valid arguments")
    void testValidStudentCreation() {
        Student s = new Student(101, "Aarav Sharma", "aarav@technova.com", 95.5);
        assertEquals(101, s.getStudentId());
        assertEquals("Aarav Sharma", s.getName());
        assertEquals("aarav@technova.com", s.getEmail());
        assertEquals(95.5, s.getMarks(), 0.001);
        assertTrue(s.toString().contains("a***@technova.com"), "toString must mask email");
    }

    @Test
    @DisplayName("Should reject invalid or non-positive student IDs")
    void testInvalidIdRejection() {
        assertThrows(IllegalArgumentException.class, () ->
                new Student(0, "Aarav", "aarav@technova.com", 80.0));
        assertThrows(IllegalArgumentException.class, () ->
                new Student(-1, "Aarav", "aarav@technova.com", 80.0));
    }

    @Test
    @DisplayName("Should reject null or blank student names")
    void testBlankNameRejection() {
        assertThrows(NullPointerException.class, () ->
                new Student(101, null, "aarav@technova.com", 80.0));
        assertThrows(IllegalArgumentException.class, () ->
                new Student(101, "   ", "aarav@technova.com", 80.0));
    }

    @Test
    @DisplayName("Should reject invalid marks outside [0.0, 100.0] range")
    void testInvalidMarksRejection() {
        assertThrows(IllegalArgumentException.class, () ->
                new Student(101, "Aarav", "aarav@technova.com", -0.1));
        assertThrows(IllegalArgumentException.class, () ->
                new Student(101, "Aarav", "aarav@technova.com", 100.1));
    }

    @Test
    @DisplayName("Should reject duplicate student IDs in StudentService")
    void testDuplicateIdRejection() {
        Student s1 = new Student(101, "Aarav", "aarav@technova.com", 85.0);
        Student s2 = new Student(101, "Duplicate Aarav", "dup@technova.com", 90.0);

        service.addStudent(s1);
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () ->
                service.addStudent(s2));
        assertTrue(ex.getMessage().contains("Duplicate student ID"));
    }

    @Test
    @DisplayName("Should reject null student in addStudent")
    void testAddStudentNull() {
        assertThrows(NullPointerException.class, () -> service.addStudent(null));
    }

    @Test
    @DisplayName("Should find registered student by valid ID")
    void testValidLookup() {
        Student s = new Student(102, "Diya Patel", "diya@technova.com", 90.0);
        service.addStudent(s);

        Optional<Student> result = service.findStudentById(102);
        assertTrue(result.isPresent());
        assertEquals("Diya Patel", result.get().getName());
    }

    @Test
    @DisplayName("Should return empty Optional when ID does not exist or is invalid")
    void testMissingLookup() {
        Optional<Student> nonExistent = service.findStudentById(999);
        assertFalse(nonExistent.isPresent());

        Optional<Student> invalidId = service.findStudentById(-1);
        assertFalse(invalidId.isPresent());
    }

    @Test
    @DisplayName("Should update existing student successfully")
    void testUpdatingStudent() {
        Student original = new Student(103, "Rohan", "rohan@technova.com", 70.0);
        service.addStudent(original);

        Student updated = original.withMarks(85.0);
        service.updateStudent(updated);

        assertEquals(85.0, service.findStudentById(103).orElseThrow().getMarks(), 0.001);
    }

    @Test
    @DisplayName("Should throw exception when updating non-existent student or null")
    void testUpdateNonExistentStudent() {
        Student ghost = new Student(999, "Ghost", "ghost@technova.com", 65.0);
        assertThrows(NoSuchElementException.class, () -> service.updateStudent(ghost));
        assertThrows(NullPointerException.class, () -> service.updateStudent(null));
    }

    @Test
    @DisplayName("Should remove student by ID")
    void testRemovingStudent() {
        Student s = new Student(104, "Kavya", "kavya@technova.com", 92.0);
        service.addStudent(s);

        assertTrue(service.removeStudent(104));
        assertFalse(service.findStudentById(104).isPresent());
        assertFalse(service.removeStudent(104), "Second removal should return false");
        assertFalse(service.removeStudent(-5), "Negative ID removal should return false");
    }

    @Test
    @DisplayName("Should return safe unmodifiable list preventing external mutation")
    void testSafeHandlingOfReturnedCollections() {
        Student s = new Student(105, "Vikram", "vikram@technova.com", 81.0);
        service.addStudent(s);

        List<Student> list = service.getAllStudents();
        assertEquals(1, list.size());
        assertThrows(UnsupportedOperationException.class, list::clear);
        assertThrows(UnsupportedOperationException.class, () ->
                list.add(new Student(106, "Hacker", "hacker@technova.com", 50.0)));
    }

    @Test
    @DisplayName("Should enforce equals and hashCode contract based on studentId")
    void testEqualityAndHashCodeConsistency() {
        Student s1 = new Student(107, "Meera", "meera@technova.com", 80.0);
        Student s2 = new Student(107, "Meera Updated", "meera.alt@technova.com", 95.0);
        Student s3 = new Student(108, "Meera", "meera@technova.com", 80.0);

        assertEquals(s1, s2, "Students with identical ID must be equal");
        assertEquals(s1.hashCode(), s2.hashCode(), "Equal objects must have equal hashCodes");
        assertNotEquals(s1, s3, "Students with different IDs must not be equal");

        Set<Student> set = new HashSet<>();
        set.add(s1);
        set.add(s2);
        assertEquals(1, set.size(), "HashSet must deduplicate based on equals/hashCode");
    }
}
