CREATE DATABASE IF NOT EXISTS lab_equipment
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE lab_equipment;

CREATE TABLE IF NOT EXISTS equipment (
    equipment_order BIGINT NOT NULL AUTO_INCREMENT UNIQUE,
    equipment_id VARCHAR(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci PRIMARY KEY,
    equipment_name VARCHAR(255) NOT NULL,
    category VARCHAR(100) NOT NULL,
    quantity INTEGER NOT NULL CHECK (quantity >= 0),
    availability VARCHAR(50) NOT NULL,
    location VARCHAR(255) NOT NULL
);

CREATE TABLE IF NOT EXISTS equipment_requests (
    queue_order BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    request_id VARCHAR(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL UNIQUE,
    equipment_id VARCHAR(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
    student_name VARCHAR(255) NOT NULL,
    requested_quantity INTEGER NOT NULL CHECK (requested_quantity > 0),
    status VARCHAR(20) NOT NULL CHECK (status IN ('PENDING', 'ALLOCATED', 'REJECTED'))
);
