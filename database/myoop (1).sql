-- phpMyAdmin SQL Dump
-- version 5.2.1
-- https://www.phpmyadmin.net/
--
-- Host: 127.0.0.1
-- Generation Time: Dec 31, 2026 at 04:51 PM
-- Server version: 10.4.32-MariaDB
-- PHP Version: 8.2.12

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- Database: `myoop`
--

-- --------------------------------------------------------

--
-- Table structure for table `items`
--

CREATE TABLE `items` (
  `item_id` int(11) NOT NULL,
  `seller_id` int(11) NOT NULL,
  `title` varchar(100) NOT NULL,
  `category` varchar(50) NOT NULL,
  `item_condition` varchar(20) NOT NULL,
  `price` double NOT NULL,
  `status` varchar(20) NOT NULL DEFAULT 'available',
  `is_deleted` tinyint(4) NOT NULL DEFAULT 0,
  `reward_points` int(11) NOT NULL DEFAULT 0
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `items`
--

INSERT INTO `items` (`item_id`, `seller_id`, `title`, `category`, `item_condition`, `price`, `status`, `is_deleted`, `reward_points`) VALUES
(1, 2, 'iPhone 11 64GB', 'Electronics', 'Used', 1200, 'available', 0, 1200),
(2, 2, 'Samsung Monitor 24\"', 'Electronics', 'Like New', 350, 'available', 0, 350),
(3, 1, 'Sony Headphones', 'Electronics', 'Used', 150, 'available', 0, 150),
(4, 2, 'Uniqlo Denim Jacket', 'Clothing', 'Like New', 60, 'sold', 0, 60),
(5, 1, 'Nike T-Shirt Size L', 'Clothing', 'Worn', 15, 'sold', 0, 15),
(6, 2, 'OOP Java Textbook', 'Books', 'Used', 45, 'sold', 0, 45),
(7, 1, 'BITP 3113 Notes Pack', 'Books', 'New', 20, 'sold', 0, 20);

-- --------------------------------------------------------

--
-- Table structure for table `reward_logs`
--

CREATE TABLE `reward_logs` (
  `log_id` int(11) NOT NULL,
  `buyer_id` int(11) NOT NULL,
  `tx_id` int(11) DEFAULT NULL,
  `change_amount` int(11) NOT NULL,
  `reason` varchar(100) NOT NULL,
  `created_at` datetime NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `reward_logs`
--

INSERT INTO `reward_logs` (`log_id`, `buyer_id`, `tx_id`, `change_amount`, `reason`, `created_at`) VALUES
(1, 3, 1, -40, 'Points redeemed at checkout', '2026-12-20 14:30:00'),
(2, 3, 1, 43, 'Points earned from purchase', '2026-12-20 14:30:00'),
(9, 5, 5, 0, 'Points redeemed at checkout', '2026-12-31 18:51:00'),
(10, 5, 5, 15, 'Points earned from purchase', '2026-12-31 18:51:00'),
(11, 5, 6, -15, 'Points redeemed at checkout', '2026-12-31 18:55:19'),
(12, 5, 6, 35, 'Points earned from purchase', '2026-12-31 18:55:19'),
(13, 7, 7, 0, 'Points redeemed at checkout', '2026-12-31 21:56:11'),
(14, 7, 7, 70, 'Points earned from purchase', '2026-12-31 21:56:11');

-- --------------------------------------------------------

--
-- Table structure for table `transactions`
--

CREATE TABLE `transactions` (
  `tx_id` int(11) NOT NULL,
  `buyer_id` int(11) NOT NULL,
  `item_id` int(11) NOT NULL,
  `original_price` double NOT NULL,
  `points_redeemed` int(11) NOT NULL DEFAULT 0,
  `discount_amount` double NOT NULL DEFAULT 0,
  `final_price` double NOT NULL,
  `points_earned` int(11) NOT NULL DEFAULT 0,
  `tx_date` datetime NOT NULL,
  `is_deleted` tinyint(4) NOT NULL DEFAULT 0
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `transactions`
--

INSERT INTO `transactions` (`tx_id`, `buyer_id`, `item_id`, `original_price`, `points_redeemed`, `discount_amount`, `final_price`, `points_earned`, `tx_date`, `is_deleted`) VALUES
(1, 3, 6, 45, 40, 4, 41, 43, '2026-12-20 14:30:00', 0),
(5, 5, 5, 15, 0, 0, 15, 15, '2026-12-31 18:51:00', 0),
(6, 5, 7, 20, 15, 1.5, 18.5, 35, '2026-12-31 18:55:19', 0),
(7, 7, 4, 60, 0, 0, 60, 70, '2026-12-31 21:56:11', 0);

-- --------------------------------------------------------

--
-- Table structure for table `users`
--

CREATE TABLE `users` (
  `user_id` int(11) NOT NULL,
  `name` varchar(100) NOT NULL,
  `email` varchar(100) NOT NULL,
  `password` varchar(100) NOT NULL,
  `role` varchar(20) NOT NULL DEFAULT 'buyer',
  `points_balance` int(11) NOT NULL DEFAULT 0,
  `is_deleted` tinyint(4) NOT NULL DEFAULT 0,
  `balance` double NOT NULL DEFAULT 0
) ;

--
-- Dumping data for table `users`
--

INSERT INTO `users` (`user_id`, `name`, `email`, `password`, `role`, `points_balance`, `is_deleted`, `balance`) VALUES
(1, 'Admin User', 'admin@test.com', '1234', 'seller', 0, 0, 0),
(2, 'Alice Tan', 'alice@test.com', '1234', 'seller', 0, 0, 0),
(3, 'Bob Lim', 'bob@test.com', '1234', 'buyer', 80, 0, 0),
(4, 'Charlie Wong', 'charlie@test.com', '1234', 'buyer', 40, 0, 0),
(5, 'JENNY', 'qianyu65872@gmail.com', 'neo@06', 'buyer', 35, 0, 66.5),
(7, 'Jack', 'jack23@gmail.com', 'jack23', 'buyer', 70, 0, 40);

--
-- Indexes for dumped tables
--

--
-- Indexes for table `items`
--
ALTER TABLE `items`
  ADD PRIMARY KEY (`item_id`),
  ADD KEY `seller_id` (`seller_id`);

--
-- Indexes for table `reward_logs`
--
ALTER TABLE `reward_logs`
  ADD PRIMARY KEY (`log_id`),
  ADD KEY `user_id` (`buyer_id`),
  ADD KEY `tx_id` (`tx_id`);

--
-- Indexes for table `transactions`
--
ALTER TABLE `transactions`
  ADD PRIMARY KEY (`tx_id`),
  ADD KEY `buyer_id` (`buyer_id`),
  ADD KEY `item_id` (`item_id`);

--
-- Indexes for table `users`
--
ALTER TABLE `users`
  ADD PRIMARY KEY (`user_id`),
  ADD UNIQUE KEY `email` (`email`);

--
-- AUTO_INCREMENT for dumped tables
--

--
-- AUTO_INCREMENT for table `items`
--
ALTER TABLE `items`
  MODIFY `item_id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=8;

--
-- AUTO_INCREMENT for table `reward_logs`
--
ALTER TABLE `reward_logs`
  MODIFY `log_id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=15;

--
-- AUTO_INCREMENT for table `transactions`
--
ALTER TABLE `transactions`
  MODIFY `tx_id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=8;

--
-- AUTO_INCREMENT for table `users`
--
ALTER TABLE `users`
  MODIFY `user_id` int(11) NOT NULL AUTO_INCREMENT;

--
-- Constraints for dumped tables
--

--
-- Constraints for table `items`
--
ALTER TABLE `items`
  ADD CONSTRAINT `items_ibfk_1` FOREIGN KEY (`seller_id`) REFERENCES `users` (`user_id`);

--
-- Constraints for table `reward_logs`
--
ALTER TABLE `reward_logs`
  ADD CONSTRAINT `reward_logs_ibfk_1` FOREIGN KEY (`buyer_id`) REFERENCES `users` (`user_id`),
  ADD CONSTRAINT `reward_logs_ibfk_2` FOREIGN KEY (`tx_id`) REFERENCES `transactions` (`tx_id`);

--
-- Constraints for table `transactions`
--
ALTER TABLE `transactions`
  ADD CONSTRAINT `transactions_ibfk_1` FOREIGN KEY (`buyer_id`) REFERENCES `users` (`user_id`),
  ADD CONSTRAINT `transactions_ibfk_2` FOREIGN KEY (`item_id`) REFERENCES `items` (`item_id`);
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
