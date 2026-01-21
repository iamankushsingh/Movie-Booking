-- MySQL Database Schema for Movie Booking System

CREATE DATABASE IF NOT EXISTS movie_booking_db;
USE movie_booking_db;

-- Users Table
CREATE TABLE IF NOT EXISTS users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    first_name VARCHAR(50) NOT NULL,
    last_name VARCHAR(50) NOT NULL,
    email VARCHAR(100) NOT NULL UNIQUE,
    login_id VARCHAR(20) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    contact_number VARCHAR(10) NOT NULL,
    role VARCHAR(20) DEFAULT 'USER',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- Movies Table (pre-requisite)
CREATE TABLE IF NOT EXISTS movies (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    movie_name VARCHAR(100) NOT NULL,
    theatre_name VARCHAR(100) NOT NULL,
    total_tickets INT NOT NULL,
    ticket_status VARCHAR(20) DEFAULT 'BOOK ASAP',
    booked_tickets INT DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- Tickets Table
CREATE TABLE IF NOT EXISTS tickets (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    movie_id BIGINT NOT NULL,
    number_of_tickets INT NOT NULL,
    seat_numbers VARCHAR(500) NOT NULL,
    user_id BIGINT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (movie_id) REFERENCES movies(id) ON DELETE CASCADE
);

-- Sample data for testing
INSERT IGNORE INTO movies (movie_name, theatre_name, total_tickets, ticket_status, booked_tickets) VALUES
('Inception', 'PVR Cinemas', 100, 'BOOK ASAP', 0),
('The Dark Knight', 'INOX', 80, 'BOOK ASAP', 0),
('Interstellar', 'Cinepolis', 120, 'BOOK ASAP', 0),
('Avatar', 'Multiplex Cinemas', 150, 'BOOK ASAP', 0),
('Oppenheimer', 'Regal Theatres', 90, 'BOOK ASAP', 0),
('Dune: Part Two', 'IMAX Theater', 110, 'BOOK ASAP', 0),
('Barbie', 'Cinemark', 95, 'BOOK ASAP', 0),
('Killers of the Flower Moon', 'Alamo Drafthouse', 75, 'BOOK ASAP', 0);
