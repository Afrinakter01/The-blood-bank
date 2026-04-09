-- =============================================================
--  Blood Bank Management System – Database Schema
--  IEM | UEM Kolkata  •  DBMS Java Assessment | April 2026
-- =============================================================

-- Create (or reuse) the database
CREATE DATABASE IF NOT EXISTS blood_bank_db
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE blood_bank_db;

-- =============================================================
--  Table: donors
--  Each row represents one donated blood unit from a donor.
-- =============================================================
CREATE TABLE IF NOT EXISTS donors (
    donor_id    INT           PRIMARY KEY AUTO_INCREMENT,
    name        VARCHAR(100)  NOT NULL,
    age         INT           NOT NULL,
    blood_group VARCHAR(5)    NOT NULL,
    donated_on  DATE          DEFAULT (CURRENT_DATE),
    status      ENUM('available', 'used') DEFAULT 'available'
);

-- =============================================================
--  Optional: seed data for quick testing
-- =============================================================
-- INSERT INTO donors (name, age, blood_group) VALUES
--     ('Arjun Sharma',   24, 'O+'),
--     ('Priya Banerjee', 29, 'A+'),
--     ('Rahul Das',      35, 'B+'),
--     ('Sneha Roy',      22, 'O-'),
--     ('Amit Ghosh',     31, 'AB+'),
--     ('Tanisha Pal',    27, 'O+'),
--     ('Souvik Dey',     26, 'A-'),
--     ('Riya Sen',       30, 'B-');
