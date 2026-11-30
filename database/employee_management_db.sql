-- phpMyAdmin SQL Dump
-- version 5.2.1
-- https://www.phpmyadmin.net/
--
-- Host: 127.0.0.1
-- Generation Time: Nov 30, 2026 at 01:00 PM
-- Server version: 10.4.32-MariaDB
-- PHP Version: 8.1.25

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- Database: `employee_management_db`
--

-- --------------------------------------------------------

--
-- Table structure for table `attendance`
--

CREATE TABLE `attendance` (
  `attendance_id` int(11) NOT NULL,
  `employee_id` int(11) NOT NULL,
  `attendance_date` date NOT NULL,
  `time_in` time DEFAULT NULL,
  `time_out` time DEFAULT NULL,
  `attendance_status` varchar(30) NOT NULL,
  `is_archived` tinyint(4) NOT NULL DEFAULT 0
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `attendance`
--

INSERT INTO `attendance` (`attendance_id`, `employee_id`, `attendance_date`, `time_in`, `time_out`, `attendance_status`, `is_archived`) VALUES
(1, 1, '2026-11-24', '08:00:00', '17:00:00', 'Present', 0),
(2, 2, '2026-11-24', '08:30:00', '17:00:00', 'Late', 0),
(3, 3, '2026-11-24', '08:00:00', '17:00:00', 'Present', 0),
(4, 4, '2026-11-24', NULL, NULL, 'Absent', 0),
(5, 5, '2026-11-24', '08:15:00', '17:00:00', 'Late', 0),
(6, 4, '2026-11-30', '08:30:00', NULL, 'PRESENT', 0),
(7, 3, '2026-11-30', '14:12:00', '14:12:00', 'LATE', 0),
(8, 5, '2026-11-30', '16:48:00', '16:48:00', 'Late', 0);

-- --------------------------------------------------------

--
-- Table structure for table `departments`
--

CREATE TABLE `departments` (
  `department_id` int(11) NOT NULL,
  `department_name` varchar(100) NOT NULL,
  `description` varchar(255) NOT NULL,
  `is_archived` tinyint(4) NOT NULL DEFAULT 0
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `departments`
--

INSERT INTO `departments` (`department_id`, `department_name`, `description`, `is_archived`) VALUES
(1, 'Human Resources', 'Handles employee concerns', 0),
(2, 'Information Technology', 'Manages technology', 0),
(3, 'Finance', 'Handles financial records', 0),
(4, 'Operations', 'Handles daily operations', 0),
(5, 'Marketing', 'Handles marketing activities', 0),
(6, 'Accounting', 'Handles accounting records', 0);

-- --------------------------------------------------------

--
-- Table structure for table `employees`
--

CREATE TABLE `employees` (
  `employee_id` int(11) NOT NULL,
  `first_name` varchar(100) NOT NULL,
  `middle_name` varchar(200) DEFAULT NULL,
  `last_name` varchar(200) NOT NULL,
  `birthday` date NOT NULL,
  `contact_number` varchar(50) NOT NULL,
  `email` varchar(150) NOT NULL,
  `hire_date` date NOT NULL,
  `department_id` int(11) NOT NULL,
  `position_id` int(11) NOT NULL,
  `address` varchar(300) NOT NULL,
  `employment_status` varchar(50) NOT NULL,
  `leave_credits` int(11) NOT NULL DEFAULT 0,
  `is_archived` tinyint(4) NOT NULL DEFAULT 0
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `employees`
--

INSERT INTO `employees` (`employee_id`, `first_name`, `middle_name`, `last_name`, `birthday`, `contact_number`, `email`, `hire_date`, `department_id`, `position_id`, `address`, `employment_status`, `leave_credits`, `is_archived`) VALUES
(1, 'Maria', '', 'Santos', '1998-05-15', '09171234567', 'maria.santos@gmail.com', '2024-01-15', 1, 2, 'Quezon City', 'Active', 7, 0),
(2, 'Juan', 'Reyes', 'Dela Cruz', '1995-08-20', '09181234567', 'juan.delacruz@gmail.com', '2023-06-01', 2, 3, 'Manila', 'Active', 10, 1),
(3, 'Angel', 'Garcia', 'Reyes', '1999-03-10', '09191234567', 'angel.reyes@yahoo.com', '2024-03-18', 3, 4, 'Makati City', 'Active', 9, 0),
(4, 'Mark', '', 'Uy', '1993-11-25', '09201234567', 'mark.uy@gmail.com', '2022-09-12', 4, 1, 'Pasig City', 'Active', 10, 0),
(5, 'Nicole', 'Lim', 'Mendoza', '2000-07-05', '09211234567', 'nicole.mendoza@yahoo.com', '2025-02-03', 5, 5, 'Caloocan City', 'Active', 8, 0),
(6, 'Aljane', 'Escaña', 'Labin', '1998-02-10', '09123456789', 'aljanejoysis@gmail.com', '2026-10-13', 3, 5, 'Malabon', 'Single', 10, 1),
(7, 'Neil', NULL, 'Francisco', '1998-02-11', '09233251034', 'neiljoysis@gmail.com', '2026-11-30', 3, 3, 'Caloocan', 'Single', 8, 0);

-- --------------------------------------------------------

--
-- Table structure for table `leaves`
--

CREATE TABLE `leaves` (
  `leave_id` int(11) NOT NULL,
  `employee_id` int(11) NOT NULL,
  `leave_type` varchar(50) NOT NULL,
  `start_date` date NOT NULL,
  `end_date` date NOT NULL,
  `reason` text DEFAULT NULL,
  `status` varchar(30) NOT NULL DEFAULT 'Pending',
  `date_requested` datetime DEFAULT current_timestamp(),
  `is_archived` tinyint(4) NOT NULL DEFAULT 0
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `leaves`
--

INSERT INTO `leaves` (`leave_id`, `employee_id`, `leave_type`, `start_date`, `end_date`, `reason`, `status`, `date_requested`, `is_archived`) VALUES
(1, 1, 'Vacation Leave', '2026-12-10', '2026-12-12', 'Family vacation', 'Approved', '2026-11-24 21:30:26', 0),
(2, 2, 'Sick Leave', '2026-11-25', '2026-11-26', 'Not feeling well', 'Pending', '2026-11-24 21:30:26', 0),
(3, 3, 'Emergency Leave', '2026-12-01', '2026-12-01', 'Family emergency', 'Approved', '2026-11-24 21:30:26', 0),
(4, 4, 'Vacation Leave', '2026-12-20', '2026-12-22', 'Personal vacation', 'Pending', '2026-11-24 21:30:26', 0),
(5, 5, 'emergency', '2026-12-01', '2026-12-02', 'Emergency', 'Approved', '2026-11-30 15:51:44', 0),
(6, 5, 'sick', '2026-11-30', '2026-11-30', 'Sick', 'Pending', '2026-11-30 16:48:55', 0),
(7, 3, 'Sick', '2026-11-30', '2026-11-30', 'Sick', 'Pending', '2026-11-30 16:50:51', 0);

-- --------------------------------------------------------

--
-- Table structure for table `positions`
--

CREATE TABLE `positions` (
  `position_id` int(11) NOT NULL,
  `position_name` varchar(100) NOT NULL,
  `description` varchar(255) DEFAULT NULL,
  `salary` decimal(10,2) NOT NULL,
  `is_archived` tinyint(4) NOT NULL DEFAULT 0
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `positions`
--

INSERT INTO `positions` (`position_id`, `position_name`, `description`, `salary`, `is_archived`) VALUES
(1, 'Manager', 'Manages the department', 35000.00, 0),
(2, 'HR Assistant', 'Handles employee records', 20000.00, 0),
(3, 'IT Support', 'Provides technical support', 25000.00, 0),
(4, 'Accountant', 'Handles financial transactions', 28000.00, 0),
(5, 'Staff', 'General office duties', 18000.00, 0),
(6, 'Assistant', 'Assisting general task', 18500.00, 0);

-- --------------------------------------------------------

--
-- Table structure for table `users`
--

CREATE TABLE `users` (
  `user_id` int(11) NOT NULL,
  `username` varchar(50) NOT NULL,
  `password` varchar(255) NOT NULL,
  `role` varchar(30) NOT NULL DEFAULT 'HR',
  `employee_id` int(11) DEFAULT NULL,
  `is_archived` int(11) NOT NULL DEFAULT 0
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `users`
--

INSERT INTO `users` (`user_id`, `username`, `password`, `role`, `employee_id`, `is_archived`) VALUES
(1, 'admin', '$2a$10$Zyk.HKlYZ6kzuOALler.nu/do87aOecowq00ypXzyYLCRlRvGq29.', 'Admin', NULL, 0),
(2, 'hrstaff', '$2a$10$UB15Qn7ILFLAu8FuKUbW/.XWHRC1w9DKSq2HytCpUyMb8jCzf6nja', 'HR Staff', 2, 0),
(3, 'employee01', '$2a$10$2WRfwVULDQfqXJvZXHXg8OYDOaFQgYf5m8kGhzhhH2sSfNGCyWIUW', 'Employee', 3, 0),
(4, 'employee02', '$2a$10$7fBPzOs7faNMdHCp1A/gqOGwVy4mg8lBCtOuWrrFzL.Unu9qmQ9D2', 'Employee', 4, 1),
(15, 'aljane', 'aljane123', 'Admin', 6, 0),
(16, 'alj', '$2a$10$r3AVkWkUTl9yppcxIDoRReuLNA9ptv6HJ/2FYS2pXCTWYj.UPNcI.', 'Employee', NULL, 1),
(17, 'aljane000', '$2a$10$N7sT/8YJIUhamVMFkl8wH.dCEHXy87GAujku..X2FiDbppuhikACS', 'HR Staff', NULL, 1),
(18, 'Ash', '$2a$10$aqDqDi3TNWGVH5sFeOUBv.qOecrvqr9ZuUddUXxTawMYB2IPJVbdK', 'HR Staff', NULL, 1),
(19, 'nicole', '$2a$10$DMyoCJo4NSlNYZlbDZnxF.zX.Ev1A0q.tAlZAFJB9qlMVMsZIBsIG', 'Employee', 5, 0),
(20, 'mark', '$2a$10$UniFNFfMN9ebSkleAwJRI.airqVmqMHsJcwGlTlIDAUd3Wvbp2b.C', 'HR Staff', NULL, 0),
(21, 'neil', '$2a$10$nOgqPpAalCr9V4hZ9rs7dOBXmgBD0ABEz/LksWYTy7nOk32aVZ0Si', 'Employee', NULL, 0);

--
-- Indexes for dumped tables
--

--
-- Indexes for table `attendance`
--
ALTER TABLE `attendance`
  ADD PRIMARY KEY (`attendance_id`),
  ADD UNIQUE KEY `employee_id` (`employee_id`,`attendance_date`);

--
-- Indexes for table `departments`
--
ALTER TABLE `departments`
  ADD PRIMARY KEY (`department_id`);

--
-- Indexes for table `employees`
--
ALTER TABLE `employees`
  ADD PRIMARY KEY (`employee_id`),
  ADD UNIQUE KEY `email` (`email`),
  ADD KEY `fk_employees_department` (`department_id`),
  ADD KEY `fk_employees_position` (`position_id`);

--
-- Indexes for table `leaves`
--
ALTER TABLE `leaves`
  ADD PRIMARY KEY (`leave_id`),
  ADD KEY `fk_leaves_employee` (`employee_id`);

--
-- Indexes for table `positions`
--
ALTER TABLE `positions`
  ADD PRIMARY KEY (`position_id`);

--
-- Indexes for table `users`
--
ALTER TABLE `users`
  ADD PRIMARY KEY (`user_id`),
  ADD UNIQUE KEY `username` (`username`),
  ADD KEY `fk_users_employee` (`employee_id`);

--
-- AUTO_INCREMENT for dumped tables
--

--
-- AUTO_INCREMENT for table `attendance`
--
ALTER TABLE `attendance`
  MODIFY `attendance_id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=9;

--
-- AUTO_INCREMENT for table `departments`
--
ALTER TABLE `departments`
  MODIFY `department_id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=8;

--
-- AUTO_INCREMENT for table `employees`
--
ALTER TABLE `employees`
  MODIFY `employee_id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=8;

--
-- AUTO_INCREMENT for table `leaves`
--
ALTER TABLE `leaves`
  MODIFY `leave_id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=8;

--
-- AUTO_INCREMENT for table `positions`
--
ALTER TABLE `positions`
  MODIFY `position_id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=7;

--
-- AUTO_INCREMENT for table `users`
--
ALTER TABLE `users`
  MODIFY `user_id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=22;

--
-- Constraints for dumped tables
--

--
-- Constraints for table `attendance`
--
ALTER TABLE `attendance`
  ADD CONSTRAINT `fk_attendance_employee` FOREIGN KEY (`employee_id`) REFERENCES `employees` (`employee_id`);

--
-- Constraints for table `employees`
--
ALTER TABLE `employees`
  ADD CONSTRAINT `fk_employees_department` FOREIGN KEY (`department_id`) REFERENCES `departments` (`department_id`),
  ADD CONSTRAINT `fk_employees_position` FOREIGN KEY (`position_id`) REFERENCES `positions` (`position_id`);

--
-- Constraints for table `leaves`
--
ALTER TABLE `leaves`
  ADD CONSTRAINT `fk_leaves_employee` FOREIGN KEY (`employee_id`) REFERENCES `employees` (`employee_id`);

--
-- Constraints for table `users`
--
ALTER TABLE `users`
  ADD CONSTRAINT `fk_users_employee` FOREIGN KEY (`employee_id`) REFERENCES `employees` (`employee_id`);
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
