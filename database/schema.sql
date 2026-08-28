-- Ocean Hazard Platform Database Schema
CREATE DATABASE IF NOT EXISTS ocean_hazard_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE ocean_hazard_db;

-- Users table
CREATE TABLE IF NOT EXISTS users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(150) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    phone VARCHAR(20),
    role ENUM('USER','MODERATOR','ADMIN') NOT NULL DEFAULT 'USER',
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_email (email),
    INDEX idx_role (role)
);

-- Hazard categories
CREATE TABLE IF NOT EXISTS hazard_categories (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL UNIQUE,
    description TEXT,
    icon VARCHAR(50),
    severity_level ENUM('LOW','MEDIUM','HIGH','CRITICAL') DEFAULT 'MEDIUM',
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Hazard reports
CREATE TABLE IF NOT EXISTS hazard_reports (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    category_id BIGINT NOT NULL,
    title VARCHAR(200) NOT NULL,
    description TEXT NOT NULL,
    latitude DECIMAL(10,7) NOT NULL,
    longitude DECIMAL(10,7) NOT NULL,
    location_name VARCHAR(255),
    severity ENUM('LOW','MEDIUM','HIGH','CRITICAL') NOT NULL DEFAULT 'MEDIUM',
    observed_at TIMESTAMP NOT NULL,
    status ENUM('PENDING','UNDER_REVIEW','VERIFIED','REJECTED','RESOLVED') NOT NULL DEFAULT 'PENDING',
    image_url VARCHAR(500),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    verified_at TIMESTAMP NULL,
    verified_by BIGINT NULL,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (category_id) REFERENCES hazard_categories(id),
    FOREIGN KEY (verified_by) REFERENCES users(id) ON DELETE SET NULL,
    INDEX idx_status (status),
    INDEX idx_severity (severity),
    INDEX idx_category (category_id),
    INDEX idx_location (latitude, longitude),
    INDEX idx_created_at (created_at),
    INDEX idx_user_id (user_id)
);

-- Report verifications
CREATE TABLE IF NOT EXISTS report_verifications (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    report_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    is_verified BOOLEAN NOT NULL DEFAULT TRUE,
    comment VARCHAR(500),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (report_id) REFERENCES hazard_reports(id) ON DELETE CASCADE,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    UNIQUE KEY unique_user_report (report_id, user_id)
);

-- Comments
CREATE TABLE IF NOT EXISTS comments (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    report_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    comment TEXT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (report_id) REFERENCES hazard_reports(id) ON DELETE CASCADE,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_report_id (report_id)
);

-- Notifications
CREATE TABLE IF NOT EXISTS notifications (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    report_id BIGINT NULL,
    title VARCHAR(200) NOT NULL,
    message TEXT NOT NULL,
    is_read BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (report_id) REFERENCES hazard_reports(id) ON DELETE SET NULL,
    INDEX idx_user_unread (user_id, is_read)
);

-- Audit logs
CREATE TABLE IF NOT EXISTS audit_logs (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NULL,
    action VARCHAR(100) NOT NULL,
    entity_type VARCHAR(50),
    entity_id BIGINT,
    description TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE SET NULL,
    INDEX idx_action (action),
    INDEX idx_created_at (created_at)
);

-- Seed hazard categories
INSERT INTO hazard_categories (name, description, icon, severity_level) VALUES
('Tsunami', 'Large ocean waves caused by seismic activity', 'waves', 'CRITICAL'),
('Cyclone', 'Tropical cyclone or hurricane activity', 'wind', 'CRITICAL'),
('Storm Surge', 'Abnormal rise in sea level during storms', 'cloud-rain', 'HIGH'),
('High Waves', 'Unusually high wave activity', 'waves', 'HIGH'),
('Rip Current', 'Strong narrow current flowing away from shore', 'arrow-right', 'HIGH'),
('Strong Current', 'Unusually strong ocean currents', 'navigation', 'MEDIUM'),
('Marine Pollution', 'Chemical or biological ocean pollution', 'alert-triangle', 'HIGH'),
('Oil Spill', 'Oil contamination in ocean waters', 'droplet', 'CRITICAL'),
('Floating Debris', 'Large amounts of floating waste or debris', 'trash', 'MEDIUM'),
('Marine Animal', 'Dangerous marine animal sighting', 'fish', 'MEDIUM'),
('Coral Reef Damage', 'Damage to coral reef ecosystems', 'anchor', 'MEDIUM'),
('Coastal Flooding', 'Flooding of coastal areas', 'home', 'HIGH'),
('Navigation Hazard', 'Hazard to ships and boats', 'ship', 'HIGH'),
('Other', 'Other ocean-related hazard', 'alert-circle', 'LOW');

-- Seed users (passwords are BCrypt hashed)
-- admin@oceanhazard.com / Admin@123
INSERT INTO users (name, email, password, phone, role, is_active) VALUES
('Admin User', 'admin@oceanhazard.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', '+91-9000000001', 'ADMIN', TRUE),
-- moderator@oceanhazard.com / Moderator@123
('Moderator User', 'moderator@oceanhazard.com', '$2a$10$8K1p/a0dR1xqM8K3Qe6MIuSDkCj1l4.4e6Qe6MIuSDkCj1l4.4e6Q', '+91-9000000002', 'MODERATOR', TRUE),
-- user@oceanhazard.com / User@123
('Demo User', 'user@oceanhazard.com', '$2a$10$ixlPY3AAd4ty1l6T2pB7oOiG8RF56GY.dn/I3NqmDTi4/3DqJ6tGi', '+91-9000000003', 'USER', TRUE),
('Ravi Kumar', 'ravi@example.com', '$2a$10$ixlPY3AAd4ty1l6T2pB7oOiG8RF56GY.dn/I3NqmDTi4/3DqJ6tGi', '+91-9000000004', 'USER', TRUE),
('Priya Nair', 'priya@example.com', '$2a$10$ixlPY3AAd4ty1l6T2pB7oOiG8RF56GY.dn/I3NqmDTi4/3DqJ6tGi', '+91-9000000005', 'USER', TRUE);

-- Sample hazard reports
INSERT INTO hazard_reports (user_id, category_id, title, description, latitude, longitude, location_name, severity, observed_at, status) VALUES
(3, 4, '[DEMO] High Waves Near Marina Beach', 'Strong waves observed near the shoreline at Marina Beach. Waves reaching 3-4 meters. Fishermen advised to stay away.', 13.0500, 80.2824, 'Marina Beach, Chennai', 'HIGH', '2024-01-15 08:30:00', 'VERIFIED'),
(4, 9, '[DEMO] Floating Debris Near Fishing Area', 'Large amount of floating plastic debris observed near the fishing harbor. Debris spread over 500m radius.', 13.0827, 80.2707, 'Chennai Fishing Harbor', 'MEDIUM', '2024-01-16 10:00:00', 'VERIFIED'),
(5, 5, '[DEMO] Strong Rip Current Warning', 'Strong outward current observed near the beach. Two swimmers had to be rescued. Area should be cordoned off.', 8.4875, 76.9525, 'Kovalam Beach, Kerala', 'HIGH', '2024-01-17 14:00:00', 'VERIFIED'),
(3, 8, '[DEMO] Oil Spill Detected', 'Visible oil slick observed on the water surface near the port area. Spreading towards the shore.', 18.9220, 72.8347, 'Mumbai Port Area', 'CRITICAL', '2024-01-18 09:00:00', 'UNDER_REVIEW'),
(4, 6, '[DEMO] Unusual Strong Currents', 'Unusually strong currents reported by local fishermen. Boats having difficulty navigating.', 15.8281, 80.4480, 'Machilipatnam, Andhra Pradesh', 'MEDIUM', '2024-01-19 07:00:00', 'PENDING'),
(5, 7, '[DEMO] Marine Pollution Alert', 'Chemical discharge observed near the industrial area. Water has unusual color and odor.', 9.9312, 76.2673, 'Kochi Industrial Zone, Kerala', 'HIGH', '2024-01-20 11:00:00', 'VERIFIED'),
(3, 12, '[DEMO] Coastal Flooding Warning', 'Low-lying coastal areas experiencing flooding due to high tide combined with heavy rainfall.', 11.0168, 76.9558, 'Coimbatore Coastal Area', 'HIGH', '2024-01-21 16:00:00', 'RESOLVED'),
(4, 13, '[DEMO] Navigation Hazard - Submerged Rocks', 'Submerged rocks visible at low tide near the harbor entrance. Risk to small boats.', 13.0827, 80.2707, 'Chennai Harbor Entrance', 'MEDIUM', '2024-01-22 06:00:00', 'VERIFIED');

-- Sample verifications
INSERT INTO report_verifications (report_id, user_id, is_verified, comment) VALUES
(1, 4, TRUE, 'Confirmed - saw the waves myself'),
(1, 5, TRUE, 'Local news also reported this'),
(2, 3, TRUE, 'Debris visible from the pier'),
(3, 4, TRUE, 'Witnessed the rescue operation'),
(6, 3, TRUE, 'Confirmed pollution visible');

-- Sample comments
INSERT INTO comments (report_id, user_id, comment) VALUES
(1, 4, 'Authorities have been notified. Beach is now closed.'),
(1, 5, 'Please stay away from the beach until further notice.'),
(2, 3, 'Coast guard has been informed about the debris.'),
(6, 4, 'Environmental agency has been alerted.');

-- Sample notifications
INSERT INTO notifications (user_id, report_id, title, message, is_read) VALUES
(3, 1, 'Report Verified', 'Your report "High Waves Near Marina Beach" has been verified by moderators.', FALSE),
(3, 7, 'Report Resolved', 'Your report "Coastal Flooding Warning" has been marked as resolved.', TRUE),
(4, 2, 'Report Verified', 'Your report "Floating Debris Near Fishing Area" has been verified.', FALSE),
(5, 3, 'Report Verified', 'Your report "Strong Rip Current Warning" has been verified.', TRUE);
