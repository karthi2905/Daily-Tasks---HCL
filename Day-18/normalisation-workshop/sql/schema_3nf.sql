-- 3NF Relational Schema for College Registrations

CREATE TABLE departments (
    dept_code VARCHAR(10) PRIMARY KEY,
    dept_name VARCHAR(100) NOT NULL UNIQUE
);

CREATE TABLE students (
    student_id VARCHAR(16) PRIMARY KEY,
    student_name VARCHAR(100) NOT NULL,
    student_email VARCHAR(120) NOT NULL UNIQUE,
    dept_code VARCHAR(10) NOT NULL,
    CONSTRAINT fk_students_dept FOREIGN KEY (dept_code) REFERENCES departments(dept_code)
);

CREATE TABLE faculty (
    faculty_id VARCHAR(16) PRIMARY KEY,
    faculty_name VARCHAR(100) NOT NULL,
    faculty_office VARCHAR(60) NOT NULL,
    dept_code VARCHAR(10) NOT NULL,
    CONSTRAINT fk_faculty_dept FOREIGN KEY (dept_code) REFERENCES departments(dept_code)
);

CREATE TABLE courses (
    course_code VARCHAR(16) PRIMARY KEY,
    course_title VARCHAR(120) NOT NULL,
    credits INT NOT NULL CHECK (credits > 0),
    course_fee DECIMAL(10, 2) NOT NULL CHECK (course_fee >= 0),
    faculty_id VARCHAR(16) NOT NULL,
    dept_code VARCHAR(10) NOT NULL,
    CONSTRAINT fk_courses_faculty FOREIGN KEY (faculty_id) REFERENCES faculty(faculty_id),
    CONSTRAINT fk_courses_dept FOREIGN KEY (dept_code) REFERENCES departments(dept_code)
);

CREATE TABLE registrations (
    registration_id VARCHAR(20) PRIMARY KEY,
    student_id VARCHAR(16) NOT NULL,
    semester VARCHAR(20) NOT NULL,
    registered_on DATE NOT NULL,
    CONSTRAINT uq_student_semester UNIQUE (student_id, semester),
    CONSTRAINT fk_registrations_student FOREIGN KEY (student_id) REFERENCES students(student_id)
);

CREATE TABLE registration_courses (
    registration_id VARCHAR(20) NOT NULL,
    course_code VARCHAR(16) NOT NULL,
    enrolled_fee DECIMAL(10, 2) NOT NULL CHECK (enrolled_fee >= 0),
    CONSTRAINT pk_registration_courses PRIMARY KEY (registration_id, course_code),
    CONSTRAINT fk_rc_registration FOREIGN KEY (registration_id) REFERENCES registrations(registration_id),
    CONSTRAINT fk_rc_course FOREIGN KEY (course_code) REFERENCES courses(course_code)
);

CREATE TABLE fee_payments (
    payment_id VARCHAR(20) PRIMARY KEY,
    registration_id VARCHAR(20) NOT NULL,
    amount_paid DECIMAL(10, 2) NOT NULL CHECK (amount_paid >= 0),
    fee_status VARCHAR(16) NOT NULL CHECK (fee_status IN ('PAID', 'PARTIAL', 'PENDING')),
    payment_date DATE,
    CONSTRAINT fk_payments_registration FOREIGN KEY (registration_id) REFERENCES registrations(registration_id)
);
