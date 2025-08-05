-- phpMyAdmin SQL Dump
-- version 5.2.1
-- https://www.phpmyadmin.net/
--
-- Host: 127.0.0.1:3306
-- Generation Time: Jul 20, 2025 at 12:30 PM
-- Server version: 8.3.0
-- PHP Version: 8.2.18

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- Database: `busreservationsystem`
--

-- --------------------------------------------------------

--
-- Table structure for table `bookings`
--

DROP TABLE IF EXISTS `bookings`;
CREATE TABLE IF NOT EXISTS `bookings` (
  `booking_id` varchar(20) DEFAULT NULL,
  `bus_number` varchar(10) DEFAULT NULL,
  `seat_no` varchar(5) DEFAULT NULL,
  `customer_email` varchar(100) DEFAULT NULL,
  `booking_time` datetime DEFAULT NULL
) ENGINE=MyISAM DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

--
-- Dumping data for table `bookings`
--

INSERT INTO `bookings` (`booking_id`, `bus_number`, `seat_no`, `customer_email`, `booking_time`) VALUES
('b89f5cef', 'BUS123', 'S38', 'john@example.com', '2025-07-10 03:41:43'),
('18b7b19b', 'BUS123', 'S9', 'john@example.com', '2025-07-10 03:57:55'),
('bfd8ac31', 'BUS123', 'S18', 'john@example.com', '2025-07-10 03:59:25'),
('96fb4749', 'BUS123', 'S26', 'john@example.com', '2025-07-10 03:59:55'),
('d8972b6c', '1000', 'S7', 'lahiru@gmail.com', '2025-07-12 01:16:38'),
('31b15346', '1001', 'S38', 'lahiru@gmail.com', '2025-07-11 00:39:54'),
('2c1134b0', 'BUS123', 'S34', 'john@example.com', '2025-07-11 00:48:28'),
('44828038', 'BUS123', 'S39', 'test@example.com', '2025-07-11 03:21:06'),
('5d7830bb', 'BUS123', 'S35', 'test@example.com', '2025-07-11 03:21:26'),
('9ea954a8', '1000', 'S5', 'lahiru@gmail.com', '2025-07-11 04:34:42'),
('967daa3b', '1000', 'S18', 'amali@gmail.com', '2025-07-11 05:29:48'),
('b07f6e80', '1000', 'S26', 'lahiru@gmail.com', '2025-07-11 19:24:35'),
('d38b26fe', 'BUS123', 'S10', 'test@example.com', '2025-07-11 22:43:00');

-- --------------------------------------------------------

--
-- Table structure for table `buses`
--

DROP TABLE IF EXISTS `buses`;
CREATE TABLE IF NOT EXISTS `buses` (
  `id` int NOT NULL AUTO_INCREMENT,
  `bus_number` varchar(50) DEFAULT NULL,
  `total_seats` int DEFAULT NULL,
  `start_point` varchar(100) DEFAULT NULL,
  `end_point` varchar(100) DEFAULT NULL,
  `start_time` varchar(20) DEFAULT NULL,
  `fare` varchar(20) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=MyISAM AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

--
-- Dumping data for table `buses`
--

INSERT INTO `buses` (`id`, `bus_number`, `total_seats`, `start_point`, `end_point`, `start_time`, `fare`) VALUES
(1, '1000', 40, 'Walasmulla', 'Matara', '07.30', '160.0'),
(2, '1001', 40, 'Middeniya', 'Matara', '04.00', '280.0'),
(3, '2025', 40, 'Matara', 'Galle', '07.00', '180.0');

-- --------------------------------------------------------

--
-- Table structure for table `users`
--

DROP TABLE IF EXISTS `users`;
CREATE TABLE IF NOT EXISTS `users` (
  `id` int NOT NULL AUTO_INCREMENT,
  `fname` varchar(100) DEFAULT NULL,
  `tp` varchar(15) DEFAULT NULL,
  `email` varchar(100) DEFAULT NULL,
  `city` varchar(100) DEFAULT NULL,
  `age` int DEFAULT NULL,
  `password` varchar(100) DEFAULT NULL,
  `type` varchar(100) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=MyISAM AUTO_INCREMENT=8 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

--
-- Dumping data for table `users`
--

INSERT INTO `users` (`id`, `fname`, `tp`, `email`, `city`, `age`, `password`, `type`) VALUES
(1, 'Lahiru', '0789959248', 'lahiru@gmail.com', 'Walasmulla', 21, '123', 'cus'),
(2, 'Dulaj', '0722691536', 'dulaj@gmail.com', 'Matara', 23, '123', 'cus'),
(3, 'Sandeeka Mandini', '0701113740', 'sandeeka@gmail.com', 'Matara', 23, '123', 'cus'),
(4, 'Sandeeka', '0701113740', 'sadii@gmail.com', 'Matara', 23, '123', 'cus'),
(5, 'Saman Kumara', '0760583706', 'saman@gmail.com', 'Walasmulla', 32, '1234', 'cus'),
(6, 'Amali', '0765830706', 'amali@gmail.com', 'matara', 18, '123', 'cus'),
(7, 'Supuni', '1234678905', 'test@gmail.com', 'Kandy', 35, '123', 'cus');
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
