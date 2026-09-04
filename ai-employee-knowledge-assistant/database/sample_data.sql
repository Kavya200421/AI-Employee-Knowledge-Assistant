-- Run this AFTER the app has started at least once (so the tables exist),
-- or after running schema.sql manually.
USE ai_employee_assistant;

INSERT INTO employees (name, email, department, designation) VALUES
('Aarav Sharma', 'aarav.sharma@trinet-demo.com', 'Engineering', 'Software Engineer'),
('Priya Nair', 'priya.nair@trinet-demo.com', 'Engineering', 'Associate Software Engineer'),
('Rohan Verma', 'rohan.verma@trinet-demo.com', 'Human Resources', 'HR Executive'),
('Sneha Reddy', 'sneha.reddy@trinet-demo.com', 'Finance', 'Financial Analyst'),
('Karthik Iyer', 'karthik.iyer@trinet-demo.com', 'Engineering', 'Senior Software Engineer');

-- Assumes the employees above got ids 1-5 in a fresh database
INSERT INTO leave_balances (employee_id, casual_leaves, sick_leaves, earned_leaves) VALUES
(1, 8, 5, 12),
(2, 10, 6, 12),
(3, 6, 4, 15),
(4, 9, 5, 10),
(5, 5, 3, 18);
