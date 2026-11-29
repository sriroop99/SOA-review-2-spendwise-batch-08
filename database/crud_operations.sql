-- =============================================================================
-- SpendWise (PS033) — PostgreSQL CRUD Operations Script
-- Course: 24SDCS03R — SOA Programming and Microservices (Review 2)
-- Database: spendwise (Port: 5432, User: postgres)
-- =============================================================================

-- 1. DROP OLD CONFLICTING TABLE (Fixes 'employee_id violates not-null constraint')
DROP TABLE IF EXISTS expense_status_history CASCADE;
DROP TABLE IF EXISTS expenses CASCADE;

-- 2. CREATE CLEAN SPRING BOOT JPA TABLE
CREATE TABLE expenses (
    id BIGSERIAL PRIMARY KEY,
    username VARCHAR(255) NOT NULL,
    amount DOUBLE PRECISION NOT NULL,
    description VARCHAR(255),
    category VARCHAR(255) NOT NULL,
    date DATE NOT NULL
);

-- =============================================================================
-- 3. CREATE (Insert New Expense Claims)
-- =============================================================================
INSERT INTO expenses (username, amount, description, category, date)
VALUES 
('sriroop', 3450.00, 'AWS Production Kubernetes Cluster Hosting Q1', 'Cloud Infrastructure', '2026-11-28'),
('sriroop', 1250.00, 'GitHub Enterprise & Datadog Annual License', 'Cloud Infrastructure', '2026-11-28'),
('employee1', 850.50, 'Flight to Bangalore Tech Summit & Hotel Stay', 'Travel & Accommodation', '2026-11-25'),
('employee1', 450.00, 'Apple Magic Keyboard and 4K Dell Display', 'Hardware & Office Equipment', '2026-11-26'),
('sriroop', 250.00, 'Team Sprint Review Celebration Dinner', 'Corporate Dining & Meals', '2026-11-27');

-- =============================================================================
-- 4. READ (Fetch & Inspect Expenses)
-- =============================================================================
-- Read All Expenses (Ordered by ID)
SELECT id, username, amount, description, category, date 
FROM expenses 
ORDER BY id ASC;

-- Read a Single Specific Expense by ID
SELECT id, username, amount, description, category, date 
FROM expenses 
WHERE id = 1;

-- =============================================================================
-- 5. UPDATE (Modify Existing Expense Details)
-- =============================================================================
-- Update Amount and Description for Expense #1
UPDATE expenses 
SET amount = 3800.00, 
    description = 'AWS Production Kubernetes + Datadog Monitoring Q1 (Updated)'
WHERE id = 1;

-- Verify the Update
SELECT id, username, amount, description, category, date 
FROM expenses 
WHERE id = 1;

-- =============================================================================
-- 6. DELETE (Remove an Expense Record)
-- =============================================================================
-- Delete Expense with ID 5
DELETE FROM expenses 
WHERE id = 5;

-- Final Verification of All Remaining Records
SELECT id, username, amount, description, category, date 
FROM expenses 
ORDER BY id ASC;
