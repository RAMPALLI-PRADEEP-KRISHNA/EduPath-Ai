-- V12: Add RBAC role column to students
ALTER TABLE students
    ADD COLUMN role VARCHAR(20) NOT NULL DEFAULT 'STUDENT';
