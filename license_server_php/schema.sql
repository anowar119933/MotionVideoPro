-- Motion Video License Server (MySQL / MariaDB)
-- Import this file once in cPanel -> phpMyAdmin

CREATE TABLE IF NOT EXISTS `admins` (
    `id` INT UNSIGNED NOT NULL AUTO_INCREMENT,
    `username` VARCHAR(64) NOT NULL,
    `password_hash` VARCHAR(255) NOT NULL,
    `created_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uniq_admin_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `license_requests` (
    `id` INT UNSIGNED NOT NULL AUTO_INCREMENT,
    `phone` VARCHAR(20) NOT NULL,
    `customer_name` VARCHAR(120) NULL DEFAULT NULL,
    `device_id` VARCHAR(128) NULL DEFAULT NULL,
    `device_model` VARCHAR(120) NULL DEFAULT NULL,
    `first_ip` VARCHAR(45) NULL DEFAULT NULL,
    `last_ip` VARCHAR(45) NULL DEFAULT NULL,
    `status` ENUM('pending', 'approved', 'rejected', 'blocked') NOT NULL DEFAULT 'pending',
    `failed_attempts` INT UNSIGNED NOT NULL DEFAULT 0,
    `session_token_hash` CHAR(64) NULL DEFAULT NULL,
    `notes` VARCHAR(255) NULL DEFAULT NULL,
    `approved_at` DATETIME NULL DEFAULT NULL,
    `blocked_at` DATETIME NULL DEFAULT NULL,
    `created_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uniq_license_phone` (`phone`),
    KEY `idx_license_status` (`status`),
    KEY `idx_license_device` (`device_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `attempt_logs` (
    `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    `phone` VARCHAR(20) NOT NULL,
    `device_id` VARCHAR(128) NULL DEFAULT NULL,
    `device_model` VARCHAR(120) NULL DEFAULT NULL,
    `ip_address` VARCHAR(45) NOT NULL,
    `event_type` VARCHAR(40) NOT NULL,
    `detail` VARCHAR(255) NULL DEFAULT NULL,
    `created_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_attempt_phone` (`phone`),
    KEY `idx_attempt_ip_time` (`ip_address`, `created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
