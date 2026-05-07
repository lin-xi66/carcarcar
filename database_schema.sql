mysqldump: [Warning] Using a password on the command line interface can be insecure.
-- MySQL dump 10.13  Distrib 8.0.38, for Win64 (x86_64)
--
-- Host: localhost    Database: car_rental
-- ------------------------------------------------------
-- Server version	8.0.38

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!50503 SET NAMES utf8mb4 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;

--
-- Table structure for table `branch`
--

DROP TABLE IF EXISTS `branch`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `branch` (
  `id` int DEFAULT NULL,
  `location` varchar(30) DEFAULT NULL COMMENT '网点位置'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='网点';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `car`
--

DROP TABLE IF EXISTS `car`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `car` (
  `id` bigint unsigned NOT NULL AUTO_INCREMENT COMMENT '车辆ID',
  `brand` varchar(30) NOT NULL COMMENT '品牌',
  `model` varchar(50) NOT NULL COMMENT '型号',
  `plate_number` varchar(20) NOT NULL COMMENT '车牌号',
  `daily_rent` decimal(10,2) NOT NULL COMMENT '日租金',
  `status` tinyint NOT NULL DEFAULT '1' COMMENT '状态：1-可租 2-已租 3-维修',
  `seat_count` tinyint DEFAULT NULL COMMENT '座位数',
  `car_type` varchar(30) DEFAULT NULL COMMENT '车型（轿车/SUV/MPV等）',
  `energy_type` varchar(20) DEFAULT NULL COMMENT '能源类型（燃油/新能源）',
  `rent_count` int DEFAULT NULL COMMENT '近一个月租赁次数',
  `current_mileage` int NOT NULL DEFAULT '0' COMMENT '当前里程',
  `availab_mileage` int NOT NULL DEFAULT '300' COMMENT '每日可用里程',
  `extra_money` int NOT NULL DEFAULT '2' COMMENT '超里程每公里费用',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_plate` (`plate_number`),
  KEY `idx_car_type` (`car_type`),
  KEY `idx_car_status` (`status`)
) ENGINE=InnoDB AUTO_INCREMENT=21 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='车辆表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `carbrand`
--

DROP TABLE IF EXISTS `carbrand`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `carbrand` (
  `id` int unsigned NOT NULL AUTO_INCREMENT COMMENT '车型ID',
  `brand_name` varchar(50) NOT NULL COMMENT '品牌名称',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_brand_name` (`brand_name`)
) ENGINE=InnoDB AUTO_INCREMENT=29 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='车型表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `carphoto`
--

DROP TABLE IF EXISTS `carphoto`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `carphoto` (
  `id` bigint unsigned NOT NULL AUTO_INCREMENT COMMENT '照片ID',
  `car_id` bigint unsigned NOT NULL COMMENT '车辆ID',
  `photo_url` varchar(500) NOT NULL COMMENT '照片存储路径',
  PRIMARY KEY (`id`),
  KEY `idx_car_id` (`car_id`),
  CONSTRAINT `fk_car_photo_car` FOREIGN KEY (`car_id`) REFERENCES `car` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=41 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='车辆照片表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `employee`
--

DROP TABLE IF EXISTS `employee`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `employee` (
  `id` bigint unsigned NOT NULL AUTO_INCREMENT COMMENT '员工ID',
  `emp_no` varchar(20) NOT NULL COMMENT '工号',
  `name` varchar(20) NOT NULL COMMENT '姓名',
  `position` varchar(30) NOT NULL COMMENT '职位',
  `phone` varchar(11) DEFAULT NULL COMMENT '联系电话',
  `branch_id` int DEFAULT NULL COMMENT '网点id',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_emp_no` (`emp_no`)
) ENGINE=InnoDB AUTO_INCREMENT=9 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='员工表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `manger_account`
--

DROP TABLE IF EXISTS `manger_account`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `manger_account` (
  `id` int DEFAULT NULL,
  `employee_id` int DEFAULT NULL,
  `login_account` varchar(30) NOT NULL,
  `login_password` varchar(30) DEFAULT NULL COMMENT '登录密码',
  `privilege` int DEFAULT NULL COMMENT '1/管理员权限  2/员工权限'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='员工账号表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `rentorder`
--

DROP TABLE IF EXISTS `rentorder`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `rentorder` (
  `id` bigint unsigned NOT NULL AUTO_INCREMENT COMMENT '订单ID',
  `order_no` varchar(30) NOT NULL COMMENT '订单编号',
  `user_id` bigint unsigned NOT NULL COMMENT '租车用户ID',
  `car_id` bigint unsigned NOT NULL COMMENT '租赁车辆ID',
  `emp_id` bigint unsigned NOT NULL COMMENT '经办员工ID',
  `rent_start_time` datetime NOT NULL COMMENT '起租时间',
  `rent_end_time` datetime NOT NULL COMMENT '预计还车时间',
  `total_amount` decimal(10,2) NOT NULL COMMENT '总租金',
  `status` tinyint NOT NULL DEFAULT '1' COMMENT '订单状态：1待交车 2待还车 3已完成',
  `branch_id` bigint unsigned DEFAULT NULL COMMENT '取还车网点ID',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_order_no` (`order_no`),
  KEY `idx_user` (`user_id`),
  KEY `idx_car` (`car_id`),
  KEY `idx_emp` (`emp_id`),
  KEY `idx_order_status` (`status`),
  KEY `idx_order_branch` (`branch_id`),
  KEY `idx_user_renttime` (`user_id`,`rent_start_time` DESC),
  KEY `idx_status_renttime` (`status`,`rent_start_time` DESC),
  KEY `idx_emp_status_endtime` (`emp_id`,`status`,`rent_end_time` DESC),
  KEY `idx_status_user_car` (`status`,`user_id`,`car_id`),
  KEY `idx_time_status_amount` (`rent_start_time`,`status`,`total_amount`),
  KEY `idx_rent_date` ((cast(`rent_start_time` as date))),
  CONSTRAINT `fk_order_car` FOREIGN KEY (`car_id`) REFERENCES `car` (`id`),
  CONSTRAINT `fk_order_emp` FOREIGN KEY (`emp_id`) REFERENCES `employee` (`id`),
  CONSTRAINT `fk_order_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=1000001 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='租赁订单表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `returnrecord`
--

DROP TABLE IF EXISTS `returnrecord`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `returnrecord` (
  `id` bigint unsigned NOT NULL AUTO_INCREMENT COMMENT '记录ID',
  `order_id` bigint unsigned NOT NULL COMMENT '关联订单ID',
  `emp_id` bigint unsigned NOT NULL COMMENT '验车员工ID',
  `return_time` datetime NOT NULL COMMENT '实际还车时间',
  `mileage` decimal(10,2) DEFAULT NULL COMMENT '还车时里程',
  `damage_fee` decimal(10,2) DEFAULT '0.00' COMMENT '车损赔偿费用',
  `overdue_days` int NOT NULL COMMENT '超时的天数',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_order_record` (`order_id`),
  KEY `idx_emp_record` (`emp_id`),
  KEY `idx_emp_returntime` (`emp_id`,`return_time` DESC),
  CONSTRAINT `fk_record_emp` FOREIGN KEY (`emp_id`) REFERENCES `employee` (`id`),
  CONSTRAINT `fk_record_order` FOREIGN KEY (`order_id`) REFERENCES `rentorder` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=10021 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='还车记录表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `user`
--

DROP TABLE IF EXISTS `user`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `user` (
  `id` bigint unsigned NOT NULL AUTO_INCREMENT COMMENT '用户ID',
  `username` varchar(50) NOT NULL COMMENT '用户名',
  `phone` varchar(11) NOT NULL COMMENT '手机号',
  `id_card` varchar(18) NOT NULL COMMENT '身份证号',
  `driver_license` varchar(20) NOT NULL COMMENT '驾驶证号',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `email` varchar(30) DEFAULT NULL COMMENT '邮箱',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_phone` (`phone`),
  UNIQUE KEY `uk_id_card` (`id_card`)
) ENGINE=InnoDB AUTO_INCREMENT=7398 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='用户表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `user_account`
--

DROP TABLE IF EXISTS `user_account`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `user_account` (
  `id` bigint unsigned NOT NULL AUTO_INCREMENT COMMENT '账号ID',
  `user_id` bigint unsigned NOT NULL COMMENT '关联用户ID',
  `login_account` varchar(50) NOT NULL COMMENT '登录账号',
  `login_password` varchar(100) NOT NULL COMMENT '登录密码',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_id` (`user_id`),
  UNIQUE KEY `uk_login_account` (`login_account`),
  CONSTRAINT `fk_account_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=31 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='账号登录账号表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping routines for database 'car_rental'
--
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2026-05-05 21:48:33
