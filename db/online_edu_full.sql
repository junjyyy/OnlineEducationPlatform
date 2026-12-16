-- MySQL dump 10.13  Distrib 8.0.21, for Win64 (x86_64)
--
-- Host: localhost    Database: online_edu
-- ------------------------------------------------------
-- Server version	8.0.21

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
-- Table structure for table `banner`
--

DROP TABLE IF EXISTS `banner`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `banner` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'Banner编号',
  `title` varchar(100) DEFAULT NULL COMMENT '标题',
  `image_url` varchar(500) NOT NULL COMMENT '图片地址',
  `link_url` varchar(500) DEFAULT NULL COMMENT '点击跳转地址',
  `sort` int NOT NULL DEFAULT '0' COMMENT '排序号，越小越靠前',
  `status` tinyint NOT NULL DEFAULT '1' COMMENT '状态：1启用 0停用',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_time` datetime DEFAULT NULL COMMENT '修改时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='首页Banner轮播图表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `banner`
--

LOCK TABLES `banner` WRITE;
/*!40000 ALTER TABLE `banner` DISABLE KEYS */;
/*!40000 ALTER TABLE `banner` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `course`
--

DROP TABLE IF EXISTS `course`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `course` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '课程编号（主键自增）',
  `teacher_id` bigint NOT NULL COMMENT '授课老师编号（关联 user 表）',
  `category_id` bigint NOT NULL COMMENT '所属分类编号（关联 course_category 表）',
  `title` varchar(100) NOT NULL COMMENT '课程标题',
  `cover` varchar(255) DEFAULT NULL COMMENT '封面图片地址',
  `price` decimal(10,2) NOT NULL DEFAULT '0.00' COMMENT '价格，0表示免费',
  `description` text COMMENT '课程详细介绍',
  `status` tinyint NOT NULL DEFAULT '0' COMMENT '状态：0待审核 1已上架 2已下架',
  `is_hot` tinyint NOT NULL DEFAULT '0' COMMENT '是否热门推荐：1是 0否',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_time` datetime DEFAULT NULL COMMENT '修改时间',
  PRIMARY KEY (`id`),
  KEY `idx_category` (`category_id`),
  KEY `idx_teacher` (`teacher_id`)
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='课程表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `course`
--

LOCK TABLES `course` WRITE;
/*!40000 ALTER TABLE `course` DISABLE KEYS */;
INSERT INTO `course` VALUES (1,2,1,'Java零基础入门到精通','/images/java.jpg',99.90,'从零开始学Java，涵盖语法基础、面向对象、集合、IO等内容。',1,1,'2026-09-10 23:56:54','2026-09-10 23:56:54'),(2,2,2,'Python数据分析实战','/images/python.jpg',129.00,'用Python做数据分析，学习Pandas、NumPy、Matplotlib等常用库。',1,1,'2026-09-10 23:56:54','2026-09-10 23:56:54'),(3,2,3,'Vue3前端实战开发','/images/vue.jpg',0.00,'使用Vue3 + Element Plus开发企业级前端项目，完全免费。',1,0,'2026-09-10 23:56:54','2026-09-10 23:56:54');
/*!40000 ALTER TABLE `course` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `course_category`
--

DROP TABLE IF EXISTS `course_category`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `course_category` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '分类编号（主键自增）',
  `name` varchar(50) NOT NULL COMMENT '分类名称',
  `sort` int NOT NULL DEFAULT '0' COMMENT '排序号，越小越靠前',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_time` datetime DEFAULT NULL COMMENT '修改时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='课程分类表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `course_category`
--

LOCK TABLES `course_category` WRITE;
/*!40000 ALTER TABLE `course_category` DISABLE KEYS */;
INSERT INTO `course_category` VALUES (1,'Java开发',1,'2026-09-10 23:59:07','2026-09-10 23:59:07'),(2,'Python开发',2,'2026-09-10 23:59:07','2026-09-10 23:59:07'),(3,'前端开发',3,'2026-09-10 23:59:07','2026-09-10 23:59:07'),(4,'英语学习',4,'2026-09-10 23:59:07','2026-09-10 23:59:07');
/*!40000 ALTER TABLE `course_category` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `course_grade`
--

DROP TABLE IF EXISTS `course_grade`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `course_grade` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '成绩编号',
  `course_id` bigint NOT NULL COMMENT '课程编号',
  `student_id` bigint NOT NULL COMMENT '学生用户编号',
  `score` decimal(5,1) DEFAULT NULL COMMENT '分数',
  `comment` varchar(255) DEFAULT NULL COMMENT '教师评语',
  `create_time` datetime DEFAULT NULL COMMENT '录入时间',
  `update_time` datetime DEFAULT NULL COMMENT '修改时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_course_student` (`course_id`,`student_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='课程成绩表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `course_grade`
--

LOCK TABLES `course_grade` WRITE;
/*!40000 ALTER TABLE `course_grade` DISABLE KEYS */;
/*!40000 ALTER TABLE `course_grade` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `course_material`
--

DROP TABLE IF EXISTS `course_material`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `course_material` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '资料编号',
  `course_id` bigint NOT NULL COMMENT '所属课程编号',
  `name` varchar(100) NOT NULL COMMENT '资料名称',
  `file_url` varchar(500) NOT NULL COMMENT '文件地址',
  `file_size` bigint NOT NULL DEFAULT '0' COMMENT '文件大小（字节）',
  `download_count` int NOT NULL DEFAULT '0' COMMENT '下载次数',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_time` datetime DEFAULT NULL COMMENT '修改时间',
  PRIMARY KEY (`id`),
  KEY `idx_course` (`course_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='课程课件资料表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `course_material`
--

LOCK TABLES `course_material` WRITE;
/*!40000 ALTER TABLE `course_material` DISABLE KEYS */;
/*!40000 ALTER TABLE `course_material` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `course_video`
--

DROP TABLE IF EXISTS `course_video`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `course_video` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '课时编号',
  `course_id` bigint NOT NULL COMMENT '所属课程编号',
  `title` varchar(100) NOT NULL COMMENT '课时名称',
  `video_url` varchar(500) NOT NULL COMMENT '视频文件地址',
  `duration` int NOT NULL DEFAULT '0' COMMENT '视频时长（秒）',
  `sort` int NOT NULL DEFAULT '0' COMMENT '排序号，越小越靠前',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_time` datetime DEFAULT NULL COMMENT '修改时间',
  PRIMARY KEY (`id`),
  KEY `idx_course` (`course_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='课程视频课时表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `course_video`
--

LOCK TABLES `course_video` WRITE;
/*!40000 ALTER TABLE `course_video` DISABLE KEYS */;
INSERT INTO `course_video` (`id`, `course_id`, `title`, `video_url`, `duration`, `sort`, `create_time`, `update_time`) VALUES
(1, 1, '第1章 课程介绍与学习路线', '/videos/java/c01_long.mp4', 68, 1, '2026-01-01 09:00:00', '2026-01-01 09:00:00'),
(2, 1, '第2章 面向对象编程基础', '/videos/java/c02_long.mp4', 64, 2, '2026-01-01 09:00:00', '2026-01-01 09:00:00'),
(3, 1, '第3章 集合框架与 IO 流', '/videos/java/c03_long.mp4', 48, 3, '2026-01-01 09:00:00', '2026-01-01 09:00:00'),
(4, 2, '第1章 数据分析入门概述', '/videos/python/c01_long.mp4', 46, 1, '2026-01-01 09:00:00', '2026-01-01 09:00:00'),
(5, 2, '第2章 NumPy 与 Pandas 基础', '/videos/python/c02_long.mp4', 53, 2, '2026-01-01 09:00:00', '2026-01-01 09:00:00'),
(6, 3, '第1章 Vue3 组件化开发概述', '/videos/vue/c01_long.mp4', 68, 1, '2026-01-01 09:00:00', '2026-01-01 09:00:00'),
(7, 3, '第2章 路由与状态管理', '/videos/vue/c02_long.mp4', 57, 2, '2026-01-01 09:00:00', '2026-01-01 09:00:00');
/*!40000 ALTER TABLE `course_video` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `operation_log`
--

DROP TABLE IF EXISTS `operation_log`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `operation_log` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '日志编号',
  `user_id` bigint DEFAULT NULL COMMENT '操作人用户编号',
  `username` varchar(50) DEFAULT NULL COMMENT '操作人姓名（留档，防止用户改名后对不上）',
  `operation` varchar(100) NOT NULL COMMENT '操作内容',
  `target` varchar(100) DEFAULT NULL COMMENT '操作对象',
  `ip` varchar(50) DEFAULT NULL COMMENT '操作IP',
  `create_time` datetime DEFAULT NULL COMMENT '操作时间',
  PRIMARY KEY (`id`),
  KEY `idx_user` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='系统操作日志表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `operation_log`
--

LOCK TABLES `operation_log` WRITE;
/*!40000 ALTER TABLE `operation_log` DISABLE KEYS */;
/*!40000 ALTER TABLE `operation_log` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `orders`
--

DROP TABLE IF EXISTS `orders`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `orders` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '订单编号',
  `order_no` varchar(32) NOT NULL COMMENT '订单号（对外展示）',
  `user_id` bigint NOT NULL COMMENT '购买用户编号',
  `course_id` bigint NOT NULL COMMENT '购买的课程编号',
  `amount` decimal(10,2) NOT NULL COMMENT '成交金额（下单时的价格快照）',
  `status` tinyint NOT NULL DEFAULT '0' COMMENT '状态：0待支付 1已支付 2已取消 3已退款',
  `pay_type` varchar(20) DEFAULT NULL COMMENT '支付方式：ALIPAY支付宝 / MOCK模拟支付',
  `trade_no` varchar(64) DEFAULT NULL COMMENT '第三方支付交易号（回调返回）',
  `pay_time` datetime DEFAULT NULL COMMENT '支付时间',
  `refund_reason` varchar(255) DEFAULT NULL COMMENT '退款原因',
  `refund_time` datetime DEFAULT NULL COMMENT '退款时间',
  `create_time` datetime DEFAULT NULL COMMENT '下单时间',
  `update_time` datetime DEFAULT NULL COMMENT '修改时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_order_no` (`order_no`),
  KEY `idx_user_course` (`user_id`,`course_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='课程订单表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `orders`
--

LOCK TABLES `orders` WRITE;
/*!40000 ALTER TABLE `orders` DISABLE KEYS */;
INSERT INTO `orders` (`id`, `order_no`, `user_id`, `course_id`, `amount`, `status`, `pay_type`, `trade_no`, `pay_time`, `create_time`, `update_time`) VALUES
(1, 'DEMO20260101001', 1, 1, 99.90, 1, 'MOCK', 'MOCKDEMO0001', '2026-01-01 09:05:00', '2026-01-01 09:00:00', '2026-01-01 09:05:00'),
(2, 'DEMO20260101002', 1, 2, 129.00, 1, 'MOCK', 'MOCKDEMO0002', '2026-01-01 09:06:00', '2026-01-01 09:00:00', '2026-01-01 09:06:00'),
(3, 'DEMO20260101003', 1, 3, 0.00, 1, 'MOCK', 'MOCKDEMO0003', '2026-01-01 09:07:00', '2026-01-01 09:00:00', '2026-01-01 09:07:00');
/*!40000 ALTER TABLE `orders` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `study_record`
--

DROP TABLE IF EXISTS `study_record`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `study_record` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '记录编号',
  `user_id` bigint NOT NULL COMMENT '学生用户编号',
  `course_id` bigint NOT NULL COMMENT '课程编号',
  `video_id` bigint NOT NULL COMMENT '视频课时编号',
  `watched_seconds` int NOT NULL DEFAULT '0' COMMENT '累计观看秒数',
  `last_position` int NOT NULL DEFAULT '0' COMMENT '上次播放位置（秒），断点续播用',
  `progress` int NOT NULL DEFAULT '0' COMMENT '进度百分比0-100',
  `create_time` datetime DEFAULT NULL COMMENT '首次学习时间',
  `update_time` datetime DEFAULT NULL COMMENT '最后更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_video` (`user_id`,`video_id`),
  KEY `idx_course` (`course_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='学习记录表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `study_record`
--

LOCK TABLES `study_record` WRITE;
/*!40000 ALTER TABLE `study_record` DISABLE KEYS */;
/*!40000 ALTER TABLE `study_record` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `teacher_apply`
--

DROP TABLE IF EXISTS `teacher_apply`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `teacher_apply` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '申请编号',
  `user_id` bigint NOT NULL COMMENT '申请用户编号',
  `real_name` varchar(50) NOT NULL COMMENT '真实姓名',
  `certificate` varchar(500) DEFAULT NULL COMMENT '资质证明图片地址',
  `description` text COMMENT '个人简介/教学经历',
  `status` tinyint NOT NULL DEFAULT '0' COMMENT '状态：0待审核 1通过 2驳回',
  `audit_remark` varchar(255) DEFAULT NULL COMMENT '审核备注（驳回原因）',
  `audit_time` datetime DEFAULT NULL COMMENT '审核时间',
  `create_time` datetime DEFAULT NULL COMMENT '申请时间',
  `update_time` datetime DEFAULT NULL COMMENT '修改时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='教师身份申请表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `teacher_apply`
--

LOCK TABLES `teacher_apply` WRITE;
/*!40000 ALTER TABLE `teacher_apply` DISABLE KEYS */;
/*!40000 ALTER TABLE `teacher_apply` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `user`
--

DROP TABLE IF EXISTS `user`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `user` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '用户编号（主键，自增）',
  `phone` varchar(20) NOT NULL COMMENT '手机号（登录账号）',
  `password` varchar(100) NOT NULL COMMENT '密码（加密存储）',
  `nickname` varchar(50) DEFAULT NULL COMMENT '昵称',
  `avatar` varchar(255) DEFAULT NULL COMMENT '头像图片地址',
  `role` varchar(20) NOT NULL DEFAULT 'STUDENT' COMMENT '角色：STUDENT学生/TEACHER教师/ADMIN管理员',
  `status` tinyint NOT NULL DEFAULT '1' COMMENT '账号状态：1正常 0禁用',
  `create_time` datetime DEFAULT NULL COMMENT '注册时间',
  `update_time` datetime DEFAULT NULL COMMENT '资料最后修改时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_phone` (`phone`)
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='用户表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `user`
--

LOCK TABLES `user` WRITE;
/*!40000 ALTER TABLE `user` DISABLE KEYS */;
INSERT INTO `user` VALUES (1,'13800000001','123456','小明',NULL,'STUDENT',1,'2026-09-10 07:40:43','2026-09-10 07:40:43'),(2,'13800000002','123456','王老师',NULL,'TEACHER',1,'2026-09-10 07:40:43','2026-09-10 07:40:43'),(3,'13800000003','123456','系统管理员',NULL,'ADMIN',1,'2026-09-10 07:40:43','2026-09-10 07:40:43');
/*!40000 ALTER TABLE `user` ENABLE KEYS */;
UNLOCK TABLES;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2026-10-19  9:01:34
