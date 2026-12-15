CREATE DATABASE IF NOT EXISTS echo_db;
USE echo_db;

CREATE TABLE IF NOT EXISTS students (
    id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(150) NOT NULL UNIQUE,
    password_hash CHAR(64) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS admins (
    id INT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) NOT NULL UNIQUE,
    password_hash CHAR(64) NOT NULL
);

CREATE TABLE IF NOT EXISTS items (
    id INT PRIMARY KEY AUTO_INCREMENT,
    student_id INT NOT NULL,
    item_name VARCHAR(120) NOT NULL,
    description VARCHAR(500),
    category VARCHAR(60) NOT NULL,
    location VARCHAR(120) NOT NULL,
    report_type ENUM('LOST','FOUND') NOT NULL,
    status ENUM('OPEN','CLAIM_PENDING','RESOLVED') NOT NULL DEFAULT 'OPEN',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_items_student FOREIGN KEY (student_id) REFERENCES students(id)
);

CREATE TABLE IF NOT EXISTS claims (
    id INT PRIMARY KEY AUTO_INCREMENT,
    item_id INT NOT NULL,
    claimant_id INT NOT NULL,
    reason VARCHAR(500) NOT NULL,
    status ENUM('PENDING','APPROVED','REJECTED') NOT NULL DEFAULT 'PENDING',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    reviewed_at TIMESTAMP NULL,
    CONSTRAINT fk_claim_item FOREIGN KEY (item_id) REFERENCES items(id),
    CONSTRAINT fk_claim_student FOREIGN KEY (claimant_id) REFERENCES students(id)
);

-- Demo admin: username=admin, password=Admin@12345
INSERT INTO admins (username, password_hash)
SELECT 'admin', SHA2('Admin@12345', 256)
WHERE NOT EXISTS (SELECT 1 FROM admins WHERE username='admin');
