CREATE DATABASE IF NOT EXISTS account_service;
USE account_service;

-- Create users table if it doesn't exist
CREATE TABLE IF NOT EXISTS users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    first_name VARCHAR(255) NOT NULL,
    last_name VARCHAR(255) NOT NULL,
    email VARCHAR(100) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    shipping_address VARCHAR(255) NOT NULL,
    billing_address VARCHAR(255) NOT NULL,
    payment_method VARCHAR(255) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- Create user_authorities table if it doesn't exist
CREATE TABLE IF NOT EXISTS user_authorities (
    user_id BIGINT NOT NULL,
    authority VARCHAR(255) NOT NULL,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

-- Insert Admin user only if no users exist in the table
INSERT INTO users (first_name, last_name, email, password, shipping_address, billing_address, payment_method)
SELECT 'Admin', 'Admin', 'admin@example.com', '$2a$10$IwDCHQu7eGXMRZXCZj.Dau.2.7GnKw9OQbH3z78sAaOrz992ETdKC', 'Default Shipping Address', 'Default Billing Address', 'Credit Card'
WHERE NOT EXISTS (SELECT 1 FROM users WHERE email = 'admin@example.com');

-- Insert admin authority for the Admin user only if it doesn't exist
INSERT INTO user_authorities (user_id, authority)
SELECT u.id, 'ROLE_ADMIN'
FROM users u
WHERE u.email = 'admin@example.com'
AND NOT EXISTS (
    SELECT 1 FROM user_authorities ua 
    WHERE ua.user_id = u.id AND ua.authority = 'ROLE_ADMIN'
);
