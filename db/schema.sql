-- MySQL schema for GesMarche

CREATE DATABASE IF NOT EXISTS gesmarche CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE gesmarche;

CREATE TABLE IF NOT EXISTS users (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  username VARCHAR(100) NOT NULL UNIQUE,
  password_hash VARCHAR(255) NOT NULL,
  role VARCHAR(20) NOT NULL
);

CREATE TABLE IF NOT EXISTS infrastructures (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  nom VARCHAR(150) NOT NULL,
  type VARCHAR(50) NOT NULL,
  statut VARCHAR(50) NOT NULL,
  zone VARCHAR(100) NOT NULL,
  adresse VARCHAR(255),
  latitude DOUBLE(10,7),
  longitude DOUBLE(10,7)
);

CREATE TABLE IF NOT EXISTS equipements (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  nom VARCHAR(150) NOT NULL,
  description VARCHAR(255),
  type VARCHAR(50) NOT NULL,
  statut VARCHAR(50) NOT NULL,
  occupant VARCHAR(150),
  redevance INT,
  infrastructure_id BIGINT NOT NULL,
  CONSTRAINT fk_equipement_infrastructure FOREIGN KEY (infrastructure_id) REFERENCES infrastructures(id) ON DELETE RESTRICT ON UPDATE CASCADE
);

-- Seed example admin and supervisor (passwords are bcrypt hashes for 'admin123' and 'super123')
INSERT INTO users (username, password_hash, role) VALUES
  ('admin', '$2a$10$Z0TQJ5Gk4cQk3H7v2QKJBeXW3lvaJ0s7mD2k2dGQb9n8Y7kR4lD1y', 'ADMIN')
  ON DUPLICATE KEY UPDATE username = username;

INSERT INTO users (username, password_hash, role) VALUES
  ('supervisor', '$2a$10$wA7h9fQbE2m4s9tG7VqZCu8sP5rV8q4sY0FQwqz3C6Y3R9B2KxU8K', 'SUPERVISOR')
  ON DUPLICATE KEY UPDATE username = username;


