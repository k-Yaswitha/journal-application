-- Journal Database Schema
-- Run this script in MySQL to set up the database

-- Create database
CREATE DATABASE IF NOT EXISTS journal_db;

-- Use the database
USE journal_db;

-- Drop table if exists (for clean setup)
DROP TABLE IF EXISTS entries;

-- Create entries table
CREATE TABLE entries (
    id INT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(255) NOT NULL,
    content TEXT NOT NULL,
    mood VARCHAR(50),
    date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_date (date),
    INDEX idx_title (title)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Insert sample data (optional)
INSERT INTO entries (title, content, mood, date) VALUES
('My First Entry', 'Today was a great day! I started working on my journal application and it''s coming together nicely.', 'happy', NOW() - INTERVAL 5 DAY),
('Reflections on Learning', 'Learning Java servlets has been challenging but rewarding. The MVC pattern makes so much sense now.', 'thoughtful', NOW() - INTERVAL 3 DAY),
('A Peaceful Evening', 'Spent the evening reading by the window. Sometimes the simple moments are the best.', 'peaceful', NOW() - INTERVAL 1 DAY),
('Exciting News!', 'Just finished the frontend design for my journal app. The warm, editorial aesthetic turned out beautifully!', 'excited', NOW());

-- Display created tables
SHOW TABLES;

-- Display sample entries
SELECT * FROM entries ORDER BY date DESC;
