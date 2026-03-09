-- ================================================
-- Leave Management System - Database Setup Script
-- ================================================

-- Drop database if exists (optional - be careful!)
-- DROP DATABASE IF EXISTS leave_management_db;

-- Create database
CREATE DATABASE IF NOT EXISTS leave_management_db;

-- Use the database
USE leave_management_db;

-- Create leave_requests table
CREATE TABLE IF NOT EXISTS leave_requests (
    leave_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    employee_id VARCHAR(255) NOT NULL,
    employee_name VARCHAR(255) NOT NULL,
    leave_type VARCHAR(50) NOT NULL,
    from_date DATE NOT NULL,
    to_date DATE NOT NULL,
    reason VARCHAR(500),
    status VARCHAR(20) NOT NULL DEFAULT 'Pending',
    applied_date_time DATETIME NOT NULL,
    
    -- Indexes for better query performance
    INDEX idx_employee_id (employee_id),
    INDEX idx_status (status),
    INDEX idx_applied_date (applied_date_time)
);

-- Insert sample data (optional)
INSERT INTO leave_requests 
(employee_id, employee_name, leave_type, from_date, to_date, reason, status, applied_date_time)
VALUES 
('EMP001', 'John Doe', 'Casual', '2026-03-15', '2026-03-17', 'Family function', 'Pending', NOW()),
('EMP002', 'Jane Smith', 'Sick', '2026-03-10', '2026-03-11', 'Medical checkup', 'Approved', NOW()),
('EMP003', 'Bob Johnson', 'Paid', '2026-03-20', '2026-03-25', 'Vacation', 'Pending', NOW()),
('EMP001', 'John Doe', 'Sick', '2026-02-28', '2026-03-01', 'Fever', 'Rejected', NOW() - INTERVAL 7 DAY);

-- Verify data
SELECT * FROM leave_requests;

-- Show table structure
DESCRIBE leave_requests;

-- ================================================
-- Useful Queries for Testing
-- ================================================

-- Get all pending leaves
-- SELECT * FROM leave_requests WHERE status = 'Pending';

-- Get all approved leaves
-- SELECT * FROM leave_requests WHERE status = 'Approved';

-- Get leaves by employee
-- SELECT * FROM leave_requests WHERE employee_id = 'EMP001';

-- Count leaves by status
-- SELECT status, COUNT(*) as count FROM leave_requests GROUP BY status;

-- Get recent leave requests
-- SELECT * FROM leave_requests ORDER BY applied_date_time DESC LIMIT 10;
