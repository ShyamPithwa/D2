CREATE DATABASE IF NOT EXISTS college_registration;
USE college_registration;

-- 1. Students Table (includes role for Student vs Admin access)
CREATE TABLE IF NOT EXISTS students (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(100) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    mobile VARCHAR(15) NOT NULL,
    role VARCHAR(20) NOT NULL DEFAULT 'STUDENT'
);

-- 2. Courses Table
CREATE TABLE IF NOT EXISTS courses (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(150) NOT NULL,
    instructor VARCHAR(100) NOT NULL,
    duration VARCHAR(50) NOT NULL,
    total_seats INT NOT NULL CHECK (total_seats >= 0),
    available_seats INT NOT NULL CHECK (available_seats >= 0)
);

-- 3. Registrations Table (UNIQUE constraint prevents duplicate registration)
CREATE TABLE IF NOT EXISTS registrations (
    id INT AUTO_INCREMENT PRIMARY KEY,
    student_id INT NOT NULL,
    course_id INT NOT NULL,
    registration_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (student_id) REFERENCES students(id) ON DELETE CASCADE,
    FOREIGN KEY (course_id) REFERENCES courses(id) ON DELETE CASCADE,
    UNIQUE KEY unique_student_course (student_id, course_id)
);

-- Seed Default Admin Account (Password: admin123 - SHA-256 hashed)
INSERT INTO students (name, email, password, mobile, role) VALUES 
('System Admin', 'admin@college.edu', '240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9', '9999999999', 'ADMIN');

-- Seed Sample Courses
INSERT INTO courses (name, instructor, duration, total_seats, available_seats) VALUES
('Core Java & Streams', 'Dr. A. Sharma', '8 Weeks', 30, 30),
('Full Stack Web Development', 'Prof. R. Verma', '12 Weeks', 25, 25),
('Database Management Systems', 'Dr. S. Iyer', '6 Weeks', 20, 2),
('Cloud Computing Essentials', 'Prof. M. Nair', '10 Weeks', 15, 0);