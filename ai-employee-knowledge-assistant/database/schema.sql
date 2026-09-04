
CREATE DATABASE IF NOT EXISTS ai_employee_assistant;
USE ai_employee_assistant;

CREATE TABLE IF NOT EXISTS employees (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    email VARCHAR(255) NOT NULL UNIQUE,
    department VARCHAR(255) NOT NULL,
    designation VARCHAR(255) NOT NULL
);

CREATE TABLE IF NOT EXISTS leave_balances (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    employee_id BIGINT NOT NULL UNIQUE,
    casual_leaves INT NOT NULL,
    sick_leaves INT NOT NULL,
    earned_leaves INT NOT NULL,
    CONSTRAINT fk_leave_employee FOREIGN KEY (employee_id) REFERENCES employees(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS document_chunks (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    document_name VARCHAR(500) NOT NULL,
    page_number INT,
    chunk_text LONGTEXT NOT NULL,
    embedding LONGTEXT NOT NULL
);
