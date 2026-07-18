-- MySQL Database Schema for FLOWTool

-- Create tables --

CREATE TABLE IF NOT EXISTS `users` (
  `id` BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  `username` VARCHAR(255) NOT NULL UNIQUE,
  `password` VARCHAR(255) NOT NULL,
  `role` VARCHAR(50) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS `areas` (
  `id` BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  `area_name` VARCHAR(255) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS `procedures` (
  `id` BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  `area_id` BIGINT NOT NULL,
  `procedure_name` VARCHAR(255) NOT NULL,
  FOREIGN KEY (`area_id`) REFERENCES `areas`(`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS `projects_machines` (
  `id` BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  `name` VARCHAR(255) NOT NULL,
  `procedure_id` BIGINT,
  FOREIGN KEY (`procedure_id`) REFERENCES `procedures`(`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS `employees` (
  `id` BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  `user_id` BIGINT NOT NULL,
  `employee_name` VARCHAR(255) NOT NULL,
  `active` BOOLEAN NOT NULL,
  FOREIGN KEY (`user_id`) REFERENCES `users`(`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS `ops` (
  `id` BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  `user_id` BIGINT,
  `op_number` VARCHAR(255) NOT NULL UNIQUE,
  `route_sheet` VARCHAR(255) NOT NULL,
  `product_reference` VARCHAR(255) NOT NULL,
  `quantity` BIGINT NOT NULL,
  `project_machine_id` BIGINT,
  `priority` INT NOT NULL,
  `op_state` VARCHAR(255) NOT NULL,
  `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  `updated_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  FOREIGN KEY (`user_id`) REFERENCES `users`(`id`),
  FOREIGN KEY (`project_machine_id`) REFERENCES `projects_machines`(`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS `defects` (
  `id` BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  `defect_name` VARCHAR(255) NOT NULL,
  `defect_description` VARCHAR(255) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS `quotas` (
  `id` BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  `procedure_id` BIGINT NOT NULL,
  `project_machine_id` BIGINT,
  `seconds_per_unit` DECIMAL(7,3) NOT NULL,
  `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  `updated_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  FOREIGN KEY (`procedure_id`) REFERENCES `procedures`(`id`),
  FOREIGN KEY (`project_machine_id`) REFERENCES `projects_machines`(`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS `activities` (
  `id` BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  `activity_date` DATE NOT NULL,
  `time` INT NOT NULL,
  `procedure_id` BIGINT NOT NULL,
  `employee_id` BIGINT NOT NULL,
  `op_id` BIGINT,
  `project_machine_id` BIGINT,
  `real_quantity` BIGINT,
  `productive_minutes` BIGINT,
  `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  `updated_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  FOREIGN KEY (`project_machine_id`) REFERENCES `projects_machines`(`id`),
  FOREIGN KEY (`procedure_id`) REFERENCES `procedures`(`id`),
  FOREIGN KEY (`employee_id`) REFERENCES `employees`(`id`),
  FOREIGN KEY (`op_id`) REFERENCES `ops`(`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS `ncs` (
  `id` BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  `defect_id` BIGINT NOT NULL,
  `employee_id` BIGINT NOT NULL,
  `op_id` BIGINT NOT NULL,
  `quantity` INT,
  `nc_quantity` INT,
  `procedure_id` BIGINT,
  `project_machine_id` BIGINT,
  `product_reference` VARCHAR(255),
  `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  `updated_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  FOREIGN KEY (`defect_id`) REFERENCES `defects`(`id`),
  FOREIGN KEY (`employee_id`) REFERENCES `employees`(`id`),
  FOREIGN KEY (`op_id`) REFERENCES `ops`(`id`),
  FOREIGN KEY (`procedure_id`) REFERENCES `procedures`(`id`),
  FOREIGN KEY (`project_machine_id`) REFERENCES `projects_machines`(`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
