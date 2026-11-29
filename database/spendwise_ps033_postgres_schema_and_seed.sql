-- =============================================================================
-- SpendWise (PS033) — Corporate Financial Expense Analytics & Budget Reconciliation
-- Complete Database DDL Schema & Seed Script for PostgreSQL / pgAdmin 4
-- Course: 24SDCS03R — SOA Programming and Microservices (Hackathon Review 1)
-- Matches exact Spring Data JPA Entities: User, Category, Expense, Report
-- =============================================================================

-- 1. CLEANUP EXISTING JPA TABLES (In dependency order)
DROP TABLE IF EXISTS expense_status_history CASCADE;
DROP TABLE IF EXISTS reports CASCADE;
DROP TABLE IF EXISTS expenses CASCADE;
DROP TABLE IF EXISTS categories CASCADE;
DROP TABLE IF EXISTS users CASCADE;

-- =============================================================================
-- 2. CREATE SCHEMAS & TABLES (Spring Boot 4 / Hibernate JPA Mappings)
-- =============================================================================

-- TABLE 1: users (Auth Service - IAM)
CREATE TABLE users (
    id BIGSERIAL PRIMARY KEY,
    username VARCHAR(255) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL
);

CREATE INDEX idx_users_username ON users(username);

-- TABLE 2: categories (Category Service - Master Taxonomy)
CREATE TABLE categories (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL UNIQUE
);

CREATE INDEX idx_categories_name ON categories(name);

-- TABLE 3: expenses (Expense Service - Transactional Claims)
CREATE TABLE expenses (
    id BIGSERIAL PRIMARY KEY,
    username VARCHAR(255) NOT NULL,
    amount DOUBLE PRECISION NOT NULL,
    description VARCHAR(255),
    category VARCHAR(255) NOT NULL,
    date DATE NOT NULL
);

CREATE INDEX idx_expenses_username ON expenses(username);
CREATE INDEX idx_expenses_category ON expenses(category);
CREATE INDEX idx_expenses_date ON expenses(date);

-- TABLE 4: reports (Report Service - Aggregated Financial Snapshots)
CREATE TABLE reports (
    id BIGSERIAL PRIMARY KEY,
    username VARCHAR(255) NOT NULL,
    total_amount DOUBLE PRECISION NOT NULL,
    total_expenses INTEGER NOT NULL
);

CREATE INDEX idx_reports_username ON reports(username);

-- =============================================================================
-- 3. INSERT REALISTIC SEED DATA (For Hackathon Review 1 Demonstration)
-- =============================================================================

-- Seed Demo Users
-- Password for all accounts is: SpendWise@2026 (BCrypt Salted Hash)
INSERT INTO users (username, password) VALUES
('sriroop',      '$2a$10$wE9j9o8mK9w2oGvH3Y8JjeG71Yq4Qy1dYjD0eX5zT6gW8hN7iKl3q'),
('admin',        '$2a$10$wE9j9o8mK9w2oGvH3Y8JjeG71Yq4Qy1dYjD0eX5zT6gW8hN7iKl3q'),
('finance_lead', '$2a$10$wE9j9o8mK9w2oGvH3Y8JjeG71Yq4Qy1dYjD0eX5zT6gW8hN7iKl3q'),
('employee1',    '$2a$10$wE9j9o8mK9w2oGvH3Y8JjeG71Yq4Qy1dYjD0eX5zT6gW8hN7iKl3q');

-- Seed Standard Corporate Categories
INSERT INTO categories (name) VALUES
('Cloud & DevOps Subscriptions'),
('Travel & Accommodation'),
('Hardware & Office Equipment'),
('Corporate Dining & Meals'),
('Training & Technical Certifications');

-- Seed Realistic Expense Records
INSERT INTO expenses (username, amount, description, category, date) VALUES
('sriroop',   3450.00, 'AWS Production Kubernetes Cluster Hosting - Q1', 'Cloud & DevOps Subscriptions', '2026-11-15'),
('sriroop',   1200.00, 'GitHub Enterprise & Datadog Monitoring Annual Seat', 'Cloud & DevOps Subscriptions', '2026-11-18'),
('employee1',  850.50, 'Flight to Bangalore Tech Summit & Hotel Stay', 'Travel & Accommodation', '2026-11-20'),
('employee1',  450.00, 'Apple Magic Keyboard and 4K Dell External Display', 'Hardware & Office Equipment', '2026-11-22'),
('sriroop',    250.00, 'Team Sprint Review Celebration Dinner', 'Corporate Dining & Meals', '2026-11-25'),
('employee1',  600.00, 'AWS Certified Solutions Architect Exam Fee', 'Training & Technical Certifications', '2026-11-27');

-- Seed Aggregated Report Snapshots (Produced by Report Service)
INSERT INTO reports (username, total_amount, total_expenses) VALUES
('SYSTEM_ANALYTICS', 6800.50, 6),
('sriroop',          4900.00, 3),
('employee1',        1900.50, 3);

-- =============================================================================
-- 4. VERIFICATION QUERIES (Run these to show tables in pgAdmin 4)
-- =============================================================================
-- SELECT * FROM users;
-- SELECT * FROM categories;
-- SELECT * FROM expenses;
-- SELECT * FROM reports;
