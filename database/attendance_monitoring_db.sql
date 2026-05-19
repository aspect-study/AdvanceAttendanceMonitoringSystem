/*
 Navicat Premium Data Transfer

 Source Server         : localhost - MYSQL 8.34
 Source Server Type    : MySQL
 Source Server Version : 80034 (8.0.34)
 Source Host           : localhost:3307
 Source Schema         : attendance_monitoring_db

 Target Server Type    : MySQL
 Target Server Version : 80034 (8.0.34)
 File Encoding         : 65001

 Date: 27/11/2024 19:33:14
*/

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for attendees
-- ----------------------------
DROP TABLE IF EXISTS `attendees`;
CREATE TABLE `attendees`  (
  `id` int NOT NULL AUTO_INCREMENT,
  `attendee_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `attendee_id` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `address` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `date_of_birth` date NULL DEFAULT NULL,
  `gender` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `contact` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `email` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `last_attendance` datetime NULL DEFAULT NULL,
  `attendance_status` enum('PRESENT','ABSENT','LATE') CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `total_present` int NULL DEFAULT 0,
  `total_absent` int NULL DEFAULT 0,
  `total_late` int NULL DEFAULT 0,
  `created_at` datetime NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `attendee_id`(`attendee_id` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 8 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of attendees
-- ----------------------------
INSERT INTO `attendees` VALUES (2, 'Test User 1', 'Seat 1', 'Manila', '1999-01-01', 'Male', '09778066354', 'testuser@gmail.com', '2024-11-26 17:46:25', 'ABSENT', 2, 1, 0, '2024-11-25 21:34:08', '2024-11-26 17:46:25');
INSERT INTO `attendees` VALUES (3, 'Test User 2', 'Seat 2', 'Cavite', '2001-02-01', 'Female', '09778066145', 'testuser2@gmail.com', '2024-11-25 21:44:08', 'PRESENT', 1, 0, 0, '2024-11-25 21:44:08', '2024-11-25 21:44:08');
INSERT INTO `attendees` VALUES (6, 'Test User 4', 'Seat 4', 'Ilo-ilo', '2006-06-05', 'Female', '09778655324', 'user4@gmai.com', '2024-11-25 22:32:14', 'LATE', 1, 0, 1, '2024-11-25 22:30:49', '2024-11-25 22:32:14');
INSERT INTO `attendees` VALUES (7, 'Test User 3', 'Seat 3', 'Tondo Manila', '1998-01-02', 'Male', '09556321456', 'user3@gmail.com', '2024-11-26 17:46:35', 'LATE', 1, 0, 1, '2024-11-25 22:31:57', '2024-11-26 17:46:35');

-- ----------------------------
-- Table structure for users
-- ----------------------------
DROP TABLE IF EXISTS `users`;
CREATE TABLE `users`  (
  `id` int NOT NULL AUTO_INCREMENT,
  `username` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `password` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `username`(`username` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 2 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of users
-- ----------------------------
INSERT INTO `users` VALUES (1, 'admin', 'admin123', '2024-11-22 22:38:09');

SET FOREIGN_KEY_CHECKS = 1;
