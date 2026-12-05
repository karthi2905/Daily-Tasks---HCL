-- Seed data corresponding losslessly to data/college_registrations_unf.csv

INSERT INTO departments (dept_code, dept_name) VALUES
    ('CSE', 'Computer Science & Engineering'),
    ('ECE', 'Electronics & Communication'),
    ('IT',  'Information Technology');

INSERT INTO students (student_id, student_name, student_email, dept_code) VALUES
    ('STU-101', 'Aarav Sharma', 'aarav.sharma@college.edu', 'CSE'),
    ('STU-102', 'Bhavya Nair',  'bhavya.nair@college.edu',  'ECE'),
    ('STU-103', 'Chirag Patel', 'chirag.patel@college.edu', 'CSE'),
    ('STU-104', 'Divya Iyer',   'divya.iyer@college.edu',   'IT'),
    ('STU-105', 'Eshan Verma',  'eshan.verma@college.edu',  'ECE');

INSERT INTO faculty (faculty_id, faculty_name, faculty_office, dept_code) VALUES
    ('FAC-11', 'Dr. Ananya Rao',     'Block-A 204', 'CSE'),
    ('FAC-12', 'Prof. Vikram Sen',   'Block-A 308', 'CSE'),
    ('FAC-13', 'Dr. Neha Kulkarni',  'Block-A 410', 'CSE'),
    ('FAC-21', 'Dr. Meera Krishnan', 'Block-B 105', 'ECE'),
    ('FAC-22', 'Prof. Rohan Das',    'Block-B 210', 'ECE'),
    ('FAC-31', 'Prof. Suresh Menon', 'Block-C 112', 'IT');

INSERT INTO courses (course_code, course_title, credits, course_fee, faculty_id, dept_code) VALUES
    ('CS301', 'Database Systems',          4, 15000.00, 'FAC-11', 'CSE'),
    ('CS302', 'Operating Systems',         4, 15000.00, 'FAC-12', 'CSE'),
    ('CS305', 'Cloud Architecture',        3, 12000.00, 'FAC-13', 'CSE'),
    ('EC201', 'Digital Signal Processing', 4, 14000.00, 'FAC-21', 'ECE'),
    ('EC204', 'Embedded Systems',          4, 14500.00, 'FAC-22', 'ECE'),
    ('IT204', 'Web Engineering',           3, 12500.00, 'FAC-31', 'IT');

INSERT INTO registrations (registration_id, student_id, semester, registered_on) VALUES
    ('REG-2026-01', 'STU-101', '2026-SPRING', '2026-01-10'),
    ('REG-2026-02', 'STU-102', '2026-SPRING', '2026-01-11'),
    ('REG-2026-03', 'STU-103', '2026-SPRING', '2026-01-12'),
    ('REG-2026-04', 'STU-104', '2026-SPRING', '2026-01-12'),
    ('REG-2026-05', 'STU-105', '2026-SPRING', '2026-01-13');

INSERT INTO registration_courses (registration_id, course_code, enrolled_fee) VALUES
    ('REG-2026-01', 'CS301', 15000.00),
    ('REG-2026-01', 'CS302', 15000.00),
    ('REG-2026-02', 'EC201', 14000.00),
    ('REG-2026-02', 'CS301', 15000.00),
    ('REG-2026-03', 'CS302', 15000.00),
    ('REG-2026-03', 'CS305', 12000.00),
    ('REG-2026-04', 'CS301', 15000.00),
    ('REG-2026-04', 'IT204', 12500.00),
    ('REG-2026-05', 'EC201', 14000.00),
    ('REG-2026-05', 'EC204', 14500.00);

INSERT INTO fee_payments (payment_id, registration_id, amount_paid, fee_status, payment_date) VALUES
    ('PAY-501', 'REG-2026-01', 30000.00, 'PAID',    '2026-01-12'),
    ('PAY-502', 'REG-2026-02', 29000.00, 'PAID',    '2026-01-14'),
    ('PAY-503', 'REG-2026-03', 15000.00, 'PARTIAL', '2026-01-18'),
    ('PAY-504', 'REG-2026-04', 27500.00, 'PAID',    '2026-01-15'),
    ('PAY-505', 'REG-2026-05',     0.00, 'PENDING', NULL);
