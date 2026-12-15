CREATE DATABASE IF NOT EXISTS lotto_db;
USE lotto_db;

CREATE TABLE IF NOT EXISTS lotto_results (
    id INT AUTO_INCREMENT PRIMARY KEY,
    run_number INT NOT NULL,
    min_number INT NOT NULL,
    max_number INT NOT NULL,
    ball_count INT NOT NULL,
    generated_numbers VARCHAR(255) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

SELECT * FROM lotto_results;