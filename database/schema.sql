-- ==============================================================
-- PawsFind - Pet Adoption Management System
-- MySQL Database Schema strictly based on Firestore Collections & Rules:
-- 1. users
-- 2. shelters
-- 3. adopters
-- 4. pets
-- 5. adoptions
-- 6. medicalhistory
-- 7. vaccination
-- ==============================================================
DROP DATABASE IF EXISTS `pawsfind_db`;

CREATE DATABASE IF NOT EXISTS `pawsfind_db`
  DEFAULT CHARACTER SET utf8mb4
  DEFAULT COLLATE utf8mb4_unicode_ci;

USE `pawsfind_db`;

-- --------------------------------------------------------------
-- 1. Base User Records (`users`)
-- Represents request.auth / users collection
-- --------------------------------------------------------------
CREATE TABLE `users` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `email` VARCHAR(255) NOT NULL UNIQUE,
  `password` VARCHAR(255) NOT NULL,
  `role` VARCHAR(50) NOT NULL, -- 'shelter' or 'adopter'
  `name` VARCHAR(255) DEFAULT NULL,
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- --------------------------------------------------------------
-- 2. Shelter Profiles (`shelters`)
-- Publicly readable; writable only by shelter owner
-- --------------------------------------------------------------
CREATE TABLE `shelters` (
  `id` BIGINT NOT NULL,
  `name` VARCHAR(255) NOT NULL,
  `owner_name` VARCHAR(255) DEFAULT NULL,
  `email` VARCHAR(255) NOT NULL,
  `phone` VARCHAR(50) DEFAULT NULL,
  `address` VARCHAR(255) DEFAULT NULL,
  `city` VARCHAR(100) DEFAULT NULL,
  `state` VARCHAR(100) DEFAULT NULL,
  `citypin` VARCHAR(50) DEFAULT NULL,
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  CONSTRAINT `fk_shelters_user` FOREIGN KEY (`id`) REFERENCES `users` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- --------------------------------------------------------------
-- 3. Adopter Profiles (`adopters`)
-- Authenticated read; writable only by adopter owner
-- --------------------------------------------------------------
CREATE TABLE `adopters` (
  `id` BIGINT NOT NULL,
  `name` VARCHAR(255) NOT NULL,
  `email` VARCHAR(255) NOT NULL,
  `phone` VARCHAR(50) DEFAULT NULL,
  `address` VARCHAR(255) DEFAULT NULL,
  `city` VARCHAR(100) DEFAULT NULL,
  `state` VARCHAR(100) DEFAULT NULL,
  `citypin` VARCHAR(50) DEFAULT NULL,
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  CONSTRAINT `fk_adopters_user` FOREIGN KEY (`id`) REFERENCES `users` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- --------------------------------------------------------------
-- 4. Pet Listings (`pets`)
-- Publicly readable; create/update/delete by owning shelter
-- --------------------------------------------------------------
CREATE TABLE `pets` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `name` VARCHAR(255) NOT NULL,
  `species` VARCHAR(100) NOT NULL,
  `breed` VARCHAR(255) DEFAULT NULL,
  `age` INT DEFAULT NULL,
  `weight` DOUBLE DEFAULT NULL,
  `gender` VARCHAR(50) DEFAULT 'Male',
  `description` TEXT DEFAULT NULL,
  `photo_url` VARCHAR(1000) DEFAULT NULL,
  `status` VARCHAR(50) NOT NULL DEFAULT 'Available', -- 'Available' or 'Adopted'
  `shelter_id` BIGINT NOT NULL,
  `shelter_name` VARCHAR(255) DEFAULT NULL,
  `shelter_city` VARCHAR(100) DEFAULT NULL,
  `shelter_owner_name` VARCHAR(255) DEFAULT NULL,
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_pets_species` (`species`),
  KEY `idx_pets_status` (`status`),
  KEY `idx_pets_shelter_id` (`shelter_id`),
  CONSTRAINT `fk_pets_shelter` FOREIGN KEY (`shelter_id`) REFERENCES `shelters` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- --------------------------------------------------------------
-- 5. Adoption Applications (`adoptions`)
-- Read: adopter or shelter; create: adopter; update: shelter; delete: adopter
-- --------------------------------------------------------------
CREATE TABLE `adoptions` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `pet_id` BIGINT NOT NULL,
  `pet_name` VARCHAR(255) DEFAULT NULL,
  `adopter_id` BIGINT NOT NULL,
  `adopter_name` VARCHAR(255) DEFAULT NULL,
  `adopter_email` VARCHAR(255) DEFAULT NULL,
  `shelter_id` BIGINT NOT NULL,
  `status` VARCHAR(50) NOT NULL DEFAULT 'Pending', -- 'Pending', 'Approved', 'Rejected'
  `date` DATETIME DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_adoptions_adopter_id` (`adopter_id`),
  KEY `idx_adoptions_shelter_id` (`shelter_id`),
  KEY `idx_adoptions_pet_id` (`pet_id`),
  CONSTRAINT `fk_adoptions_pet` FOREIGN KEY (`pet_id`) REFERENCES `pets` (`id`) ON DELETE CASCADE,
  CONSTRAINT `fk_adoptions_adopter` FOREIGN KEY (`adopter_id`) REFERENCES `adopters` (`id`) ON DELETE CASCADE,
  CONSTRAINT `fk_adoptions_shelter` FOREIGN KEY (`shelter_id`) REFERENCES `shelters` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- --------------------------------------------------------------
-- 6. Medical Records (`medicalhistory`)
-- Publicly readable; create/update/delete by pet's shelter
-- --------------------------------------------------------------
CREATE TABLE `medicalhistory` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `pet_id` BIGINT NOT NULL,
  `medical_condition` VARCHAR(255) NOT NULL,
  `treatment` TEXT DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_med_pet_id` (`pet_id`),
  CONSTRAINT `fk_med_pet` FOREIGN KEY (`pet_id`) REFERENCES `pets` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- --------------------------------------------------------------
-- 7. Vaccination Records (`vaccination`)
-- Publicly readable; create/update/delete by pet's shelter
-- --------------------------------------------------------------
CREATE TABLE `vaccination` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `pet_id` BIGINT NOT NULL,
  `vaccin_type` VARCHAR(255) NOT NULL,
  `date` DATE DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_vac_pet_id` (`pet_id`),
  CONSTRAINT `fk_vac_pet` FOREIGN KEY (`pet_id`) REFERENCES `pets` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ==============================================================
-- INITIAL SEED DATA
-- Default Passwords:
-- 'shelter123' / 'adopter123'
-- ==============================================================

-- 1. Base Users
INSERT INTO `users` (`id`, `email`, `password`, `role`, `name`, `created_at`) VALUES
(1, 'shelter@pawsfind.com', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi', 'shelter', 'Happy Paws Rescue', NOW()),
(2, 'adopter@pawsfind.com', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi', 'adopter', 'Alex Rivera', NOW());

-- 2. Shelter Profile
INSERT INTO `shelters` (`id`, `name`, `owner_name`, `email`, `phone`, `address`, `city`, `state`, `citypin`, `created_at`) VALUES
(1, 'Happy Paws Rescue', 'Sarah Jenkins', 'shelter@pawsfind.com', '9876543210', '42 Blossom Valley Lane', 'Seattle', 'Washington', '98101', NOW());

-- 3. Adopter Profile
INSERT INTO `adopters` (`id`, `name`, `email`, `phone`, `address`, `city`, `state`, `citypin`, `created_at`) VALUES
(2, 'Alex Rivera', 'adopter@pawsfind.com', '9123456780', '742 Evergreen Terrace', 'Seattle', 'Washington', '98104', NOW());

-- 4. Pets
INSERT INTO `pets` (`id`, `name`, `species`, `breed`, `age`, `weight`, `gender`, `description`, `photo_url`, `status`, `shelter_id`, `shelter_name`, `shelter_city`, `shelter_owner_name`, `created_at`) VALUES
(1, 'Luna', 'Dog', 'Golden Retriever', 2, 28.5, 'Female', 'Luna is an energetic, affectionate golden retriever who loves playing fetch and splashing in puddles. Friendly with kids and other dogs.', 'https://images.unsplash.com/photo-1552053831-71594a27632d?auto=format&fit=crop&w=700&q=80', 'Available', 1, 'Happy Paws Rescue', 'Seattle', 'Sarah Jenkins', NOW()),
(2, 'Milo', 'Cat', 'British Shorthair', 3, 4.8, 'Male', 'Milo is a calm, dignified indoor cat who enjoys sunbeams, soft purrs, and quiet companionship. Litter trained and very tidy.', 'https://images.unsplash.com/photo-1514888286974-6c03e2ca1dba?auto=format&fit=crop&w=700&q=80', 'Available', 1, 'Happy Paws Rescue', 'Seattle', 'Sarah Jenkins', NOW()),
(3, 'Barnaby', 'Rabbit', 'Holland Lop', 1, 1.7, 'Male', 'Barnaby is an adorable fluffy lop-eared rabbit who adores fresh parsley, hay tunnels, and gentle head scratches.', 'https://images.unsplash.com/photo-1585110396000-c9ffd4e4b308?auto=format&fit=crop&w=700&q=80', 'Available', 1, 'Happy Paws Rescue', 'Seattle', 'Sarah Jenkins', NOW()),
(4, 'Bella', 'Dog', 'French Bulldog', 4, 11.2, 'Female', 'Bella is a sweet and gentle Frenchie. She loves lap naps, short park walks, and snoozing beside you while you work.', 'https://images.unsplash.com/photo-1583511655857-d19b40a7a54e?auto=format&fit=crop&w=700&q=80', 'Adopted', 1, 'Happy Paws Rescue', 'Seattle', 'Sarah Jenkins', NOW()),
(5, 'Pip', 'Guinea Pig', 'Abyssinian', 1, 0.9, 'Male', 'Pip is a joyful guinea pig known for singing cheerful wheeks whenever bell peppers appear. Very social and healthy.', 'https://images.unsplash.com/photo-1548767797-d8c844163c4c?auto=format&fit=crop&w=700&q=80', 'Available', 1, 'Happy Paws Rescue', 'Seattle', 'Sarah Jenkins', NOW()),
(6, 'Mango', 'Bird', 'Sun Conure', 2, 0.12, 'Male', 'Mango is vibrant, intelligent, and curious. Loves sitting on shoulders and mimicking soft whistles.', 'https://images.unsplash.com/photo-1552728089-57bdde30beb3?auto=format&fit=crop&w=700&q=80', 'Available', 1, 'Happy Paws Rescue', 'Seattle', 'Sarah Jenkins', NOW());

-- 5. Medical History
INSERT INTO `medicalhistory` (`id`, `pet_id`, `medical_condition`, `treatment`) VALUES
(1, 1, 'Spayed', 'Routine neuter surgery completed smoothly without complications.'),
(2, 4, 'Mild Allergy', 'Responded well to hypoallergenic diet and routine bathing.');

-- 6. Vaccination Records
INSERT INTO `vaccination` (`id`, `pet_id`, `vaccin_type`, `date`) VALUES
(1, 1, 'Rabies', '2026-05-10'),
(2, 1, 'DHPP (Distemper, Parvo)', '2026-07-15'),
(3, 2, 'FVRCP', '2026-06-01'),
(4, 2, 'Feline Leukemia', '2026-06-01'),
(5, 4, 'Rabies', '2026-08-20');

-- 7. Adoption Applications
INSERT INTO `adoptions` (`id`, `pet_id`, `pet_name`, `adopter_id`, `adopter_name`, `adopter_email`, `shelter_id`, `status`, `date`) VALUES
(1, 1, 'Luna', 2, 'Alex Rivera', 'adopter@pawsfind.com', 1, 'Pending', NOW());
