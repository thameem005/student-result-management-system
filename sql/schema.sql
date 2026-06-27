-- ============================================================
-- Student Result Management System — Database Schema
-- Run this file in MySQL before starting the application
-- ============================================================

CREATE DATABASE IF NOT EXISTS student_result_db;
USE student_result_db;

-- ─── STUDENTS ────────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS students (
    id            INT           AUTO_INCREMENT PRIMARY KEY,
    name          VARCHAR(100)  NOT NULL,
    email         VARCHAR(150)  NOT NULL UNIQUE,
    roll_number   VARCHAR(30)   NOT NULL UNIQUE,
    department    VARCHAR(50)   NOT NULL,
    semester      TINYINT       NOT NULL CHECK (semester BETWEEN 1 AND 8),
    date_of_birth DATE,
    created_at    TIMESTAMP     DEFAULT CURRENT_TIMESTAMP,

    INDEX idx_department (department),
    INDEX idx_semester   (semester)
);

-- ─── SUBJECTS ────────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS subjects (
    id            INT           AUTO_INCREMENT PRIMARY KEY,
    code          VARCHAR(15)   NOT NULL UNIQUE,
    name          VARCHAR(100)  NOT NULL,
    department    VARCHAR(50)   NOT NULL,
    credits       TINYINT       NOT NULL CHECK (credits BETWEEN 1 AND 6),
    semester      TINYINT       NOT NULL,

    INDEX idx_subject_dept (department),
    INDEX idx_subject_sem  (semester)
);

-- ─── RESULTS ─────────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS results (
    id              INT         AUTO_INCREMENT PRIMARY KEY,
    student_id      INT         NOT NULL,
    subject_id      INT         NOT NULL,
    marks_obtained  INT         NOT NULL,
    max_marks       INT         NOT NULL DEFAULT 100,
    semester        TINYINT     NOT NULL,
    exam_type       ENUM('INTERNAL','EXTERNAL','FINAL') NOT NULL DEFAULT 'FINAL',
    created_at      TIMESTAMP   DEFAULT CURRENT_TIMESTAMP,

    FOREIGN KEY (student_id) REFERENCES students(id) ON DELETE CASCADE,
    FOREIGN KEY (subject_id) REFERENCES subjects(id) ON DELETE CASCADE,
    INDEX idx_result_student  (student_id),
    INDEX idx_result_subject  (subject_id),
    INDEX idx_result_semester (semester)
);

-- ============================================================
-- SAMPLE DATA — For testing
-- ============================================================

INSERT INTO subjects (code, name, department, credits, semester) VALUES
    ('CS101', 'Data Structures & Algorithms', 'CSE', 4, 1),
    ('CS102', 'Object Oriented Programming',   'CSE', 4, 1),
    ('CS103', 'Database Management Systems',    'CSE', 3, 2),
    ('CS104', 'Operating Systems',              'CSE', 3, 2),
    ('CS105', 'Computer Networks',              'CSE', 3, 3),
    ('MA101', 'Engineering Mathematics I',      'MATH', 4, 1),
    ('MA102', 'Engineering Mathematics II',     'MATH', 4, 2);

INSERT INTO students (name, email, roll_number, department, semester) VALUES
    ('Mohamed Thameem K', 'thameem@example.com', 'CSE/2023/001', 'CSE', 3),
    ('Ayesha Banu',       'ayesha@example.com',  'CSE/2023/002', 'CSE', 3),
    ('Rahul Sharma',      'rahul@example.com',   'CSE/2023/003', 'CSE', 3),
    ('Priya Nair',        'priya@example.com',   'CSE/2023/004', 'CSE', 3),
    ('Abdul Kalam',       'abdul@example.com',   'CSE/2023/005', 'CSE', 3);

INSERT INTO results (student_id, subject_id, marks_obtained, max_marks, semester, exam_type) VALUES
    (1, 1, 88, 100, 1, 'FINAL'), (1, 2, 91, 100, 1, 'FINAL'),
    (1, 6, 75, 100, 1, 'FINAL'), (1, 3, 82, 100, 2, 'FINAL'),
    (1, 4, 78, 100, 2, 'FINAL'),

    (2, 1, 72, 100, 1, 'FINAL'), (2, 2, 68, 100, 1, 'FINAL'),
    (2, 6, 80, 100, 1, 'FINAL'), (2, 3, 65, 100, 2, 'FINAL'),

    (3, 1, 95, 100, 1, 'FINAL'), (3, 2, 89, 100, 1, 'FINAL'),
    (3, 6, 92, 100, 1, 'FINAL'),

    (4, 1, 45, 100, 1, 'FINAL'), (4, 2, 38, 100, 1, 'FINAL'),
    (4, 6, 52, 100, 1, 'FINAL'),

    (5, 1, 60, 100, 1, 'FINAL'), (5, 2, 74, 100, 1, 'FINAL'),
    (5, 6, 69, 100, 1, 'FINAL');
