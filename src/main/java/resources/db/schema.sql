-- Courier-Hub Database Schema
-- Create database
CREATE DATABASE IF NOT EXISTS courier_hub;
USE courier_hub;

-- Users table
CREATE TABLE IF NOT EXISTS users (
    user_id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) UNIQUE NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    full_name VARCHAR(100) NOT NULL,
    phone_number VARCHAR(20),
    address TEXT,
    city VARCHAR(50),
    is_admin BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- Parcels table
CREATE TABLE IF NOT EXISTS parcels (
    parcel_id INT AUTO_INCREMENT PRIMARY KEY,
    tracking_number VARCHAR(50) UNIQUE NOT NULL,
    sender_id INT NOT NULL,
    receiver_name VARCHAR(100) NOT NULL,
    receiver_phone VARCHAR(20) NOT NULL,
    receiver_email VARCHAR(100),
    origin_location VARCHAR(255) NOT NULL,
    destination_location VARCHAR(255) NOT NULL,
    weight_kg DECIMAL(10, 2) NOT NULL,
    description TEXT,
    cost DECIMAL(10, 2),
    status ENUM('Pending', 'In Transit', 'Delivered', 'Cancelled') DEFAULT 'Pending',
    distance_km INT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (sender_id) REFERENCES users(user_id) ON DELETE CASCADE
);

-- Payments table
CREATE TABLE IF NOT EXISTS payments (
    payment_id INT AUTO_INCREMENT PRIMARY KEY,
    parcel_id INT NOT NULL,
    amount DECIMAL(10, 2) NOT NULL,
    payment_method ENUM('M-Pesa', 'Card', 'Cash') DEFAULT 'M-Pesa',
    transaction_ref VARCHAR(100),
    phone_number VARCHAR(20),
    status ENUM('Pending', 'Completed', 'Failed') DEFAULT 'Pending',
    mpesa_receipt_number VARCHAR(50),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (parcel_id) REFERENCES parcels(parcel_id) ON DELETE CASCADE
);

-- Insert sample admin user (password: admin123)
INSERT INTO users (username, email, password_hash, full_name, phone_number, is_admin) 
VALUES ('admin', 'admin@courierhub.com', '\\\.kY5rOHWNNxXhL1eL2yM8X8yL8.Q1bCq8q3AW', 'Administrator', '254700000000', TRUE);

-- Create indexes for better query performance
CREATE INDEX idx_sender_id ON parcels(sender_id);
CREATE INDEX idx_tracking_number ON parcels(tracking_number);
CREATE INDEX idx_parcel_status ON parcels(status);
CREATE INDEX idx_payment_status ON payments(status);
CREATE INDEX idx_username ON users(username);
