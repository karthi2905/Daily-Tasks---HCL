package com.technova.normalisation;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class NormalisationSchemaTest {

    private Connection conn;

    @BeforeEach
    void setUp() throws Exception {
        conn = DriverManager.getConnection("jdbc:h2:mem:test_norm_" + System.nanoTime());
        NormalisationVerifierApp.executeSqlScript(conn, Path.of("sql", "schema_3nf.sql"));
        NormalisationVerifierApp.executeSqlScript(conn, Path.of("sql", "seed_3nf.sql"));
    }

    @AfterEach
    void tearDown() throws Exception {
        if (conn != null) {
            conn.close();
        }
    }

    @Test
    void losslessJoinReconstructsAllTenAtomicEnrollmentsAndTotals() throws SQLException {
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("""
                     SELECT COUNT(*) AS row_count, SUM(rc.enrolled_fee) AS grand_total
                     FROM registrations r
                     JOIN students s ON r.student_id = s.student_id
                     JOIN departments d ON s.dept_code = d.dept_code
                     JOIN registration_courses rc ON r.registration_id = rc.registration_id
                     JOIN courses c ON rc.course_code = c.course_code
                     JOIN faculty f ON c.faculty_id = f.faculty_id
                     """)) {
            rs.next();
            assertEquals(10, rs.getInt("row_count"));
            assertEquals(new BigDecimal("142000.00"), rs.getBigDecimal("grand_total"));
        }
    }

    @Test
    void updatingFacultyOfficeAffectsExactlyOneRowEliminatingUpdateAnomaly() throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(
                "UPDATE faculty SET faculty_office = ? WHERE faculty_id = ?")) {
            ps.setString(1, "Block-A 299");
            ps.setString(2, "FAC-11");
            assertEquals(1, ps.executeUpdate());
        }

        try (PreparedStatement ps = conn.prepareStatement(
                "SELECT COUNT(*) FROM courses c JOIN faculty f ON c.faculty_id = f.faculty_id WHERE f.faculty_office = 'Block-A 299'");
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            assertEquals(1, rs.getInt(1));
        }
    }

    @Test
    void enforcesForeignKeyAndUniquenessConstraints() throws SQLException {
        try (Statement st = conn.createStatement()) {
            // Cannot register a student in a non-existent department
            assertThrows(SQLException.class, () -> st.executeUpdate(
                    "INSERT INTO students VALUES ('STU-999', 'Ghost', 'ghost@college.edu', 'NOPE')"));

            // Cannot duplicate student email
            assertThrows(SQLException.class, () -> st.executeUpdate(
                    "INSERT INTO students VALUES ('STU-998', 'Dup Email', 'aarav.sharma@college.edu', 'CSE')"));

            // Cannot enroll same course twice in the same registration
            assertThrows(SQLException.class, () -> st.executeUpdate(
                    "INSERT INTO registration_courses VALUES ('REG-2026-01', 'CS301', 15000.00)"));
        }
    }

    @Test
    void supportsAddingNewCourseWithoutStudentRegistrationEliminatingInsertionAnomaly() throws SQLException {
        try (Statement st = conn.createStatement()) {
            int inserted = st.executeUpdate(
                    "INSERT INTO courses VALUES ('CS410', 'Distributed Systems', 4, 16000.00, 'FAC-11', 'CSE')");
            assertEquals(1, inserted);
        }
    }
}
