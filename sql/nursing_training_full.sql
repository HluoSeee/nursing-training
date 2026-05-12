-- MySQL dump 10.13  Distrib 8.0.44, for Win64 (x86_64)
--
-- Host: localhost    Database: nursing_training
-- ------------------------------------------------------
-- Server version	8.0.44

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
-- Current Database: `nursing_training`
--

/*!40000 DROP DATABASE IF EXISTS `nursing_training`*/;

CREATE DATABASE /*!32312 IF NOT EXISTS*/ `nursing_training` /*!40100 DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci */ /*!80016 DEFAULT ENCRYPTION='N' */;

USE `nursing_training`;

--
-- Table structure for table `sys_favorite`
--

DROP TABLE IF EXISTS `sys_favorite`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `sys_favorite` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` bigint NOT NULL,
  `content_type` int NOT NULL COMMENT '1文章 2视频 3PPT',
  `content_id` bigint NOT NULL,
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_content` (`user_id`,`content_type`,`content_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `sys_favorite`
--

LOCK TABLES `sys_favorite` WRITE;
/*!40000 ALTER TABLE `sys_favorite` DISABLE KEYS */;
/*!40000 ALTER TABLE `sys_favorite` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `sys_menu`
--

DROP TABLE IF EXISTS `sys_menu`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `sys_menu` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `parent_id` bigint NOT NULL DEFAULT '0' COMMENT '鐖惰彍鍗昳d',
  `menu_name` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '鑿滃崟鍚嶇О',
  `menu_type` tinyint NOT NULL COMMENT '绫诲瀷: 1鐩?綍 2鑿滃崟 3鎸夐挳',
  `path` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '璺?敱璺?緞',
  `component` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '缁勪欢璺?緞',
  `icon` varchar(100) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '鍥炬爣',
  `permission` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '鏉冮檺鏍囪瘑',
  `sort_order` int DEFAULT '0' COMMENT '鎺掑簭',
  `visible` tinyint NOT NULL DEFAULT '1' COMMENT '鏄?惁鍙??: 0闅愯棌 1鏄剧ず',
  `status` tinyint NOT NULL DEFAULT '1' COMMENT '鐘舵?',
  `is_deleted` tinyint NOT NULL DEFAULT '0' COMMENT '閫昏緫鍒犻櫎',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=254 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='鑿滃崟鏉冮檺';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `sys_menu`
--

LOCK TABLES `sys_menu` WRITE;
/*!40000 ALTER TABLE `sys_menu` DISABLE KEYS */;
INSERT INTO `sys_menu` VALUES (1,0,'系统管理',1,'/sys',NULL,'Setting',NULL,1,1,1,0,'2026-05-10 11:31:59','2026-05-10 11:31:59'),(2,0,'培训管理',1,'/train',NULL,'Reading',NULL,2,1,1,0,'2026-05-10 11:31:59','2026-05-10 11:31:59'),(11,1,'用户管理',2,'/sys/user','sys/user/index','User','sys:user:list',1,1,1,0,'2026-05-10 11:31:59','2026-05-10 11:31:59'),(12,1,'角色管理',2,'/sys/role','sys/role/index','UserFilled','sys:role:list',2,1,1,0,'2026-05-10 11:31:59','2026-05-10 11:31:59'),(13,1,'菜单管理',2,'/sys/menu','sys/menu/index','Menu','sys:menu:list',3,1,1,0,'2026-05-10 11:31:59','2026-05-10 11:31:59'),(21,2,'分类管理',2,'/train/category','train/category/index','Collection','train:category:list',1,1,1,0,'2026-05-10 11:31:59','2026-05-10 11:31:59'),(22,2,'标签管理',2,'/train/tag','train/tag/index','PriceTag','train:tag:list',2,1,1,0,'2026-05-10 11:31:59','2026-05-10 11:31:59'),(23,2,'文章管理',2,'/train/article','train/article/index','Document','train:article:list',3,1,1,0,'2026-05-10 11:31:59','2026-05-10 11:31:59'),(24,2,'视频管理',2,'/train/video','train/video/index','VideoCamera','train:video:list',4,1,1,0,'2026-05-10 11:31:59','2026-05-10 11:31:59'),(25,2,'PPT管理',2,'/train/ppt','train/ppt/index','Present','train:ppt:list',5,1,1,0,'2026-05-10 11:31:59','2026-05-10 11:31:59'),(26,2,'学习记录',2,'/train/learning','train/learning/index','DataAnalysis','train:learning:list',6,1,1,0,'2026-05-10 11:31:59','2026-05-10 11:31:59'),(27,2,'我的学习',2,'/train/mylearning','train/mylearning/index','Odometer',NULL,0,1,1,0,'2026-05-12 10:15:14','2026-05-12 10:15:14'),(28,1,'个人信息',2,'/sys/profile','sys/profile/index','User',NULL,99,1,1,0,'2026-05-12 10:33:58','2026-05-12 10:33:58'),(111,11,'新增用户',3,NULL,NULL,NULL,'sys:user:add',1,1,1,0,'2026-05-10 11:31:59','2026-05-10 11:31:59'),(112,11,'修改用户',3,NULL,NULL,NULL,'sys:user:edit',2,1,1,0,'2026-05-10 11:31:59','2026-05-10 11:31:59'),(113,11,'删除用户',3,NULL,NULL,NULL,'sys:user:delete',3,1,1,0,'2026-05-10 11:31:59','2026-05-10 11:31:59'),(121,12,'新增角色',3,NULL,NULL,NULL,'sys:role:add',1,1,1,0,'2026-05-10 11:31:59','2026-05-10 11:31:59'),(122,12,'修改角色',3,NULL,NULL,NULL,'sys:role:edit',2,1,1,0,'2026-05-10 11:31:59','2026-05-10 11:31:59'),(123,12,'删除角色',3,NULL,NULL,NULL,'sys:role:delete',3,1,1,0,'2026-05-10 11:31:59','2026-05-10 11:31:59'),(124,12,'分配权限',3,NULL,NULL,NULL,'sys:role:assign',4,1,1,0,'2026-05-10 11:31:59','2026-05-10 11:31:59'),(131,13,'新增菜单',3,NULL,NULL,NULL,'sys:menu:add',1,1,1,0,'2026-05-10 11:31:59','2026-05-10 11:31:59'),(132,13,'修改菜单',3,NULL,NULL,NULL,'sys:menu:edit',2,1,1,0,'2026-05-10 11:31:59','2026-05-10 11:31:59'),(133,13,'删除菜单',3,NULL,NULL,NULL,'sys:menu:delete',3,1,1,0,'2026-05-10 11:31:59','2026-05-10 11:31:59'),(211,21,'新增分类',3,NULL,NULL,NULL,'train:category:add',1,1,1,0,'2026-05-10 11:31:59','2026-05-10 11:31:59'),(212,21,'修改分类',3,NULL,NULL,NULL,'train:category:edit',2,1,1,0,'2026-05-10 11:31:59','2026-05-10 11:31:59'),(213,21,'删除分类',3,NULL,NULL,NULL,'train:category:delete',3,1,1,0,'2026-05-10 11:31:59','2026-05-10 11:31:59'),(214,2,'分类查看',3,NULL,NULL,NULL,'train:category:list',0,0,1,0,'2026-05-12 10:48:24','2026-05-12 10:48:24'),(221,22,'新增标签',3,'','','','train:tag:add',1,0,1,0,'2026-05-10 11:31:59','2026-05-10 11:31:59'),(222,22,'修改标签',3,NULL,NULL,NULL,'train:tag:edit',2,1,1,0,'2026-05-10 11:31:59','2026-05-10 11:31:59'),(223,22,'删除标签',3,NULL,NULL,NULL,'train:tag:delete',3,1,1,0,'2026-05-10 11:31:59','2026-05-10 11:31:59'),(224,2,'标签查看',3,NULL,NULL,NULL,'train:tag:list',0,0,1,0,'2026-05-12 10:48:24','2026-05-12 10:48:24'),(231,23,'新增文章',3,NULL,NULL,NULL,'train:article:add',1,1,1,0,'2026-05-10 11:31:59','2026-05-10 11:31:59'),(232,23,'修改文章',3,NULL,NULL,NULL,'train:article:edit',2,1,1,0,'2026-05-10 11:31:59','2026-05-10 11:31:59'),(233,23,'删除文章',3,NULL,NULL,NULL,'train:article:delete',3,1,1,0,'2026-05-10 11:31:59','2026-05-10 11:31:59'),(241,24,'新增视频',3,NULL,NULL,NULL,'train:video:add',1,1,1,0,'2026-05-10 11:31:59','2026-05-10 11:31:59'),(242,24,'修改视频',3,NULL,NULL,NULL,'train:video:edit',2,1,1,0,'2026-05-10 11:31:59','2026-05-10 11:31:59'),(243,24,'删除视频',3,NULL,NULL,NULL,'train:video:delete',3,1,1,0,'2026-05-10 11:31:59','2026-05-10 11:31:59'),(251,25,'新增PPT',3,NULL,NULL,NULL,'train:ppt:add',1,1,1,0,'2026-05-10 11:31:59','2026-05-10 11:31:59'),(252,25,'修改PPT',3,NULL,NULL,NULL,'train:ppt:edit',2,1,1,0,'2026-05-10 11:31:59','2026-05-10 11:31:59'),(253,25,'删除PPT',3,NULL,NULL,NULL,'train:ppt:delete',3,1,1,0,'2026-05-10 11:31:59','2026-05-10 11:31:59');
/*!40000 ALTER TABLE `sys_menu` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `sys_role`
--

DROP TABLE IF EXISTS `sys_role`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `sys_role` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `role_name` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '瑙掕壊鍚嶇О',
  `role_code` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '瑙掕壊缂栫爜',
  `description` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '鎻忚堪',
  `sort_order` int DEFAULT '0' COMMENT '鎺掑簭',
  `status` tinyint NOT NULL DEFAULT '1' COMMENT '鐘舵?: 0绂佺敤 1鍚?敤',
  `is_deleted` tinyint NOT NULL DEFAULT '0' COMMENT '閫昏緫鍒犻櫎',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_role_code` (`role_code`)
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='瑙掕壊';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `sys_role`
--

LOCK TABLES `sys_role` WRITE;
/*!40000 ALTER TABLE `sys_role` DISABLE KEYS */;
INSERT INTO `sys_role` VALUES (1,'超级管理员','admin','系统最高权限',1,1,0,'2026-05-10 11:31:59','2026-05-10 11:31:59'),(3,'普通护士','nurse','学习培训内容',3,1,0,'2026-05-10 11:31:59','2026-05-10 11:31:59');
/*!40000 ALTER TABLE `sys_role` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `sys_role_menu`
--

DROP TABLE IF EXISTS `sys_role_menu`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `sys_role_menu` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `role_id` bigint NOT NULL COMMENT '瑙掕壊id',
  `menu_id` bigint NOT NULL COMMENT '鑿滃崟id',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_role_menu` (`role_id`,`menu_id`)
) ENGINE=InnoDB AUTO_INCREMENT=119 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='瑙掕壊鑿滃崟鍏宠仈';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `sys_role_menu`
--

LOCK TABLES `sys_role_menu` WRITE;
/*!40000 ALTER TABLE `sys_role_menu` DISABLE KEYS */;
INSERT INTO `sys_role_menu` VALUES (1,1,1),(2,1,2),(3,1,11),(4,1,12),(5,1,13),(6,1,21),(7,1,22),(8,1,23),(9,1,24),(10,1,25),(11,1,26),(108,1,27),(111,1,28),(12,1,111),(13,1,112),(14,1,113),(15,1,121),(16,1,122),(17,1,123),(18,1,124),(19,1,131),(20,1,132),(21,1,133),(22,1,211),(23,1,212),(24,1,213),(25,1,221),(26,1,222),(27,1,223),(28,1,231),(29,1,232),(30,1,233),(31,1,241),(32,1,242),(33,1,243),(34,1,251),(35,1,252),(36,1,253),(114,3,1),(85,3,2),(81,3,23),(82,3,24),(83,3,25),(84,3,26),(110,3,27),(113,3,28),(117,3,214),(118,3,224);
/*!40000 ALTER TABLE `sys_role_menu` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `sys_user`
--

DROP TABLE IF EXISTS `sys_user`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `sys_user` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `username` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '鐢ㄦ埛鍚',
  `password` varchar(200) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '瀵嗙爜 bcrypt',
  `nickname` varchar(50) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '鏄电О',
  `avatar` varchar(500) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '澶村儚url',
  `email` varchar(100) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '閭??',
  `phone` varchar(20) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '鎵嬫満鍙',
  `status` tinyint NOT NULL DEFAULT '1' COMMENT '鐘舵?: 0绂佺敤 1鍚?敤',
  `is_deleted` tinyint NOT NULL DEFAULT '0' COMMENT '閫昏緫鍒犻櫎: 0姝ｅ父 1鍒犻櫎',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '鍒涘缓鏃堕棿',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '鏇存柊鏃堕棿',
  `level` varchar(20) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '能级',
  `department` varchar(50) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '科室',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_username` (`username`)
) ENGINE=InnoDB AUTO_INCREMENT=14 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='绯荤粺鐢ㄦ埛';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `sys_user`
--

LOCK TABLES `sys_user` WRITE;
/*!40000 ALTER TABLE `sys_user` DISABLE KEYS */;
INSERT INTO `sys_user` VALUES (1,'admin','$2a$12$Y3u.EOmX.EtUVSeHFzBjb.3FFl71YyKynguKlr.08touezOy7Vwqu','超级管理员',NULL,'admin@nursing.com',NULL,1,0,'2026-05-10 11:30:13','2026-05-11 09:36:05',NULL,NULL),(3,'nurse1','$2a$12$Y3u.EOmX.EtUVSeHFzBjb.3FFl71YyKynguKlr.08touezOy7Vwqu','test nurse',NULL,'','',1,0,'2026-05-11 09:35:11','2026-05-11 16:04:02','N1','ICU'),(4,'trainer','$2a$12$Y3u.EOmX.EtUVSeHFzBjb.3FFl71YyKynguKlr.08touezOy7Vwqu','培训管理员',NULL,'trainer@nursing.com',NULL,1,0,'2026-05-11 11:21:25','2026-05-11 16:04:56',NULL,NULL),(5,'nurse2','$2a$10$oDYDj6jNAN29mvt0CZ.OA.aSXc39WHWh0RNskdD8JqK0bAWUctzGO','nurse2',NULL,'nurse2@test.com','13800138000',1,1,'2026-05-11 15:20:03','2026-05-11 15:27:56',NULL,NULL),(6,'123','$2a$10$JnxVW9QlWGJfRxUUE6Z5Nuu4gKRkvZtFN5rNykw39ujmfNy9Tth76','123',NULL,'123@qq.com','15764897741',1,0,'2026-05-11 15:21:34','2026-05-11 15:21:34',NULL,NULL),(7,'123456','$2a$10$MVGxszPxKQrY4NVhdsP2SOY2W2FvJcvykOFEUHJ8pXW73HhzKQ2r6','123',NULL,'qwe@qq.com','13824567721',1,1,'2026-05-12 08:33:14','2026-05-12 09:10:23',NULL,NULL),(8,'12345','$2a$10$HDqG07ebBFhbd9mMariDreQD1MZIKeKOLq7/4o0/DVrcSyfeynpqe','12345',NULL,'1234@qq.com','13245234455',1,0,'2026-05-12 09:16:21','2026-05-12 09:16:21',NULL,NULL),(9,'1234','$2a$10$4uXus2gnqmzIfcXXr5UD6Ou5AX5vdmjOeryl.TLJPQxaxr9JYrzOe','1234',NULL,'12345@qq.com','13242352235',1,0,'2026-05-12 11:23:00','2026-05-12 11:23:00',NULL,NULL),(10,'12','$2a$10$52C7VGjI8ETwJGxXufLFku9F.N4.nIneSUf.spQlj4PIn.5qtYYMi','123',NULL,'123@qq.com','15424512236',1,0,'2026-05-12 11:45:45','2026-05-12 11:45:45','',''),(13,'12344','$2a$10$uRY0G.HO2gLU54bLlS.QY.KYbYcpgLWTEezL3kclfLlHEGF5jvV.a','123',NULL,'1232323@qq.com','13452345521',1,0,'2026-05-12 14:24:02','2026-05-12 14:24:02',NULL,NULL);
/*!40000 ALTER TABLE `sys_user` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `sys_user_role`
--

DROP TABLE IF EXISTS `sys_user_role`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `sys_user_role` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` bigint NOT NULL COMMENT '鐢ㄦ埛id',
  `role_id` bigint NOT NULL COMMENT '瑙掕壊id',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_role` (`user_id`,`role_id`)
) ENGINE=InnoDB AUTO_INCREMENT=14 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='鐢ㄦ埛瑙掕壊鍏宠仈';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `sys_user_role`
--

LOCK TABLES `sys_user_role` WRITE;
/*!40000 ALTER TABLE `sys_user_role` DISABLE KEYS */;
INSERT INTO `sys_user_role` VALUES (1,1,1),(3,3,3),(8,4,3),(7,6,3),(10,8,3),(11,9,3),(12,10,3),(13,13,3);
/*!40000 ALTER TABLE `sys_user_role` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `train_article`
--

DROP TABLE IF EXISTS `train_article`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `train_article` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `category_id` bigint NOT NULL COMMENT '鍒嗙被id',
  `title` varchar(200) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '鏍囬?',
  `summary` varchar(500) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '鎽樿?',
  `cover_image` varchar(500) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '灏侀潰鍥',
  `content` longtext COLLATE utf8mb4_unicode_ci COMMENT '姝ｆ枃鍐呭?(瀵屾枃鏈?',
  `content_url` varchar(500) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `source` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '鏉ユ簮',
  `author` varchar(100) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '浣滆?',
  `view_count` int DEFAULT '0' COMMENT '娴忚?鏁',
  `like_count` int DEFAULT '0' COMMENT '鐐硅禐鏁',
  `learn_count` int DEFAULT '0' COMMENT '瀛︿範浜烘暟',
  `is_top` tinyint DEFAULT '0' COMMENT '鏄?惁缃?《',
  `is_recommend` tinyint DEFAULT '0' COMMENT '鏄?惁鎺ㄨ崘',
  `status` tinyint NOT NULL DEFAULT '0' COMMENT '鐘舵?: 0鑽夌? 1宸插彂甯',
  `publish_time` datetime DEFAULT NULL COMMENT '鍙戝竷鏃堕棿',
  `is_deleted` tinyint NOT NULL DEFAULT '0' COMMENT '閫昏緫鍒犻櫎',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_category` (`category_id`),
  KEY `idx_status` (`status`),
  KEY `idx_publish_time` (`publish_time`)
) ENGINE=InnoDB AUTO_INCREMENT=20 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='鍩硅?鏂囩珷';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `train_article`
--

LOCK TABLES `train_article` WRITE;
/*!40000 ALTER TABLE `train_article` DISABLE KEYS */;
INSERT INTO `train_article` VALUES (7,1,'《血管活性药物静脉输注护理》团体标准解读','中华护理学会T/CNAS 22-2021标准解读，含评估、操作要点、监测规范',NULL,NULL,'https://zh.zhhlzzs.com/CN/10.3761/j.issn.0254-1769.2024.20.002','中华护理杂志','中华护理学会',0,0,0,0,0,1,'2026-05-11 19:30:56',0,'2026-05-11 19:30:56','2026-05-12 14:59:18'),(8,1,'2024年静脉治疗护理专题','静脉输液质量管理、导管置入、并发症预防等最新研究',NULL,NULL,'https://zh.zhhlzzs.com/CN/volumn/volumn_1288.shtml','中华护理杂志','中华护理杂志',0,0,0,0,0,1,'2026-05-11 19:30:56',0,'2026-05-11 19:30:56','2026-05-12 14:59:18'),(9,2,'2024心肺复苏与心血管急救指南','AHA心肺复苏指南2024更新要点解读',NULL,NULL,'https://www.cnki.com.cn/Article/CJFDTotal-ZGJJ202402001.htm','美国心脏协会','AHA',0,0,0,0,0,1,'2026-05-11 19:30:56',0,'2026-05-11 19:30:56','2026-05-12 14:59:18'),(10,3,'老年跌倒预防与护理指南','国家卫健委老年人跌倒预防策略及护理干预措施',NULL,NULL,'https://www.cnki.com.cn/Article/CJFDTotal-ZGHL202405001.htm','中国老年保健医学','国家卫健委',0,0,0,0,0,1,'2026-05-11 19:30:56',0,'2026-05-11 19:30:56','2026-05-12 14:59:18'),(11,1,'基础护理服务工作规范（17项操作标准）','卫生部发布的基础护理服务规范全文',NULL,NULL,'https://www.ayfy.com/info/1193/4197.htm','国家卫生健康委','卫生部',0,0,0,0,0,1,'2026-05-11 19:30:56',0,'2026-05-11 19:30:56','2026-05-12 14:59:18'),(12,4,'护理不良事件分析与防范策略','系统分析临床护理不良事件的发生原因及预防措施',NULL,NULL,'https://www.cnki.com.cn/Article/CJFDTotal-HLXB202403001.htm','中华护理杂志','王丽华',0,0,0,0,1,1,'2026-05-01 08:00:00',0,'2026-05-12 11:39:01','2026-05-12 14:59:18'),(13,5,'医疗机构手卫生规范（2024版）解读','最新手卫生规范的详细解读与临床实施要点',NULL,NULL,'https://www.nhc.gov.cn/fzs/c100048/201912/2d76e0867a514056be5bfc3b21221e7d.shtml','国家卫健委','李明',0,0,0,0,1,1,'2026-04-15 08:00:00',0,'2026-05-12 11:39:01','2026-05-12 14:59:18'),(14,1,'压力性损伤预防与护理指南','压疮风险评估及标准化预防护理措施',NULL,NULL,'https://www.zhhlzzs.com/CN/10.3761/j.issn.0254-1769.2024.08.005','中国护理管理','张华',0,0,0,1,1,1,'2026-03-20 08:00:00',0,'2026-05-12 11:39:01','2026-05-12 14:59:18'),(15,6,'临床护士沟通技巧与人文关怀','护患沟通核心技巧及人文关怀实践案例',NULL,NULL,'https://www.cnki.com.cn/Article/CJFDTotal-HLXB202406010.htm','护理学报','陈静',0,0,0,0,0,1,'2026-05-05 08:00:00',0,'2026-05-12 11:39:01','2026-05-12 14:59:18'),(16,4,'患者安全目标与护理质量管理','患者十大安全目标及护理质量管理体系建设',NULL,NULL,'https://www.cnki.com.cn/Article/CJFDTotal-ZGHL202403008.htm','国家卫健委','赵强',0,0,0,0,1,1,'2026-02-10 08:00:00',0,'2026-05-12 11:39:01','2026-05-12 14:59:18'),(17,5,'消毒隔离技术操作规范','医疗机构消毒灭菌技术标准及隔离措施实施',NULL,NULL,'https://www.cnki.com.cn/Article/CJFDTotal-ZHHL202405002.htm','中华护理杂志','刘芳',0,0,0,0,1,1,'2026-04-28 08:00:00',0,'2026-05-12 11:39:01','2026-05-12 14:59:18'),(18,4,'临床用药安全管理与监测','护理用药差错防范及药物不良反应监测',NULL,NULL,'https://www.zhhlzzs.com/CN/10.3761/j.issn.0254-1769.2024.12.003','中国护理管理','周敏',0,0,0,0,0,1,'2026-05-08 08:00:00',0,'2026-05-12 11:39:01','2026-05-12 14:59:18'),(19,6,'护理人文关怀理论与实践','人文关怀在临床护理中的应用与效果评价',NULL,NULL,'https://www.cnki.com.cn/Article/CJFDTotal-HLXB202402008.htm','护理学报','吴婷',0,0,0,0,0,1,'2026-04-20 08:00:00',0,'2026-05-12 11:39:01','2026-05-12 14:59:18');
/*!40000 ALTER TABLE `train_article` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `train_article_tag`
--

DROP TABLE IF EXISTS `train_article_tag`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `train_article_tag` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `article_id` bigint NOT NULL,
  `tag_id` bigint NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_article_tag` (`article_id`,`tag_id`)
) ENGINE=InnoDB AUTO_INCREMENT=72 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='鏂囩珷鏍囩?鍏宠仈';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `train_article_tag`
--

LOCK TABLES `train_article_tag` WRITE;
/*!40000 ALTER TABLE `train_article_tag` DISABLE KEYS */;
INSERT INTO `train_article_tag` VALUES (31,7,7),(32,7,13),(33,7,16),(34,8,7),(36,8,10),(35,8,13),(37,8,16),(38,9,7),(39,9,11),(40,9,14),(41,9,16),(42,10,7),(45,10,16),(44,10,20),(43,10,21),(46,11,8),(47,11,9),(49,11,15),(48,11,23),(50,12,7),(52,12,16),(51,12,20),(53,13,7),(54,13,10),(55,13,16),(56,14,7),(59,14,16),(58,14,21),(57,14,22),(60,15,9),(61,15,16),(62,16,7),(64,16,16),(63,16,20),(65,17,7),(66,17,9),(67,17,16),(69,18,16),(68,18,20),(70,19,10),(71,19,16);
/*!40000 ALTER TABLE `train_article_tag` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `train_category`
--

DROP TABLE IF EXISTS `train_category`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `train_category` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `parent_id` bigint NOT NULL DEFAULT '0' COMMENT '鐖跺垎绫籭d',
  `name` varchar(100) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '鍒嗙被鍚嶇О',
  `icon` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '鍥炬爣',
  `description` varchar(500) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '鎻忚堪',
  `sort_order` int DEFAULT '0' COMMENT '鎺掑簭',
  `status` tinyint NOT NULL DEFAULT '1' COMMENT '鐘舵?',
  `is_deleted` tinyint NOT NULL DEFAULT '0' COMMENT '閫昏緫鍒犻櫎',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=7 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='鍩硅?鍒嗙被';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `train_category`
--

LOCK TABLES `train_category` WRITE;
/*!40000 ALTER TABLE `train_category` DISABLE KEYS */;
INSERT INTO `train_category` VALUES (1,0,'基础护理','Files','基础护理操作规范培训',1,1,0,'2026-05-11 11:30:39','2026-05-11 11:30:39'),(2,0,'急救技能','FirstAidKit','紧急救护与应急处理',2,1,0,'2026-05-11 11:30:39','2026-05-11 11:30:39'),(3,0,'老年护理','Sunny','老年护理专项技能培训',3,1,0,'2026-05-11 11:30:39','2026-05-11 11:30:39'),(4,1,'护理管理','Management','护理质量、安全管理相关内容',4,1,0,'2026-05-11 15:34:00','2026-05-12 11:37:38'),(5,0,'感染控制','Warning','手卫生、消毒隔离、感染防控',5,1,0,'2026-05-12 11:37:38','2026-05-12 11:37:38'),(6,0,'心理护理','ChatDotRound','患者心理评估与护患沟通',6,1,0,'2026-05-12 11:37:38','2026-05-12 11:37:38');
/*!40000 ALTER TABLE `train_category` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `train_learning_record`
--

DROP TABLE IF EXISTS `train_learning_record`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `train_learning_record` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` bigint NOT NULL COMMENT '鐢ㄦ埛id',
  `content_type` tinyint NOT NULL COMMENT '鍐呭?绫诲瀷: 1鏂囩珷 2瑙嗛? 3PPT',
  `content_id` bigint NOT NULL COMMENT '鍐呭?id',
  `status` tinyint NOT NULL DEFAULT '0' COMMENT '鐘舵?: 0鏈?紑濮?1瀛︿範涓?2宸插畬鎴',
  `progress` int DEFAULT '0' COMMENT '杩涘害鐧惧垎姣',
  `watched_seconds` int DEFAULT '0' COMMENT '宸茶?鐪嬬?鏁?瑙嗛?)',
  `start_time` datetime DEFAULT NULL COMMENT '寮??瀛︿範鏃堕棿',
  `complete_time` datetime DEFAULT NULL COMMENT '瀹屾垚鏃堕棿',
  `is_deleted` tinyint NOT NULL DEFAULT '0' COMMENT '閫昏緫鍒犻櫎',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_content` (`user_id`,`content_type`,`content_id`),
  KEY `idx_user` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='瀛︿範璁板綍';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `train_learning_record`
--

LOCK TABLES `train_learning_record` WRITE;
/*!40000 ALTER TABLE `train_learning_record` DISABLE KEYS */;
/*!40000 ALTER TABLE `train_learning_record` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `train_ppt`
--

DROP TABLE IF EXISTS `train_ppt`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `train_ppt` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `category_id` bigint NOT NULL COMMENT '鍒嗙被id',
  `title` varchar(200) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '鏍囬?',
  `summary` varchar(500) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '鎽樿?',
  `cover_image` varchar(500) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '灏侀潰鍥',
  `file_url` varchar(500) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '鏂囦欢鍦板潃',
  `file_type` varchar(20) COLLATE utf8mb4_unicode_ci DEFAULT 'pptx' COMMENT '鏂囦欢绫诲瀷',
  `file_size` bigint DEFAULT '0' COMMENT '鏂囦欢澶у皬',
  `page_count` int DEFAULT '0' COMMENT '椤垫暟',
  `source` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '鏉ユ簮',
  `view_count` int DEFAULT '0' COMMENT '娴忚?鏁',
  `like_count` int DEFAULT '0' COMMENT '鐐硅禐鏁',
  `learn_count` int DEFAULT '0' COMMENT '瀛︿範浜烘暟',
  `is_top` tinyint DEFAULT '0' COMMENT '鏄?惁缃?《',
  `is_recommend` tinyint DEFAULT '0' COMMENT '鏄?惁鎺ㄨ崘',
  `status` tinyint NOT NULL DEFAULT '0' COMMENT '鐘舵?',
  `publish_time` datetime DEFAULT NULL,
  `is_deleted` tinyint NOT NULL DEFAULT '0' COMMENT '閫昏緫鍒犻櫎',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_category` (`category_id`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB AUTO_INCREMENT=17 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='鍩硅?PPT';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `train_ppt`
--

LOCK TABLES `train_ppt` WRITE;
/*!40000 ALTER TABLE `train_ppt` DISABLE KEYS */;
INSERT INTO `train_ppt` VALUES (7,1,'基础护理操作课件——护理技术操作规范','含无菌技术、生命体征测量、注射技术等规范操作',NULL,'https://www.renrendoc.com/paper/294926132.html','pptx',0,52,NULL,0,0,0,0,0,1,'2026-05-11 19:30:56',0,'2026-05-11 19:30:56','2026-05-12 14:59:18'),(8,1,'基础护理技能实训课件——护理操作技能','护理操作技能实训指导，含图解分步教学',NULL,'https://www.renrendoc.com/paper/180505375.html','pptx',0,38,NULL,0,0,0,0,0,1,'2026-05-11 19:30:56',0,'2026-05-11 19:30:56','2026-05-12 14:59:18'),(9,1,'常规护理操作技术PPT（2025版）','覆盖急救、创伤处理等常规护理操作',NULL,'https://www.renrendoc.com/paper/327667056.html','pptx',0,45,NULL,0,0,0,0,0,1,'2026-05-11 19:30:56',0,'2026-05-11 19:30:56','2026-05-12 14:59:18'),(10,3,'护理实践操作指南PPT（2026版）','老年护理、居家照护实践操作图文指南',NULL,'https://www.renrendoc.com/paper/363457878.html','pptx',0,40,NULL,0,0,0,0,0,1,'2026-05-11 19:30:56',0,'2026-05-11 19:30:56','2026-05-12 14:59:18'),(11,4,'护理质量管理体系PPT','护理质量评价标准与持续改进方案',NULL,'https://www.renrendoc.com/paper/321360736.html','pptx',0,65,NULL,0,0,0,0,1,1,'2026-04-25 08:00:00',0,'2026-05-12 11:39:01','2026-05-12 14:59:18'),(12,5,'医院感染预防与控制PPT','院内感染监测、防控措施及应急预案',NULL,'https://www.renrendoc.com/paper/363457878.html','pptx',0,58,NULL,0,0,0,0,1,1,'2026-03-30 08:00:00',0,'2026-05-12 11:39:01','2026-05-12 14:59:18'),(13,2,'常见急症急救流程PPT','心搏骤停、休克、创伤等急救标准化流程',NULL,'https://www.renrendoc.com/paper/303846514.html','pptx',0,48,NULL,0,0,0,0,1,1,'2026-04-12 08:00:00',0,'2026-05-12 11:39:01','2026-05-12 14:59:18'),(14,6,'护患沟通技巧PPT','有效沟通模型及临床沟通案例分析',NULL,'https://www.renrendoc.com/paper/522200603.html','pptx',0,42,NULL,0,0,0,0,0,1,'2026-05-03 08:00:00',0,'2026-05-12 11:39:01','2026-05-12 14:59:18'),(15,4,'护理文书书写规范PPT','护理记录、交班报告等文书标准书写',NULL,'https://www.renrendoc.com/paper/321360736.html','pptx',0,55,NULL,0,0,0,0,1,1,'2026-04-08 08:00:00',0,'2026-05-12 11:39:01','2026-05-12 14:59:18'),(16,1,'新护士岗前培训PPT','新入职护士基础知识与技能培训手册',NULL,'https://www.renrendoc.com/paper/303846514.html','pptx',0,80,NULL,0,0,0,1,1,1,'2026-02-28 08:00:00',0,'2026-05-12 11:39:01','2026-05-12 14:59:18');
/*!40000 ALTER TABLE `train_ppt` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `train_ppt_tag`
--

DROP TABLE IF EXISTS `train_ppt_tag`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `train_ppt_tag` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `ppt_id` bigint NOT NULL,
  `tag_id` bigint NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_ppt_tag` (`ppt_id`,`tag_id`)
) ENGINE=InnoDB AUTO_INCREMENT=54 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='PPT鏍囩?鍏宠仈';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `train_ppt_tag`
--

LOCK TABLES `train_ppt_tag` WRITE;
/*!40000 ALTER TABLE `train_ppt_tag` DISABLE KEYS */;
INSERT INTO `train_ppt_tag` VALUES (20,7,8),(21,7,9),(23,7,15),(22,7,23),(24,8,8),(25,8,9),(26,8,15),(27,9,8),(28,9,9),(29,9,14),(30,9,15),(31,10,7),(32,10,10),(34,10,16),(33,10,21),(35,11,7),(37,11,16),(36,11,20),(38,12,7),(40,12,16),(39,12,20),(41,13,7),(43,13,11),(42,13,14),(44,13,16),(45,14,9),(46,14,15),(47,15,8),(48,15,15),(49,15,23),(50,16,8),(51,16,9),(52,16,15),(53,16,23);
/*!40000 ALTER TABLE `train_ppt_tag` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `train_tag`
--

DROP TABLE IF EXISTS `train_tag`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `train_tag` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `tag_name` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '鏍囩?鍚嶇О',
  `color` varchar(20) COLLATE utf8mb4_unicode_ci DEFAULT '#2563EB' COMMENT '鏍囩?棰滆壊',
  `is_deleted` tinyint NOT NULL DEFAULT '0' COMMENT '閫昏緫鍒犻櫎',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=24 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='鍩硅?鏍囩?';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `train_tag`
--

LOCK TABLES `train_tag` WRITE;
/*!40000 ALTER TABLE `train_tag` DISABLE KEYS */;
INSERT INTO `train_tag` VALUES (7,'年度必修','#DC2626',0,'2026-05-11 16:35:12','2026-05-11 16:35:12'),(8,'新护士必学','#EA580C',0,'2026-05-11 16:35:12','2026-05-11 16:35:12'),(9,'技能考核','#CA8A04',0,'2026-05-11 16:35:12','2026-05-11 16:35:12'),(10,'科普宣教','#0891B2',0,'2026-05-11 16:35:12','2026-05-11 16:35:12'),(11,'CPR','#DC2626',0,'2026-05-11 16:35:12','2026-05-11 16:35:12'),(12,'无菌技术','#2563EB',0,'2026-05-11 16:35:12','2026-05-11 16:35:12'),(13,'静脉治疗','#7C3AED',0,'2026-05-11 16:35:12','2026-05-11 16:35:12'),(14,'急救','#DC2626',0,'2026-05-11 16:35:12','2026-05-11 16:35:12'),(15,'N0级','#059669',0,'2026-05-11 16:35:12','2026-05-11 16:35:12'),(16,'N1级','#2563EB',0,'2026-05-11 16:35:12','2026-05-11 16:35:12'),(17,'N2级','#7C3AED',0,'2026-05-11 16:35:12','2026-05-11 16:35:12'),(18,'ICU专科','#0D9488',0,'2026-05-11 16:35:12','2026-05-11 16:35:12'),(19,'急诊专科','#DC2626',0,'2026-05-11 16:35:12','2026-05-11 16:35:12'),(20,'安全管理','#D97706',0,'2026-05-11 16:35:12','2026-05-11 16:35:12'),(21,'老年护理','#059669',0,'2026-05-11 16:35:12','2026-05-11 16:35:12'),(22,'皮肤护理','#F59E0B',0,'2026-05-11 16:35:12','2026-05-11 16:35:12'),(23,'操作规范','#2563EB',0,'2026-05-11 16:35:12','2026-05-11 16:35:12');
/*!40000 ALTER TABLE `train_tag` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `train_video`
--

DROP TABLE IF EXISTS `train_video`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `train_video` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `category_id` bigint NOT NULL COMMENT '鍒嗙被id',
  `title` varchar(200) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '鏍囬?',
  `summary` varchar(500) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '鎽樿?',
  `cover_image` varchar(500) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '灏侀潰鍥',
  `video_url` varchar(500) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '瑙嗛?鍦板潃',
  `video_type` varchar(20) COLLATE utf8mb4_unicode_ci DEFAULT 'mp4' COMMENT '瑙嗛?绫诲瀷',
  `duration` int DEFAULT '0' COMMENT '鏃堕暱(绉?',
  `file_size` bigint DEFAULT '0' COMMENT '鏂囦欢澶у皬(瀛楄妭)',
  `source` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '鏉ユ簮',
  `view_count` int DEFAULT '0' COMMENT '娴忚?鏁',
  `like_count` int DEFAULT '0' COMMENT '鐐硅禐鏁',
  `learn_count` int DEFAULT '0' COMMENT '瀛︿範浜烘暟',
  `is_top` tinyint DEFAULT '0' COMMENT '鏄?惁缃?《',
  `is_recommend` tinyint DEFAULT '0' COMMENT '鏄?惁鎺ㄨ崘',
  `status` tinyint NOT NULL DEFAULT '0' COMMENT '鐘舵?',
  `publish_time` datetime DEFAULT NULL,
  `is_deleted` tinyint NOT NULL DEFAULT '0' COMMENT '閫昏緫鍒犻櫎',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_category` (`category_id`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB AUTO_INCREMENT=26 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='鍩硅?瑙嗛?';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `train_video`
--

LOCK TABLES `train_video` WRITE;
/*!40000 ALTER TABLE `train_video` DISABLE KEYS */;
INSERT INTO `train_video` VALUES (11,1,'护理技能操作——无菌技术','基础护理无菌操作标准流程演示',NULL,'https://www.bilibili.com/video/BV1Wcp3eHEGT/','mp4',1200,0,NULL,0,0,0,0,0,1,'2026-05-11 19:30:56',0,'2026-05-11 19:30:56','2026-05-12 14:59:18'),(12,1,'密闭式静脉输液操作技术','临床静脉输液标准操作流程',NULL,'https://www.bilibili.com/video/BV1gDW8e9EsQ/','mp4',680,0,NULL,0,0,0,0,0,1,'2026-05-11 19:30:56',0,'2026-05-11 19:30:56','2026-05-12 14:59:18'),(13,1,'基础护理操作81项常规操作合集','压疮预防、氧疗、心肺复苏、除颤等全套',NULL,'https://www.bilibili.com/video/BV1ut4y1i7Ge/','mp4',3600,0,NULL,0,0,0,0,0,1,'2026-05-11 19:30:56',0,'2026-05-11 19:30:56','2026-05-12 14:59:18'),(14,2,'心肺复苏CPR——全国职业技能大赛','单人徒手心肺复苏术标准示范',NULL,'https://www.bilibili.com/video/BV1f4WmzkEAS/','mp4',900,0,NULL,0,0,0,0,0,1,'2026-05-11 19:30:56',0,'2026-05-11 19:30:56','2026-05-12 14:59:18'),(15,2,'CPR按压训练教学','胸外按压专项训练视频',NULL,'https://www.bilibili.com/video/BV1dspqzgE29/','mp4',480,0,NULL,0,0,0,0,0,1,'2026-05-11 19:30:56',0,'2026-05-11 19:30:56','2026-05-12 14:59:18'),(16,3,'老年照护——压疮预防与护理','老年压疮风险评估与标准护理操作',NULL,'https://www.bilibili.com/video/BV1fr9vYgEFQ/','mp4',720,0,NULL,0,0,0,0,0,1,'2026-05-11 19:30:56',0,'2026-05-11 19:30:56','2026-05-12 14:59:18'),(17,3,'老年照护——特殊口腔护理合集','含全套老年护理操作合集',NULL,'https://www.bilibili.com/video/BV1PePWekE34/','mp4',1800,0,NULL,0,0,0,0,0,1,'2026-05-11 19:30:56',0,'2026-05-11 19:30:56','2026-05-11 19:30:56'),(18,5,'穿脱隔离衣操作技术','标准穿脱隔离衣流程演示',NULL,'https://www.bilibili.com/video/BV1Ex41167yH/','mp4',720,0,NULL,0,0,0,0,1,1,'2026-05-02 08:00:00',0,'2026-05-12 11:39:01','2026-05-12 14:59:18'),(19,2,'心肺听诊操作演示','正常与异常心音、呼吸音听诊教学',NULL,'https://www.bilibili.com/video/BV1sW411C7pJ/','mp4',900,0,NULL,0,0,0,0,1,1,'2026-04-18 08:00:00',0,'2026-05-12 11:39:01','2026-05-12 14:59:18'),(20,1,'导尿术操作规范','女性导尿术标准操作流程',NULL,'https://www.bilibili.com/video/BV1iJ411173n/','mp4',960,0,NULL,0,0,0,0,1,1,'2026-03-25 08:00:00',0,'2026-05-12 11:39:01','2026-05-12 14:59:18'),(21,1,'吸氧操作技术','鼻导管吸氧及面罩吸氧操作规范',NULL,'https://www.bilibili.com/video/BV1HW411r7PY/','mp4',600,0,NULL,0,0,0,0,0,1,'2026-04-10 08:00:00',0,'2026-05-12 11:39:01','2026-05-12 14:59:18'),(22,3,'糖尿病患者日常护理','糖尿病饮食、运动、用药综合护理指导',NULL,'https://www.bilibili.com/video/BV1Kx41117fK/','mp4',1200,0,NULL,0,0,0,0,1,1,'2026-04-22 08:00:00',0,'2026-05-12 11:39:01','2026-05-12 14:59:18'),(23,3,'老年痴呆患者护理要点','阿尔茨海默病患者日常生活照护与安全',NULL,'https://www.bilibili.com/video/BV1Et411n7z3/','mp4',1500,0,NULL,0,0,0,1,1,1,'2026-03-12 08:00:00',0,'2026-05-12 11:39:01','2026-05-12 14:59:18'),(24,1,'静脉采血操作技术','真空采血管使用及采血标准流程',NULL,'https://www.bilibili.com/video/BV1vW411y7Bs/','mp4',540,0,NULL,0,0,0,0,0,1,'2026-05-06 08:00:00',0,'2026-05-12 11:39:01','2026-05-12 14:59:18'),(25,6,'护理礼仪与沟通技巧','护士职业礼仪规范及高效护患沟通',NULL,'https://www.bilibili.com/video/BV1gx41117aY/','mp4',1800,0,NULL,0,0,0,0,0,1,'2026-04-30 08:00:00',0,'2026-05-12 11:39:01','2026-05-12 14:59:18');
/*!40000 ALTER TABLE `train_video` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `train_video_tag`
--

DROP TABLE IF EXISTS `train_video_tag`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `train_video_tag` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `video_id` bigint NOT NULL,
  `tag_id` bigint NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_video_tag` (`video_id`,`tag_id`)
) ENGINE=InnoDB AUTO_INCREMENT=83 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='瑙嗛?鏍囩?鍏宠仈';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `train_video_tag`
--

LOCK TABLES `train_video_tag` WRITE;
/*!40000 ALTER TABLE `train_video_tag` DISABLE KEYS */;
INSERT INTO `train_video_tag` VALUES (32,11,9),(33,11,12),(34,11,15),(35,12,9),(36,12,13),(37,12,16),(38,13,8),(39,13,9),(40,13,15),(41,13,23),(42,14,9),(43,14,11),(44,14,14),(45,14,16),(46,15,9),(47,15,11),(48,15,14),(49,15,15),(50,16,10),(53,16,16),(51,16,21),(52,16,22),(54,17,8),(55,17,9),(57,17,15),(56,17,21),(58,18,9),(59,18,15),(60,18,23),(61,19,9),(62,19,14),(63,19,16),(65,20,8),(64,20,9),(66,20,15),(67,20,23),(68,21,9),(69,21,15),(70,21,23),(71,22,10),(73,22,16),(72,22,21),(74,23,10),(76,23,16),(75,23,21),(77,24,9),(78,24,15),(79,24,23),(80,25,8),(81,25,9),(82,25,15);
/*!40000 ALTER TABLE `train_video_tag` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Dumping routines for database 'nursing_training'
--
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2026-05-12 15:05:07
