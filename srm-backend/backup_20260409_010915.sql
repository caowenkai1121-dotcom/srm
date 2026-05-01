mysqldump: [Warning] Using a password on the command line interface can be insecure.
-- MySQL dump 10.13  Distrib 8.0.45, for Linux (x86_64)
--
-- Host: localhost    Database: srm_huangjiaxiaohu
-- ------------------------------------------------------
-- Server version	8.0.45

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
-- Table structure for table `batch_trace`
--

DROP TABLE IF EXISTS `batch_trace`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `batch_trace` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `batch_no` varchar(50) NOT NULL COMMENT '批次号',
  `supplier_id` bigint NOT NULL COMMENT '供应商ID',
  `material_name` varchar(200) NOT NULL COMMENT '物料名称',
  `production_date` date DEFAULT NULL COMMENT '生产日期',
  `expiry_date` date DEFAULT NULL COMMENT '过期日期',
  `quantity` decimal(15,4) DEFAULT NULL COMMENT '数量',
  `unit` varchar(20) DEFAULT NULL COMMENT '单位',
  `delivery_id` bigint DEFAULT NULL COMMENT '发货单ID',
  `order_id` bigint DEFAULT NULL COMMENT '订单ID',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `create_by` varchar(50) DEFAULT NULL COMMENT '创建人',
  `deleted` tinyint DEFAULT '0' COMMENT '删除标记：0-未删除，1-已删除',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_batch_no` (`batch_no`),
  KEY `idx_supplier_id` (`supplier_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='批次追溯表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `batch_trace`
--

LOCK TABLES `batch_trace` WRITE;
/*!40000 ALTER TABLE `batch_trace` DISABLE KEYS */;
/*!40000 ALTER TABLE `batch_trace` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `bid_announcement`
--

DROP TABLE IF EXISTS `bid_announcement`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `bid_announcement` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `project_id` bigint NOT NULL COMMENT '招标项目ID',
  `announcement_type` tinyint NOT NULL COMMENT '公告类型：1-招标公告，2-中标公告，3-变更公告，4-结果公告',
  `title` varchar(200) NOT NULL COMMENT '公告标题',
  `content` text COMMENT '公告内容',
  `publish_time` datetime DEFAULT NULL COMMENT '发布时间',
  `status` tinyint DEFAULT '0' COMMENT '状态：0-草稿，1-已发布',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `create_by` varchar(50) DEFAULT NULL COMMENT '创建人',
  `deleted` tinyint DEFAULT '0' COMMENT '删除标记',
  PRIMARY KEY (`id`),
  KEY `idx_project` (`project_id`),
  KEY `idx_type` (`announcement_type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='招标公告表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `bid_announcement`
--

LOCK TABLES `bid_announcement` WRITE;
/*!40000 ALTER TABLE `bid_announcement` DISABLE KEYS */;
/*!40000 ALTER TABLE `bid_announcement` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `bid_approval_record`
--

DROP TABLE IF EXISTS `bid_approval_record`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `bid_approval_record` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `project_id` bigint NOT NULL COMMENT '招标项目ID',
  `approval_type` tinyint NOT NULL COMMENT '审批类型：1-立项审批，2-定标审批，3-废标审批',
  `approval_node` varchar(100) DEFAULT NULL COMMENT '审批节点',
  `approver_id` bigint DEFAULT NULL COMMENT '审批人ID',
  `approver_name` varchar(50) DEFAULT NULL COMMENT '审批人姓名',
  `approval_status` tinyint DEFAULT '0' COMMENT '审批状态：0-待审批，1-审批通过，2-审批驳回',
  `approval_time` datetime DEFAULT NULL COMMENT '审批时间',
  `approval_opinion` varchar(500) DEFAULT NULL COMMENT '审批意见',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_project_id` (`project_id`),
  KEY `idx_approver_id` (`approver_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='招标审批记录表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `bid_approval_record`
--

LOCK TABLES `bid_approval_record` WRITE;
/*!40000 ALTER TABLE `bid_approval_record` DISABLE KEYS */;
/*!40000 ALTER TABLE `bid_approval_record` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `bid_award_record`
--

DROP TABLE IF EXISTS `bid_award_record`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `bid_award_record` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `project_id` bigint NOT NULL COMMENT '招标项目ID',
  `supplier_id` bigint NOT NULL COMMENT '中标供应商ID',
  `supplier_name` varchar(100) DEFAULT NULL COMMENT '供应商名称',
  `award_amount` decimal(15,2) DEFAULT NULL COMMENT '中标金额',
  `award_time` datetime DEFAULT NULL COMMENT '定标时间',
  `awarder` varchar(50) DEFAULT NULL COMMENT '定标人',
  `notice_sent` tinyint DEFAULT '0' COMMENT '是否已发送中标通知书',
  `notice_time` datetime DEFAULT NULL COMMENT '发送通知书时间',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_project` (`project_id`),
  KEY `idx_supplier` (`supplier_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='定标记录表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `bid_award_record`
--

LOCK TABLES `bid_award_record` WRITE;
/*!40000 ALTER TABLE `bid_award_record` DISABLE KEYS */;
/*!40000 ALTER TABLE `bid_award_record` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `bid_document`
--

DROP TABLE IF EXISTS `bid_document`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `bid_document` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `project_id` bigint NOT NULL COMMENT '项目ID',
  `document_name` varchar(200) NOT NULL COMMENT '文件名称',
  `document_type` varchar(50) DEFAULT NULL COMMENT '文件类型',
  `file_url` varchar(500) DEFAULT NULL COMMENT '文件URL',
  `file_size` bigint DEFAULT NULL COMMENT '文件大小',
  `sort` int DEFAULT '0' COMMENT '排序',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `create_by` varchar(50) DEFAULT NULL COMMENT '创建人',
  `deleted` tinyint DEFAULT '0' COMMENT '删除标记：0-未删除，1-已删除',
  PRIMARY KEY (`id`),
  KEY `idx_project_id` (`project_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='招标文件表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `bid_document`
--

LOCK TABLES `bid_document` WRITE;
/*!40000 ALTER TABLE `bid_document` DISABLE KEYS */;
/*!40000 ALTER TABLE `bid_document` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `bid_evaluation_committee`
--

DROP TABLE IF EXISTS `bid_evaluation_committee`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `bid_evaluation_committee` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `project_id` bigint NOT NULL COMMENT '招标项目ID',
  `user_id` bigint NOT NULL COMMENT '评委用户ID',
  `user_name` varchar(50) DEFAULT NULL COMMENT '评委姓名',
  `role_type` tinyint DEFAULT '1' COMMENT '角色类型：1-评委，2-组长',
  `is_submitted` tinyint DEFAULT '0' COMMENT '是否已提交评分：0-否，1-是',
  `submit_time` datetime DEFAULT NULL COMMENT '提交时间',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `create_by` varchar(50) DEFAULT NULL COMMENT '创建人',
  `deleted` tinyint DEFAULT '0' COMMENT '删除标记',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_project_user` (`project_id`,`user_id`),
  KEY `idx_project` (`project_id`),
  KEY `idx_user` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='评标委员会表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `bid_evaluation_committee`
--

LOCK TABLES `bid_evaluation_committee` WRITE;
/*!40000 ALTER TABLE `bid_evaluation_committee` DISABLE KEYS */;
/*!40000 ALTER TABLE `bid_evaluation_committee` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `bid_evaluation_criteria`
--

DROP TABLE IF EXISTS `bid_evaluation_criteria`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `bid_evaluation_criteria` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `project_id` bigint NOT NULL COMMENT '招标项目ID',
  `criteria_name` varchar(100) NOT NULL COMMENT '评审项名称',
  `criteria_type` tinyint NOT NULL COMMENT '评审项类型：1-技术评审，2-商务评审',
  `weight` decimal(5,2) NOT NULL COMMENT '权重(%)',
  `max_score` int DEFAULT '100' COMMENT '满分',
  `description` varchar(500) DEFAULT NULL COMMENT '评审说明',
  `sort` int DEFAULT '0' COMMENT '排序号',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `create_by` varchar(50) DEFAULT NULL COMMENT '创建人',
  `deleted` tinyint DEFAULT '0' COMMENT '删除标记',
  PRIMARY KEY (`id`),
  KEY `idx_project` (`project_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='评标标准表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `bid_evaluation_criteria`
--

LOCK TABLES `bid_evaluation_criteria` WRITE;
/*!40000 ALTER TABLE `bid_evaluation_criteria` DISABLE KEYS */;
/*!40000 ALTER TABLE `bid_evaluation_criteria` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `bid_evaluation_result`
--

DROP TABLE IF EXISTS `bid_evaluation_result`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `bid_evaluation_result` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `project_id` bigint NOT NULL COMMENT '招标项目ID',
  `tender_id` bigint NOT NULL COMMENT '投标记录ID',
  `supplier_id` bigint NOT NULL COMMENT '供应商ID',
  `technical_score` decimal(5,2) DEFAULT NULL COMMENT '技术得分',
  `business_score` decimal(5,2) DEFAULT NULL COMMENT '商务得分',
  `total_score` decimal(5,2) DEFAULT NULL COMMENT '综合得分',
  `ranking` int DEFAULT NULL COMMENT '排名',
  `is_winner` tinyint DEFAULT '0' COMMENT '是否中标：0-否，1-是',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_project` (`project_id`),
  KEY `idx_tender` (`tender_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='评标结果表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `bid_evaluation_result`
--

LOCK TABLES `bid_evaluation_result` WRITE;
/*!40000 ALTER TABLE `bid_evaluation_result` DISABLE KEYS */;
/*!40000 ALTER TABLE `bid_evaluation_result` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `bid_evaluation_score`
--

DROP TABLE IF EXISTS `bid_evaluation_score`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `bid_evaluation_score` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `project_id` bigint NOT NULL COMMENT '招标项目ID',
  `tender_id` bigint NOT NULL COMMENT '投标记录ID',
  `criteria_id` bigint NOT NULL COMMENT '评标标准ID',
  `evaluator_id` bigint NOT NULL COMMENT '评委ID',
  `score` decimal(5,2) NOT NULL COMMENT '得分',
  `comment` varchar(500) DEFAULT NULL COMMENT '评语',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `create_by` varchar(50) DEFAULT NULL COMMENT '创建人',
  PRIMARY KEY (`id`),
  KEY `idx_project` (`project_id`),
  KEY `idx_tender` (`tender_id`),
  KEY `idx_evaluator` (`evaluator_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='评标评分表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `bid_evaluation_score`
--

LOCK TABLES `bid_evaluation_score` WRITE;
/*!40000 ALTER TABLE `bid_evaluation_score` DISABLE KEYS */;
/*!40000 ALTER TABLE `bid_evaluation_score` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `bid_history_price`
--

DROP TABLE IF EXISTS `bid_history_price`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `bid_history_price` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `item_code` varchar(50) DEFAULT NULL COMMENT '物料编码',
  `item_name` varchar(200) NOT NULL COMMENT '物料名称',
  `specification` varchar(500) DEFAULT NULL COMMENT '规格型号',
  `supplier_id` bigint DEFAULT NULL COMMENT '供应商ID',
  `supplier_name` varchar(100) DEFAULT NULL COMMENT '供应商名称',
  `project_id` bigint DEFAULT NULL COMMENT '招标项目ID',
  `project_code` varchar(50) DEFAULT NULL COMMENT '项目编号',
  `unit_price` decimal(15,2) DEFAULT NULL COMMENT '单价',
  `quantity` decimal(15,4) DEFAULT NULL COMMENT '数量',
  `total_price` decimal(15,2) DEFAULT NULL COMMENT '总价',
  `currency` varchar(10) DEFAULT 'CNY' COMMENT '币种',
  `transaction_date` date DEFAULT NULL COMMENT '成交日期',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_item_code` (`item_code`),
  KEY `idx_item_name` (`item_name`),
  KEY `idx_supplier` (`supplier_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='历史价格表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `bid_history_price`
--

LOCK TABLES `bid_history_price` WRITE;
/*!40000 ALTER TABLE `bid_history_price` DISABLE KEYS */;
/*!40000 ALTER TABLE `bid_history_price` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `bid_invite`
--

DROP TABLE IF EXISTS `bid_invite`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `bid_invite` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `project_id` bigint NOT NULL COMMENT '项目ID',
  `supplier_id` bigint NOT NULL COMMENT '供应商ID',
  `invite_status` tinyint DEFAULT '0' COMMENT '邀请状态：0-待确认，1-已接受，2-已拒绝',
  `invite_time` datetime DEFAULT NULL COMMENT '邀请时间',
  `response_time` datetime DEFAULT NULL COMMENT '响应时间',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `create_by` varchar(50) DEFAULT NULL COMMENT '创建人',
  `deleted` tinyint DEFAULT '0' COMMENT '删除标记：0-未删除，1-已删除',
  PRIMARY KEY (`id`),
  KEY `idx_project_id` (`project_id`),
  KEY `idx_supplier_id` (`supplier_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='邀请供应商表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `bid_invite`
--

LOCK TABLES `bid_invite` WRITE;
/*!40000 ALTER TABLE `bid_invite` DISABLE KEYS */;
/*!40000 ALTER TABLE `bid_invite` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `bid_invite_supplier`
--

DROP TABLE IF EXISTS `bid_invite_supplier`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `bid_invite_supplier` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `project_id` bigint NOT NULL COMMENT '招标项目ID',
  `supplier_id` bigint NOT NULL COMMENT '供应商ID',
  `supplier_name` varchar(100) DEFAULT NULL COMMENT '供应商名称',
  `invite_status` tinyint DEFAULT '0' COMMENT '邀请状态：0-待确认，1-已接受，2-已拒绝',
  `invite_time` datetime DEFAULT NULL COMMENT '邀请时间',
  `response_time` datetime DEFAULT NULL COMMENT '响应时间',
  `is_submitted` tinyint DEFAULT '0' COMMENT '是否已投标：0-否，1-是',
  `notify_sent` tinyint DEFAULT '0' COMMENT '是否已发送通知：0-否，1-是',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `create_by` varchar(50) DEFAULT NULL COMMENT '创建人',
  `deleted` tinyint DEFAULT '0' COMMENT '删除标记',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_project_supplier` (`project_id`,`supplier_id`),
  KEY `idx_project` (`project_id`),
  KEY `idx_supplier` (`supplier_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='邀请供应商表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `bid_invite_supplier`
--

LOCK TABLES `bid_invite_supplier` WRITE;
/*!40000 ALTER TABLE `bid_invite_supplier` DISABLE KEYS */;
/*!40000 ALTER TABLE `bid_invite_supplier` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `bid_opening_record`
--

DROP TABLE IF EXISTS `bid_opening_record`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `bid_opening_record` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `project_id` bigint NOT NULL COMMENT '招标项目ID',
  `tender_id` bigint NOT NULL COMMENT '投标记录ID',
  `supplier_id` bigint NOT NULL COMMENT '供应商ID',
  `supplier_name` varchar(100) DEFAULT NULL COMMENT '供应商名称',
  `tender_amount` decimal(15,2) DEFAULT NULL COMMENT '投标金额',
  `opening_time` datetime DEFAULT NULL COMMENT '开标时间',
  `opener` varchar(50) DEFAULT NULL COMMENT '开标人',
  `is_valid` tinyint DEFAULT '1' COMMENT '是否有效',
  `invalid_reason` varchar(500) DEFAULT NULL COMMENT '废标原因',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_project` (`project_id`),
  KEY `idx_tender` (`tender_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='开标记录表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `bid_opening_record`
--

LOCK TABLES `bid_opening_record` WRITE;
/*!40000 ALTER TABLE `bid_opening_record` DISABLE KEYS */;
/*!40000 ALTER TABLE `bid_opening_record` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `bid_project`
--

DROP TABLE IF EXISTS `bid_project`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `bid_project` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `project_code` varchar(50) NOT NULL COMMENT '项目编号',
  `project_name` varchar(200) NOT NULL COMMENT '项目名称',
  `category_id` bigint DEFAULT NULL COMMENT '品类ID',
  `bid_type` tinyint NOT NULL COMMENT '招标类型：1-公开招标，2-邀请招标，3-线上定价',
  `procurement_type` tinyint DEFAULT '1' COMMENT 'é‡‡è´­ç±»åž‹ï¼š1-ç‰©èµ„é‡‡è´­ï¼Œ2-å·¥ç¨‹é‡‡è´­ï¼Œ3-æœåŠ¡é‡‡è´­',
  `procurement_method` tinyint DEFAULT '1' COMMENT 'é‡‡è´­æ–¹å¼ï¼š1-å…¬å¼€æ‹›æ ‡ï¼Œ2-é‚€è¯·æ‹›æ ‡ï¼Œ3-ç«žäº‰æ€§è°ˆåˆ¤ï¼Œ4-è¯¢ä»·é‡‡è´­ï¼Œ5-å•ä¸€æ¥æº',
  `evaluation_method` tinyint DEFAULT '1' COMMENT 'è¯„æ ‡æ–¹æ³•ï¼š1-ç»¼åˆè¯„åˆ†æ³•ï¼Œ2-æœ€ä½Žä»·ä¸­æ ‡æ³•ï¼Œ3-æ€§ä»·æ¯”æ³•',
  `bond_required` tinyint DEFAULT '0' COMMENT 'æ˜¯å¦éœ€è¦ä¿è¯é‡‘ï¼š0-å¦ï¼Œ1-æ˜¯',
  `bond_amount` decimal(15,2) DEFAULT NULL COMMENT 'ä¿è¯é‡‘é‡‘é¢',
  `bond_deadline` datetime DEFAULT NULL COMMENT 'ä¿è¯é‡‘æˆªæ­¢æ—¶é—´',
  `max_rounds` int DEFAULT '1' COMMENT 'æœ€å¤§æŠ¥ä»·è½®æ¬¡',
  `current_round` int DEFAULT '1' COMMENT 'å½“å‰æŠ¥ä»·è½®æ¬¡',
  `allow_partial_bid` tinyint DEFAULT '1' COMMENT 'æ˜¯å¦å…è®¸åˆ†é¡¹æŠ•æ ‡ï¼š0-å¦ï¼Œ1-æ˜¯',
  `delivery_address` varchar(500) DEFAULT NULL COMMENT 'äº¤è´§åœ°å€',
  `delivery_requirement` varchar(1000) DEFAULT NULL COMMENT 'äº¤è´§è¦æ±‚',
  `payment_terms` varchar(500) DEFAULT NULL COMMENT 'ä»˜æ¬¾æ¡ä»¶',
  `contact_person` varchar(50) DEFAULT NULL COMMENT 'è”ç³»äºº',
  `contact_phone` varchar(20) DEFAULT NULL COMMENT 'è”ç³»ç”µè¯',
  `invited_supplier_count` int DEFAULT '0' COMMENT 'é‚€è¯·ä¾›åº”å•†æ•°é‡',
  `submitted_supplier_count` int DEFAULT '0' COMMENT 'å·²æŠ•æ ‡ä¾›åº”å•†æ•°é‡',
  `lowest_bid_amount` decimal(15,2) DEFAULT NULL COMMENT 'æœ€ä½ŽæŠ•æ ‡é‡‘é¢',
  `highest_bid_amount` decimal(15,2) DEFAULT NULL COMMENT 'æœ€é«˜æŠ•æ ‡é‡‘é¢',
  `winning_supplier_id` bigint DEFAULT NULL COMMENT 'ä¸­æ ‡ä¾›åº”å•†ID',
  `winning_amount` decimal(15,2) DEFAULT NULL COMMENT 'ä¸­æ ‡é‡‘é¢',
  `flow_status` tinyint DEFAULT '0' COMMENT 'å®¡æ‰¹çŠ¶æ€ï¼š0-æœªæäº¤ï¼Œ1-å®¡æ‰¹ä¸­ï¼Œ2-å®¡æ‰¹é€šè¿‡ï¼Œ3-å®¡æ‰¹é©³å›ž',
  `flow_instance_id` varchar(50) DEFAULT NULL COMMENT 'å®¡æ‰¹æµç¨‹å®žä¾‹ID',
  `org_id` bigint DEFAULT NULL COMMENT 'ç»„ç»‡æœºæž„ID',
  `budget_amount` decimal(15,2) DEFAULT NULL COMMENT '预算金额',
  `currency` varchar(10) DEFAULT 'CNY' COMMENT '币种',
  `bid_start_time` datetime DEFAULT NULL COMMENT '开始时间',
  `bid_end_time` datetime DEFAULT NULL COMMENT '截止时间',
  `open_bid_time` datetime DEFAULT NULL COMMENT '开标时间',
  `project_status` tinyint DEFAULT '1' COMMENT '项目状态：1-草稿，2-发布中，3-开标中，4-评标中，5-已定标，6-已流标',
  `description` text COMMENT '项目描述',
  `requirements` text COMMENT '技术要求',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `create_by` varchar(50) DEFAULT NULL COMMENT '创建人',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `update_by` varchar(50) DEFAULT NULL COMMENT '更新人',
  `deleted` tinyint DEFAULT '0' COMMENT '删除标记：0-未删除，1-已删除',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  `sourcing_request_id` bigint DEFAULT NULL COMMENT '关联寻源需求ID',
  `sourcing_request_code` varchar(50) DEFAULT NULL COMMENT '寻源需求编号',
  `contract_id` bigint DEFAULT NULL COMMENT '关联合同ID',
  `contract_code` varchar(50) DEFAULT NULL COMMENT '合同编号',
  `order_id` bigint DEFAULT NULL COMMENT '关联采购订单ID',
  `order_code` varchar(50) DEFAULT NULL COMMENT '采购订单编号',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_project_code` (`project_code`),
  KEY `idx_project_status` (`project_status`),
  KEY `idx_project_time` (`bid_start_time`,`bid_end_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='招标项目表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `bid_project`
--

LOCK TABLES `bid_project` WRITE;
/*!40000 ALTER TABLE `bid_project` DISABLE KEYS */;
/*!40000 ALTER TABLE `bid_project` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `bid_project_file`
--

DROP TABLE IF EXISTS `bid_project_file`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `bid_project_file` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `project_id` bigint NOT NULL COMMENT '招标项目ID',
  `file_name` varchar(200) NOT NULL COMMENT '文件名称',
  `file_type` varchar(50) DEFAULT NULL COMMENT '文件类型：1-招标文件，2-技术规格书，3-图纸，4-其他',
  `file_url` varchar(500) NOT NULL COMMENT '文件URL',
  `file_size` bigint DEFAULT NULL COMMENT '文件大小(字节)',
  `download_count` int DEFAULT '0' COMMENT '下载次数',
  `sort` int DEFAULT '0' COMMENT '排序号',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `create_by` varchar(50) DEFAULT NULL COMMENT '创建人',
  `deleted` tinyint DEFAULT '0' COMMENT '删除标记',
  PRIMARY KEY (`id`),
  KEY `idx_project` (`project_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='招标文件表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `bid_project_file`
--

LOCK TABLES `bid_project_file` WRITE;
/*!40000 ALTER TABLE `bid_project_file` DISABLE KEYS */;
/*!40000 ALTER TABLE `bid_project_file` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `bid_project_item`
--

DROP TABLE IF EXISTS `bid_project_item`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `bid_project_item` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `project_id` bigint NOT NULL COMMENT '招标项目ID',
  `item_code` varchar(50) DEFAULT NULL COMMENT '物料编码',
  `item_name` varchar(200) NOT NULL COMMENT '物料名称',
  `specification` varchar(500) DEFAULT NULL COMMENT '规格型号',
  `unit` varchar(20) DEFAULT NULL COMMENT '计量单位',
  `quantity` decimal(15,4) NOT NULL COMMENT '采购数量',
  `budget_price` decimal(15,2) DEFAULT NULL COMMENT '预算单价',
  `budget_amount` decimal(15,2) DEFAULT NULL COMMENT '预算金额',
  `delivery_date` date DEFAULT NULL COMMENT '交货日期',
  `quality_requirement` varchar(1000) DEFAULT NULL COMMENT '质量要求',
  `technical_params` text COMMENT '技术参数',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  `sort` int DEFAULT '0' COMMENT '排序号',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint DEFAULT '0' COMMENT '删除标记',
  PRIMARY KEY (`id`),
  KEY `idx_project` (`project_id`),
  KEY `idx_item_code` (`item_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='招标物料明细表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `bid_project_item`
--

LOCK TABLES `bid_project_item` WRITE;
/*!40000 ALTER TABLE `bid_project_item` DISABLE KEYS */;
/*!40000 ALTER TABLE `bid_project_item` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `bid_quotation_round`
--

DROP TABLE IF EXISTS `bid_quotation_round`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `bid_quotation_round` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `project_id` bigint NOT NULL COMMENT '招标项目ID',
  `round_number` int NOT NULL COMMENT '轮次号',
  `start_time` datetime DEFAULT NULL COMMENT '开始时间',
  `end_time` datetime DEFAULT NULL COMMENT '截止时间',
  `round_status` tinyint DEFAULT '1' COMMENT '轮次状态：1-进行中，2-已结束',
  `min_amount` decimal(15,2) DEFAULT NULL COMMENT '本轮最低报价',
  `max_amount` decimal(15,2) DEFAULT NULL COMMENT '本轮最高报价',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_project` (`project_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='报价轮次表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `bid_quotation_round`
--

LOCK TABLES `bid_quotation_round` WRITE;
/*!40000 ALTER TABLE `bid_quotation_round` DISABLE KEYS */;
/*!40000 ALTER TABLE `bid_quotation_round` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `bid_template`
--

DROP TABLE IF EXISTS `bid_template`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `bid_template` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `template_name` varchar(100) NOT NULL COMMENT '模板名称',
  `template_type` tinyint DEFAULT NULL COMMENT '模板类型：1-招标文件模板，2-评标标准模板',
  `content` text COMMENT '模板内容(JSON)',
  `status` tinyint DEFAULT '1' COMMENT '状态：0-禁用，1-启用',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `create_by` varchar(50) DEFAULT NULL COMMENT '创建人',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint DEFAULT '0' COMMENT '删除标记',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='招标模板表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `bid_template`
--

LOCK TABLES `bid_template` WRITE;
/*!40000 ALTER TABLE `bid_template` DISABLE KEYS */;
/*!40000 ALTER TABLE `bid_template` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `bid_tender`
--

DROP TABLE IF EXISTS `bid_tender`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `bid_tender` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `project_id` bigint NOT NULL COMMENT '招标项目ID',
  `tender_code` varchar(50) DEFAULT NULL COMMENT '投标编号',
  `supplier_id` bigint NOT NULL COMMENT '供应商ID',
  `tender_amount` decimal(15,2) DEFAULT NULL COMMENT '投标金额',
  `tender_files` text COMMENT '投标文件(JSON)',
  `technical_files` text COMMENT '技术文件(JSON)',
  `business_files` text COMMENT '商务文件(JSON)',
  `bid_round` int DEFAULT '1' COMMENT '报价轮次',
  `bond_status` tinyint DEFAULT '0' COMMENT '保证金状态：0-未缴纳，1-已缴纳，2-已退还，3-已没收',
  `bond_amount` decimal(15,2) DEFAULT NULL COMMENT '保证金金额',
  `bond_time` datetime DEFAULT NULL COMMENT '保证金缴纳时间',
  `bond_refund_time` datetime DEFAULT NULL COMMENT '保证金退还时间',
  `validity_period` int DEFAULT NULL COMMENT '投标有效期(天)',
  `expire_date` datetime DEFAULT NULL COMMENT '投标截止日期',
  `is_valid` tinyint DEFAULT '1' COMMENT '是否有效：0-废标，1-有效',
  `invalid_reason` varchar(500) DEFAULT NULL COMMENT '废标原因',
  `contact_person` varchar(50) DEFAULT NULL COMMENT '联系人',
  `contact_phone` varchar(20) DEFAULT NULL COMMENT '联系电话',
  `tender_status` tinyint DEFAULT '1' COMMENT '投标状态：1-已提交，2-已开标，3-中标，4-未中标',
  `technical_score` decimal(5,2) DEFAULT NULL COMMENT '技术得分',
  `business_score` decimal(5,2) DEFAULT NULL COMMENT '商务得分',
  `total_score` decimal(5,2) DEFAULT NULL COMMENT '综合得分',
  `ranking` int DEFAULT NULL COMMENT '排名',
  `submit_time` datetime DEFAULT NULL COMMENT '提交时间',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `create_by` varchar(50) DEFAULT NULL COMMENT '创建人',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `update_by` varchar(50) DEFAULT NULL COMMENT '更新人',
  `deleted` tinyint DEFAULT '0' COMMENT '删除标记',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`id`),
  KEY `idx_project` (`project_id`),
  KEY `idx_supplier` (`supplier_id`),
  KEY `idx_status` (`tender_status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='投标记录表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `bid_tender`
--

LOCK TABLES `bid_tender` WRITE;
/*!40000 ALTER TABLE `bid_tender` DISABLE KEYS */;
/*!40000 ALTER TABLE `bid_tender` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `bid_tender_item`
--

DROP TABLE IF EXISTS `bid_tender_item`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `bid_tender_item` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `tender_id` bigint NOT NULL COMMENT '投标记录ID',
  `project_item_id` bigint DEFAULT NULL COMMENT '招标物料明细ID',
  `item_code` varchar(50) DEFAULT NULL COMMENT '物料编码',
  `item_name` varchar(200) NOT NULL COMMENT '物料名称',
  `specification` varchar(500) DEFAULT NULL COMMENT '规格型号',
  `unit` varchar(20) DEFAULT NULL COMMENT '计量单位',
  `quantity` decimal(15,4) DEFAULT NULL COMMENT '投标数量',
  `unit_price` decimal(15,2) DEFAULT NULL COMMENT '投标单价',
  `total_price` decimal(15,2) DEFAULT NULL COMMENT '投标总价',
  `delivery_date` date DEFAULT NULL COMMENT '交货日期',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `deleted` tinyint DEFAULT '0' COMMENT '删除标记',
  PRIMARY KEY (`id`),
  KEY `idx_tender` (`tender_id`),
  KEY `idx_project_item` (`project_item_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='投标明细表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `bid_tender_item`
--

LOCK TABLES `bid_tender_item` WRITE;
/*!40000 ALTER TABLE `bid_tender_item` DISABLE KEYS */;
/*!40000 ALTER TABLE `bid_tender_item` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `contract`
--

DROP TABLE IF EXISTS `contract`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `contract` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `contract_code` varchar(50) NOT NULL COMMENT '合同编号',
  `contract_name` varchar(200) NOT NULL COMMENT '合同名称',
  `supplier_id` bigint NOT NULL COMMENT '供应商ID',
  `contract_type` tinyint NOT NULL COMMENT '合同类型：1-采购合同，2-框架协议',
  `contract_amount` decimal(15,2) DEFAULT NULL COMMENT '合同金额',
  `currency` varchar(10) DEFAULT 'CNY' COMMENT '币种',
  `start_date` date DEFAULT NULL COMMENT '开始日期',
  `end_date` date DEFAULT NULL COMMENT '结束日期',
  `sign_date` date DEFAULT NULL COMMENT '签订日期',
  `contract_status` tinyint DEFAULT '1' COMMENT '合同状态：1-草稿，2-审批中，3-已签订，4-执行中，5-已完成，6-已终止',
  `payment_method` varchar(50) DEFAULT NULL COMMENT '付款方式',
  `delivery_address` varchar(200) DEFAULT NULL COMMENT '交货地址',
  `contract_file` varchar(500) DEFAULT NULL COMMENT '合同文件',
  `seal_file` varchar(500) DEFAULT NULL COMMENT '盖章文件',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `create_by` varchar(50) DEFAULT NULL COMMENT '创建人',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `update_by` varchar(50) DEFAULT NULL COMMENT '更新人',
  `deleted` tinyint DEFAULT '0' COMMENT '删除标记：0-未删除，1-已删除',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  `project_id` bigint DEFAULT NULL COMMENT '关联招标项目ID',
  `project_code` varchar(50) DEFAULT NULL COMMENT '招标项目编号',
  `sourcing_request_id` bigint DEFAULT NULL COMMENT '关联寻源需求ID',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_contract_code` (`contract_code`),
  KEY `idx_supplier_id` (`supplier_id`),
  KEY `idx_contract_status` (`contract_status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='合同表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `contract`
--

LOCK TABLES `contract` WRITE;
/*!40000 ALTER TABLE `contract` DISABLE KEYS */;
/*!40000 ALTER TABLE `contract` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `contract_item`
--

DROP TABLE IF EXISTS `contract_item`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `contract_item` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `contract_id` bigint NOT NULL COMMENT '合同ID',
  `material_code` varchar(50) DEFAULT NULL COMMENT '物料编码',
  `material_name` varchar(200) NOT NULL COMMENT '物料名称',
  `specification` varchar(200) DEFAULT NULL COMMENT '规格型号',
  `unit` varchar(20) DEFAULT NULL COMMENT '单位',
  `quantity` decimal(15,4) DEFAULT NULL COMMENT '数量',
  `unit_price` decimal(15,4) DEFAULT NULL COMMENT '单价',
  `total_price` decimal(15,2) DEFAULT NULL COMMENT '总价',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `create_by` varchar(50) DEFAULT NULL COMMENT '创建人',
  `deleted` tinyint DEFAULT '0' COMMENT '删除标记：0-未删除，1-已删除',
  PRIMARY KEY (`id`),
  KEY `idx_contract_id` (`contract_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='合同明细表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `contract_item`
--

LOCK TABLES `contract_item` WRITE;
/*!40000 ALTER TABLE `contract_item` DISABLE KEYS */;
/*!40000 ALTER TABLE `contract_item` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `contract_template`
--

DROP TABLE IF EXISTS `contract_template`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `contract_template` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `template_name` varchar(200) NOT NULL COMMENT '模板名称',
  `template_code` varchar(50) DEFAULT NULL COMMENT '模板编码',
  `template_type` tinyint DEFAULT NULL COMMENT '模板类型：1-采购合同，2-框架协议',
  `template_content` text COMMENT '模板内容',
  `status` tinyint DEFAULT '1' COMMENT '状态：0-禁用，1-启用',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `create_by` varchar(50) DEFAULT NULL COMMENT '创建人',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `update_by` varchar(50) DEFAULT NULL COMMENT '更新人',
  `deleted` tinyint DEFAULT '0' COMMENT '删除标记：0-未删除，1-已删除',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='合同模板表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `contract_template`
--

LOCK TABLES `contract_template` WRITE;
/*!40000 ALTER TABLE `contract_template` DISABLE KEYS */;
INSERT INTO `contract_template` VALUES (1,'标准采购合同模板','STANDARD_PURCHASE',1,NULL,1,'2026-04-03 09:47:20',NULL,'2026-04-03 09:47:20',NULL,0,NULL),(2,'框架协议模板','FRAMEWORK_AGREEMENT',2,NULL,1,'2026-04-03 09:47:20',NULL,'2026-04-03 09:47:20',NULL,0,NULL);
/*!40000 ALTER TABLE `contract_template` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `delivery_order`
--

DROP TABLE IF EXISTS `delivery_order`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `delivery_order` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `delivery_code` varchar(50) NOT NULL COMMENT '发货单编号',
  `order_id` bigint NOT NULL COMMENT '订单ID',
  `supplier_id` bigint NOT NULL COMMENT '供应商ID',
  `delivery_time` datetime DEFAULT NULL COMMENT '发货时间',
  `estimated_arrival_time` datetime DEFAULT NULL COMMENT '预计到货时间',
  `actual_arrival_time` datetime DEFAULT NULL COMMENT '实际到货时间',
  `logistics_company` varchar(100) DEFAULT NULL COMMENT '物流公司',
  `logistics_no` varchar(100) DEFAULT NULL COMMENT '物流单号',
  `driver_name` varchar(50) DEFAULT NULL COMMENT '司机姓名',
  `driver_phone` varchar(20) DEFAULT NULL COMMENT '司机电话',
  `delivery_status` tinyint DEFAULT '1' COMMENT '发货状态：1-已发货，2-运输中，3-已到货，4-已签收',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `create_by` varchar(50) DEFAULT NULL COMMENT '创建人',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `update_by` varchar(50) DEFAULT NULL COMMENT '更新人',
  `deleted` tinyint DEFAULT '0' COMMENT '删除标记：0-未删除，1-已删除',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_delivery_code` (`delivery_code`),
  KEY `idx_order_id` (`order_id`),
  KEY `idx_supplier_id` (`supplier_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='发货单表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `delivery_order`
--

LOCK TABLES `delivery_order` WRITE;
/*!40000 ALTER TABLE `delivery_order` DISABLE KEYS */;
/*!40000 ALTER TABLE `delivery_order` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `delivery_order_item`
--

DROP TABLE IF EXISTS `delivery_order_item`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `delivery_order_item` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `delivery_id` bigint NOT NULL COMMENT '发货单ID',
  `order_item_id` bigint NOT NULL COMMENT '订单明细ID',
  `material_name` varchar(200) NOT NULL COMMENT '物料名称',
  `specification` varchar(200) DEFAULT NULL COMMENT '规格型号',
  `unit` varchar(20) DEFAULT NULL COMMENT '单位',
  `delivery_quantity` decimal(15,4) DEFAULT NULL COMMENT '发货数量',
  `received_quantity` decimal(15,4) DEFAULT '0.0000' COMMENT '收货数量',
  `batch_no` varchar(50) DEFAULT NULL COMMENT '批次号',
  `production_date` date DEFAULT NULL COMMENT '生产日期',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `deleted` tinyint DEFAULT '0' COMMENT '删除标记：0-未删除，1-已删除',
  PRIMARY KEY (`id`),
  KEY `idx_delivery_id` (`delivery_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='发货单明细表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `delivery_order_item`
--

LOCK TABLES `delivery_order_item` WRITE;
/*!40000 ALTER TABLE `delivery_order_item` DISABLE KEYS */;
/*!40000 ALTER TABLE `delivery_order_item` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `finance_invoice`
--

DROP TABLE IF EXISTS `finance_invoice`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `finance_invoice` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `invoice_code` varchar(50) NOT NULL COMMENT '发票编号',
  `invoice_type` tinyint NOT NULL COMMENT '发票类型：1-增值税专用发票，2-增值税普通发票',
  `supplier_id` bigint NOT NULL COMMENT '供应商ID',
  `reconciliation_id` bigint DEFAULT NULL COMMENT '对账单ID',
  `invoice_amount` decimal(15,2) DEFAULT NULL COMMENT '发票金额',
  `tax_amount` decimal(15,2) DEFAULT NULL COMMENT '税额',
  `invoice_date` date DEFAULT NULL COMMENT '开票日期',
  `invoice_file` varchar(500) DEFAULT NULL COMMENT '发票文件',
  `verify_status` tinyint DEFAULT '0' COMMENT '校验状态：0-待校验，1-校验通过，2-校验失败',
  `verify_result` varchar(500) DEFAULT NULL COMMENT '校验结果',
  `verify_time` datetime DEFAULT NULL COMMENT '校验时间',
  `audit_status` tinyint DEFAULT '0' COMMENT '审核状态：0-待审核，1-已通过，2-已拒绝',
  `audit_time` datetime DEFAULT NULL COMMENT '审核时间',
  `audit_by` varchar(50) DEFAULT NULL COMMENT '审核人',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `create_by` varchar(50) DEFAULT NULL COMMENT '创建人',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `update_by` varchar(50) DEFAULT NULL COMMENT '更新人',
  `deleted` tinyint DEFAULT '0' COMMENT '删除标记：0-未删除，1-已删除',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_invoice_code` (`invoice_code`),
  KEY `idx_supplier_id` (`supplier_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='发票表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `finance_invoice`
--

LOCK TABLES `finance_invoice` WRITE;
/*!40000 ALTER TABLE `finance_invoice` DISABLE KEYS */;
/*!40000 ALTER TABLE `finance_invoice` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `finance_payment`
--

DROP TABLE IF EXISTS `finance_payment`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `finance_payment` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `payment_code` varchar(50) NOT NULL COMMENT '付款单编号',
  `supplier_id` bigint NOT NULL COMMENT '供应商ID',
  `invoice_id` bigint DEFAULT NULL COMMENT '发票ID',
  `payment_amount` decimal(15,2) DEFAULT NULL COMMENT '付款金额',
  `payment_method` tinyint DEFAULT NULL COMMENT '付款方式：1-银行转账，2-承兑汇票，3-现金',
  `bank_name` varchar(100) DEFAULT NULL COMMENT '开户银行',
  `bank_account` varchar(50) DEFAULT NULL COMMENT '银行账号',
  `payment_status` tinyint DEFAULT '1' COMMENT '付款状态：1-待付款，2-付款中，3-已付款，4-已拒绝',
  `apply_time` datetime DEFAULT NULL COMMENT '申请时间',
  `apply_by` varchar(50) DEFAULT NULL COMMENT '申请人',
  `audit_status` tinyint DEFAULT '0' COMMENT '审核状态：0-待审核，1-已通过，2-已拒绝',
  `audit_time` datetime DEFAULT NULL COMMENT '审核时间',
  `audit_by` varchar(50) DEFAULT NULL COMMENT '审核人',
  `payment_time` datetime DEFAULT NULL COMMENT '付款时间',
  `payment_voucher` varchar(500) DEFAULT NULL COMMENT '付款凭证',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `create_by` varchar(50) DEFAULT NULL COMMENT '创建人',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `update_by` varchar(50) DEFAULT NULL COMMENT '更新人',
  `deleted` tinyint DEFAULT '0' COMMENT '删除标记：0-未删除，1-已删除',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_payment_code` (`payment_code`),
  KEY `idx_supplier_id` (`supplier_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='付款单表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `finance_payment`
--

LOCK TABLES `finance_payment` WRITE;
/*!40000 ALTER TABLE `finance_payment` DISABLE KEYS */;
/*!40000 ALTER TABLE `finance_payment` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `finance_reconciliation`
--

DROP TABLE IF EXISTS `finance_reconciliation`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `finance_reconciliation` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `reconciliation_code` varchar(50) NOT NULL COMMENT '对账单编号',
  `supplier_id` bigint NOT NULL COMMENT '供应商ID',
  `period_start` date DEFAULT NULL COMMENT '账期开始',
  `period_end` date DEFAULT NULL COMMENT '账期结束',
  `total_amount` decimal(15,2) DEFAULT NULL COMMENT '对账金额',
  `confirmed_amount` decimal(15,2) DEFAULT NULL COMMENT '确认金额',
  `reconciliation_status` tinyint DEFAULT '1' COMMENT '状态：1-待确认，2-已确认，3-有异议',
  `confirm_time` datetime DEFAULT NULL COMMENT '确认时间',
  `confirm_by` varchar(50) DEFAULT NULL COMMENT '确认人',
  `seal_file` varchar(500) DEFAULT NULL COMMENT '盖章文件',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `create_by` varchar(50) DEFAULT NULL COMMENT '创建人',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `update_by` varchar(50) DEFAULT NULL COMMENT '更新人',
  `deleted` tinyint DEFAULT '0' COMMENT '删除标记：0-未删除，1-已删除',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_reconciliation_code` (`reconciliation_code`),
  KEY `idx_supplier_id` (`supplier_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='对账单表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `finance_reconciliation`
--

LOCK TABLES `finance_reconciliation` WRITE;
/*!40000 ALTER TABLE `finance_reconciliation` DISABLE KEYS */;
/*!40000 ALTER TABLE `finance_reconciliation` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `finance_reconciliation_item`
--

DROP TABLE IF EXISTS `finance_reconciliation_item`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `finance_reconciliation_item` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `reconciliation_id` bigint NOT NULL COMMENT '对账单ID',
  `order_id` bigint DEFAULT NULL COMMENT '订单ID',
  `order_code` varchar(50) DEFAULT NULL COMMENT '订单编号',
  `material_name` varchar(200) DEFAULT NULL COMMENT '物料名称',
  `quantity` decimal(15,4) DEFAULT NULL COMMENT '数量',
  `unit_price` decimal(15,4) DEFAULT NULL COMMENT '单价',
  `amount` decimal(15,2) DEFAULT NULL COMMENT '金额',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `deleted` tinyint DEFAULT '0' COMMENT '删除标记：0-未删除，1-已删除',
  PRIMARY KEY (`id`),
  KEY `idx_reconciliation_id` (`reconciliation_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='对账单明细表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `finance_reconciliation_item`
--

LOCK TABLES `finance_reconciliation_item` WRITE;
/*!40000 ALTER TABLE `finance_reconciliation_item` DISABLE KEYS */;
/*!40000 ALTER TABLE `finance_reconciliation_item` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `purchase_order`
--

DROP TABLE IF EXISTS `purchase_order`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `purchase_order` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `order_code` varchar(50) NOT NULL COMMENT '订单编号',
  `supplier_id` bigint NOT NULL COMMENT '供应商ID',
  `contract_id` bigint DEFAULT NULL COMMENT '合同ID',
  `order_type` tinyint DEFAULT '1' COMMENT '订单类型：1-普通订单，2-合同订单',
  `total_amount` decimal(15,2) DEFAULT NULL COMMENT '订单金额',
  `currency` varchar(10) DEFAULT 'CNY' COMMENT '币种',
  `delivery_date` date DEFAULT NULL COMMENT '交货日期',
  `delivery_address` varchar(200) DEFAULT NULL COMMENT '交货地址',
  `order_status` tinyint DEFAULT '1' COMMENT '订单状态：1-待确认，2-已确认，3-发货中，4-已收货，5-已完结，6-已取消',
  `erp_order_code` varchar(50) DEFAULT NULL COMMENT 'ERP订单编号',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `create_by` varchar(50) DEFAULT NULL COMMENT '创建人',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `update_by` varchar(50) DEFAULT NULL COMMENT '更新人',
  `deleted` tinyint DEFAULT '0' COMMENT '删除标记：0-未删除，1-已删除',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  `project_id` bigint DEFAULT NULL COMMENT '关联招标项目ID',
  `project_code` varchar(50) DEFAULT NULL COMMENT '招标项目编号',
  `sourcing_request_id` bigint DEFAULT NULL COMMENT '关联寻源需求ID',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_order_code` (`order_code`),
  KEY `idx_supplier_id` (`supplier_id`),
  KEY `idx_order_status` (`order_status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='采购订单表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `purchase_order`
--

LOCK TABLES `purchase_order` WRITE;
/*!40000 ALTER TABLE `purchase_order` DISABLE KEYS */;
/*!40000 ALTER TABLE `purchase_order` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `purchase_order_item`
--

DROP TABLE IF EXISTS `purchase_order_item`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `purchase_order_item` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `order_id` bigint NOT NULL COMMENT '订单ID',
  `material_code` varchar(50) DEFAULT NULL COMMENT '物料编码',
  `material_name` varchar(200) NOT NULL COMMENT '物料名称',
  `specification` varchar(200) DEFAULT NULL COMMENT '规格型号',
  `unit` varchar(20) DEFAULT NULL COMMENT '单位',
  `quantity` decimal(15,4) DEFAULT NULL COMMENT '订购数量',
  `received_quantity` decimal(15,4) DEFAULT '0.0000' COMMENT '已收数量',
  `unit_price` decimal(15,4) DEFAULT NULL COMMENT '单价',
  `total_price` decimal(15,2) DEFAULT NULL COMMENT '总价',
  `delivery_date` date DEFAULT NULL COMMENT '交货日期',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `create_by` varchar(50) DEFAULT NULL COMMENT '创建人',
  `deleted` tinyint DEFAULT '0' COMMENT '删除标记：0-未删除，1-已删除',
  PRIMARY KEY (`id`),
  KEY `idx_order_id` (`order_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='采购订单明细表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `purchase_order_item`
--

LOCK TABLES `purchase_order_item` WRITE;
/*!40000 ALTER TABLE `purchase_order_item` DISABLE KEYS */;
/*!40000 ALTER TABLE `purchase_order_item` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `quality_complaint`
--

DROP TABLE IF EXISTS `quality_complaint`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `quality_complaint` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `complaint_code` varchar(50) NOT NULL COMMENT '客诉单编号',
  `supplier_id` bigint NOT NULL COMMENT '供应商ID',
  `order_id` bigint DEFAULT NULL COMMENT '订单ID',
  `batch_no` varchar(50) DEFAULT NULL COMMENT '批次号',
  `complaint_type` tinyint NOT NULL COMMENT '投诉类型：1-质量问题，2-包装问题，3-数量问题，4-其他',
  `complaint_content` text COMMENT '投诉内容',
  `cause_analysis` text COMMENT '原因分析',
  `corrective_action` text COMMENT '整改措施',
  `complaint_status` tinyint DEFAULT '1' COMMENT '状态：1-待处理，2-处理中，3-已整改，4-已关闭',
  `handler` varchar(50) DEFAULT NULL COMMENT '处理人',
  `handle_time` datetime DEFAULT NULL COMMENT '处理时间',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `create_by` varchar(50) DEFAULT NULL COMMENT '创建人',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `update_by` varchar(50) DEFAULT NULL COMMENT '更新人',
  `deleted` tinyint DEFAULT '0' COMMENT '删除标记：0-未删除，1-已删除',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_complaint_code` (`complaint_code`),
  KEY `idx_supplier_id` (`supplier_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='客诉单表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `quality_complaint`
--

LOCK TABLES `quality_complaint` WRITE;
/*!40000 ALTER TABLE `quality_complaint` DISABLE KEYS */;
/*!40000 ALTER TABLE `quality_complaint` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `quality_inspection`
--

DROP TABLE IF EXISTS `quality_inspection`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `quality_inspection` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `inspection_code` varchar(50) NOT NULL COMMENT '质检单编号',
  `delivery_id` bigint NOT NULL COMMENT '发货单ID',
  `supplier_id` bigint NOT NULL COMMENT '供应商ID',
  `inspection_type` tinyint DEFAULT '1' COMMENT '质检类型：1-到货检验，2-过程检验',
  `inspection_result` tinyint DEFAULT NULL COMMENT '检验结果：1-合格，2-不合格，3-让步接收',
  `inspector` varchar(50) DEFAULT NULL COMMENT '检验员',
  `inspection_time` datetime DEFAULT NULL COMMENT '检验时间',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `create_by` varchar(50) DEFAULT NULL COMMENT '创建人',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `update_by` varchar(50) DEFAULT NULL COMMENT '更新人',
  `deleted` tinyint DEFAULT '0' COMMENT '删除标记：0-未删除，1-已删除',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_inspection_code` (`inspection_code`),
  KEY `idx_delivery_id` (`delivery_id`),
  KEY `idx_supplier_id` (`supplier_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='质检单表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `quality_inspection`
--

LOCK TABLES `quality_inspection` WRITE;
/*!40000 ALTER TABLE `quality_inspection` DISABLE KEYS */;
/*!40000 ALTER TABLE `quality_inspection` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `quality_inspection_item`
--

DROP TABLE IF EXISTS `quality_inspection_item`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `quality_inspection_item` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `inspection_id` bigint NOT NULL COMMENT '质检单ID',
  `standard_id` bigint DEFAULT NULL COMMENT '质检标准ID',
  `inspection_item` varchar(100) NOT NULL COMMENT '检验项目',
  `standard_value` varchar(100) DEFAULT NULL COMMENT '标准值',
  `actual_value` varchar(100) DEFAULT NULL COMMENT '实际值',
  `inspection_result` tinyint DEFAULT NULL COMMENT '检验结果：1-合格，2-不合格',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `deleted` tinyint DEFAULT '0' COMMENT '删除标记：0-未删除，1-已删除',
  PRIMARY KEY (`id`),
  KEY `idx_inspection_id` (`inspection_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='质检明细表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `quality_inspection_item`
--

LOCK TABLES `quality_inspection_item` WRITE;
/*!40000 ALTER TABLE `quality_inspection_item` DISABLE KEYS */;
/*!40000 ALTER TABLE `quality_inspection_item` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `quality_standard`
--

DROP TABLE IF EXISTS `quality_standard`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `quality_standard` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `standard_name` varchar(200) NOT NULL COMMENT '标准名称',
  `category_id` bigint DEFAULT NULL COMMENT '品类ID',
  `inspection_item` varchar(100) NOT NULL COMMENT '检验项目',
  `inspection_method` varchar(200) DEFAULT NULL COMMENT '检验方法',
  `standard_value` varchar(100) DEFAULT NULL COMMENT '标准值',
  `tolerance` varchar(100) DEFAULT NULL COMMENT '允差范围',
  `status` tinyint DEFAULT '1' COMMENT '状态：0-禁用，1-启用',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `create_by` varchar(50) DEFAULT NULL COMMENT '创建人',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `update_by` varchar(50) DEFAULT NULL COMMENT '更新人',
  `deleted` tinyint DEFAULT '0' COMMENT '删除标记：0-未删除，1-已删除',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`id`),
  KEY `idx_category_id` (`category_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='质检标准表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `quality_standard`
--

LOCK TABLES `quality_standard` WRITE;
/*!40000 ALTER TABLE `quality_standard` DISABLE KEYS */;
/*!40000 ALTER TABLE `quality_standard` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `sourcing_request`
--

DROP TABLE IF EXISTS `sourcing_request`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `sourcing_request` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `request_code` varchar(50) DEFAULT NULL COMMENT '需求编号',
  `request_name` varchar(200) NOT NULL COMMENT '需求名称',
  `request_type` tinyint DEFAULT '1' COMMENT '需求类型：1-物资采购，2-工程采购，3-服务采购',
  `urgency` tinyint DEFAULT '1' COMMENT '紧急程度：1-普通，2-紧急，3-特急',
  `budget_amount` decimal(15,2) DEFAULT NULL COMMENT '预算金额',
  `currency` varchar(20) DEFAULT 'CNY' COMMENT '币种',
  `dept_id` bigint DEFAULT NULL COMMENT '申请部门ID',
  `dept_name` varchar(100) DEFAULT NULL COMMENT '申请部门名称',
  `applicant_id` bigint DEFAULT NULL COMMENT '申请人ID',
  `applicant_name` varchar(50) DEFAULT NULL COMMENT '申请人姓名',
  `expect_date` date DEFAULT NULL COMMENT '期望完成日期',
  `requirement_desc` text COMMENT '需求描述',
  `technical_requirement` text COMMENT '技术要求',
  `delivery_address` varchar(500) DEFAULT NULL COMMENT '交货地址',
  `payment_terms` varchar(500) DEFAULT NULL COMMENT '付款条件',
  `status` tinyint DEFAULT '0' COMMENT '状态：0-草稿，1-审批中，2-已审批，3-已转招标，4-已取消',
  `project_id` bigint DEFAULT NULL COMMENT '关联招标项目ID',
  `project_code` varchar(50) DEFAULT NULL COMMENT '招标项目编号',
  `approval_time` datetime DEFAULT NULL COMMENT '审批时间',
  `approver_name` varchar(50) DEFAULT NULL COMMENT '审批人',
  `approval_opinion` varchar(500) DEFAULT NULL COMMENT '审批意见',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `create_by` varchar(50) DEFAULT NULL COMMENT '创建人',
  `update_by` varchar(50) DEFAULT NULL COMMENT '更新人',
  `deleted` tinyint DEFAULT '0' COMMENT '删除标记',
  PRIMARY KEY (`id`),
  KEY `idx_dept` (`dept_id`),
  KEY `idx_applicant` (`applicant_id`),
  KEY `idx_status` (`status`),
  KEY `idx_project` (`project_id`)
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='寻源需求表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `sourcing_request`
--

LOCK TABLES `sourcing_request` WRITE;
/*!40000 ALTER TABLE `sourcing_request` DISABLE KEYS */;
/*!40000 ALTER TABLE `sourcing_request` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `sourcing_request_item`
--

DROP TABLE IF EXISTS `sourcing_request_item`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `sourcing_request_item` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `request_id` bigint NOT NULL COMMENT '需求ID',
  `item_code` varchar(50) DEFAULT NULL COMMENT '物料编码',
  `item_name` varchar(200) NOT NULL COMMENT '物料名称',
  `specification` varchar(500) DEFAULT NULL COMMENT '规格型号',
  `unit` varchar(20) DEFAULT NULL COMMENT '计量单位',
  `quantity` decimal(15,4) NOT NULL COMMENT '需求数量',
  `estimated_price` decimal(15,2) DEFAULT NULL COMMENT '预估单价',
  `estimated_amount` decimal(15,2) DEFAULT NULL COMMENT '预估金额',
  `delivery_date` date DEFAULT NULL COMMENT '要求交货日期',
  `quality_requirement` varchar(1000) DEFAULT NULL COMMENT '质量要求',
  `technical_params` text COMMENT '技术参数',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  `sort` int DEFAULT '0' COMMENT '排序号',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint DEFAULT '0' COMMENT '删除标记',
  PRIMARY KEY (`id`),
  KEY `idx_request` (`request_id`),
  KEY `idx_item_code` (`item_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='寻源需求明细表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `sourcing_request_item`
--

LOCK TABLES `sourcing_request_item` WRITE;
/*!40000 ALTER TABLE `sourcing_request_item` DISABLE KEYS */;
/*!40000 ALTER TABLE `sourcing_request_item` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `supplier`
--

DROP TABLE IF EXISTS `supplier`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `supplier` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `supplier_code` varchar(50) NOT NULL COMMENT '供应商编码',
  `supplier_name` varchar(100) NOT NULL COMMENT '供应商名称',
  `short_name` varchar(50) DEFAULT NULL COMMENT '简称',
  `category_ids` varchar(500) DEFAULT NULL COMMENT '供应品类IDs（逗号分隔）',
  `supplier_level` tinyint DEFAULT '4' COMMENT '供应商等级：1-战略，2-核心，3-一般，4-受限',
  `supplier_status` tinyint DEFAULT '1' COMMENT '供应商状态：1-注册，2-准入，3-潜在，4-合格，5-淘汰，6-黑名单',
  `credit_code` varchar(50) DEFAULT NULL COMMENT '统一社会信用代码',
  `legal_person` varchar(50) DEFAULT NULL COMMENT '法人代表',
  `registered_capital` decimal(15,2) DEFAULT NULL COMMENT '注册资本（万元）',
  `establish_date` date DEFAULT NULL COMMENT '成立日期',
  `company_type` varchar(50) DEFAULT NULL COMMENT '企业类型',
  `province` varchar(50) DEFAULT NULL COMMENT '省',
  `city` varchar(50) DEFAULT NULL COMMENT '市',
  `district` varchar(50) DEFAULT NULL COMMENT '区',
  `address` varchar(200) DEFAULT NULL COMMENT '详细地址',
  `contact_person` varchar(50) DEFAULT NULL COMMENT '联系人',
  `contact_phone` varchar(20) DEFAULT NULL COMMENT '联系电话',
  `contact_email` varchar(100) DEFAULT NULL COMMENT '联系邮箱',
  `bank_name` varchar(100) DEFAULT NULL COMMENT '开户银行',
  `bank_account` varchar(50) DEFAULT NULL COMMENT '银行账号',
  `tax_number` varchar(50) DEFAULT NULL COMMENT '税号',
  `company_intro` text COMMENT '公司简介',
  `status` tinyint DEFAULT '1' COMMENT '状态：0-禁用，1-启用',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `create_by` varchar(50) DEFAULT NULL COMMENT '创建人',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `update_by` varchar(50) DEFAULT NULL COMMENT '更新人',
  `deleted` tinyint DEFAULT '0' COMMENT '删除标记：0-未删除，1-已删除',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  `company_nature` varchar(50) DEFAULT NULL COMMENT 'ä¼ä¸šæ€§è´¨ï¼šå›½ä¼/æ°‘ä¼/å¤–ä¼/åˆèµ„',
  `business_scope` varchar(500) DEFAULT NULL COMMENT 'ç»è¥èŒƒå›´',
  `employee_count` int DEFAULT NULL COMMENT 'å‘˜å·¥äººæ•°',
  `annual_revenue` decimal(18,2) DEFAULT NULL COMMENT 'å¹´è¥ä¸šé¢(ä¸‡å…ƒ)',
  `website` varchar(200) DEFAULT NULL COMMENT 'å…¬å¸ç½‘å€',
  `industry` varchar(100) DEFAULT NULL COMMENT 'æ‰€å±žè¡Œä¸š',
  `is_vip` tinyint DEFAULT '0' COMMENT 'æ˜¯å¦VIPï¼š0-å¦ 1-æ˜¯',
  `credit_rating` varchar(10) DEFAULT NULL COMMENT 'ä¿¡ç”¨è¯„çº§ï¼šAAA/AA/A/BBB/BB/B/CCC',
  `cooperation_start_date` date DEFAULT NULL COMMENT 'åˆä½œå¼€å§‹æ—¶é—´',
  `last_cooperation_date` date DEFAULT NULL COMMENT 'æœ€åŽåˆä½œæ—¶é—´',
  `total_purchase_amount` decimal(18,2) DEFAULT '0.00' COMMENT 'ç´¯è®¡é‡‡è´­é‡‘é¢',
  `total_order_count` int DEFAULT '0' COMMENT 'ç´¯è®¡è®¢å•æ•°é‡',
  `approve_status` int DEFAULT '0' COMMENT 'å®¡æ‰¹çŠ¶æ€ï¼š0-å¾…æäº¤ 1-å®¡æ‰¹ä¸­ 2-é€šè¿‡ 3-æ‹’ç»',
  `current_approve_level` int DEFAULT '0' COMMENT 'å½“å‰å®¡æ‰¹å±‚çº§',
  `portal_enabled` tinyint DEFAULT '0' COMMENT 'ååŒé—¨æˆ·å¼€é€šçŠ¶æ€ï¼š0-æœªå¼€é€š 1-å·²å¼€é€š',
  `portal_open_time` datetime DEFAULT NULL COMMENT 'ååŒé—¨æˆ·å¼€é€šæ—¶é—´',
  `composite_score` decimal(5,2) DEFAULT '0.00' COMMENT 'ç»¼åˆè¯„åˆ†',
  `risk_score` int DEFAULT '50' COMMENT 'é£Žé™©åˆ†å€¼ï¼ˆ0-100ï¼‰',
  `activity_level` int DEFAULT '3' COMMENT 'æ´»è·ƒåº¦ï¼š1-ä¸æ´»è·ƒ 2-ä½Žæ´»è·ƒ 3-ä¸€èˆ¬ 4-è¾ƒæ´»è·ƒ 5-éžå¸¸æ´»è·ƒ',
  `cooperation_status` varchar(50) DEFAULT 'normal' COMMENT 'åˆä½œçŠ¶æ€ï¼šnormal-æ­£å¸¸ warning-é¢„è­¦ frozen-å†»ç»“ stopped-åœæ­¢',
  `lifecycle_stage` varchar(50) DEFAULT 'register' COMMENT 'ç”Ÿå‘½å‘¨æœŸé˜¶æ®µ',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_supplier_code` (`supplier_code`),
  KEY `idx_supplier_name` (`supplier_name`),
  KEY `idx_supplier_status` (`supplier_status`)
) ENGINE=InnoDB AUTO_INCREMENT=6 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='供应商表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `supplier`
--

LOCK TABLES `supplier` WRITE;
/*!40000 ALTER TABLE `supplier` DISABLE KEYS */;
INSERT INTO `supplier` VALUES (1,'SUP1775233789067','测试供应商A','测试A',NULL,3,4,'91110000123456789X',NULL,NULL,NULL,NULL,NULL,NULL,NULL,'','张三','13800138000',NULL,NULL,NULL,NULL,NULL,1,'2026-04-04 00:29:49','system','2026-04-04 00:29:49','system',0,'',NULL,NULL,NULL,NULL,NULL,NULL,0,NULL,NULL,NULL,0.00,0,0,0,0,NULL,0.00,50,3,'normal','register'),(2,'SUP1775288544972','测试供应商B','',NULL,3,4,'91110000MA00ABCD12',NULL,NULL,NULL,NULL,NULL,NULL,NULL,'北京市朝阳区测试路123号','李四','13900139000',NULL,NULL,NULL,NULL,NULL,1,'2026-04-04 15:42:25','system','2026-04-04 15:42:25','system',0,'',NULL,NULL,NULL,NULL,NULL,NULL,0,NULL,NULL,NULL,0.00,0,0,0,0,NULL,0.00,50,3,'normal','register'),(3,'SUP1775292648302','ces1','12',NULL,3,4,'e123',NULL,NULL,NULL,NULL,NULL,NULL,NULL,'','123213','123',NULL,NULL,NULL,NULL,NULL,1,'2026-04-04 16:50:48','system','2026-04-04 18:28:57','system',0,'',NULL,NULL,NULL,NULL,NULL,NULL,0,NULL,NULL,NULL,0.00,0,0,0,0,NULL,0.00,50,3,'normal','register'),(4,'SUP1775297743395','测试供应商C','','2',3,4,'91110000MA00ABCD123',NULL,NULL,NULL,NULL,NULL,NULL,NULL,'北京市朝阳区测试路100号','王五','13700137000',NULL,NULL,NULL,NULL,NULL,1,'2026-04-04 18:15:43','system','2026-04-04 18:15:43','system',0,'',NULL,NULL,NULL,NULL,NULL,NULL,0,NULL,NULL,NULL,0.00,0,1,1,0,NULL,0.00,50,3,'normal','register'),(5,'SUP1775354734548','测试供应商D','',NULL,3,4,'91110000MA00ABCD4E','',NULL,NULL,NULL,NULL,NULL,NULL,'','赵六','13600136000','','','','','',1,'2026-04-05 10:05:35','system','2026-04-05 10:05:35','system',0,NULL,'民企','',NULL,NULL,'','',1,'AA',NULL,NULL,0.00,0,1,1,0,NULL,0.00,50,3,'normal','register');
/*!40000 ALTER TABLE `supplier` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `supplier_alert_config`
--

DROP TABLE IF EXISTS `supplier_alert_config`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `supplier_alert_config` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'ä¸»é”®ID',
  `alert_type` varchar(50) NOT NULL COMMENT 'é¢„è­¦ç±»åž‹',
  `alert_name` varchar(100) NOT NULL COMMENT 'é¢„è­¦åç§°',
  `alert_level` int DEFAULT '2' COMMENT 'é¢„è­¦ç­‰çº§ï¼š1-é«˜ 2-ä¸­ 3-ä½Ž',
  `alert_condition` json NOT NULL COMMENT 'é¢„è­¦æ¡ä»¶é…ç½®JSON',
  `notify_type` varchar(100) DEFAULT 'system' COMMENT 'é€šçŸ¥æ–¹å¼ï¼šsystem-ç³»ç»Ÿ email-é‚®ä»¶ sms-çŸ­ä¿¡',
  `notify_users` varchar(500) DEFAULT NULL COMMENT 'é€šçŸ¥äººå‘˜IDåˆ—è¡¨',
  `notify_roles` varchar(200) DEFAULT NULL COMMENT 'é€šçŸ¥è§’è‰²åˆ—è¡¨',
  `is_enabled` tinyint DEFAULT '1' COMMENT 'æ˜¯å¦å¯ç”¨',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT 'åˆ›å»ºæ—¶é—´',
  `create_by` varchar(50) DEFAULT NULL COMMENT 'åˆ›å»ºäºº',
  `update_time` datetime DEFAULT NULL COMMENT 'æ›´æ–°æ—¶é—´',
  `update_by` varchar(50) DEFAULT NULL COMMENT 'æ›´æ–°äºº',
  `deleted` tinyint DEFAULT '0' COMMENT 'åˆ é™¤æ ‡è®°',
  PRIMARY KEY (`id`),
  KEY `idx_alert_type` (`alert_type`),
  KEY `idx_is_enabled` (`is_enabled`),
  KEY `idx_deleted` (`deleted`)
) ENGINE=InnoDB AUTO_INCREMENT=9 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='ä¾›åº”å•†é¢„è­¦é…ç½®';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `supplier_alert_config`
--

LOCK TABLES `supplier_alert_config` WRITE;
/*!40000 ALTER TABLE `supplier_alert_config` DISABLE KEYS */;
INSERT INTO `supplier_alert_config` VALUES (1,'qualification_expire','èµ„è´¨åˆ°æœŸé¢„è­¦',2,'{\"days_before\": [90, 60, 30, 7]}','system,email',NULL,NULL,1,'2026-04-05 03:21:48','system',NULL,NULL,0),(2,'performance_decline','ç»©æ•ˆä¸‹æ»‘é¢„è­¦',2,'{\"decline_rate\": 10, \"decline_count\": 2}','system',NULL,NULL,1,'2026-04-05 03:21:48','system',NULL,NULL,0),(3,'delivery_delay','äº¤ä»˜å»¶è¿Ÿé¢„è­¦',1,'{\"period\": \"month\", \"delay_rate\": 10}','system,email',NULL,NULL,1,'2026-04-05 03:21:48','system',NULL,NULL,0),(4,'quality_issue','è´¨é‡é—®é¢˜é¢„è­¦',1,'{\"period\": \"month\", \"complaint_count\": 5}','system,email',NULL,NULL,1,'2026-04-05 03:21:48','system',NULL,NULL,0),(5,'no_cooperation','åˆä½œä¸­æ–­é¢„è­¦',2,'{\"months\": 6}','system',NULL,NULL,1,'2026-04-05 03:21:48','system',NULL,NULL,0),(6,'level_down','ç­‰çº§ä¸‹é™é¢„è­¦',3,'{\"level_change\": \"down\"}','system',NULL,NULL,1,'2026-04-05 03:21:48','system',NULL,NULL,0),(7,'risk_high','é«˜é£Žé™©é¢„è­¦',1,'{\"risk_level\": 1}','system,email,sms',NULL,NULL,1,'2026-04-05 03:21:48','system',NULL,NULL,0),(8,'blacklist_check','é»‘åå•é¢„è­¦',1,'{\"check_field\": \"credit_code\"}','system',NULL,NULL,1,'2026-04-05 03:21:48','system',NULL,NULL,0);
/*!40000 ALTER TABLE `supplier_alert_config` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `supplier_alert_record`
--

DROP TABLE IF EXISTS `supplier_alert_record`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `supplier_alert_record` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'ä¸»é”®ID',
  `config_id` bigint DEFAULT NULL COMMENT 'é…ç½®ID',
  `supplier_id` bigint NOT NULL COMMENT 'ä¾›åº”å•†ID',
  `alert_type` varchar(50) NOT NULL COMMENT 'é¢„è­¦ç±»åž‹',
  `alert_level` int DEFAULT NULL COMMENT 'é¢„è­¦ç­‰çº§',
  `alert_title` varchar(200) NOT NULL COMMENT 'é¢„è­¦æ ‡é¢˜',
  `alert_content` varchar(1000) DEFAULT NULL COMMENT 'é¢„è­¦å†…å®¹',
  `trigger_value` varchar(200) DEFAULT NULL COMMENT 'è§¦å‘å€¼',
  `threshold_value` varchar(200) DEFAULT NULL COMMENT 'é˜ˆå€¼',
  `status` tinyint DEFAULT '0' COMMENT 'çŠ¶æ€ï¼š0-å¾…å¤„ç† 1-å·²å¤„ç† 2-å·²å¿½ç•¥',
  `handler_id` bigint DEFAULT NULL COMMENT 'å¤„ç†äººID',
  `handler_name` varchar(50) DEFAULT NULL COMMENT 'å¤„ç†äººå§“å',
  `handle_time` datetime DEFAULT NULL COMMENT 'å¤„ç†æ—¶é—´',
  `handle_result` varchar(500) DEFAULT NULL COMMENT 'å¤„ç†ç»“æžœ',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT 'åˆ›å»ºæ—¶é—´',
  PRIMARY KEY (`id`),
  KEY `idx_supplier_id` (`supplier_id`),
  KEY `idx_alert_type` (`alert_type`),
  KEY `idx_status` (`status`),
  KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='ä¾›åº”å•†é¢„è­¦è®°å½•';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `supplier_alert_record`
--

LOCK TABLES `supplier_alert_record` WRITE;
/*!40000 ALTER TABLE `supplier_alert_record` DISABLE KEYS */;
/*!40000 ALTER TABLE `supplier_alert_record` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `supplier_approve_record`
--

DROP TABLE IF EXISTS `supplier_approve_record`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `supplier_approve_record` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'ä¸»é”®ID',
  `supplier_id` bigint NOT NULL COMMENT 'ä¾›åº”å•†ID',
  `approve_type` varchar(50) DEFAULT NULL COMMENT 'å®¡æ‰¹ç±»åž‹ï¼šentry-å‡†å…¥ level-ç­‰çº§å˜æ›´ blacklist-æ‹‰é»‘',
  `approve_level` int DEFAULT NULL COMMENT 'å®¡æ‰¹å±‚çº§',
  `approve_status` tinyint DEFAULT NULL COMMENT 'å®¡æ‰¹çŠ¶æ€ï¼š0-å¾…å®¡æ‰¹ 1-é€šè¿‡ 2-æ‹’ç»',
  `approver_id` bigint DEFAULT NULL COMMENT 'å®¡æ‰¹äººID',
  `approver_name` varchar(50) DEFAULT NULL COMMENT 'å®¡æ‰¹äººå§“å',
  `approve_time` datetime DEFAULT NULL COMMENT 'å®¡æ‰¹æ—¶é—´',
  `opinion` varchar(500) DEFAULT NULL COMMENT 'å®¡æ‰¹æ„è§',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT 'åˆ›å»ºæ—¶é—´',
  PRIMARY KEY (`id`),
  KEY `idx_supplier_id` (`supplier_id`),
  KEY `idx_approve_type` (`approve_type`)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='ä¾›åº”å•†å®¡æ‰¹è®°å½•';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `supplier_approve_record`
--

LOCK TABLES `supplier_approve_record` WRITE;
/*!40000 ALTER TABLE `supplier_approve_record` DISABLE KEYS */;
INSERT INTO `supplier_approve_record` VALUES (1,5,'entry',1,0,NULL,NULL,NULL,NULL,'2026-04-07 18:42:08'),(2,4,'entry',1,0,NULL,NULL,NULL,NULL,'2026-04-07 18:42:16');
/*!40000 ALTER TABLE `supplier_approve_record` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `supplier_attachment`
--

DROP TABLE IF EXISTS `supplier_attachment`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `supplier_attachment` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'ä¸»é”®ID',
  `supplier_id` bigint NOT NULL COMMENT 'ä¾›åº”å•†ID',
  `file_name` varchar(200) NOT NULL COMMENT 'æ–‡ä»¶åç§°',
  `file_url` varchar(500) NOT NULL COMMENT 'æ–‡ä»¶URL',
  `file_type` varchar(50) DEFAULT NULL COMMENT 'æ–‡ä»¶ç±»åž‹',
  `file_size` bigint DEFAULT NULL COMMENT 'æ–‡ä»¶å¤§å°(å­—èŠ‚)',
  `category` varchar(50) DEFAULT NULL COMMENT 'é™„ä»¶åˆ†ç±»ï¼šlicense-æ‰§ç…§ cert-è¯ä¹¦ contract-åˆåŒ other-å…¶ä»–',
  `download_count` int DEFAULT '0' COMMENT 'ä¸‹è½½æ¬¡æ•°',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT 'åˆ›å»ºæ—¶é—´',
  `create_by` varchar(50) DEFAULT NULL COMMENT 'åˆ›å»ºäºº',
  `deleted` tinyint DEFAULT '0' COMMENT 'åˆ é™¤æ ‡è®°ï¼š0-æœªåˆ é™¤ 1-å·²åˆ é™¤',
  `remark` varchar(500) DEFAULT NULL COMMENT 'å¤‡æ³¨',
  PRIMARY KEY (`id`),
  KEY `idx_supplier_id` (`supplier_id`),
  KEY `idx_deleted` (`deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='ä¾›åº”å•†é™„ä»¶';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `supplier_attachment`
--

LOCK TABLES `supplier_attachment` WRITE;
/*!40000 ALTER TABLE `supplier_attachment` DISABLE KEYS */;
/*!40000 ALTER TABLE `supplier_attachment` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `supplier_bank_account`
--

DROP TABLE IF EXISTS `supplier_bank_account`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `supplier_bank_account` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'ä¸»é”®ID',
  `supplier_id` bigint NOT NULL COMMENT 'ä¾›åº”å•†ID',
  `bank_name` varchar(100) NOT NULL COMMENT 'å¼€æˆ·é“¶è¡Œ',
  `bank_branch` varchar(200) DEFAULT NULL COMMENT 'å¼€æˆ·æ”¯è¡Œ',
  `account_no` varchar(50) NOT NULL COMMENT 'é“¶è¡Œè´¦å·',
  `account_name` varchar(100) NOT NULL COMMENT 'è´¦æˆ·åç§°',
  `currency` varchar(20) DEFAULT 'CNY' COMMENT 'å¸ç§',
  `is_default` tinyint DEFAULT '0' COMMENT 'æ˜¯å¦é»˜è®¤è´¦æˆ·ï¼š0-å¦ 1-æ˜¯',
  `status` tinyint DEFAULT '1' COMMENT 'çŠ¶æ€ï¼š0-ç¦ç”¨ 1-å¯ç”¨',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT 'åˆ›å»ºæ—¶é—´',
  `create_by` varchar(50) DEFAULT NULL COMMENT 'åˆ›å»ºäºº',
  `update_time` datetime DEFAULT NULL COMMENT 'æ›´æ–°æ—¶é—´',
  `update_by` varchar(50) DEFAULT NULL COMMENT 'æ›´æ–°äºº',
  `deleted` tinyint DEFAULT '0' COMMENT 'åˆ é™¤æ ‡è®°ï¼š0-æœªåˆ é™¤ 1-å·²åˆ é™¤',
  `remark` varchar(500) DEFAULT NULL COMMENT 'å¤‡æ³¨',
  PRIMARY KEY (`id`),
  KEY `idx_supplier_id` (`supplier_id`),
  KEY `idx_deleted` (`deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='ä¾›åº”å•†é“¶è¡Œè´¦æˆ·';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `supplier_bank_account`
--

LOCK TABLES `supplier_bank_account` WRITE;
/*!40000 ALTER TABLE `supplier_bank_account` DISABLE KEYS */;
/*!40000 ALTER TABLE `supplier_bank_account` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `supplier_blacklist`
--

DROP TABLE IF EXISTS `supplier_blacklist`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `supplier_blacklist` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'ä¸»é”®ID',
  `supplier_id` bigint NOT NULL COMMENT 'ä¾›åº”å•†ID',
  `reason` varchar(500) NOT NULL COMMENT 'æ‹‰é»‘åŽŸå› ',
  `start_date` date NOT NULL COMMENT 'å¼€å§‹æ—¥æœŸ',
  `end_date` date DEFAULT NULL COMMENT 'ç»“æŸæ—¥æœŸï¼ˆç©ºè¡¨ç¤ºæ°¸ä¹…ï¼‰',
  `status` tinyint DEFAULT '1' COMMENT 'çŠ¶æ€ï¼š1-ç”Ÿæ•ˆä¸­ 0-å·²è§£é™¤',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT 'åˆ›å»ºæ—¶é—´',
  `create_by` varchar(50) DEFAULT NULL COMMENT 'åˆ›å»ºäºº',
  `update_time` datetime DEFAULT NULL COMMENT 'æ›´æ–°æ—¶é—´',
  `update_by` varchar(50) DEFAULT NULL COMMENT 'æ›´æ–°äºº',
  `deleted` tinyint DEFAULT '0' COMMENT 'åˆ é™¤æ ‡è®°ï¼š0-æœªåˆ é™¤ 1-å·²åˆ é™¤',
  `remark` varchar(500) DEFAULT NULL COMMENT 'å¤‡æ³¨',
  PRIMARY KEY (`id`),
  KEY `idx_supplier_id` (`supplier_id`),
  KEY `idx_status` (`status`),
  KEY `idx_deleted` (`deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='ä¾›åº”å•†é»‘åå•';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `supplier_blacklist`
--

LOCK TABLES `supplier_blacklist` WRITE;
/*!40000 ALTER TABLE `supplier_blacklist` DISABLE KEYS */;
/*!40000 ALTER TABLE `supplier_blacklist` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `supplier_category`
--

DROP TABLE IF EXISTS `supplier_category`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `supplier_category` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `category_name` varchar(50) NOT NULL COMMENT '品类名称',
  `category_code` varchar(50) NOT NULL COMMENT '品类编码',
  `category_type` tinyint NOT NULL COMMENT '品类类型：1-原辅材料，2-MRO，3-工程项目，4-服务类',
  `parent_id` bigint DEFAULT '0' COMMENT '父级ID',
  `sort` int DEFAULT '0' COMMENT '排序',
  `status` tinyint DEFAULT '1' COMMENT '状态：0-禁用，1-启用',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `create_by` varchar(50) DEFAULT NULL COMMENT '创建人',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `update_by` varchar(50) DEFAULT NULL COMMENT '更新人',
  `deleted` tinyint DEFAULT '0' COMMENT '删除标记：0-未删除，1-已删除',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_category_code` (`category_code`),
  KEY `idx_parent_id` (`parent_id`)
) ENGINE=InnoDB AUTO_INCREMENT=11 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='供应商品类表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `supplier_category`
--

LOCK TABLES `supplier_category` WRITE;
/*!40000 ALTER TABLE `supplier_category` DISABLE KEYS */;
INSERT INTO `supplier_category` VALUES (1,'原辅材料','YFCL',1,0,1,0,'2026-04-03 09:47:17',NULL,'2026-04-04 16:50:25','system',0,NULL),(2,'MRO','MRO',2,0,2,1,'2026-04-03 09:47:17',NULL,'2026-04-03 09:47:17',NULL,0,NULL),(3,'工程项目','GCXM',3,0,3,1,'2026-04-03 09:47:17',NULL,'2026-04-03 09:47:17',NULL,0,NULL),(4,'服务类','FWL',4,0,4,1,'2026-04-03 09:47:17',NULL,'2026-04-03 09:47:17',NULL,0,NULL),(5,'肉类原料','YFCL_MRYL',1,1,1,1,'2026-04-03 09:47:17',NULL,'2026-04-03 09:47:17',NULL,0,NULL),(6,'蔬菜原料','YFCL_SCYL',1,1,2,1,'2026-04-03 09:47:17',NULL,'2026-04-03 09:47:17',NULL,0,NULL),(7,'调味料','YFCL_TWL',1,1,3,1,'2026-04-03 09:47:17',NULL,'2026-04-03 09:47:17',NULL,0,NULL),(8,'包装材料','YFCL_BZCL',1,1,4,1,'2026-04-03 09:47:17',NULL,'2026-04-03 09:47:17',NULL,0,NULL),(9,'肉类原料','MLYL',1,0,0,0,'2026-04-04 14:13:41','system','2026-04-04 16:50:02','system',0,'测试品类-肉类原料'),(10,'原材料','YCL',1,0,0,1,'2026-04-04 18:27:47','system','2026-04-04 18:27:47','system',0,'');
/*!40000 ALTER TABLE `supplier_category` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `supplier_contact`
--

DROP TABLE IF EXISTS `supplier_contact`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `supplier_contact` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'ä¸»é”®ID',
  `supplier_id` bigint NOT NULL COMMENT 'ä¾›åº”å•†ID',
  `contact_name` varchar(50) NOT NULL COMMENT 'è”ç³»äººå§“å',
  `position` varchar(50) DEFAULT NULL COMMENT 'èŒä½',
  `department` varchar(50) DEFAULT NULL COMMENT 'éƒ¨é—¨',
  `phone` varchar(20) DEFAULT NULL COMMENT 'è”ç³»ç”µè¯',
  `mobile` varchar(20) DEFAULT NULL COMMENT 'æ‰‹æœºå·ç ',
  `email` varchar(100) DEFAULT NULL COMMENT 'ç”µå­é‚®ç®±',
  `wechat` varchar(50) DEFAULT NULL COMMENT 'å¾®ä¿¡å·',
  `is_default` tinyint DEFAULT '0' COMMENT 'æ˜¯å¦é»˜è®¤è”ç³»äººï¼š0-å¦ 1-æ˜¯',
  `status` tinyint DEFAULT '1' COMMENT 'çŠ¶æ€ï¼š0-ç¦ç”¨ 1-å¯ç”¨',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT 'åˆ›å»ºæ—¶é—´',
  `create_by` varchar(50) DEFAULT NULL COMMENT 'åˆ›å»ºäºº',
  `update_time` datetime DEFAULT NULL COMMENT 'æ›´æ–°æ—¶é—´',
  `update_by` varchar(50) DEFAULT NULL COMMENT 'æ›´æ–°äºº',
  `deleted` tinyint DEFAULT '0' COMMENT 'åˆ é™¤æ ‡è®°ï¼š0-æœªåˆ é™¤ 1-å·²åˆ é™¤',
  `remark` varchar(500) DEFAULT NULL COMMENT 'å¤‡æ³¨',
  PRIMARY KEY (`id`),
  KEY `idx_supplier_id` (`supplier_id`),
  KEY `idx_deleted` (`deleted`)
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='ä¾›åº”å•†è”ç³»äºº';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `supplier_contact`
--

LOCK TABLES `supplier_contact` WRITE;
/*!40000 ALTER TABLE `supplier_contact` DISABLE KEYS */;
INSERT INTO `supplier_contact` VALUES (1,5,'张经理','销售经理','','','13800138001','','',0,1,'2026-04-05 10:08:31','admin','2026-04-05 10:08:31','system',0,NULL);
/*!40000 ALTER TABLE `supplier_contact` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `supplier_evaluation_detail`
--

DROP TABLE IF EXISTS `supplier_evaluation_detail`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `supplier_evaluation_detail` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'ä¸»é”®ID',
  `task_id` bigint NOT NULL COMMENT 'ä»»åŠ¡ID',
  `supplier_id` bigint NOT NULL COMMENT 'ä¾›åº”å•†ID',
  `evaluator_id` bigint DEFAULT NULL COMMENT 'è¯„ä¼°äººID',
  `evaluator_name` varchar(50) DEFAULT NULL COMMENT 'è¯„ä¼°äººå§“å',
  `dimension_code` varchar(50) DEFAULT NULL COMMENT 'ç»´åº¦ç¼–ç ',
  `dimension_name` varchar(50) DEFAULT NULL COMMENT 'ç»´åº¦åç§°',
  `weight` decimal(5,2) DEFAULT NULL COMMENT 'æƒé‡',
  `score` decimal(5,2) DEFAULT NULL COMMENT 'å¾—åˆ†',
  `weight_score` decimal(5,2) DEFAULT NULL COMMENT 'åŠ æƒå¾—åˆ†',
  `comment` varchar(500) DEFAULT NULL COMMENT 'è¯„ä»·è¯´æ˜Ž',
  `submit_time` datetime DEFAULT NULL COMMENT 'æäº¤æ—¶é—´',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT 'åˆ›å»ºæ—¶é—´',
  PRIMARY KEY (`id`),
  KEY `idx_task_supplier` (`task_id`,`supplier_id`),
  KEY `idx_evaluator` (`evaluator_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='ä¾›åº”å•†è¯„ä¼°æ˜Žç»†';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `supplier_evaluation_detail`
--

LOCK TABLES `supplier_evaluation_detail` WRITE;
/*!40000 ALTER TABLE `supplier_evaluation_detail` DISABLE KEYS */;
/*!40000 ALTER TABLE `supplier_evaluation_detail` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `supplier_evaluation_result`
--

DROP TABLE IF EXISTS `supplier_evaluation_result`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `supplier_evaluation_result` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'ä¸»é”®ID',
  `task_id` bigint NOT NULL COMMENT 'ä»»åŠ¡ID',
  `supplier_id` bigint NOT NULL COMMENT 'ä¾›åº”å•†ID',
  `total_score` decimal(5,2) DEFAULT NULL COMMENT 'ç»¼åˆå¾—åˆ†',
  `grade` varchar(10) DEFAULT NULL COMMENT 'ç­‰çº§ï¼šA/B/C/D',
  `ranking` int DEFAULT NULL COMMENT 'æŽ’å',
  `old_level` int DEFAULT NULL COMMENT 'åŽŸä¾›åº”å•†ç­‰çº§',
  `new_level` int DEFAULT NULL COMMENT 'æ–°ä¾›åº”å•†ç­‰çº§',
  `is_level_changed` tinyint DEFAULT '0' COMMENT 'æ˜¯å¦ç­‰çº§å˜æ›´ï¼š0-å¦ 1-æ˜¯',
  `evaluator_count` int DEFAULT NULL COMMENT 'è¯„ä¼°äººæ•°',
  `status` tinyint DEFAULT '0' COMMENT 'çŠ¶æ€ï¼š0-å¾…ç¡®è®¤ 1-å·²ç¡®è®¤',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT 'åˆ›å»ºæ—¶é—´',
  `create_by` varchar(50) DEFAULT NULL COMMENT 'åˆ›å»ºäºº',
  `update_time` datetime DEFAULT NULL COMMENT 'æ›´æ–°æ—¶é—´',
  `update_by` varchar(50) DEFAULT NULL COMMENT 'æ›´æ–°äºº',
  PRIMARY KEY (`id`),
  KEY `idx_task_supplier` (`task_id`,`supplier_id`),
  KEY `idx_supplier` (`supplier_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='ä¾›åº”å•†è¯„ä¼°ç»“æžœ';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `supplier_evaluation_result`
--

LOCK TABLES `supplier_evaluation_result` WRITE;
/*!40000 ALTER TABLE `supplier_evaluation_result` DISABLE KEYS */;
/*!40000 ALTER TABLE `supplier_evaluation_result` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `supplier_evaluation_task`
--

DROP TABLE IF EXISTS `supplier_evaluation_task`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `supplier_evaluation_task` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'ä¸»é”®ID',
  `task_no` varchar(50) DEFAULT NULL COMMENT 'ä»»åŠ¡ç¼–å·',
  `task_name` varchar(100) NOT NULL COMMENT 'ä»»åŠ¡åç§°',
  `template_id` bigint DEFAULT NULL COMMENT 'æ¨¡æ¿ID',
  `period_value` varchar(20) DEFAULT NULL COMMENT 'è¯„ä¼°å‘¨æœŸå€¼',
  `start_date` date DEFAULT NULL COMMENT 'å¼€å§‹æ—¥æœŸ',
  `end_date` date DEFAULT NULL COMMENT 'ç»“æŸæ—¥æœŸ',
  `status` tinyint DEFAULT '0' COMMENT 'çŠ¶æ€ï¼š0-å¾…åˆ†é… 1-è¿›è¡Œä¸­ 2-å·²å®Œæˆ 3-å·²å½’æ¡£',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT 'åˆ›å»ºæ—¶é—´',
  `create_by` varchar(50) DEFAULT NULL COMMENT 'åˆ›å»ºäºº',
  `update_time` datetime DEFAULT NULL COMMENT 'æ›´æ–°æ—¶é—´',
  `update_by` varchar(50) DEFAULT NULL COMMENT 'æ›´æ–°äºº',
  `deleted` tinyint DEFAULT '0' COMMENT 'åˆ é™¤æ ‡è®°ï¼š0-æœªåˆ é™¤ 1-å·²åˆ é™¤',
  `remark` varchar(500) DEFAULT NULL COMMENT 'å¤‡æ³¨',
  PRIMARY KEY (`id`),
  KEY `idx_status` (`status`),
  KEY `idx_deleted` (`deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='ä¾›åº”å•†è¯„ä¼°ä»»åŠ¡';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `supplier_evaluation_task`
--

LOCK TABLES `supplier_evaluation_task` WRITE;
/*!40000 ALTER TABLE `supplier_evaluation_task` DISABLE KEYS */;
/*!40000 ALTER TABLE `supplier_evaluation_task` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `supplier_evaluation_template`
--

DROP TABLE IF EXISTS `supplier_evaluation_template`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `supplier_evaluation_template` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'ä¸»é”®ID',
  `template_name` varchar(100) NOT NULL COMMENT 'æ¨¡æ¿åç§°',
  `template_code` varchar(50) DEFAULT NULL COMMENT 'æ¨¡æ¿ç¼–ç ',
  `description` varchar(500) DEFAULT NULL COMMENT 'æ¨¡æ¿è¯´æ˜Ž',
  `dimensions` json DEFAULT NULL COMMENT 'è¯„ä¼°ç»´åº¦é…ç½®JSON',
  `period_type` tinyint DEFAULT '3' COMMENT 'å‘¨æœŸç±»åž‹ï¼š1-æœˆåº¦ 2-å­£åº¦ 3-å¹´åº¦',
  `is_default` tinyint DEFAULT '0' COMMENT 'æ˜¯å¦é»˜è®¤æ¨¡æ¿ï¼š0-å¦ 1-æ˜¯',
  `status` tinyint DEFAULT '1' COMMENT 'çŠ¶æ€ï¼š0-ç¦ç”¨ 1-å¯ç”¨',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT 'åˆ›å»ºæ—¶é—´',
  `create_by` varchar(50) DEFAULT NULL COMMENT 'åˆ›å»ºäºº',
  `update_time` datetime DEFAULT NULL COMMENT 'æ›´æ–°æ—¶é—´',
  `update_by` varchar(50) DEFAULT NULL COMMENT 'æ›´æ–°äºº',
  `deleted` tinyint DEFAULT '0' COMMENT 'åˆ é™¤æ ‡è®°ï¼š0-æœªåˆ é™¤ 1-å·²åˆ é™¤',
  `remark` varchar(500) DEFAULT NULL COMMENT 'å¤‡æ³¨',
  PRIMARY KEY (`id`),
  KEY `idx_status` (`status`),
  KEY `idx_deleted` (`deleted`)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='ä¾›åº”å•†è¯„ä¼°æ¨¡æ¿';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `supplier_evaluation_template`
--

LOCK TABLES `supplier_evaluation_template` WRITE;
/*!40000 ALTER TABLE `supplier_evaluation_template` DISABLE KEYS */;
INSERT INTO `supplier_evaluation_template` VALUES (1,'ä¾›åº”å•†å¹´åº¦è¯„ä¼°æ¨¡æ¿','TPL-ANNUAL-001','ç”¨äºŽä¾›åº”å•†å¹´åº¦ç»¼åˆç»©æ•ˆè¯„ä¼°','[{\"code\": \"quality\", \"name\": \"è´¨é‡\", \"weight\": 30, \"description\": \"äº§å“è´¨é‡è¯„åˆ†\"}, {\"code\": \"delivery\", \"name\": \"äº¤ä»˜\", \"weight\": 25, \"description\": \"äº¤ä»˜åŠæ—¶æ€§è¯„åˆ†\"}, {\"code\": \"price\", \"name\": \"ä»·æ ¼\", \"weight\": 20, \"description\": \"ä»·æ ¼ç«žäº‰åŠ›è¯„åˆ†\"}, {\"code\": \"service\", \"name\": \"æœåŠ¡\", \"weight\": 15, \"description\": \"å”®åŽæœåŠ¡è¯„åˆ†\"}, {\"code\": \"technology\", \"name\": \"æŠ€æœ¯\", \"weight\": 10, \"description\": \"æŠ€æœ¯èƒ½åŠ›è¯„åˆ†\"}]',3,1,1,'2026-04-05 02:01:11','system',NULL,NULL,0,NULL),(2,'ä¾›åº”å•†å­£åº¦è¯„ä¼°æ¨¡æ¿','TPL-QUARTER-001','ç”¨äºŽä¾›åº”å•†å­£åº¦ç»©æ•ˆè¯„ä¼°','[{\"code\": \"quality\", \"name\": \"è´¨é‡\", \"weight\": 35, \"description\": \"äº§å“è´¨é‡è¯„åˆ†\"}, {\"code\": \"delivery\", \"name\": \"äº¤ä»˜\", \"weight\": 30, \"description\": \"äº¤ä»˜åŠæ—¶æ€§è¯„åˆ†\"}, {\"code\": \"service\", \"name\": \"æœåŠ¡\", \"weight\": 20, \"description\": \"å”®åŽæœåŠ¡è¯„åˆ†\"}, {\"code\": \"price\", \"name\": \"ä»·æ ¼\", \"weight\": 15, \"description\": \"ä»·æ ¼ç«žäº‰åŠ›è¯„åˆ†\"}]',2,0,1,'2026-04-05 02:01:11','system',NULL,NULL,0,NULL);
/*!40000 ALTER TABLE `supplier_evaluation_template` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `supplier_feedback`
--

DROP TABLE IF EXISTS `supplier_feedback`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `supplier_feedback` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'ä¸»é”®ID',
  `supplier_id` bigint NOT NULL COMMENT 'ä¾›åº”å•†ID',
  `feedback_type` varchar(50) NOT NULL COMMENT 'åé¦ˆç±»åž‹ï¼šcomplaint-æŠ•è¯‰ suggestion-å»ºè®® consultation-å’¨è¯¢',
  `feedback_title` varchar(200) NOT NULL COMMENT 'åé¦ˆæ ‡é¢˜',
  `feedback_content` text NOT NULL COMMENT 'åé¦ˆå†…å®¹',
  `contact_name` varchar(50) DEFAULT NULL COMMENT 'è”ç³»äºº',
  `contact_phone` varchar(20) DEFAULT NULL COMMENT 'è”ç³»ç”µè¯',
  `contact_email` varchar(100) DEFAULT NULL COMMENT 'è”ç³»é‚®ç®±',
  `status` tinyint DEFAULT '0' COMMENT 'çŠ¶æ€ï¼š0-å¾…å¤„ç† 1-å¤„ç†ä¸­ 2-å·²å¤„ç† 3-å·²å…³é—­',
  `handler_id` bigint DEFAULT NULL COMMENT 'å¤„ç†äººID',
  `handler_name` varchar(50) DEFAULT NULL COMMENT 'å¤„ç†äººå§“å',
  `handle_time` datetime DEFAULT NULL COMMENT 'å¤„ç†æ—¶é—´',
  `handle_result` text COMMENT 'å¤„ç†ç»“æžœ',
  `satisfaction_level` int DEFAULT NULL COMMENT 'æ»¡æ„åº¦ï¼š1-5æ˜Ÿ',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT 'åˆ›å»ºæ—¶é—´',
  `update_time` datetime DEFAULT NULL COMMENT 'æ›´æ–°æ—¶é—´',
  PRIMARY KEY (`id`),
  KEY `idx_supplier_id` (`supplier_id`),
  KEY `idx_feedback_type` (`feedback_type`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='ä¾›åº”å•†è¯„ä»·åé¦ˆ';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `supplier_feedback`
--

LOCK TABLES `supplier_feedback` WRITE;
/*!40000 ALTER TABLE `supplier_feedback` DISABLE KEYS */;
/*!40000 ALTER TABLE `supplier_feedback` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `supplier_kpi_config`
--

DROP TABLE IF EXISTS `supplier_kpi_config`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `supplier_kpi_config` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `kpi_name` varchar(100) NOT NULL COMMENT '指标名称',
  `kpi_code` varchar(50) NOT NULL COMMENT '指标编码',
  `kpi_type` tinyint NOT NULL COMMENT '指标类型：1-质量，2-交付，3-价格，4-服务',
  `weight` decimal(5,2) DEFAULT '0.00' COMMENT '权重（百分比）',
  `max_score` int DEFAULT '100' COMMENT '满分',
  `description` varchar(500) DEFAULT NULL COMMENT '描述',
  `status` tinyint DEFAULT '1' COMMENT '状态：0-禁用，1-启用',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `create_by` varchar(50) DEFAULT NULL COMMENT '创建人',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `update_by` varchar(50) DEFAULT NULL COMMENT '更新人',
  `deleted` tinyint DEFAULT '0' COMMENT '删除标记：0-未删除，1-已删除',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_kpi_code` (`kpi_code`)
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='绩效指标配置表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `supplier_kpi_config`
--

LOCK TABLES `supplier_kpi_config` WRITE;
/*!40000 ALTER TABLE `supplier_kpi_config` DISABLE KEYS */;
INSERT INTO `supplier_kpi_config` VALUES (1,'到货合格率','ARRIVAL_QUALIFIED_RATE',1,30.00,100,'到货质检合格率',1,'2026-04-03 09:47:20',NULL,'2026-04-03 09:47:20',NULL,0,NULL),(2,'准时交付率','ON_TIME_RATE',2,25.00,100,'按期交付率',1,'2026-04-03 09:47:20',NULL,'2026-04-03 09:47:20',NULL,0,NULL),(3,'价格竞争力','PRICE_COMPETITIVENESS',3,25.00,100,'价格水平评估',1,'2026-04-03 09:47:20',NULL,'2026-04-03 09:47:20',NULL,0,NULL),(4,'服务响应','SERVICE_RESPONSE',4,20.00,100,'服务响应及时性',1,'2026-04-03 09:47:20',NULL,'2026-04-03 09:47:20',NULL,0,NULL);
/*!40000 ALTER TABLE `supplier_kpi_config` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `supplier_level_history`
--

DROP TABLE IF EXISTS `supplier_level_history`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `supplier_level_history` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'ä¸»é”®ID',
  `supplier_id` bigint NOT NULL COMMENT 'ä¾›åº”å•†ID',
  `old_level` int DEFAULT NULL COMMENT 'åŽŸç­‰çº§ï¼š1-æˆ˜ç•¥ 2-æ ¸å¿ƒ 3-ä¸€èˆ¬ 4-å—é™',
  `new_level` int DEFAULT NULL COMMENT 'æ–°ç­‰çº§',
  `change_reason` varchar(500) DEFAULT NULL COMMENT 'å˜æ›´åŽŸå› ',
  `evaluation_id` bigint DEFAULT NULL COMMENT 'å…³è”è¯„ä¼°ID',
  `operator_id` bigint DEFAULT NULL COMMENT 'æ“ä½œäººID',
  `operator_name` varchar(50) DEFAULT NULL COMMENT 'æ“ä½œäººå§“å',
  `change_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT 'å˜æ›´æ—¶é—´',
  PRIMARY KEY (`id`),
  KEY `idx_supplier_id` (`supplier_id`),
  KEY `idx_change_time` (`change_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='ä¾›åº”å•†ç­‰çº§å˜æ›´åŽ†å²';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `supplier_level_history`
--

LOCK TABLES `supplier_level_history` WRITE;
/*!40000 ALTER TABLE `supplier_level_history` DISABLE KEYS */;
/*!40000 ALTER TABLE `supplier_level_history` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `supplier_lifecycle`
--

DROP TABLE IF EXISTS `supplier_lifecycle`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `supplier_lifecycle` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'ä¸»é”®ID',
  `supplier_id` bigint NOT NULL COMMENT 'ä¾›åº”å•†ID',
  `stage` varchar(50) NOT NULL COMMENT 'é˜¶æ®µï¼šregister-æ³¨å†Œ potential-æ½œåœ¨ approved-å‡†å…¥ qualified-åˆæ ¼ core-æ ¸å¿ƒ strategic-æˆ˜ç•¥ eliminated-æ·˜æ±°',
  `from_stage` varchar(50) DEFAULT NULL COMMENT 'åŽŸé˜¶æ®µ',
  `to_stage` varchar(50) DEFAULT NULL COMMENT 'ç›®æ ‡é˜¶æ®µ',
  `change_reason` varchar(500) DEFAULT NULL COMMENT 'å˜æ›´åŽŸå› ',
  `change_type` varchar(50) DEFAULT NULL COMMENT 'å˜æ›´ç±»åž‹ï¼šupgrade-å‡çº§ downgrade-é™çº§ maintain-ä¿æŒ',
  `operator_id` bigint DEFAULT NULL COMMENT 'æ“ä½œäººID',
  `operator_name` varchar(50) DEFAULT NULL COMMENT 'æ“ä½œäººå§“å',
  `operate_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT 'æ“ä½œæ—¶é—´',
  `remark` varchar(500) DEFAULT NULL COMMENT 'å¤‡æ³¨',
  PRIMARY KEY (`id`),
  KEY `idx_supplier_id` (`supplier_id`),
  KEY `idx_stage` (`stage`),
  KEY `idx_operate_time` (`operate_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='ä¾›åº”å•†ç”Ÿå‘½å‘¨æœŸè®°å½•';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `supplier_lifecycle`
--

LOCK TABLES `supplier_lifecycle` WRITE;
/*!40000 ALTER TABLE `supplier_lifecycle` DISABLE KEYS */;
/*!40000 ALTER TABLE `supplier_lifecycle` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `supplier_material`
--

DROP TABLE IF EXISTS `supplier_material`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `supplier_material` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'ä¸»é”®ID',
  `supplier_id` bigint NOT NULL COMMENT 'ä¾›åº”å•†ID',
  `material_code` varchar(50) NOT NULL COMMENT 'ç‰©æ–™ç¼–ç ',
  `material_name` varchar(200) NOT NULL COMMENT 'ç‰©æ–™åç§°',
  `specification` varchar(200) DEFAULT NULL COMMENT 'è§„æ ¼åž‹å·',
  `unit` varchar(20) DEFAULT NULL COMMENT 'å•ä½',
  `price` decimal(18,4) DEFAULT NULL COMMENT 'å•ä»·',
  `currency` varchar(20) DEFAULT 'CNY' COMMENT 'å¸ç§',
  `min_order_qty` decimal(18,2) DEFAULT NULL COMMENT 'æœ€å°èµ·è®¢é‡',
  `lead_time` int DEFAULT NULL COMMENT 'äº¤è´§å‘¨æœŸ(å¤©)',
  `category_id` bigint DEFAULT NULL COMMENT 'å“ç±»ID',
  `status` tinyint DEFAULT '1' COMMENT 'çŠ¶æ€ï¼š0-ç¦ç”¨ 1-å¯ç”¨',
  `valid_from` date DEFAULT NULL COMMENT 'æœ‰æ•ˆæœŸèµ·',
  `valid_to` date DEFAULT NULL COMMENT 'æœ‰æ•ˆæœŸæ­¢',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT 'åˆ›å»ºæ—¶é—´',
  `create_by` varchar(50) DEFAULT NULL COMMENT 'åˆ›å»ºäºº',
  `update_time` datetime DEFAULT NULL COMMENT 'æ›´æ–°æ—¶é—´',
  `update_by` varchar(50) DEFAULT NULL COMMENT 'æ›´æ–°äºº',
  `deleted` tinyint DEFAULT '0' COMMENT 'åˆ é™¤æ ‡è®°ï¼š0-æœªåˆ é™¤ 1-å·²åˆ é™¤',
  `remark` varchar(500) DEFAULT NULL COMMENT 'å¤‡æ³¨',
  PRIMARY KEY (`id`),
  KEY `idx_supplier_id` (`supplier_id`),
  KEY `idx_material_code` (`material_code`),
  KEY `idx_deleted` (`deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='ä¾›åº”ç‰©æ–™';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `supplier_material`
--

LOCK TABLES `supplier_material` WRITE;
/*!40000 ALTER TABLE `supplier_material` DISABLE KEYS */;
/*!40000 ALTER TABLE `supplier_material` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `supplier_order_confirm`
--

DROP TABLE IF EXISTS `supplier_order_confirm`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `supplier_order_confirm` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'ä¸»é”®ID',
  `order_id` bigint NOT NULL COMMENT 'é‡‡è´­è®¢å•ID',
  `order_no` varchar(50) DEFAULT NULL COMMENT 'è®¢å•ç¼–å·',
  `supplier_id` bigint NOT NULL COMMENT 'ä¾›åº”å•†ID',
  `confirm_status` tinyint DEFAULT '0' COMMENT 'ç¡®è®¤çŠ¶æ€ï¼š0-å¾…ç¡®è®¤ 1-å·²ç¡®è®¤ 2-å·²æ‹’ç»',
  `confirm_user_id` bigint DEFAULT NULL COMMENT 'ç¡®è®¤äººID',
  `confirm_user_name` varchar(50) DEFAULT NULL COMMENT 'ç¡®è®¤äººå§“å',
  `confirm_time` datetime DEFAULT NULL COMMENT 'ç¡®è®¤æ—¶é—´',
  `confirm_remark` varchar(500) DEFAULT NULL COMMENT 'ç¡®è®¤å¤‡æ³¨',
  `reject_reason` varchar(500) DEFAULT NULL COMMENT 'æ‹’ç»åŽŸå› ',
  `estimated_delivery_date` date DEFAULT NULL COMMENT 'é¢„è®¡äº¤è´§æ—¥æœŸ',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT 'åˆ›å»ºæ—¶é—´',
  PRIMARY KEY (`id`),
  KEY `idx_order_id` (`order_id`),
  KEY `idx_supplier_id` (`supplier_id`),
  KEY `idx_confirm_status` (`confirm_status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='ä¾›åº”å•†è®¢å•ç¡®è®¤';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `supplier_order_confirm`
--

LOCK TABLES `supplier_order_confirm` WRITE;
/*!40000 ALTER TABLE `supplier_order_confirm` DISABLE KEYS */;
/*!40000 ALTER TABLE `supplier_order_confirm` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `supplier_performance`
--

DROP TABLE IF EXISTS `supplier_performance`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `supplier_performance` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'ä¸»é”®ID',
  `supplier_id` bigint NOT NULL COMMENT 'ä¾›åº”å•†ID',
  `period_type` tinyint DEFAULT '3' COMMENT 'å‘¨æœŸç±»åž‹ï¼š1-æœˆåº¦ 2-å­£åº¦ 3-å¹´åº¦',
  `period_value` varchar(20) DEFAULT NULL COMMENT 'å‘¨æœŸå€¼ï¼ˆå¦‚ï¼š2024-01, 2024-Q1, 2024ï¼‰',
  `total_score` decimal(5,2) DEFAULT NULL COMMENT 'ç»¼åˆå¾—åˆ†',
  `quality_score` decimal(5,2) DEFAULT NULL COMMENT 'è´¨é‡å¾—åˆ†',
  `delivery_score` decimal(5,2) DEFAULT NULL COMMENT 'äº¤ä»˜å¾—åˆ†',
  `price_score` decimal(5,2) DEFAULT NULL COMMENT 'ä»·æ ¼å¾—åˆ†',
  `service_score` decimal(5,2) DEFAULT NULL COMMENT 'æœåŠ¡å¾—åˆ†',
  `ranking` int DEFAULT NULL COMMENT 'æŽ’å',
  `level` int DEFAULT NULL COMMENT 'ç­‰çº§ï¼š1-A 2-B 3-C 4-D',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT 'åˆ›å»ºæ—¶é—´',
  `create_by` varchar(50) DEFAULT NULL COMMENT 'åˆ›å»ºäºº',
  `update_time` datetime DEFAULT NULL COMMENT 'æ›´æ–°æ—¶é—´',
  `update_by` varchar(50) DEFAULT NULL COMMENT 'æ›´æ–°äºº',
  `deleted` tinyint DEFAULT '0' COMMENT 'åˆ é™¤æ ‡è®°ï¼š0-æœªåˆ é™¤ 1-å·²åˆ é™¤',
  `remark` varchar(500) DEFAULT NULL COMMENT 'å¤‡æ³¨',
  PRIMARY KEY (`id`),
  KEY `idx_supplier_id` (`supplier_id`),
  KEY `idx_period` (`period_type`,`period_value`),
  KEY `idx_deleted` (`deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='ä¾›åº”å•†ç»©æ•ˆ';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `supplier_performance`
--

LOCK TABLES `supplier_performance` WRITE;
/*!40000 ALTER TABLE `supplier_performance` DISABLE KEYS */;
/*!40000 ALTER TABLE `supplier_performance` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `supplier_portal_file`
--

DROP TABLE IF EXISTS `supplier_portal_file`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `supplier_portal_file` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'ä¸»é”®ID',
  `supplier_id` bigint NOT NULL COMMENT 'ä¾›åº”å•†ID',
  `file_category` varchar(50) NOT NULL COMMENT 'æ–‡ä»¶åˆ†ç±»ï¼šqualification-èµ„è´¨ contract-åˆåŒ invoice-å‘ç¥¨ delivery-å‘è´§å• other-å…¶ä»–',
  `file_name` varchar(200) NOT NULL COMMENT 'æ–‡ä»¶åç§°',
  `file_url` varchar(500) NOT NULL COMMENT 'æ–‡ä»¶URL',
  `file_type` varchar(50) DEFAULT NULL COMMENT 'æ–‡ä»¶ç±»åž‹',
  `file_size` bigint DEFAULT NULL COMMENT 'æ–‡ä»¶å¤§å°(å­—èŠ‚)',
  `upload_user_id` bigint DEFAULT NULL COMMENT 'ä¸Šä¼ ç”¨æˆ·ID',
  `upload_user_name` varchar(50) DEFAULT NULL COMMENT 'ä¸Šä¼ ç”¨æˆ·å§“å',
  `status` tinyint DEFAULT '1' COMMENT 'çŠ¶æ€ï¼š0-å¾…å®¡æ ¸ 1-å·²å®¡æ ¸ 2-å·²æ‹’ç»',
  `audit_user_id` bigint DEFAULT NULL COMMENT 'å®¡æ ¸äººID',
  `audit_user_name` varchar(50) DEFAULT NULL COMMENT 'å®¡æ ¸äººå§“å',
  `audit_time` datetime DEFAULT NULL COMMENT 'å®¡æ ¸æ—¶é—´',
  `audit_remark` varchar(500) DEFAULT NULL COMMENT 'å®¡æ ¸å¤‡æ³¨',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT 'åˆ›å»ºæ—¶é—´',
  `deleted` tinyint DEFAULT '0' COMMENT 'åˆ é™¤æ ‡è®°',
  PRIMARY KEY (`id`),
  KEY `idx_supplier_id` (`supplier_id`),
  KEY `idx_file_category` (`file_category`),
  KEY `idx_status` (`status`),
  KEY `idx_deleted` (`deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='ä¾›åº”å•†ååŒæ–‡ä»¶';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `supplier_portal_file`
--

LOCK TABLES `supplier_portal_file` WRITE;
/*!40000 ALTER TABLE `supplier_portal_file` DISABLE KEYS */;
/*!40000 ALTER TABLE `supplier_portal_file` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `supplier_portal_message`
--

DROP TABLE IF EXISTS `supplier_portal_message`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `supplier_portal_message` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'ä¸»é”®ID',
  `supplier_id` bigint NOT NULL COMMENT 'ä¾›åº”å•†ID',
  `message_type` varchar(50) NOT NULL COMMENT 'æ¶ˆæ¯ç±»åž‹ï¼šorder-è®¢å• notice-å…¬å‘Š qualification-èµ„è´¨',
  `title` varchar(200) NOT NULL COMMENT 'æ¶ˆæ¯æ ‡é¢˜',
  `content` text COMMENT 'æ¶ˆæ¯å†…å®¹',
  `is_read` tinyint DEFAULT '0' COMMENT 'æ˜¯å¦å·²è¯»ï¼š0-æœªè¯» 1-å·²è¯»',
  `read_time` datetime DEFAULT NULL COMMENT 'é˜…è¯»æ—¶é—´',
  `related_id` bigint DEFAULT NULL COMMENT 'å…³è”ä¸šåŠ¡ID',
  `related_type` varchar(50) DEFAULT NULL COMMENT 'å…³è”ä¸šåŠ¡ç±»åž‹',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT 'åˆ›å»ºæ—¶é—´',
  PRIMARY KEY (`id`),
  KEY `idx_supplier_id` (`supplier_id`),
  KEY `idx_is_read` (`is_read`),
  KEY `idx_message_type` (`message_type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='ä¾›åº”å•†é—¨æˆ·æ¶ˆæ¯';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `supplier_portal_message`
--

LOCK TABLES `supplier_portal_message` WRITE;
/*!40000 ALTER TABLE `supplier_portal_message` DISABLE KEYS */;
/*!40000 ALTER TABLE `supplier_portal_message` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `supplier_portal_user`
--

DROP TABLE IF EXISTS `supplier_portal_user`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `supplier_portal_user` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'ä¸»é”®ID',
  `supplier_id` bigint NOT NULL COMMENT 'ä¾›åº”å•†ID',
  `username` varchar(50) NOT NULL COMMENT 'ç”¨æˆ·å',
  `password` varchar(200) NOT NULL COMMENT 'å¯†ç ',
  `real_name` varchar(50) DEFAULT NULL COMMENT 'çœŸå®žå§“å',
  `mobile` varchar(20) DEFAULT NULL COMMENT 'æ‰‹æœºå·',
  `email` varchar(100) DEFAULT NULL COMMENT 'é‚®ç®±',
  `role_type` tinyint DEFAULT '1' COMMENT 'è§’è‰²ç±»åž‹ï¼š1-æ™®é€šç”¨æˆ· 2-ç®¡ç†å‘˜',
  `last_login_time` datetime DEFAULT NULL COMMENT 'æœ€åŽç™»å½•æ—¶é—´',
  `last_login_ip` varchar(50) DEFAULT NULL COMMENT 'æœ€åŽç™»å½•IP',
  `status` tinyint DEFAULT '1' COMMENT 'çŠ¶æ€ï¼š0-ç¦ç”¨ 1-å¯ç”¨',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT 'åˆ›å»ºæ—¶é—´',
  `create_by` varchar(50) DEFAULT NULL COMMENT 'åˆ›å»ºäºº',
  `update_time` datetime DEFAULT NULL COMMENT 'æ›´æ–°æ—¶é—´',
  `update_by` varchar(50) DEFAULT NULL COMMENT 'æ›´æ–°äºº',
  `deleted` tinyint DEFAULT '0' COMMENT 'åˆ é™¤æ ‡è®°',
  PRIMARY KEY (`id`),
  KEY `idx_supplier_id` (`supplier_id`),
  KEY `idx_username` (`username`),
  KEY `idx_deleted` (`deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='ä¾›åº”å•†é—¨æˆ·ç”¨æˆ·';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `supplier_portal_user`
--

LOCK TABLES `supplier_portal_user` WRITE;
/*!40000 ALTER TABLE `supplier_portal_user` DISABLE KEYS */;
/*!40000 ALTER TABLE `supplier_portal_user` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `supplier_profile_tag`
--

DROP TABLE IF EXISTS `supplier_profile_tag`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `supplier_profile_tag` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'ä¸»é”®ID',
  `supplier_id` bigint NOT NULL COMMENT 'ä¾›åº”å•†ID',
  `tag_type` varchar(50) NOT NULL COMMENT 'æ ‡ç­¾ç±»åž‹ï¼šability-èƒ½åŠ› risk-é£Žé™© quality-è´¨é‡ delivery-äº¤ä»˜',
  `tag_code` varchar(50) NOT NULL COMMENT 'æ ‡ç­¾ç¼–ç ',
  `tag_name` varchar(100) NOT NULL COMMENT 'æ ‡ç­¾åç§°',
  `tag_value` varchar(200) DEFAULT NULL COMMENT 'æ ‡ç­¾å€¼',
  `score` decimal(5,2) DEFAULT NULL COMMENT 'è¯„åˆ†',
  `source` varchar(50) DEFAULT NULL COMMENT 'æ¥æºï¼šmanual-æ‰‹åŠ¨ system-ç³»ç»Ÿè®¡ç®—',
  `valid_from` date DEFAULT NULL COMMENT 'æœ‰æ•ˆæœŸèµ·',
  `valid_to` date DEFAULT NULL COMMENT 'æœ‰æ•ˆæœŸæ­¢',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT 'åˆ›å»ºæ—¶é—´',
  `create_by` varchar(50) DEFAULT NULL COMMENT 'åˆ›å»ºäºº',
  PRIMARY KEY (`id`),
  KEY `idx_supplier_id` (`supplier_id`),
  KEY `idx_tag_type` (`tag_type`),
  KEY `idx_tag_code` (`tag_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='ä¾›åº”å•†ç”»åƒæ ‡ç­¾';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `supplier_profile_tag`
--

LOCK TABLES `supplier_profile_tag` WRITE;
/*!40000 ALTER TABLE `supplier_profile_tag` DISABLE KEYS */;
/*!40000 ALTER TABLE `supplier_profile_tag` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `supplier_qualification`
--

DROP TABLE IF EXISTS `supplier_qualification`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `supplier_qualification` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `supplier_id` bigint NOT NULL COMMENT '供应商ID',
  `qualification_name` varchar(100) NOT NULL COMMENT '资质名称',
  `qualification_type` varchar(50) DEFAULT NULL COMMENT '资质类型',
  `certificate_no` varchar(100) DEFAULT NULL COMMENT '证书编号',
  `issue_date` date DEFAULT NULL COMMENT '发证日期',
  `expiry_date` date DEFAULT NULL COMMENT '到期日期',
  `issue_authority` varchar(100) DEFAULT NULL COMMENT '发证机关',
  `file_url` varchar(255) DEFAULT NULL COMMENT '文件URL',
  `status` tinyint DEFAULT '1' COMMENT '状态：0-禁用，1-启用',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `create_by` varchar(50) DEFAULT NULL COMMENT '创建人',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `update_by` varchar(50) DEFAULT NULL COMMENT '更新人',
  `deleted` tinyint DEFAULT '0' COMMENT '删除标记：0-未删除，1-已删除',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`id`),
  KEY `idx_supplier_id` (`supplier_id`),
  KEY `idx_expiry_date` (`expiry_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='供应商资质表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `supplier_qualification`
--

LOCK TABLES `supplier_qualification` WRITE;
/*!40000 ALTER TABLE `supplier_qualification` DISABLE KEYS */;
/*!40000 ALTER TABLE `supplier_qualification` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `supplier_qualification_alert`
--

DROP TABLE IF EXISTS `supplier_qualification_alert`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `supplier_qualification_alert` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'ä¸»é”®ID',
  `supplier_id` bigint NOT NULL COMMENT 'ä¾›åº”å•†ID',
  `qualification_id` bigint NOT NULL COMMENT 'èµ„è´¨ID',
  `qualification_name` varchar(100) DEFAULT NULL COMMENT 'èµ„è´¨åç§°',
  `qualification_type` varchar(50) DEFAULT NULL COMMENT 'èµ„è´¨ç±»åž‹',
  `expire_date` date DEFAULT NULL COMMENT 'åˆ°æœŸæ—¥æœŸ',
  `days_before` int DEFAULT NULL COMMENT 'æå‰å¤©æ•°',
  `alert_level` int DEFAULT NULL COMMENT 'é¢„è­¦ç­‰çº§',
  `alert_status` tinyint DEFAULT '0' COMMENT 'é¢„è­¦çŠ¶æ€ï¼š0-å¾…å‘é€ 1-å·²å‘é€ 2-å·²å¤„ç†',
  `send_time` datetime DEFAULT NULL COMMENT 'å‘é€æ—¶é—´',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT 'åˆ›å»ºæ—¶é—´',
  PRIMARY KEY (`id`),
  KEY `idx_supplier_id` (`supplier_id`),
  KEY `idx_qualification_id` (`qualification_id`),
  KEY `idx_alert_status` (`alert_status`),
  KEY `idx_expire_date` (`expire_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='ä¾›åº”å•†èµ„è´¨åˆ°æœŸæé†’';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `supplier_qualification_alert`
--

LOCK TABLES `supplier_qualification_alert` WRITE;
/*!40000 ALTER TABLE `supplier_qualification_alert` DISABLE KEYS */;
/*!40000 ALTER TABLE `supplier_qualification_alert` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `supplier_recommend_record`
--

DROP TABLE IF EXISTS `supplier_recommend_record`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `supplier_recommend_record` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'ä¸»é”®ID',
  `recommend_type` varchar(50) NOT NULL COMMENT 'æŽ¨èç±»åž‹ï¼šmaterial-ç‰©æ–™ project-é¡¹ç›® bid-æ‹›æ ‡',
  `recommend_scene` varchar(100) DEFAULT NULL COMMENT 'æŽ¨èåœºæ™¯',
  `target_id` bigint DEFAULT NULL COMMENT 'ç›®æ ‡IDï¼ˆç‰©æ–™/é¡¹ç›®/æ‹›æ ‡IDï¼‰',
  `target_name` varchar(200) DEFAULT NULL COMMENT 'ç›®æ ‡åç§°',
  `supplier_id` bigint NOT NULL COMMENT 'ä¾›åº”å•†ID',
  `supplier_name` varchar(100) DEFAULT NULL COMMENT 'ä¾›åº”å•†åç§°',
  `match_score` decimal(5,2) DEFAULT NULL COMMENT 'åŒ¹é…åˆ†æ•°',
  `match_factors` json DEFAULT NULL COMMENT 'åŒ¹é…å› ç´ JSON',
  `rank_no` int DEFAULT NULL COMMENT 'æŽ’å',
  `is_selected` tinyint DEFAULT '0' COMMENT 'æ˜¯å¦è¢«é€‰ä¸­ï¼š0-å¦ 1-æ˜¯',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT 'åˆ›å»ºæ—¶é—´',
  PRIMARY KEY (`id`),
  KEY `idx_recommend_type` (`recommend_type`),
  KEY `idx_target_id` (`target_id`),
  KEY `idx_supplier_id` (`supplier_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='ä¾›åº”å•†æŽ¨èè®°å½•';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `supplier_recommend_record`
--

LOCK TABLES `supplier_recommend_record` WRITE;
/*!40000 ALTER TABLE `supplier_recommend_record` DISABLE KEYS */;
/*!40000 ALTER TABLE `supplier_recommend_record` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `supplier_recommend_rule`
--

DROP TABLE IF EXISTS `supplier_recommend_rule`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `supplier_recommend_rule` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'ä¸»é”®ID',
  `rule_name` varchar(100) NOT NULL COMMENT 'è§„åˆ™åç§°',
  `rule_code` varchar(50) DEFAULT NULL COMMENT 'è§„åˆ™ç¼–ç ',
  `rule_type` varchar(50) DEFAULT NULL COMMENT 'è§„åˆ™ç±»åž‹ï¼šcategory-å“ç±» location-åŒºåŸŸ price-ä»·æ ¼ quality-è´¨é‡',
  `rule_config` json DEFAULT NULL COMMENT 'è§„åˆ™é…ç½®JSON',
  `priority` int DEFAULT '0' COMMENT 'ä¼˜å…ˆçº§',
  `is_enabled` tinyint DEFAULT '1' COMMENT 'æ˜¯å¦å¯ç”¨ï¼š0-ç¦ç”¨ 1-å¯ç”¨',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT 'åˆ›å»ºæ—¶é—´',
  `create_by` varchar(50) DEFAULT NULL COMMENT 'åˆ›å»ºäºº',
  `update_time` datetime DEFAULT NULL COMMENT 'æ›´æ–°æ—¶é—´',
  `update_by` varchar(50) DEFAULT NULL COMMENT 'æ›´æ–°äºº',
  `deleted` tinyint DEFAULT '0' COMMENT 'åˆ é™¤æ ‡è®°',
  PRIMARY KEY (`id`),
  KEY `idx_rule_type` (`rule_type`),
  KEY `idx_is_enabled` (`is_enabled`),
  KEY `idx_deleted` (`deleted`)
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='ä¾›åº”å•†æŽ¨èè§„åˆ™';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `supplier_recommend_rule`
--

LOCK TABLES `supplier_recommend_rule` WRITE;
/*!40000 ALTER TABLE `supplier_recommend_rule` DISABLE KEYS */;
INSERT INTO `supplier_recommend_rule` VALUES (1,'å“ç±»åŒ¹é…æŽ¨è','RULE-CATEGORY-001','category','{\"weight\": 40, \"match_fields\": [\"category_ids\"]}',1,1,'2026-04-05 03:21:48','system',NULL,NULL,0),(2,'åŒºåŸŸå°±è¿‘æŽ¨è','RULE-LOCATION-001','location','{\"weight\": 20, \"match_fields\": [\"province\", \"city\"]}',2,1,'2026-04-05 03:21:48','system',NULL,NULL,0),(3,'ä»·æ ¼ä¼˜åŠ¿æŽ¨è','RULE-PRICE-001','price','{\"weight\": 20, \"order_by\": \"price\", \"direction\": \"asc\"}',3,1,'2026-04-05 03:21:48','system',NULL,NULL,0),(4,'è´¨é‡è¯„åˆ†æŽ¨è','RULE-QUALITY-001','quality','{\"weight\": 20, \"order_by\": \"quality_score\", \"direction\": \"desc\"}',4,1,'2026-04-05 03:21:48','system',NULL,NULL,0);
/*!40000 ALTER TABLE `supplier_recommend_rule` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `supplier_risk`
--

DROP TABLE IF EXISTS `supplier_risk`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `supplier_risk` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'ä¸»é”®ID',
  `supplier_id` bigint NOT NULL COMMENT 'ä¾›åº”å•†ID',
  `risk_type` int NOT NULL COMMENT 'é£Žé™©ç±»åž‹ï¼š1-è´¢åŠ¡ 2-äº¤ä»˜ 3-è´¨é‡ 4-åˆè§„',
  `risk_level` int NOT NULL COMMENT 'é£Žé™©ç­‰çº§ï¼š1-é«˜ 2-ä¸­ 3-ä½Ž',
  `risk_score` int DEFAULT '50' COMMENT 'é£Žé™©åˆ†å€¼',
  `risk_source` varchar(50) DEFAULT NULL COMMENT 'é£Žé™©æ¥æºï¼šmanual-æ‰‹åŠ¨ rule-è§„åˆ™',
  `rule_id` bigint DEFAULT NULL COMMENT 'è§¦å‘è§„åˆ™ID',
  `risk_content` varchar(500) NOT NULL COMMENT 'é£Žé™©å†…å®¹',
  `handle_status` tinyint DEFAULT '0' COMMENT 'å¤„ç†çŠ¶æ€ï¼š0-æœªå¤„ç† 1-å¤„ç†ä¸­ 2-å·²å¤„ç† 3-å·²å¿½ç•¥',
  `process_type` varchar(50) DEFAULT NULL COMMENT 'å¤„ç†æ–¹å¼ï¼šmitigate-é£Žé™©ç¼“è§£ transfer-é£Žé™©è½¬ç§» avoid-é£Žé™©è§„é¿',
  `status` tinyint DEFAULT '0' COMMENT 'çŠ¶æ€ï¼š0-å¾…å¤„ç† 1-å·²å¤„ç† 2-å·²å¿½ç•¥',
  `handler_id` bigint DEFAULT NULL COMMENT 'å¤„ç†äººID',
  `handler_name` varchar(50) DEFAULT NULL COMMENT 'å¤„ç†äººå§“å',
  `handle_time` datetime DEFAULT NULL COMMENT 'å¤„ç†æ—¶é—´',
  `handle_by` varchar(50) DEFAULT NULL COMMENT 'å¤„ç†äºº',
  `handle_result` varchar(500) DEFAULT NULL COMMENT 'å¤„ç†ç»“æžœ',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT 'åˆ›å»ºæ—¶é—´',
  `create_by` varchar(50) DEFAULT NULL COMMENT 'åˆ›å»ºäºº',
  `update_time` datetime DEFAULT NULL COMMENT 'æ›´æ–°æ—¶é—´',
  `update_by` varchar(50) DEFAULT NULL COMMENT 'æ›´æ–°äºº',
  `deleted` tinyint DEFAULT '0' COMMENT 'åˆ é™¤æ ‡è®°ï¼š0-æœªåˆ é™¤ 1-å·²åˆ é™¤',
  `remark` varchar(500) DEFAULT NULL COMMENT 'å¤‡æ³¨',
  PRIMARY KEY (`id`),
  KEY `idx_supplier_id` (`supplier_id`),
  KEY `idx_risk_type` (`risk_type`),
  KEY `idx_status` (`status`),
  KEY `idx_deleted` (`deleted`)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='ä¾›åº”å•†é£Žé™©é¢„è­¦';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `supplier_risk`
--

LOCK TABLES `supplier_risk` WRITE;
/*!40000 ALTER TABLE `supplier_risk` DISABLE KEYS */;
INSERT INTO `supplier_risk` VALUES (1,1,3,2,60,NULL,NULL,'近期交付产品质量出现波动，需关注质量改进情况',2,'mitigate',0,NULL,NULL,'2026-04-05 10:53:32',NULL,NULL,'2026-04-05 10:46:59','system','2026-04-05 10:46:59','system',0,NULL),(2,2,2,1,60,NULL,NULL,'测试预警：供应商交付延迟风险',0,NULL,0,NULL,NULL,NULL,NULL,NULL,'2026-04-05 13:41:26','system','2026-04-05 13:41:26','system',0,NULL);
/*!40000 ALTER TABLE `supplier_risk` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `supplier_risk_rule`
--

DROP TABLE IF EXISTS `supplier_risk_rule`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `supplier_risk_rule` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'ä¸»é”®ID',
  `rule_name` varchar(100) NOT NULL COMMENT 'è§„åˆ™åç§°',
  `rule_code` varchar(50) DEFAULT NULL COMMENT 'è§„åˆ™ç¼–ç ',
  `risk_type` int DEFAULT NULL COMMENT 'é£Žé™©ç±»åž‹ï¼š1-è´¢åŠ¡ 2-äº¤ä»˜ 3-è´¨é‡ 4-åˆè§„',
  `risk_level` int DEFAULT NULL COMMENT 'é£Žé™©ç­‰çº§ï¼š1-é«˜ 2-ä¸­ 3-ä½Ž',
  `rule_expression` varchar(500) DEFAULT NULL COMMENT 'è§„åˆ™è¡¨è¾¾å¼',
  `threshold_value` varchar(100) DEFAULT NULL COMMENT 'é˜ˆå€¼',
  `description` varchar(500) DEFAULT NULL COMMENT 'è§„åˆ™è¯´æ˜Ž',
  `is_enabled` tinyint DEFAULT '1' COMMENT 'æ˜¯å¦å¯ç”¨ï¼š0-ç¦ç”¨ 1-å¯ç”¨',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT 'åˆ›å»ºæ—¶é—´',
  `create_by` varchar(50) DEFAULT NULL COMMENT 'åˆ›å»ºäºº',
  `update_time` datetime DEFAULT NULL COMMENT 'æ›´æ–°æ—¶é—´',
  `update_by` varchar(50) DEFAULT NULL COMMENT 'æ›´æ–°äºº',
  `deleted` tinyint DEFAULT '0' COMMENT 'åˆ é™¤æ ‡è®°ï¼š0-æœªåˆ é™¤ 1-å·²åˆ é™¤',
  PRIMARY KEY (`id`),
  KEY `idx_risk_type` (`risk_type`),
  KEY `idx_is_enabled` (`is_enabled`),
  KEY `idx_deleted` (`deleted`)
) ENGINE=InnoDB AUTO_INCREMENT=7 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='ä¾›åº”å•†é£Žé™©è§„åˆ™';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `supplier_risk_rule`
--

LOCK TABLES `supplier_risk_rule` WRITE;
/*!40000 ALTER TABLE `supplier_risk_rule` DISABLE KEYS */;
INSERT INTO `supplier_risk_rule` VALUES (1,'èµ„è´¨å³å°†åˆ°æœŸ','RISK-QUAL-001',4,2,'qualification_expiring','30','èµ„è´¨è¯ä¹¦30å¤©å†…åˆ°æœŸ',1,'2026-04-05 02:01:11','system',NULL,NULL,0),(2,'ç»©æ•ˆè¿žç»­ä¸‹æ»‘','RISK-PERF-001',3,2,'performance_decline','2','è¿žç»­2æ¬¡ç»©æ•ˆè¯„ä¼°åˆ†æ•°ä¸‹é™',1,'2026-04-05 02:01:11','system',NULL,NULL,0),(3,'äº¤ä»˜å»¶è¿ŸçŽ‡è¿‡é«˜','RISK-DELIVERY-001',2,1,'delivery_delay_rate','10','æœˆåº¦äº¤ä»˜å»¶è¿ŸçŽ‡è¶…è¿‡10%',1,'2026-04-05 02:01:11','system',NULL,NULL,0),(4,'è´¨é‡æŠ•è¯‰è¿‡å¤š','RISK-QUALITY-001',3,1,'quality_complaint_count','5','æœˆåº¦è´¨é‡æŠ•è¯‰è¶…è¿‡5æ¬¡',1,'2026-04-05 02:01:11','system',NULL,NULL,0),(5,'åˆä½œä¸­æ–­è¶…æœŸ','RISK-COOP-001',1,2,'no_cooperation_months','6','è¶…è¿‡6ä¸ªæœˆæ— åˆä½œè®°å½•',1,'2026-04-05 02:01:11','system',NULL,NULL,0),(6,'ä¾›åº”å•†ç­‰çº§ä¸‹é™','RISK-LEVEL-001',1,3,'level_down','1','ä¾›åº”å•†ç­‰çº§å‘ç”Ÿä¸‹é™',1,'2026-04-05 02:01:11','system',NULL,NULL,0);
/*!40000 ALTER TABLE `supplier_risk_rule` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `supplier_score_detail`
--

DROP TABLE IF EXISTS `supplier_score_detail`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `supplier_score_detail` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'ä¸»é”®ID',
  `supplier_id` bigint NOT NULL COMMENT 'ä¾›åº”å•†ID',
  `score_type` varchar(50) NOT NULL COMMENT 'è¯„åˆ†ç±»åž‹ï¼šquality-è´¨é‡ delivery-äº¤ä»˜ price-ä»·æ ¼ service-æœåŠ¡ technology-æŠ€æœ¯',
  `score_name` varchar(100) DEFAULT NULL COMMENT 'è¯„åˆ†é¡¹åç§°',
  `score_value` decimal(5,2) DEFAULT NULL COMMENT 'å¾—åˆ†',
  `max_score` decimal(5,2) DEFAULT NULL COMMENT 'æ»¡åˆ†',
  `weight` decimal(5,2) DEFAULT NULL COMMENT 'æƒé‡',
  `weighted_score` decimal(5,2) DEFAULT NULL COMMENT 'åŠ æƒå¾—åˆ†',
  `data_source` varchar(50) DEFAULT NULL COMMENT 'æ•°æ®æ¥æºï¼šmanual-æ‰‹åŠ¨ system-ç³»ç»Ÿ automatic-è‡ªåŠ¨',
  `period_type` tinyint DEFAULT NULL COMMENT 'å‘¨æœŸç±»åž‹ï¼š1-æœˆåº¦ 2-å­£åº¦ 3-å¹´åº¦',
  `period_value` varchar(20) DEFAULT NULL COMMENT 'å‘¨æœŸå€¼',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT 'åˆ›å»ºæ—¶é—´',
  PRIMARY KEY (`id`),
  KEY `idx_supplier_id` (`supplier_id`),
  KEY `idx_score_type` (`score_type`),
  KEY `idx_period` (`period_type`,`period_value`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='ä¾›åº”å•†è¯„åˆ†æ˜Žç»†';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `supplier_score_detail`
--

LOCK TABLES `supplier_score_detail` WRITE;
/*!40000 ALTER TABLE `supplier_score_detail` DISABLE KEYS */;
/*!40000 ALTER TABLE `supplier_score_detail` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `supplier_score_weight`
--

DROP TABLE IF EXISTS `supplier_score_weight`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `supplier_score_weight` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'ä¸»é”®ID',
  `category_id` bigint DEFAULT NULL COMMENT 'å“ç±»IDï¼ˆä¸ºç©ºè¡¨ç¤ºå…¨å±€ï¼‰',
  `dimension` varchar(50) NOT NULL COMMENT 'è¯„åˆ†ç»´åº¦',
  `dimension_name` varchar(100) NOT NULL COMMENT 'ç»´åº¦åç§°',
  `weight` decimal(5,2) NOT NULL COMMENT 'æƒé‡ï¼ˆç™¾åˆ†æ¯”ï¼‰',
  `max_score` decimal(5,2) DEFAULT '100.00' COMMENT 'æ»¡åˆ†',
  `description` varchar(500) DEFAULT NULL COMMENT 'è¯´æ˜Ž',
  `is_enabled` tinyint DEFAULT '1' COMMENT 'æ˜¯å¦å¯ç”¨',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT 'åˆ›å»ºæ—¶é—´',
  `create_by` varchar(50) DEFAULT NULL COMMENT 'åˆ›å»ºäºº',
  `update_time` datetime DEFAULT NULL COMMENT 'æ›´æ–°æ—¶é—´',
  `update_by` varchar(50) DEFAULT NULL COMMENT 'æ›´æ–°äºº',
  `deleted` tinyint DEFAULT '0' COMMENT 'åˆ é™¤æ ‡è®°',
  PRIMARY KEY (`id`),
  KEY `idx_category_id` (`category_id`),
  KEY `idx_dimension` (`dimension`),
  KEY `idx_deleted` (`deleted`)
) ENGINE=InnoDB AUTO_INCREMENT=6 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='ä¾›åº”å•†è¯„åˆ†æƒé‡é…ç½®';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `supplier_score_weight`
--

LOCK TABLES `supplier_score_weight` WRITE;
/*!40000 ALTER TABLE `supplier_score_weight` DISABLE KEYS */;
INSERT INTO `supplier_score_weight` VALUES (1,NULL,'quality','è´¨é‡ç»´åº¦',30.00,100.00,NULL,1,'2026-04-05 03:21:48','system',NULL,NULL,0),(2,NULL,'delivery','äº¤ä»˜ç»´åº¦',25.00,100.00,NULL,1,'2026-04-05 03:21:48','system',NULL,NULL,0),(3,NULL,'price','ä»·æ ¼ç»´åº¦',20.00,100.00,NULL,1,'2026-04-05 03:21:48','system',NULL,NULL,0),(4,NULL,'service','æœåŠ¡ç»´åº¦',15.00,100.00,NULL,1,'2026-04-05 03:21:48','system',NULL,NULL,0),(5,NULL,'technology','æŠ€æœ¯ç»´åº¦',10.00,100.00,NULL,1,'2026-04-05 03:21:48','system',NULL,NULL,0);
/*!40000 ALTER TABLE `supplier_score_weight` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `sys_dept`
--

DROP TABLE IF EXISTS `sys_dept`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `sys_dept` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `parent_id` bigint DEFAULT '0' COMMENT '父部门ID',
  `dept_name` varchar(100) NOT NULL COMMENT '部门名称',
  `dept_code` varchar(50) DEFAULT NULL COMMENT '部门编码',
  `leader` varchar(50) DEFAULT NULL COMMENT '负责人',
  `phone` varchar(20) DEFAULT NULL COMMENT '联系电话',
  `email` varchar(100) DEFAULT NULL COMMENT '邮箱',
  `sort` int DEFAULT '0' COMMENT '排序',
  `status` tinyint DEFAULT '1' COMMENT '状态：0-禁用，1-启用',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `create_by` varchar(50) DEFAULT NULL COMMENT '创建人',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `update_by` varchar(50) DEFAULT NULL COMMENT '更新人',
  `deleted` tinyint DEFAULT '0' COMMENT '删除标记',
  PRIMARY KEY (`id`),
  KEY `idx_parent_id` (`parent_id`)
) ENGINE=InnoDB AUTO_INCREMENT=6 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='部门表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `sys_dept`
--

LOCK TABLES `sys_dept` WRITE;
/*!40000 ALTER TABLE `sys_dept` DISABLE KEYS */;
INSERT INTO `sys_dept` VALUES (1,0,'皇家小虎','HJXH','总经理',NULL,NULL,1,1,'2026-04-08 07:02:07',NULL,'2026-04-08 07:02:07',NULL,0),(2,1,'采购部','CGB','采购经理',NULL,NULL,1,1,'2026-04-08 07:02:07',NULL,'2026-04-08 07:02:07',NULL,0),(3,1,'财务部','CWB','财务经理',NULL,NULL,2,1,'2026-04-08 07:02:07',NULL,'2026-04-08 07:02:07',NULL,0),(4,1,'质量部','ZLB','质量经理',NULL,NULL,3,1,'2026-04-08 07:02:07',NULL,'2026-04-08 07:02:07',NULL,0),(5,1,'仓储部','CCB','仓储经理',NULL,NULL,4,1,'2026-04-08 07:02:07',NULL,'2026-04-08 07:02:07',NULL,0);
/*!40000 ALTER TABLE `sys_dept` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `sys_login_log`
--

DROP TABLE IF EXISTS `sys_login_log`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `sys_login_log` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'æ—¥å¿—ID',
  `user_id` bigint DEFAULT NULL COMMENT 'ç”¨æˆ·ID',
  `username` varchar(50) DEFAULT NULL COMMENT 'ç”¨æˆ·å',
  `real_name` varchar(50) DEFAULT NULL COMMENT 'å§“å',
  `dept_id` bigint DEFAULT NULL COMMENT 'éƒ¨é—¨ID',
  `dept_name` varchar(100) DEFAULT NULL COMMENT 'éƒ¨é—¨åç§°',
  `login_type` tinyint DEFAULT NULL COMMENT 'ç™»å½•ç±»åž‹ï¼š1-ç™»å½•ï¼Œ2-ç™»å‡º',
  `ip_address` varchar(50) DEFAULT NULL COMMENT 'IPåœ°å€',
  `location` varchar(200) DEFAULT NULL COMMENT 'ç™»å½•åœ°ç‚¹',
  `browser` varchar(100) DEFAULT NULL COMMENT 'æµè§ˆå™¨',
  `os` varchar(100) DEFAULT NULL COMMENT 'æ“ä½œç³»ç»Ÿ',
  `device_type` varchar(20) DEFAULT NULL COMMENT 'è®¾å¤‡ç±»åž‹ï¼špc/mobile',
  `device_info` varchar(200) DEFAULT NULL COMMENT 'è®¾å¤‡ä¿¡æ¯',
  `status` tinyint DEFAULT NULL COMMENT 'ç™»å½•çŠ¶æ€ï¼š0-å¤±è´¥ï¼Œ1-æˆåŠŸ',
  `status_text` varchar(20) DEFAULT NULL COMMENT 'çŠ¶æ€æ–‡æœ¬',
  `msg` varchar(200) DEFAULT NULL COMMENT 'æç¤ºæ¶ˆæ¯',
  `login_time` datetime DEFAULT NULL COMMENT 'ç™»å½•æ—¶é—´',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT 'åˆ›å»ºæ—¶é—´',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_login_time` (`login_time`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='ç™»å½•æ—¥å¿—è¡¨';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `sys_login_log`
--

LOCK TABLES `sys_login_log` WRITE;
/*!40000 ALTER TABLE `sys_login_log` DISABLE KEYS */;
/*!40000 ALTER TABLE `sys_login_log` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `sys_oper_log`
--

DROP TABLE IF EXISTS `sys_oper_log`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `sys_oper_log` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'æ—¥å¿—ID',
  `module` varchar(50) DEFAULT NULL COMMENT 'æ“ä½œæ¨¡å—',
  `module_text` varchar(100) DEFAULT NULL COMMENT 'æ¨¡å—åç§°',
  `operation_type` varchar(20) DEFAULT NULL COMMENT 'æ“ä½œç±»åž‹ï¼šadd/update/delete/query/export/import/login/logout',
  `operation_type_text` varchar(50) DEFAULT NULL COMMENT 'æ“ä½œç±»åž‹åç§°',
  `title` varchar(200) DEFAULT NULL COMMENT 'æ“ä½œæ ‡é¢˜',
  `business_type` varchar(50) DEFAULT NULL COMMENT 'ä¸šåŠ¡ç±»åž‹',
  `method` varchar(200) DEFAULT NULL COMMENT 'æ–¹æ³•åç§°',
  `request_method` varchar(10) DEFAULT NULL COMMENT 'è¯·æ±‚æ–¹å¼',
  `request_url` varchar(500) DEFAULT NULL COMMENT 'è¯·æ±‚URL',
  `request_params` text COMMENT 'è¯·æ±‚å‚æ•°',
  `response_result` text COMMENT 'å“åº”ç»“æžœ',
  `operator_id` bigint DEFAULT NULL COMMENT 'æ“ä½œäººID',
  `operator_name` varchar(50) DEFAULT NULL COMMENT 'æ“ä½œäººå§“å',
  `operator_username` varchar(50) DEFAULT NULL COMMENT 'æ“ä½œäººè´¦å·',
  `dept_id` bigint DEFAULT NULL COMMENT 'éƒ¨é—¨ID',
  `dept_name` varchar(100) DEFAULT NULL COMMENT 'éƒ¨é—¨åç§°',
  `ip_address` varchar(50) DEFAULT NULL COMMENT 'IPåœ°å€',
  `location` varchar(200) DEFAULT NULL COMMENT 'æ“ä½œåœ°ç‚¹',
  `browser` varchar(100) DEFAULT NULL COMMENT 'æµè§ˆå™¨',
  `os` varchar(100) DEFAULT NULL COMMENT 'æ“ä½œç³»ç»Ÿ',
  `status` tinyint DEFAULT '1' COMMENT 'æ“ä½œçŠ¶æ€ï¼š0-å¤±è´¥ï¼Œ1-æˆåŠŸ',
  `status_text` varchar(20) DEFAULT NULL COMMENT 'çŠ¶æ€æ–‡æœ¬',
  `error_msg` text COMMENT 'é”™è¯¯ä¿¡æ¯',
  `duration` bigint DEFAULT NULL COMMENT 'è€—æ—¶(æ¯«ç§’)',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT 'æ“ä½œæ—¶é—´',
  PRIMARY KEY (`id`),
  KEY `idx_module` (`module`),
  KEY `idx_operator_id` (`operator_id`),
  KEY `idx_create_time` (`create_time`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB AUTO_INCREMENT=600 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='æ“ä½œæ—¥å¿—è¡¨';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `sys_oper_log`
--

LOCK TABLES `sys_oper_log` WRITE;
/*!40000 ALTER TABLE `sys_oper_log` DISABLE KEYS */;
INSERT INTO `sys_oper_log` VALUES (513,'permission','权限管理','query','查询','权限管理查询',NULL,'SysPermissionController.tree','GET','/api/system/permission/tree',NULL,NULL,1,'admin','admin',NULL,NULL,'0:0:0:0:0:0:0:1','未知','未知','未知',1,'成功',NULL,8,'2026-04-08 21:25:33'),(514,'permission','权限管理','query','查询','权限管理查询',NULL,'SysPermissionController.tree','GET','/api/system/permission/tree',NULL,NULL,1,'admin','admin',NULL,NULL,'0:0:0:0:0:0:0:1','未知','未知','未知',1,'成功',NULL,7,'2026-04-08 21:25:50'),(515,'supplier','供应商管理','query','查询','供应商管理查询',NULL,'SupplierRiskController.overview','GET','/api/supplier/risk/overview',NULL,NULL,1,'admin','admin',NULL,NULL,'0:0:0:0:0:0:0:1','未知','未知','未知',1,'成功',NULL,7,'2026-04-08 21:26:11'),(516,'permission','权限管理','query','查询','权限管理查询',NULL,'SysPermissionController.tree','GET','/api/system/permission/tree',NULL,NULL,1,'admin','admin',NULL,NULL,'0:0:0:0:0:0:0:1','未知','未知','未知',1,'成功',NULL,10,'2026-04-08 21:30:08'),(517,'permission','权限管理','query','查询','权限管理查询',NULL,'SysPermissionController.tree','GET','/api/system/permission/tree',NULL,NULL,1,'admin','admin',NULL,NULL,'0:0:0:0:0:0:0:1','未知','未知','未知',1,'成功',NULL,6,'2026-04-08 21:30:15'),(518,'system','系统设置','query','查询','系统设置查询',NULL,'AnalysisController.supplierRanking','GET','/api/analysis/supplier/ranking','{\"limit\":5}',NULL,1,'admin','admin',NULL,NULL,'0:0:0:0:0:0:0:1','未知','未知','未知',1,'成功',NULL,1,'2026-04-08 21:30:19'),(519,'system','系统设置','query','查询','系统设置查询',NULL,'AnalysisController.purchaseTrend','GET','/api/analysis/purchase/trend','{\"months\":12}',NULL,1,'admin','admin',NULL,NULL,'0:0:0:0:0:0:0:1','未知','未知','未知',1,'成功',NULL,2,'2026-04-08 21:30:19'),(520,'system','系统设置','query','查询','系统设置查询',NULL,'AnalysisController.supplierByLevel','GET','/api/analysis/supplier/level',NULL,NULL,1,'admin','admin',NULL,NULL,'0:0:0:0:0:0:0:1','未知','未知','未知',1,'成功',NULL,1,'2026-04-08 21:30:19'),(521,'system','系统设置','query','查询','系统设置查询',NULL,'AnalysisController.todoList','GET','/api/analysis/todo',NULL,NULL,1,'admin','admin',NULL,NULL,'0:0:0:0:0:0:0:1','未知','未知','未知',1,'成功',NULL,4,'2026-04-08 21:30:19'),(522,'system','系统设置','query','查询','系统设置查询',NULL,'AnalysisController.overview','GET','/api/analysis/overview',NULL,NULL,1,'admin','admin',NULL,NULL,'0:0:0:0:0:0:0:1','未知','未知','未知',1,'成功',NULL,7,'2026-04-08 21:30:19'),(523,'system','系统设置','query','查询','系统设置查询',NULL,'AnalysisController.purchaseTrend','GET','/api/analysis/purchase/trend','{\"months\":12}',NULL,1,'admin','admin',NULL,NULL,'0:0:0:0:0:0:0:1','未知','未知','未知',1,'成功',NULL,1,'2026-04-08 21:30:31'),(524,'system','系统设置','query','查询','系统设置查询',NULL,'AnalysisController.supplierRanking','GET','/api/analysis/supplier/ranking','{\"limit\":5}',NULL,1,'admin','admin',NULL,NULL,'0:0:0:0:0:0:0:1','未知','未知','未知',1,'成功',NULL,2,'2026-04-08 21:30:31'),(525,'system','系统设置','query','查询','系统设置查询',NULL,'AnalysisController.supplierByLevel','GET','/api/analysis/supplier/level',NULL,NULL,1,'admin','admin',NULL,NULL,'0:0:0:0:0:0:0:1','未知','未知','未知',1,'成功',NULL,1,'2026-04-08 21:30:31'),(526,'system','系统设置','query','查询','系统设置查询',NULL,'AnalysisController.todoList','GET','/api/analysis/todo',NULL,NULL,1,'admin','admin',NULL,NULL,'0:0:0:0:0:0:0:1','未知','未知','未知',1,'成功',NULL,3,'2026-04-08 21:30:31'),(527,'system','系统设置','query','查询','系统设置查询',NULL,'AnalysisController.overview','GET','/api/analysis/overview',NULL,NULL,1,'admin','admin',NULL,NULL,'0:0:0:0:0:0:0:1','未知','未知','未知',1,'成功',NULL,5,'2026-04-08 21:30:31'),(528,'permission','权限管理','query','查询','权限管理查询',NULL,'SysPermissionController.tree','GET','/api/system/permission/tree',NULL,NULL,1,'admin','admin',NULL,NULL,'0:0:0:0:0:0:0:1','未知','未知','未知',1,'成功',NULL,5,'2026-04-08 21:30:51'),(529,'permission','权限管理','query','查询','权限管理查询',NULL,'SysPermissionController.tree','GET','/api/system/permission/tree',NULL,NULL,1,'admin','admin',NULL,NULL,'0:0:0:0:0:0:0:1','未知','未知','未知',1,'成功',NULL,6,'2026-04-08 21:41:01'),(530,'system','系统设置','query','查询','系统设置查询',NULL,'AnalysisController.supplierRanking','GET','/api/analysis/supplier/ranking','{\"limit\":5}',NULL,1,'admin','admin',NULL,NULL,'0:0:0:0:0:0:0:1','未知','未知','未知',1,'成功',NULL,1,'2026-04-08 21:41:04'),(531,'system','系统设置','query','查询','系统设置查询',NULL,'AnalysisController.purchaseTrend','GET','/api/analysis/purchase/trend','{\"months\":12}',NULL,1,'admin','admin',NULL,NULL,'0:0:0:0:0:0:0:1','未知','未知','未知',1,'成功',NULL,1,'2026-04-08 21:41:04'),(532,'system','系统设置','query','查询','系统设置查询',NULL,'AnalysisController.supplierByLevel','GET','/api/analysis/supplier/level',NULL,NULL,1,'admin','admin',NULL,NULL,'0:0:0:0:0:0:0:1','未知','未知','未知',1,'成功',NULL,1,'2026-04-08 21:41:04'),(533,'system','系统设置','query','查询','系统设置查询',NULL,'AnalysisController.todoList','GET','/api/analysis/todo',NULL,NULL,1,'admin','admin',NULL,NULL,'0:0:0:0:0:0:0:1','未知','未知','未知',1,'成功',NULL,3,'2026-04-08 21:41:04'),(534,'system','系统设置','query','查询','系统设置查询',NULL,'AnalysisController.overview','GET','/api/analysis/overview',NULL,NULL,1,'admin','admin',NULL,NULL,'0:0:0:0:0:0:0:1','未知','未知','未知',1,'成功',NULL,6,'2026-04-08 21:41:04'),(535,'user','用户管理','query','查询','用户管理查询',NULL,'SysUserController.changeStatus','PUT','/api/system/user/changeStatus','{\"user\":{\"id\":2,\"createTime\":null,\"createBy\":null,\"updateTime\":null,\"updateBy\":null,\"deleted\":null,\"remark\":null,\"username\":null,\"password\":null,\"realName\":null,\"phone\":null,\"email\":null,\"gender\":null,\"avatar\":null,\"userType\":null,\"supplierId\":null,\"status\":0,\"deptId\":null,\"position\":null}}',NULL,1,'admin','admin',NULL,NULL,'0:0:0:0:0:0:0:1','未知','未知','未知',1,'成功',NULL,20,'2026-04-08 21:41:21'),(536,'user','用户管理','query','查询','用户管理查询',NULL,'SysUserController.changeStatus','PUT','/api/system/user/changeStatus','{\"user\":{\"id\":2,\"createTime\":null,\"createBy\":null,\"updateTime\":null,\"updateBy\":null,\"deleted\":null,\"remark\":null,\"username\":null,\"password\":null,\"realName\":null,\"phone\":null,\"email\":null,\"gender\":null,\"avatar\":null,\"userType\":null,\"supplierId\":null,\"status\":1,\"deptId\":null,\"position\":null}}',NULL,1,'admin','admin',NULL,NULL,'0:0:0:0:0:0:0:1','未知','未知','未知',1,'成功',NULL,21,'2026-04-08 21:41:22'),(537,'permission','权限管理','query','查询','权限管理查询',NULL,'SysPermissionController.tree','GET','/api/system/permission/tree',NULL,NULL,1,'admin','admin',NULL,NULL,'0:0:0:0:0:0:0:1','未知','未知','未知',1,'成功',NULL,7,'2026-04-08 21:41:28'),(538,'supplier','供应商管理','query','查询','供应商管理查询',NULL,'SupplierCategoryController.tree','GET','/api/supplier/category/tree',NULL,NULL,1,'admin','admin',NULL,NULL,'0:0:0:0:0:0:0:1','未知','未知','未知',1,'成功',NULL,3,'2026-04-08 21:41:47'),(539,'supplier','供应商管理','query','查询','供应商管理查询',NULL,'SupplierCategoryController.tree','GET','/api/supplier/category/tree',NULL,NULL,1,'admin','admin',NULL,NULL,'0:0:0:0:0:0:0:1','未知','未知','未知',1,'成功',NULL,3,'2026-04-08 21:41:51'),(540,'supplier','供应商管理','query','查询','供应商管理查询',NULL,'SupplierRiskController.overview','GET','/api/supplier/risk/overview',NULL,NULL,1,'admin','admin',NULL,NULL,'0:0:0:0:0:0:0:1','未知','未知','未知',1,'成功',NULL,12,'2026-04-08 21:42:04'),(541,'permission','权限管理','query','查询','权限管理查询',NULL,'SysPermissionController.tree','GET','/api/system/permission/tree',NULL,NULL,1,'admin','admin',NULL,NULL,'0:0:0:0:0:0:0:1','未知','未知','未知',1,'成功',NULL,5,'2026-04-08 21:45:42'),(542,'system','系统设置','query','查询','系统设置查询',NULL,'AnalysisController.supplierByLevel','GET','/api/analysis/supplier/level',NULL,NULL,1,'admin','admin',NULL,NULL,'0:0:0:0:0:0:0:1','未知','未知','未知',1,'成功',NULL,1,'2026-04-08 21:47:20'),(543,'system','系统设置','query','查询','系统设置查询',NULL,'AnalysisController.supplierRanking','GET','/api/analysis/supplier/ranking','{\"limit\":5}',NULL,1,'admin','admin',NULL,NULL,'0:0:0:0:0:0:0:1','未知','未知','未知',1,'成功',NULL,2,'2026-04-08 21:47:20'),(544,'system','系统设置','query','查询','系统设置查询',NULL,'AnalysisController.purchaseTrend','GET','/api/analysis/purchase/trend','{\"months\":12}',NULL,1,'admin','admin',NULL,NULL,'0:0:0:0:0:0:0:1','未知','未知','未知',1,'成功',NULL,2,'2026-04-08 21:47:20'),(545,'system','系统设置','query','查询','系统设置查询',NULL,'AnalysisController.todoList','GET','/api/analysis/todo',NULL,NULL,1,'admin','admin',NULL,NULL,'0:0:0:0:0:0:0:1','未知','未知','未知',1,'成功',NULL,3,'2026-04-08 21:47:20'),(546,'system','系统设置','query','查询','系统设置查询',NULL,'AnalysisController.overview','GET','/api/analysis/overview',NULL,NULL,1,'admin','admin',NULL,NULL,'0:0:0:0:0:0:0:1','未知','未知','未知',1,'成功',NULL,5,'2026-04-08 21:47:20'),(547,'permission','权限管理','query','查询','权限管理查询',NULL,'SysPermissionController.tree','GET','/api/system/permission/tree',NULL,NULL,1,'admin','admin',NULL,NULL,'0:0:0:0:0:0:0:1','未知','未知','未知',1,'成功',NULL,6,'2026-04-08 21:52:34'),(548,'permission','权限管理','query','查询','权限管理查询',NULL,'SysPermissionController.tree','GET','/api/system/permission/tree',NULL,NULL,1,'admin','admin',NULL,NULL,'0:0:0:0:0:0:0:1','未知','未知','未知',1,'成功',NULL,7,'2026-04-08 21:58:43'),(549,'permission','权限管理','query','查询','权限管理查询',NULL,'SysPermissionController.tree','GET','/api/system/permission/tree',NULL,NULL,1,'admin','admin',NULL,NULL,'0:0:0:0:0:0:0:1','未知','未知','未知',1,'成功',NULL,7,'2026-04-08 21:58:46'),(550,'supplier','供应商管理','query','查询','供应商管理查询',NULL,'SupplierCategoryController.tree','GET','/api/supplier/category/tree',NULL,NULL,1,'admin','admin',NULL,NULL,'0:0:0:0:0:0:0:1','未知','未知','未知',1,'成功',NULL,3,'2026-04-08 21:58:50'),(551,'supplier','供应商管理','query','查询','供应商管理查询',NULL,'SupplierCategoryController.tree','GET','/api/supplier/category/tree',NULL,NULL,1,'admin','admin',NULL,NULL,'0:0:0:0:0:0:0:1','未知','未知','未知',1,'成功',NULL,3,'2026-04-08 21:58:54'),(552,'system','系统设置','query','查询','系统设置查询',NULL,'AnalysisController.supplierByLevel','GET','/api/analysis/supplier/level',NULL,NULL,1,'admin','admin',NULL,NULL,'0:0:0:0:0:0:0:1','未知','未知','未知',1,'成功',NULL,2,'2026-04-08 21:59:19'),(553,'system','系统设置','query','查询','系统设置查询',NULL,'AnalysisController.supplierRanking','GET','/api/analysis/supplier/ranking','{\"limit\":5}',NULL,1,'admin','admin',NULL,NULL,'0:0:0:0:0:0:0:1','未知','未知','未知',1,'成功',NULL,2,'2026-04-08 21:59:19'),(554,'system','系统设置','query','查询','系统设置查询',NULL,'AnalysisController.purchaseTrend','GET','/api/analysis/purchase/trend','{\"months\":12}',NULL,1,'admin','admin',NULL,NULL,'0:0:0:0:0:0:0:1','未知','未知','未知',1,'成功',NULL,1,'2026-04-08 21:59:19'),(555,'system','系统设置','query','查询','系统设置查询',NULL,'AnalysisController.todoList','GET','/api/analysis/todo',NULL,NULL,1,'admin','admin',NULL,NULL,'0:0:0:0:0:0:0:1','未知','未知','未知',1,'成功',NULL,3,'2026-04-08 21:59:19'),(556,'system','系统设置','query','查询','系统设置查询',NULL,'AnalysisController.overview','GET','/api/analysis/overview',NULL,NULL,1,'admin','admin',NULL,NULL,'0:0:0:0:0:0:0:1','未知','未知','未知',1,'成功',NULL,7,'2026-04-08 21:59:19'),(557,'supplier','供应商管理','query','查询','供应商管理查询',NULL,'SupplierCategoryController.tree','GET','/api/supplier/category/tree',NULL,NULL,1,'admin','admin',NULL,NULL,'0:0:0:0:0:0:0:1','未知','未知','未知',1,'成功',NULL,2,'2026-04-08 21:59:23'),(558,'supplier','供应商管理','query','查询','供应商管理查询',NULL,'SupplierCategoryController.tree','GET','/api/supplier/category/tree',NULL,NULL,1,'admin','admin',NULL,NULL,'0:0:0:0:0:0:0:1','未知','未知','未知',1,'成功',NULL,3,'2026-04-08 21:59:45'),(559,'permission','权限管理','query','查询','权限管理查询',NULL,'SysPermissionController.tree','GET','/api/system/permission/tree',NULL,NULL,1,'admin','admin',NULL,NULL,'0:0:0:0:0:0:0:1','未知','未知','未知',1,'成功',NULL,6,'2026-04-08 22:08:00'),(560,'permission','权限管理','query','查询','权限管理查询',NULL,'SysPermissionController.tree','GET','/api/system/permission/tree',NULL,NULL,1,'admin','admin',NULL,NULL,'0:0:0:0:0:0:0:1','未知','未知','未知',1,'成功',NULL,6,'2026-04-08 22:08:19'),(561,'permission','权限管理','query','查询','权限管理查询',NULL,'SysPermissionController.tree','GET','/api/system/permission/tree',NULL,NULL,1,'admin','admin',NULL,NULL,'0:0:0:0:0:0:0:1','未知','未知','未知',1,'成功',NULL,9,'2026-04-08 22:08:22'),(562,'permission','权限管理','query','查询','权限管理查询',NULL,'SysPermissionController.tree','GET','/api/system/permission/tree',NULL,NULL,1,'admin','admin',NULL,NULL,'0:0:0:0:0:0:0:1','未知','未知','未知',1,'成功',NULL,8,'2026-04-08 22:08:23'),(563,'permission','权限管理','query','查询','权限管理查询',NULL,'SysPermissionController.tree','GET','/api/system/permission/tree',NULL,NULL,1,'admin','admin',NULL,NULL,'0:0:0:0:0:0:0:1','未知','未知','未知',1,'成功',NULL,6,'2026-04-08 22:10:20'),(564,'permission','权限管理','query','查询','权限管理查询',NULL,'SysPermissionController.tree','GET','/api/system/permission/tree',NULL,NULL,1,'admin','admin',NULL,NULL,'0:0:0:0:0:0:0:1','未知','未知','未知',1,'成功',NULL,7,'2026-04-08 22:10:22'),(565,'permission','权限管理','query','查询','权限管理查询',NULL,'SysPermissionController.tree','GET','/api/system/permission/tree',NULL,NULL,1,'admin','admin',NULL,NULL,'0:0:0:0:0:0:0:1','未知','未知','未知',1,'成功',NULL,13,'2026-04-08 22:14:29'),(566,'permission','权限管理','query','查询','权限管理查询',NULL,'SysPermissionController.tree','GET','/api/system/permission/tree',NULL,NULL,1,'admin','admin',NULL,NULL,'0:0:0:0:0:0:0:1','未知','未知','未知',1,'成功',NULL,18,'2026-04-08 22:14:31'),(567,'supplier','供应商管理','query','查询','供应商管理查询',NULL,'SupplierRiskController.overview','GET','/api/supplier/risk/overview',NULL,NULL,1,'admin','admin',NULL,NULL,'0:0:0:0:0:0:0:1','未知','未知','未知',1,'成功',NULL,16,'2026-04-08 22:15:03'),(568,'supplier','供应商管理','query','查询','供应商管理查询',NULL,'SupplierCategoryController.tree','GET','/api/supplier/category/tree',NULL,NULL,1,'admin','admin',NULL,NULL,'0:0:0:0:0:0:0:1','未知','未知','未知',1,'成功',NULL,8,'2026-04-08 22:15:22'),(569,'supplier','供应商管理','query','查询','供应商管理查询',NULL,'SupplierCategoryController.tree','GET','/api/supplier/category/tree',NULL,NULL,1,'admin','admin',NULL,NULL,'0:0:0:0:0:0:0:1','未知','未知','未知',1,'成功',NULL,7,'2026-04-08 22:16:55'),(570,'permission','权限管理','query','查询','权限管理查询',NULL,'SysPermissionController.tree','GET','/api/system/permission/tree',NULL,NULL,1,'admin','admin',NULL,NULL,'0:0:0:0:0:0:0:1','未知','未知','未知',1,'成功',NULL,14,'2026-04-08 22:21:17'),(571,'permission','权限管理','query','查询','权限管理查询',NULL,'SysPermissionController.tree','GET','/api/system/permission/tree',NULL,NULL,1,'admin','admin',NULL,NULL,'0:0:0:0:0:0:0:1','未知','未知','未知',1,'成功',NULL,28,'2026-04-08 22:21:49'),(572,'permission','权限管理','query','查询','权限管理查询',NULL,'SysPermissionController.tree','GET','/api/system/permission/tree',NULL,NULL,1,'admin','admin',NULL,NULL,'0:0:0:0:0:0:0:1','未知','未知','未知',1,'成功',NULL,29,'2026-04-08 22:21:51'),(573,'permission','权限管理','query','查询','权限管理查询',NULL,'SysPermissionController.tree','GET','/api/system/permission/tree',NULL,NULL,1,'admin','admin',NULL,NULL,'0:0:0:0:0:0:0:1','未知','未知','未知',1,'成功',NULL,28,'2026-04-08 22:22:19'),(574,'permission','权限管理','query','查询','权限管理查询',NULL,'SysPermissionController.tree','GET','/api/system/permission/tree',NULL,NULL,1,'admin','admin',NULL,NULL,'0:0:0:0:0:0:0:1','未知','未知','未知',1,'成功',NULL,19,'2026-04-08 22:22:21'),(575,'permission','权限管理','query','查询','权限管理查询',NULL,'SysPermissionController.tree','GET','/api/system/permission/tree',NULL,NULL,1,'admin','admin',NULL,NULL,'0:0:0:0:0:0:0:1','未知','未知','未知',1,'成功',NULL,20,'2026-04-08 22:22:24'),(576,'permission','权限管理','query','查询','权限管理查询',NULL,'SysPermissionController.tree','GET','/api/system/permission/tree',NULL,NULL,1,'admin','admin',NULL,NULL,'0:0:0:0:0:0:0:1','未知','未知','未知',1,'成功',NULL,20,'2026-04-08 22:28:54'),(577,'permission','权限管理','query','查询','权限管理查询',NULL,'SysPermissionController.tree','GET','/api/system/permission/tree',NULL,NULL,1,'admin','admin',NULL,NULL,'0:0:0:0:0:0:0:1','未知','未知','未知',1,'成功',NULL,17,'2026-04-08 22:29:05'),(578,'supplier','供应商管理','query','查询','供应商管理查询',NULL,'SupplierCategoryController.tree','GET','/api/supplier/category/tree',NULL,NULL,1,'admin','admin',NULL,NULL,'0:0:0:0:0:0:0:1','未知','未知','未知',1,'成功',NULL,10,'2026-04-08 22:29:46'),(579,'supplier','供应商管理','query','查询','供应商管理查询',NULL,'SupplierCategoryController.tree','GET','/api/supplier/category/tree',NULL,NULL,1,'admin','admin',NULL,NULL,'0:0:0:0:0:0:0:1','未知','未知','未知',1,'成功',NULL,9,'2026-04-08 22:29:54'),(580,'supplier','供应商管理','query','查询','供应商管理查询',NULL,'SupplierRiskController.overview','GET','/api/supplier/risk/overview',NULL,NULL,1,'admin','admin',NULL,NULL,'0:0:0:0:0:0:0:1','未知','未知','未知',1,'成功',NULL,24,'2026-04-08 22:30:14'),(581,'supplier','供应商管理','query','查询','供应商管理查询',NULL,'SupplierCategoryController.tree','GET','/api/supplier/category/tree',NULL,NULL,1,'admin','admin',NULL,NULL,'0:0:0:0:0:0:0:1','未知','未知','未知',1,'成功',NULL,6,'2026-04-08 22:39:19'),(582,'permission','权限管理','query','查询','权限管理查询',NULL,'SysPermissionController.tree','GET','/api/system/permission/tree',NULL,NULL,1,'admin','admin',NULL,NULL,'0:0:0:0:0:0:0:1','未知','未知','未知',1,'成功',NULL,15,'2026-04-08 22:54:30'),(583,'permission','权限管理','query','查询','权限管理查询',NULL,'SysPermissionController.tree','GET','/api/system/permission/tree',NULL,NULL,1,'admin','admin',NULL,NULL,'0:0:0:0:0:0:0:1','未知','未知','未知',1,'成功',NULL,14,'2026-04-08 22:54:37'),(584,'supplier','供应商管理','query','查询','供应商管理查询',NULL,'SupplierCategoryController.tree','GET','/api/supplier/category/tree',NULL,NULL,1,'admin','admin',NULL,NULL,'0:0:0:0:0:0:0:1','未知','未知','未知',1,'成功',NULL,5,'2026-04-08 22:55:03'),(585,'supplier','供应商管理','query','查询','供应商管理查询',NULL,'SupplierCategoryController.tree','GET','/api/supplier/category/tree',NULL,NULL,1,'admin','admin',NULL,NULL,'0:0:0:0:0:0:0:1','未知','未知','未知',1,'成功',NULL,8,'2026-04-08 22:55:10'),(586,'supplier','供应商管理','query','查询','供应商管理查询',NULL,'SupplierRiskController.overview','GET','/api/supplier/risk/overview',NULL,NULL,1,'admin','admin',NULL,NULL,'0:0:0:0:0:0:0:1','未知','未知','未知',1,'成功',NULL,18,'2026-04-08 22:55:47'),(587,'supplier','供应商管理','query','查询','供应商管理查询',NULL,'SupplierRiskController.overview','GET','/api/supplier/risk/overview',NULL,NULL,1,'admin','admin',NULL,NULL,'0:0:0:0:0:0:0:1','未知','未知','未知',1,'成功',NULL,13,'2026-04-08 22:55:52'),(588,'supplier','供应商管理','query','查询','供应商管理查询',NULL,'SupplierCategoryController.tree','GET','/api/supplier/category/tree',NULL,NULL,1,'admin','admin',NULL,NULL,'0:0:0:0:0:0:0:1','未知','未知','未知',1,'成功',NULL,11,'2026-04-08 23:02:57'),(589,'permission','权限管理','query','查询','权限管理查询',NULL,'SysPermissionController.tree','GET','/api/system/permission/tree',NULL,NULL,1,'admin','admin',NULL,NULL,'0:0:0:0:0:0:0:1','未知','未知','未知',1,'成功',NULL,27,'2026-04-08 23:40:23'),(590,'permission','权限管理','query','查询','权限管理查询',NULL,'SysPermissionController.tree','GET','/api/system/permission/tree',NULL,NULL,1,'admin','admin',NULL,NULL,'0:0:0:0:0:0:0:1','未知','未知','未知',1,'成功',NULL,17,'2026-04-08 23:41:11'),(591,'auth','认证登录','logout','登出','认证登录登出',NULL,'AuthController.logout','POST','/api/auth/logout',NULL,NULL,1,'admin','admin',NULL,NULL,'0:0:0:0:0:0:0:1','未知','未知','未知',1,'成功',NULL,6,'2026-04-08 23:41:56'),(592,'auth','认证登录','login','登录','认证登录登录',NULL,'AuthController.login','POST','/api/auth/login','{\"dto\":{\"username\":\"admin\",\"password\":\"123456\",\"captcha\":null,\"captchaKey\":null}}',NULL,1,'anonymousUser','anonymousUser',NULL,NULL,'0:0:0:0:0:0:0:1','未知','未知','未知',1,'成功',NULL,216,'2026-04-08 23:42:05'),(593,'auth','认证登录','query','查询','认证登录查询',NULL,'AuthController.info','GET','/api/auth/info',NULL,NULL,1,'admin','admin',NULL,NULL,'0:0:0:0:0:0:0:1','未知','未知','未知',1,'成功',NULL,23,'2026-04-08 23:42:05'),(594,'system','系统设置','query','查询','系统设置查询',NULL,'AnalysisController.supplierByLevel','GET','/api/analysis/supplier/level',NULL,NULL,1,'admin','admin',NULL,NULL,'0:0:0:0:0:0:0:1','未知','未知','未知',1,'成功',NULL,11,'2026-04-08 23:42:06'),(595,'system','系统设置','query','查询','系统设置查询',NULL,'AnalysisController.purchaseTrend','GET','/api/analysis/purchase/trend','{\"months\":12}',NULL,1,'admin','admin',NULL,NULL,'0:0:0:0:0:0:0:1','未知','未知','未知',1,'成功',NULL,5,'2026-04-08 23:42:06'),(596,'system','系统设置','query','查询','系统设置查询',NULL,'AnalysisController.supplierRanking','GET','/api/analysis/supplier/ranking','{\"limit\":5}',NULL,1,'admin','admin',NULL,NULL,'0:0:0:0:0:0:0:1','未知','未知','未知',1,'成功',NULL,8,'2026-04-08 23:42:06'),(597,'system','系统设置','query','查询','系统设置查询',NULL,'AnalysisController.overview','GET','/api/analysis/overview',NULL,NULL,1,'admin','admin',NULL,NULL,'0:0:0:0:0:0:0:1','未知','未知','未知',1,'成功',NULL,29,'2026-04-08 23:42:06'),(598,'system','系统设置','query','查询','系统设置查询',NULL,'AnalysisController.todoList','GET','/api/analysis/todo',NULL,NULL,1,'admin','admin',NULL,NULL,'0:0:0:0:0:0:0:1','未知','未知','未知',1,'成功',NULL,15,'2026-04-08 23:42:06'),(599,'permission','权限管理','query','查询','权限管理查询',NULL,'SysPermissionController.tree','GET','/api/system/permission/tree',NULL,NULL,1,'admin','admin',NULL,NULL,'0:0:0:0:0:0:0:1','未知','未知','未知',1,'成功',NULL,16,'2026-04-08 23:42:10');
/*!40000 ALTER TABLE `sys_oper_log` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `sys_permission`
--

DROP TABLE IF EXISTS `sys_permission`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `sys_permission` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `permission_name` varchar(50) NOT NULL COMMENT '权限名称',
  `permission_code` varchar(100) NOT NULL COMMENT '权限编码',
  `permission_type` tinyint NOT NULL COMMENT '权限类型：1-菜单，2-按钮，3-接口',
  `parent_id` bigint DEFAULT '0' COMMENT '父级ID',
  `path` varchar(200) DEFAULT NULL COMMENT '菜单路径',
  `component` varchar(200) DEFAULT NULL COMMENT '组件路径',
  `icon` varchar(50) DEFAULT NULL COMMENT '图标',
  `sort` int DEFAULT '0' COMMENT '排序',
  `status` tinyint DEFAULT '1' COMMENT '状态：0-禁用，1-启用',
  `visible` tinyint DEFAULT '1' COMMENT '是否可见：0-隐藏，1-显示',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `create_by` varchar(50) DEFAULT NULL COMMENT '创建人',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `update_by` varchar(50) DEFAULT NULL COMMENT '更新人',
  `deleted` tinyint DEFAULT '0' COMMENT '删除标记：0-未删除，1-已删除',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`id`),
  KEY `idx_parent_id` (`parent_id`)
) ENGINE=InnoDB AUTO_INCREMENT=95 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='权限表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `sys_permission`
--

LOCK TABLES `sys_permission` WRITE;
/*!40000 ALTER TABLE `sys_permission` DISABLE KEYS */;
INSERT INTO `sys_permission` VALUES (1,'系统管理','system',1,0,'/system','Layout','setting',1,1,1,'2026-04-03 09:47:17',NULL,'2026-04-06 14:20:29','system',0,NULL),(2,'供应商管理','supplier',1,0,'/supplier','Layout','peoples',2,1,1,'2026-04-03 09:47:17',NULL,'2026-04-03 09:47:17',NULL,0,NULL),(3,'采购管理','purchase',1,0,'/purchase','Layout','shopping',3,1,1,'2026-04-03 09:47:17',NULL,'2026-04-03 09:47:17',NULL,0,NULL),(4,'质量管理','quality',1,0,'/quality','Layout','quality',4,1,1,'2026-04-03 09:47:17',NULL,'2026-04-03 09:47:17',NULL,0,NULL),(5,'财务管理','finance',1,0,'/finance','Layout','money',5,1,1,'2026-04-03 09:47:17',NULL,'2026-04-03 09:47:17',NULL,0,NULL),(6,'数据分析','analysis',1,0,'/analysis','Layout','chart',6,1,1,'2026-04-03 09:47:17',NULL,'2026-04-03 09:47:17',NULL,0,NULL),(7,'用户管理','system:user',1,1,'/system/user','system/user/index','user',1,1,1,'2026-04-03 09:47:17',NULL,'2026-04-03 09:47:17',NULL,0,NULL),(8,'角色管理','system:role',1,1,'/system/role','system/role/index','role',2,1,1,'2026-04-03 09:47:17',NULL,'2026-04-03 09:47:17',NULL,0,NULL),(9,'权限管理','system:permission',1,1,'/system/permission','system/permission/index','permission',3,1,1,'2026-04-03 09:47:17',NULL,'2026-04-03 09:47:17',NULL,0,NULL),(10,'品类管理','supplier:category',1,2,'/supplier/category','supplier/category/index','tree',1,1,1,'2026-04-03 09:47:17',NULL,'2026-04-03 09:47:17',NULL,0,NULL),(11,'供应商准入','supplier:entry',1,2,'/supplier/entry','supplier/entry/index','audit',2,1,1,'2026-04-03 09:47:17',NULL,'2026-04-03 09:47:17',NULL,0,NULL),(12,'供应商档案','supplier:archive',1,2,'/supplier/archive','supplier/archive/index','list',3,1,1,'2026-04-03 09:47:17',NULL,'2026-04-03 09:47:17',NULL,0,NULL),(13,'绩效评估','supplier:performance',1,2,'/supplier/performance','supplier/performance/index','score',4,1,1,'2026-04-03 09:47:17',NULL,'2026-04-03 09:47:17',NULL,0,NULL),(14,'风险监控','supplier:risk',1,2,'/supplier/risk','supplier/risk/index','warning',5,1,1,'2026-04-03 09:47:17',NULL,'2026-04-03 09:47:17',NULL,0,NULL),(15,'招标管理','purchase:bidding',1,3,'/purchase/bidding','purchase/bidding/index','bid',1,1,1,'2026-04-03 09:47:17',NULL,'2026-04-03 09:47:17',NULL,0,NULL),(16,'合同管理','purchase:contract',1,3,'/purchase/contract','purchase/contract/index','document',2,1,1,'2026-04-03 09:47:17',NULL,'2026-04-03 09:47:17',NULL,0,NULL),(17,'采购订单','purchase:order',1,3,'/purchase/order','purchase/order/index','order',3,1,1,'2026-04-03 09:47:17',NULL,'2026-04-03 09:47:17',NULL,0,NULL),(18,'交付物流','purchase:delivery',1,3,'/purchase/delivery','purchase/delivery/index','truck',4,1,1,'2026-04-03 09:47:17',NULL,'2026-04-03 09:47:17',NULL,0,NULL),(19,'质检标准','quality:standard',1,4,'/quality/standard','quality/standard/index','standard',1,1,1,'2026-04-03 09:47:17',NULL,'2026-04-03 09:47:17',NULL,0,NULL),(20,'质检记录','quality:inspection',1,4,'/quality/inspection','quality/inspection/index','inspection',2,1,1,'2026-04-03 09:47:17',NULL,'2026-04-03 09:47:17',NULL,0,NULL),(21,'客诉管理','quality:complaint',1,4,'/quality/complaint','quality/complaint/index','complaint',3,1,1,'2026-04-03 09:47:17',NULL,'2026-04-03 09:47:17',NULL,0,NULL),(22,'批次追溯','quality:trace',1,4,'/quality/trace','quality/trace/index','trace',4,1,1,'2026-04-03 09:47:17',NULL,'2026-04-03 09:47:17',NULL,0,NULL),(23,'对账管理','finance:reconciliation',1,5,'/finance/reconciliation','finance/reconciliation/index','reconcile',1,1,1,'2026-04-03 09:47:17',NULL,'2026-04-03 09:47:17',NULL,0,NULL),(24,'发票管理','finance:invoice',1,5,'/finance/invoice','finance/invoice/index','invoice',2,1,1,'2026-04-03 09:47:17',NULL,'2026-04-03 09:47:17',NULL,0,NULL),(25,'付款管理','finance:payment',1,5,'/finance/payment','finance/payment/index','payment',3,1,1,'2026-04-03 09:47:17',NULL,'2026-04-03 09:47:17',NULL,0,NULL),(26,'供应商绩效','analysis:supplier',1,6,'/analysis/supplier','analysis/supplier/index','chart',1,1,1,'2026-04-03 09:47:17',NULL,'2026-04-03 09:47:17',NULL,0,NULL),(27,'采购分析','analysis:purchase',1,6,'/analysis/purchase','analysis/purchase/index','chart',2,1,1,'2026-04-03 09:47:17',NULL,'2026-04-03 09:47:17',NULL,0,NULL),(28,'质量分析','analysis:quality',1,6,'/analysis/quality','analysis/quality/index','chart',3,1,1,'2026-04-03 09:47:17',NULL,'2026-04-03 09:47:17',NULL,0,NULL),(29,'éƒ¨é—¨ç®¡ç†','system:dept',1,1,'/system/dept','system/dept/index','tree',4,1,1,'2026-04-05 06:29:35',NULL,'2026-04-05 06:29:35',NULL,0,NULL),(30,'åœ¨çº¿ç”¨æˆ·','system:online',1,1,'/system/online','system/online/index','monitor',5,1,1,'2026-04-05 06:29:35',NULL,'2026-04-05 06:29:35',NULL,0,NULL),(31,'æ“ä½œæ—¥å¿—','system:log',1,1,'/system/log','system/log/index','log',6,1,1,'2026-04-05 06:29:35',NULL,'2026-04-05 06:29:35',NULL,0,NULL),(32,'éƒ¨é—¨æ–°å¢ž','system:dept:add',2,27,NULL,NULL,NULL,1,1,1,'2026-04-05 06:29:35',NULL,'2026-04-05 06:29:35',NULL,0,NULL),(33,'éƒ¨é—¨ç¼–è¾‘','system:dept:edit',2,27,NULL,NULL,NULL,2,1,1,'2026-04-05 06:29:35',NULL,'2026-04-05 06:29:35',NULL,0,NULL),(34,'éƒ¨é—¨åˆ é™¤','system:dept:remove',2,27,NULL,NULL,NULL,3,1,1,'2026-04-05 06:29:35',NULL,'2026-04-05 06:29:35',NULL,0,NULL),(35,'å¼ºåˆ¶ä¸‹çº¿','system:online:forceLogout',2,28,NULL,NULL,NULL,1,1,1,'2026-04-05 06:29:35',NULL,'2026-04-05 06:29:35',NULL,0,NULL),(36,'æ—¥å¿—æŸ¥è¯¢','system:log:query',2,29,NULL,NULL,NULL,1,1,1,'2026-04-05 06:29:35',NULL,'2026-04-05 06:29:35',NULL,0,NULL),(37,'æ—¥å¿—å¯¼å‡º','system:log:export',2,29,NULL,NULL,NULL,2,1,1,'2026-04-05 06:29:35',NULL,'2026-04-05 06:29:35',NULL,0,NULL),(38,'æ—¥å¿—æ¸…ç©º','system:log:clear',2,29,NULL,NULL,NULL,3,1,1,'2026-04-05 06:29:35',NULL,'2026-04-05 06:29:35',NULL,0,NULL),(39,'招标管理','bidding',1,0,'/bidding',NULL,'document',3,1,1,'2026-04-06 06:44:48',NULL,'2026-04-06 06:44:48',NULL,0,NULL),(40,'招标项目','bidding:project',1,39,'/bidding/project','bidding/project/index','list',1,1,1,'2026-04-06 06:44:48',NULL,'2026-04-06 06:44:48',NULL,0,NULL),(41,'招标公告','bidding:announcement',1,39,'/bidding/announcement','bidding/announcement/index','notification',2,1,1,'2026-04-06 06:44:48',NULL,'2026-04-06 06:44:48',NULL,0,NULL),(42,'开标管理','bidding:opening',1,39,'/bidding/opening','bidding/opening/index','unlock',3,1,1,'2026-04-06 06:44:48',NULL,'2026-04-06 06:44:48',NULL,0,NULL),(43,'评标管理','bidding:evaluation',1,39,'/bidding/evaluation','bidding/evaluation/index','star',4,1,1,'2026-04-06 06:44:48',NULL,'2026-04-06 06:44:48',NULL,0,NULL),(44,'定标管理','bidding:award',1,39,'/bidding/award','bidding/award/index','check',5,1,1,'2026-04-06 06:44:48',NULL,'2026-04-06 06:44:48',NULL,0,NULL),(45,'招标模板','bidding:template',1,39,'/bidding/template','bidding/template/index','document-copy',6,1,1,'2026-04-06 06:44:48',NULL,'2026-04-06 06:44:48',NULL,0,NULL),(46,'历史价格','bidding:history',1,39,'/bidding/history','bidding/history/index','time-range',7,1,1,'2026-04-06 06:44:48',NULL,'2026-04-06 06:44:48',NULL,0,NULL),(47,'新增招标','bidding:project:add',2,40,NULL,NULL,NULL,1,1,1,'2026-04-06 06:44:48',NULL,'2026-04-06 06:44:48',NULL,0,NULL),(48,'编辑招标','bidding:project:edit',2,40,NULL,NULL,NULL,2,1,1,'2026-04-06 06:44:48',NULL,'2026-04-06 06:44:48',NULL,0,NULL),(49,'删除招标','bidding:project:remove',2,40,NULL,NULL,NULL,3,1,1,'2026-04-06 06:44:48',NULL,'2026-04-06 06:44:48',NULL,0,NULL),(50,'发布招标','bidding:project:publish',2,40,NULL,NULL,NULL,4,1,1,'2026-04-06 06:44:48',NULL,'2026-04-06 06:44:48',NULL,0,NULL),(51,'撤销招标','bidding:project:revoke',2,40,NULL,NULL,NULL,5,1,1,'2026-04-06 06:44:48',NULL,'2026-04-06 06:44:48',NULL,0,NULL),(52,'邀请供应商','bidding:project:invite',2,40,NULL,NULL,NULL,6,1,1,'2026-04-06 06:44:48',NULL,'2026-04-06 06:44:48',NULL,0,NULL),(53,'查看投标','bidding:project:view-bid',2,40,NULL,NULL,NULL,7,1,1,'2026-04-06 06:44:48',NULL,'2026-04-06 06:44:48',NULL,0,NULL),(54,'开标','bidding:project:open',2,40,NULL,NULL,NULL,8,1,1,'2026-04-06 06:44:48',NULL,'2026-04-06 06:44:48',NULL,0,NULL),(55,'评标','bidding:project:evaluate',2,40,NULL,NULL,NULL,9,1,1,'2026-04-06 06:44:48',NULL,'2026-04-06 06:44:48',NULL,0,NULL),(56,'定标','bidding:project:award',2,40,NULL,NULL,NULL,10,1,1,'2026-04-06 06:44:48',NULL,'2026-04-06 06:44:48',NULL,0,NULL),(57,'废标','bidding:project:abort',2,40,NULL,NULL,NULL,11,1,1,'2026-04-06 06:44:48',NULL,'2026-04-06 06:44:48',NULL,0,NULL),(58,'寻源管理','sourcing',1,0,'/sourcing',NULL,'search',2,1,1,'2026-04-07 08:46:26',NULL,'2026-04-07 08:46:26',NULL,0,NULL),(59,'寻源需求','sourcing:request',1,58,'/sourcing/request','sourcing/request/index','list',1,1,1,'2026-04-07 08:46:26',NULL,'2026-04-07 08:46:26',NULL,0,NULL),(60,'新增需求','sourcing:request:add',2,59,NULL,NULL,NULL,1,1,1,'2026-04-07 08:46:26',NULL,'2026-04-07 08:46:26',NULL,0,NULL),(61,'编辑需求','sourcing:request:edit',2,59,NULL,NULL,NULL,2,1,1,'2026-04-07 08:46:26',NULL,'2026-04-07 08:46:26',NULL,0,NULL),(62,'删除需求','sourcing:request:remove',2,59,NULL,NULL,NULL,3,1,1,'2026-04-07 08:46:26',NULL,'2026-04-07 08:46:26',NULL,0,NULL),(63,'提交审批','sourcing:request:submit',2,59,NULL,NULL,NULL,4,1,1,'2026-04-07 08:46:26',NULL,'2026-04-07 08:46:26',NULL,0,NULL),(64,'转招标','sourcing:request:convert',2,59,NULL,NULL,NULL,5,1,1,'2026-04-07 08:46:26',NULL,'2026-04-07 08:46:26',NULL,0,NULL),(65,'采购寻源','procurement',1,0,'/procurement',NULL,'ShoppingCart',2,1,1,'2026-04-08 07:02:07',NULL,'2026-04-08 07:02:07',NULL,0,NULL),(66,'寻源需求','procurement:sourcing',1,65,'/procurement/sourcing','procurement/sourcing/index','Search',1,1,1,'2026-04-08 07:02:07',NULL,'2026-04-08 07:02:07',NULL,0,NULL),(67,'招标管理','procurement:bidding',1,65,'/procurement/bidding','procurement/bidding/index','TrendCharts',2,1,1,'2026-04-08 07:02:07',NULL,'2026-04-08 07:02:07',NULL,0,NULL),(68,'投标管理','procurement:tender',1,65,'/procurement/tender','procurement/tender/index','Edit',3,1,1,'2026-04-08 07:02:07',NULL,'2026-04-08 07:02:07',NULL,0,NULL),(69,'合同管理','procurement:contract',1,65,'/procurement/contract','procurement/contract/index','Document',4,1,1,'2026-04-08 07:02:07',NULL,'2026-04-08 07:02:07',NULL,0,NULL),(70,'采购订单','procurement:order',1,65,'/procurement/order','procurement/order/index','List',5,1,1,'2026-04-08 07:02:07',NULL,'2026-04-08 07:02:07',NULL,0,NULL),(71,'新增需求','procurement:sourcing:add',2,66,NULL,NULL,NULL,1,1,1,'2026-04-08 07:02:07',NULL,'2026-04-08 07:02:07',NULL,0,NULL),(72,'编辑需求','procurement:sourcing:edit',2,66,NULL,NULL,NULL,2,1,1,'2026-04-08 07:02:07',NULL,'2026-04-08 07:02:07',NULL,0,NULL),(73,'删除需求','procurement:sourcing:remove',2,66,NULL,NULL,NULL,3,1,1,'2026-04-08 07:02:07',NULL,'2026-04-08 07:02:07',NULL,0,NULL),(74,'提交审批','procurement:sourcing:submit',2,66,NULL,NULL,NULL,4,1,1,'2026-04-08 07:02:07',NULL,'2026-04-08 07:02:07',NULL,0,NULL),(75,'转招标','procurement:sourcing:convert',2,66,NULL,NULL,NULL,5,1,1,'2026-04-08 07:02:07',NULL,'2026-04-08 07:02:07',NULL,0,NULL),(76,'新增招标','procurement:bidding:add',2,67,NULL,NULL,NULL,1,1,1,'2026-04-08 07:02:07',NULL,'2026-04-08 07:02:07',NULL,0,NULL),(77,'编辑招标','procurement:bidding:edit',2,67,NULL,NULL,NULL,2,1,1,'2026-04-08 07:02:07',NULL,'2026-04-08 07:02:07',NULL,0,NULL),(78,'删除招标','procurement:bidding:remove',2,67,NULL,NULL,NULL,3,1,1,'2026-04-08 07:02:07',NULL,'2026-04-08 07:02:07',NULL,0,NULL),(79,'发布招标','procurement:bidding:publish',2,67,NULL,NULL,NULL,4,1,1,'2026-04-08 07:02:07',NULL,'2026-04-08 07:02:07',NULL,0,NULL),(80,'开标','procurement:bidding:open',2,67,NULL,NULL,NULL,5,1,1,'2026-04-08 07:02:07',NULL,'2026-04-08 07:02:07',NULL,0,NULL),(81,'评标','procurement:bidding:evaluate',2,67,NULL,NULL,NULL,6,1,1,'2026-04-08 07:02:07',NULL,'2026-04-08 07:02:07',NULL,0,NULL),(82,'定标','procurement:bidding:award',2,67,NULL,NULL,NULL,7,1,1,'2026-04-08 07:02:07',NULL,'2026-04-08 07:02:07',NULL,0,NULL),(83,'邀请供应商','procurement:bidding:invite',2,67,NULL,NULL,NULL,8,1,1,'2026-04-08 07:02:07',NULL,'2026-04-08 07:02:07',NULL,0,NULL),(84,'投标','procurement:tender:submit',2,68,NULL,NULL,NULL,1,1,1,'2026-04-08 07:02:07',NULL,'2026-04-08 07:02:07',NULL,0,NULL),(85,'撤回投标','procurement:tender:withdraw',2,68,NULL,NULL,NULL,2,1,1,'2026-04-08 07:02:07',NULL,'2026-04-08 07:02:07',NULL,0,NULL),(86,'新增合同','procurement:contract:add',2,69,NULL,NULL,NULL,1,1,1,'2026-04-08 07:02:07',NULL,'2026-04-08 07:02:07',NULL,0,NULL),(87,'编辑合同','procurement:contract:edit',2,69,NULL,NULL,NULL,2,1,1,'2026-04-08 07:02:07',NULL,'2026-04-08 07:02:07',NULL,0,NULL),(88,'删除合同','procurement:contract:remove',2,69,NULL,NULL,NULL,3,1,1,'2026-04-08 07:02:07',NULL,'2026-04-08 07:02:07',NULL,0,NULL),(89,'审核合同','procurement:contract:audit',2,69,NULL,NULL,NULL,4,1,1,'2026-04-08 07:02:07',NULL,'2026-04-08 07:02:07',NULL,0,NULL),(90,'签订合同','procurement:contract:sign',2,69,NULL,NULL,NULL,5,1,1,'2026-04-08 07:02:07',NULL,'2026-04-08 07:02:07',NULL,0,NULL),(91,'新增订单','procurement:order:add',2,70,NULL,NULL,NULL,1,1,1,'2026-04-08 07:02:07',NULL,'2026-04-08 07:02:07',NULL,0,NULL),(92,'编辑订单','procurement:order:edit',2,70,NULL,NULL,NULL,2,1,1,'2026-04-08 07:02:07',NULL,'2026-04-08 07:02:07',NULL,0,NULL),(93,'删除订单','procurement:order:remove',2,70,NULL,NULL,NULL,3,1,1,'2026-04-08 07:02:07',NULL,'2026-04-08 07:02:07',NULL,0,NULL),(94,'取消订单','procurement:order:cancel',2,70,NULL,NULL,NULL,4,1,1,'2026-04-08 07:02:07',NULL,'2026-04-08 07:02:07',NULL,0,NULL);
/*!40000 ALTER TABLE `sys_permission` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `sys_role`
--

DROP TABLE IF EXISTS `sys_role`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `sys_role` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `role_name` varchar(50) NOT NULL COMMENT '角色名称',
  `role_code` varchar(50) NOT NULL COMMENT '角色编码',
  `role_type` tinyint NOT NULL COMMENT '角色类型：1-平台端，2-供应商端',
  `sort` int DEFAULT '0' COMMENT '排序',
  `status` tinyint DEFAULT '1' COMMENT '状态：0-禁用，1-启用',
  `description` varchar(200) DEFAULT NULL COMMENT '描述',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `create_by` varchar(50) DEFAULT NULL COMMENT '创建人',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `update_by` varchar(50) DEFAULT NULL COMMENT '更新人',
  `deleted` tinyint DEFAULT '0' COMMENT '删除标记：0-未删除，1-已删除',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_role_code` (`role_code`)
) ENGINE=InnoDB AUTO_INCREMENT=12 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='角色表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `sys_role`
--

LOCK TABLES `sys_role` WRITE;
/*!40000 ALTER TABLE `sys_role` DISABLE KEYS */;
INSERT INTO `sys_role` VALUES (1,'系统管理员','ADMIN',1,1,1,'平台端系统管理员，拥有所有权限','2026-04-03 09:47:17',NULL,'2026-04-03 09:47:17',NULL,0,NULL),(2,'总经理','GM',1,2,1,'平台端总经理','2026-04-03 09:47:17',NULL,'2026-04-03 09:47:17',NULL,0,NULL),(3,'采购经理','PURCHASE_MANAGER',1,3,1,'平台端采购经理','2026-04-03 09:47:17',NULL,'2026-04-03 09:47:17',NULL,0,NULL),(4,'采购员','PURCHASER',1,4,1,'平台端采购员','2026-04-03 09:47:17',NULL,'2026-04-03 09:47:17',NULL,0,NULL),(5,'招标员','BIDDER',1,5,1,'平台端招标员','2026-04-03 09:47:17',NULL,'2026-04-03 09:47:17',NULL,0,NULL),(6,'计划员','PLANNER',1,6,1,'平台端计划员','2026-04-03 09:47:17',NULL,'2026-04-03 09:47:17',NULL,0,NULL),(7,'仓库收货员','WAREHOUSE',1,7,1,'平台端仓库收货员','2026-04-03 09:47:17',NULL,'2026-04-03 09:47:17',NULL,0,NULL),(8,'财务专员','FINANCE',1,8,1,'平台端财务专员','2026-04-03 09:47:17',NULL,'2026-04-03 09:47:17',NULL,0,NULL),(9,'供应商管理员','SUPPLIER_ADMIN',2,1,1,'供应商端管理员','2026-04-03 09:47:17',NULL,'2026-04-03 09:47:17',NULL,0,NULL),(10,'销售内勤','SALES_CLERK',2,2,1,'供应商端销售内勤','2026-04-03 09:47:17',NULL,'2026-04-03 09:47:17',NULL,0,NULL),(11,'供应商财务','SUPPLIER_FINANCE',2,3,1,'供应商端财务','2026-04-03 09:47:17',NULL,'2026-04-03 09:47:17',NULL,0,NULL);
/*!40000 ALTER TABLE `sys_role` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `sys_role_permission`
--

DROP TABLE IF EXISTS `sys_role_permission`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `sys_role_permission` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `role_id` bigint NOT NULL COMMENT '角色ID',
  `permission_id` bigint NOT NULL COMMENT '权限ID',
  PRIMARY KEY (`id`),
  KEY `idx_role_id` (`role_id`),
  KEY `idx_permission_id` (`permission_id`)
) ENGINE=InnoDB AUTO_INCREMENT=214 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='角色权限关联表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `sys_role_permission`
--

LOCK TABLES `sys_role_permission` WRITE;
/*!40000 ALTER TABLE `sys_role_permission` DISABLE KEYS */;
INSERT INTO `sys_role_permission` VALUES (1,1,1),(2,1,2),(3,1,3),(4,1,4),(5,1,5),(6,1,6),(7,1,7),(8,1,8),(9,1,9),(10,1,10),(11,1,11),(12,1,12),(13,1,13),(14,1,14),(15,1,15),(16,1,16),(17,1,17),(18,1,18),(19,1,19),(20,1,20),(21,1,21),(22,1,22),(23,1,23),(24,1,24),(25,1,25),(26,1,26),(27,1,27),(28,1,28),(29,1,29),(30,1,30),(31,1,31),(32,1,32),(33,1,33),(34,1,34),(35,1,35),(36,1,36),(37,1,37),(38,1,38),(39,5,39),(40,5,40),(41,5,41),(42,5,42),(43,5,43),(44,5,44),(45,5,45),(46,5,46),(47,5,47),(48,5,48),(49,5,49),(50,5,50),(51,5,51),(52,5,52),(53,5,53),(54,5,54),(55,5,55),(56,5,56),(57,5,57),(70,1,39),(71,1,40),(72,1,41),(73,1,42),(74,1,43),(75,1,44),(76,1,45),(77,1,46),(78,1,47),(79,1,48),(80,1,49),(81,1,50),(82,1,51),(83,1,52),(84,1,53),(85,1,54),(86,1,55),(87,1,56),(88,1,57),(89,4,58),(90,4,59),(91,4,60),(92,4,61),(93,4,62),(94,4,63),(95,4,64),(96,1,58),(97,1,59),(98,1,60),(99,1,61),(100,1,62),(101,1,63),(102,1,64),(103,1,65),(104,1,66),(105,1,67),(106,1,68),(107,1,69),(108,1,70),(109,1,71),(110,1,72),(111,1,73),(112,1,74),(113,1,75),(114,1,76),(115,1,77),(116,1,78),(117,1,79),(118,1,80),(119,1,81),(120,1,82),(121,1,83),(122,1,84),(123,1,85),(124,1,86),(125,1,87),(126,1,88),(127,1,89),(128,1,90),(129,1,91),(130,1,92),(131,1,93),(132,1,94),(134,3,65),(135,3,66),(136,3,67),(137,3,68),(138,3,69),(139,3,70),(140,3,71),(141,3,72),(142,3,73),(143,3,74),(144,3,75),(145,3,76),(146,3,77),(147,3,78),(148,3,79),(149,3,80),(150,3,81),(151,3,82),(152,3,83),(153,3,84),(154,3,85),(155,3,86),(156,3,87),(157,3,88),(158,3,89),(159,3,90),(160,3,91),(161,3,92),(162,3,93),(163,3,94),(165,4,65),(166,4,66),(167,4,67),(168,4,68),(169,4,69),(170,4,70),(171,4,71),(172,4,72),(173,4,73),(174,4,74),(175,4,75),(176,4,76),(177,4,77),(178,4,78),(179,4,79),(180,4,80),(181,4,81),(182,4,82),(183,4,83),(184,4,84),(185,4,85),(186,4,86),(187,4,87),(188,4,88),(189,4,89),(190,4,90),(191,4,91),(192,4,92),(193,4,93),(194,4,94),(196,5,66),(197,5,67),(198,5,71),(199,5,72),(200,5,73),(201,5,74),(202,5,75),(203,5,76),(204,5,77),(205,5,78),(206,5,79),(207,5,80),(208,5,81),(209,5,82),(210,5,83),(211,9,68),(212,9,84),(213,9,85);
/*!40000 ALTER TABLE `sys_role_permission` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `sys_user`
--

DROP TABLE IF EXISTS `sys_user`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `sys_user` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `username` varchar(50) NOT NULL COMMENT '用户名',
  `password` varchar(100) NOT NULL COMMENT '密码',
  `real_name` varchar(50) NOT NULL COMMENT '真实姓名',
  `phone` varchar(20) DEFAULT NULL COMMENT '手机号',
  `email` varchar(100) DEFAULT NULL COMMENT '邮箱',
  `gender` tinyint DEFAULT '0' COMMENT '性别：0-未知，1-男，2-女',
  `avatar` varchar(255) DEFAULT NULL COMMENT '头像',
  `user_type` tinyint NOT NULL COMMENT '用户类型：1-平台用户，2-供应商用户',
  `supplier_id` bigint DEFAULT NULL COMMENT '供应商ID',
  `status` tinyint DEFAULT '1' COMMENT '状态：0-禁用，1-启用',
  `dept_id` bigint DEFAULT NULL COMMENT '部门ID',
  `position` varchar(50) DEFAULT NULL COMMENT '职位',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `create_by` varchar(50) DEFAULT NULL COMMENT '创建人',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `update_by` varchar(50) DEFAULT NULL COMMENT '更新人',
  `deleted` tinyint DEFAULT '0' COMMENT '删除标记：0-未删除，1-已删除',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_username` (`username`),
  KEY `idx_supplier_id` (`supplier_id`),
  KEY `idx_user_type` (`user_type`)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='用户表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `sys_user`
--

LOCK TABLES `sys_user` WRITE;
/*!40000 ALTER TABLE `sys_user` DISABLE KEYS */;
INSERT INTO `sys_user` VALUES (1,'admin','$2a$10$9LS4a88AoNdqsB6psNJgMeJhriY9XcvzT.XCrfthpRsd0WscizGBq','系统管理员',NULL,NULL,0,NULL,1,NULL,1,NULL,NULL,'2026-04-03 09:47:17',NULL,'2026-04-06 12:49:57','system',0,NULL),(2,'cwk','$2a$10$DjbbaYqXUNCC6CjVBwovDu07n7.kvrW3lC6yRxJOlfAP/TD9WMAlq','曹文凯','','',0,NULL,2,NULL,1,NULL,NULL,'2026-04-08 17:31:32','system','2026-04-08 21:41:22','system',0,'');
/*!40000 ALTER TABLE `sys_user` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `sys_user_role`
--

DROP TABLE IF EXISTS `sys_user_role`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `sys_user_role` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `role_id` bigint NOT NULL COMMENT '角色ID',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_role_id` (`role_id`)
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='用户角色关联表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `sys_user_role`
--

LOCK TABLES `sys_user_role` WRITE;
/*!40000 ALTER TABLE `sys_user_role` DISABLE KEYS */;
INSERT INTO `sys_user_role` VALUES (1,1,1);
/*!40000 ALTER TABLE `sys_user_role` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `workflow_definition`
--

DROP TABLE IF EXISTS `workflow_definition`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `workflow_definition` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `workflow_name` varchar(100) NOT NULL COMMENT '流程名称',
  `workflow_code` varchar(50) NOT NULL COMMENT '流程编码',
  `workflow_type` tinyint NOT NULL COMMENT '流程类型：1-供应商准入，2-合同审批，3-订单审批，4-付款审批',
  `description` varchar(500) DEFAULT NULL COMMENT '描述',
  `status` tinyint DEFAULT '1' COMMENT '状态：0-禁用，1-启用',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `create_by` varchar(50) DEFAULT NULL COMMENT '创建人',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `update_by` varchar(50) DEFAULT NULL COMMENT '更新人',
  `deleted` tinyint DEFAULT '0' COMMENT '删除标记：0-未删除，1-已删除',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_workflow_code` (`workflow_code`)
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='审批流程定义表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `workflow_definition`
--

LOCK TABLES `workflow_definition` WRITE;
/*!40000 ALTER TABLE `workflow_definition` DISABLE KEYS */;
INSERT INTO `workflow_definition` VALUES (1,'供应商准入审批','SUPPLIER_ENTRY',1,'供应商准入多级审批流程',1,'2026-04-03 09:47:20',NULL,'2026-04-03 09:47:20',NULL,0,NULL);
/*!40000 ALTER TABLE `workflow_definition` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `workflow_instance`
--

DROP TABLE IF EXISTS `workflow_instance`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `workflow_instance` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `workflow_id` bigint NOT NULL COMMENT '流程ID',
  `business_type` tinyint NOT NULL COMMENT '业务类型：1-供应商准入，2-合同审批，3-订单审批，4-付款审批',
  `business_id` bigint NOT NULL COMMENT '业务ID',
  `current_node_id` bigint DEFAULT NULL COMMENT '当前节点ID',
  `instance_status` tinyint DEFAULT '1' COMMENT '实例状态：1-审批中，2-已通过，3-已拒绝，4-已撤销',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `create_by` varchar(50) DEFAULT NULL COMMENT '创建人',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `update_by` varchar(50) DEFAULT NULL COMMENT '更新人',
  `deleted` tinyint DEFAULT '0' COMMENT '删除标记：0-未删除，1-已删除',
  PRIMARY KEY (`id`),
  KEY `idx_workflow_id` (`workflow_id`),
  KEY `idx_business_id` (`business_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='审批实例表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `workflow_instance`
--

LOCK TABLES `workflow_instance` WRITE;
/*!40000 ALTER TABLE `workflow_instance` DISABLE KEYS */;
/*!40000 ALTER TABLE `workflow_instance` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `workflow_node`
--

DROP TABLE IF EXISTS `workflow_node`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `workflow_node` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `workflow_id` bigint NOT NULL COMMENT '流程ID',
  `node_name` varchar(100) NOT NULL COMMENT '节点名称',
  `node_type` tinyint NOT NULL COMMENT '节点类型：1-开始，2-审批，3-结束',
  `approver_type` tinyint DEFAULT NULL COMMENT '审批人类型：1-角色，2-指定用户',
  `approver_id` bigint DEFAULT NULL COMMENT '审批人ID（角色ID或用户ID）',
  `sort` int DEFAULT '0' COMMENT '排序',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `create_by` varchar(50) DEFAULT NULL COMMENT '创建人',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `update_by` varchar(50) DEFAULT NULL COMMENT '更新人',
  `deleted` tinyint DEFAULT '0' COMMENT '删除标记：0-未删除，1-已删除',
  PRIMARY KEY (`id`),
  KEY `idx_workflow_id` (`workflow_id`)
) ENGINE=InnoDB AUTO_INCREMENT=8 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='审批节点表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `workflow_node`
--

LOCK TABLES `workflow_node` WRITE;
/*!40000 ALTER TABLE `workflow_node` DISABLE KEYS */;
INSERT INTO `workflow_node` VALUES (1,1,'开始',1,NULL,NULL,1,'2026-04-03 09:47:20',NULL,'2026-04-03 09:47:20',NULL,0),(2,1,'采购审批',2,1,3,2,'2026-04-03 09:47:20',NULL,'2026-04-03 09:47:20',NULL,0),(3,1,'品控审批',2,1,1,3,'2026-04-03 09:47:20',NULL,'2026-04-03 09:47:20',NULL,0),(4,1,'财务法务审批',2,1,8,4,'2026-04-03 09:47:20',NULL,'2026-04-03 09:47:20',NULL,0),(5,1,'生产总审批',2,1,1,5,'2026-04-03 09:47:20',NULL,'2026-04-03 09:47:20',NULL,0),(6,1,'CFO审批',2,1,1,6,'2026-04-03 09:47:20',NULL,'2026-04-03 09:47:20',NULL,0),(7,1,'结束',3,NULL,NULL,7,'2026-04-03 09:47:20',NULL,'2026-04-03 09:47:20',NULL,0);
/*!40000 ALTER TABLE `workflow_node` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `workflow_record`
--

DROP TABLE IF EXISTS `workflow_record`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `workflow_record` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `instance_id` bigint NOT NULL COMMENT '实例ID',
  `node_id` bigint NOT NULL COMMENT '节点ID',
  `approver_id` bigint NOT NULL COMMENT '审批人ID',
  `approver_name` varchar(50) DEFAULT NULL COMMENT '审批人姓名',
  `approve_result` tinyint DEFAULT NULL COMMENT '审批结果：1-通过，2-拒绝，3-退回',
  `approve_opinion` varchar(500) DEFAULT NULL COMMENT '审批意见',
  `approve_time` datetime DEFAULT NULL COMMENT '审批时间',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_instance_id` (`instance_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='审批记录表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `workflow_record`
--

LOCK TABLES `workflow_record` WRITE;
/*!40000 ALTER TABLE `workflow_record` DISABLE KEYS */;
/*!40000 ALTER TABLE `workflow_record` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Dumping routines for database 'srm_huangjiaxiaohu'
--
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2026-04-08 17:09:18
