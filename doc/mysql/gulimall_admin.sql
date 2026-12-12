/*
 Navicat MySQL Dump SQL

 Source Server         : 本地docker
 Source Server Type    : MySQL
 Source Server Version : 80043 (8.0.43)
 Source Host           : localhost:3306
 Source Schema         : gulimall_admin

 Target Server Type    : MySQL
 Target Server Version : 80043 (8.0.43)
 File Encoding         : 65001

 Date: 12/12/2026 09:09:53
*/

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for QRTZ_BLOB_TRIGGERS
-- ----------------------------
DROP TABLE IF EXISTS `QRTZ_BLOB_TRIGGERS`;
CREATE TABLE `QRTZ_BLOB_TRIGGERS` (
  `SCHED_NAME` varchar(120) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL,
  `TRIGGER_NAME` varchar(200) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL,
  `TRIGGER_GROUP` varchar(200) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL,
  `BLOB_DATA` blob,
  PRIMARY KEY (`SCHED_NAME`,`TRIGGER_NAME`,`TRIGGER_GROUP`) USING BTREE,
  KEY `SCHED_NAME` (`SCHED_NAME`,`TRIGGER_NAME`,`TRIGGER_GROUP`) USING BTREE,
  CONSTRAINT `QRTZ_BLOB_TRIGGERS_ibfk_1` FOREIGN KEY (`SCHED_NAME`, `TRIGGER_NAME`, `TRIGGER_GROUP`) REFERENCES `QRTZ_TRIGGERS` (`SCHED_NAME`, `TRIGGER_NAME`, `TRIGGER_GROUP`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb3 ROW_FORMAT=DYNAMIC;

-- ----------------------------
-- Records of QRTZ_BLOB_TRIGGERS
-- ----------------------------
BEGIN;
COMMIT;

-- ----------------------------
-- Table structure for QRTZ_CALENDARS
-- ----------------------------
DROP TABLE IF EXISTS `QRTZ_CALENDARS`;
CREATE TABLE `QRTZ_CALENDARS` (
  `SCHED_NAME` varchar(120) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL,
  `CALENDAR_NAME` varchar(200) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL,
  `CALENDAR` blob NOT NULL,
  PRIMARY KEY (`SCHED_NAME`,`CALENDAR_NAME`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb3 ROW_FORMAT=DYNAMIC;

-- ----------------------------
-- Records of QRTZ_CALENDARS
-- ----------------------------
BEGIN;
COMMIT;

-- ----------------------------
-- Table structure for QRTZ_CRON_TRIGGERS
-- ----------------------------
DROP TABLE IF EXISTS `QRTZ_CRON_TRIGGERS`;
CREATE TABLE `QRTZ_CRON_TRIGGERS` (
  `SCHED_NAME` varchar(120) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL,
  `TRIGGER_NAME` varchar(200) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL,
  `TRIGGER_GROUP` varchar(200) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL,
  `CRON_EXPRESSION` varchar(120) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL,
  `TIME_ZONE_ID` varchar(80) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci DEFAULT NULL,
  PRIMARY KEY (`SCHED_NAME`,`TRIGGER_NAME`,`TRIGGER_GROUP`) USING BTREE,
  CONSTRAINT `QRTZ_CRON_TRIGGERS_ibfk_1` FOREIGN KEY (`SCHED_NAME`, `TRIGGER_NAME`, `TRIGGER_GROUP`) REFERENCES `QRTZ_TRIGGERS` (`SCHED_NAME`, `TRIGGER_NAME`, `TRIGGER_GROUP`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb3 ROW_FORMAT=DYNAMIC;

-- ----------------------------
-- Records of QRTZ_CRON_TRIGGERS
-- ----------------------------
BEGIN;
COMMIT;

-- ----------------------------
-- Table structure for QRTZ_FIRED_TRIGGERS
-- ----------------------------
DROP TABLE IF EXISTS `QRTZ_FIRED_TRIGGERS`;
CREATE TABLE `QRTZ_FIRED_TRIGGERS` (
  `SCHED_NAME` varchar(120) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL,
  `ENTRY_ID` varchar(95) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL,
  `TRIGGER_NAME` varchar(200) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL,
  `TRIGGER_GROUP` varchar(200) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL,
  `INSTANCE_NAME` varchar(200) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL,
  `FIRED_TIME` bigint NOT NULL,
  `SCHED_TIME` bigint NOT NULL,
  `PRIORITY` int NOT NULL,
  `STATE` varchar(16) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL,
  `JOB_NAME` varchar(200) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci DEFAULT NULL,
  `JOB_GROUP` varchar(200) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci DEFAULT NULL,
  `IS_NONCONCURRENT` varchar(1) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci DEFAULT NULL,
  `REQUESTS_RECOVERY` varchar(1) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci DEFAULT NULL,
  PRIMARY KEY (`SCHED_NAME`,`ENTRY_ID`) USING BTREE,
  KEY `IDX_QRTZ_FT_TRIG_INST_NAME` (`SCHED_NAME`,`INSTANCE_NAME`) USING BTREE,
  KEY `IDX_QRTZ_FT_INST_JOB_REQ_RCVRY` (`SCHED_NAME`,`INSTANCE_NAME`,`REQUESTS_RECOVERY`) USING BTREE,
  KEY `IDX_QRTZ_FT_J_G` (`SCHED_NAME`,`JOB_NAME`,`JOB_GROUP`) USING BTREE,
  KEY `IDX_QRTZ_FT_JG` (`SCHED_NAME`,`JOB_GROUP`) USING BTREE,
  KEY `IDX_QRTZ_FT_T_G` (`SCHED_NAME`,`TRIGGER_NAME`,`TRIGGER_GROUP`) USING BTREE,
  KEY `IDX_QRTZ_FT_TG` (`SCHED_NAME`,`TRIGGER_GROUP`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb3 ROW_FORMAT=DYNAMIC;

-- ----------------------------
-- Records of QRTZ_FIRED_TRIGGERS
-- ----------------------------
BEGIN;
COMMIT;

-- ----------------------------
-- Table structure for QRTZ_JOB_DETAILS
-- ----------------------------
DROP TABLE IF EXISTS `QRTZ_JOB_DETAILS`;
CREATE TABLE `QRTZ_JOB_DETAILS` (
  `SCHED_NAME` varchar(120) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL,
  `JOB_NAME` varchar(200) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL,
  `JOB_GROUP` varchar(200) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL,
  `DESCRIPTION` varchar(250) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci DEFAULT NULL,
  `JOB_CLASS_NAME` varchar(250) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL,
  `IS_DURABLE` varchar(1) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL,
  `IS_NONCONCURRENT` varchar(1) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL,
  `IS_UPDATE_DATA` varchar(1) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL,
  `REQUESTS_RECOVERY` varchar(1) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL,
  `JOB_DATA` blob,
  PRIMARY KEY (`SCHED_NAME`,`JOB_NAME`,`JOB_GROUP`) USING BTREE,
  KEY `IDX_QRTZ_J_REQ_RECOVERY` (`SCHED_NAME`,`REQUESTS_RECOVERY`) USING BTREE,
  KEY `IDX_QRTZ_J_GRP` (`SCHED_NAME`,`JOB_GROUP`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb3 ROW_FORMAT=DYNAMIC;

-- ----------------------------
-- Records of QRTZ_JOB_DETAILS
-- ----------------------------
BEGIN;
COMMIT;

-- ----------------------------
-- Table structure for QRTZ_LOCKS
-- ----------------------------
DROP TABLE IF EXISTS `QRTZ_LOCKS`;
CREATE TABLE `QRTZ_LOCKS` (
  `SCHED_NAME` varchar(120) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL,
  `LOCK_NAME` varchar(40) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL,
  PRIMARY KEY (`SCHED_NAME`,`LOCK_NAME`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb3 ROW_FORMAT=DYNAMIC;

-- ----------------------------
-- Records of QRTZ_LOCKS
-- ----------------------------
BEGIN;
COMMIT;

-- ----------------------------
-- Table structure for QRTZ_PAUSED_TRIGGER_GRPS
-- ----------------------------
DROP TABLE IF EXISTS `QRTZ_PAUSED_TRIGGER_GRPS`;
CREATE TABLE `QRTZ_PAUSED_TRIGGER_GRPS` (
  `SCHED_NAME` varchar(120) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL,
  `TRIGGER_GROUP` varchar(200) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL,
  PRIMARY KEY (`SCHED_NAME`,`TRIGGER_GROUP`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb3 ROW_FORMAT=DYNAMIC;

-- ----------------------------
-- Records of QRTZ_PAUSED_TRIGGER_GRPS
-- ----------------------------
BEGIN;
COMMIT;

-- ----------------------------
-- Table structure for QRTZ_SCHEDULER_STATE
-- ----------------------------
DROP TABLE IF EXISTS `QRTZ_SCHEDULER_STATE`;
CREATE TABLE `QRTZ_SCHEDULER_STATE` (
  `SCHED_NAME` varchar(120) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL,
  `INSTANCE_NAME` varchar(200) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL,
  `LAST_CHECKIN_TIME` bigint NOT NULL,
  `CHECKIN_INTERVAL` bigint NOT NULL,
  PRIMARY KEY (`SCHED_NAME`,`INSTANCE_NAME`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb3 ROW_FORMAT=DYNAMIC;

-- ----------------------------
-- Records of QRTZ_SCHEDULER_STATE
-- ----------------------------
BEGIN;
COMMIT;

-- ----------------------------
-- Table structure for QRTZ_SIMPLE_TRIGGERS
-- ----------------------------
DROP TABLE IF EXISTS `QRTZ_SIMPLE_TRIGGERS`;
CREATE TABLE `QRTZ_SIMPLE_TRIGGERS` (
  `SCHED_NAME` varchar(120) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL,
  `TRIGGER_NAME` varchar(200) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL,
  `TRIGGER_GROUP` varchar(200) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL,
  `REPEAT_COUNT` bigint NOT NULL,
  `REPEAT_INTERVAL` bigint NOT NULL,
  `TIMES_TRIGGERED` bigint NOT NULL,
  PRIMARY KEY (`SCHED_NAME`,`TRIGGER_NAME`,`TRIGGER_GROUP`) USING BTREE,
  CONSTRAINT `QRTZ_SIMPLE_TRIGGERS_ibfk_1` FOREIGN KEY (`SCHED_NAME`, `TRIGGER_NAME`, `TRIGGER_GROUP`) REFERENCES `QRTZ_TRIGGERS` (`SCHED_NAME`, `TRIGGER_NAME`, `TRIGGER_GROUP`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb3 ROW_FORMAT=DYNAMIC;

-- ----------------------------
-- Records of QRTZ_SIMPLE_TRIGGERS
-- ----------------------------
BEGIN;
COMMIT;

-- ----------------------------
-- Table structure for QRTZ_SIMPROP_TRIGGERS
-- ----------------------------
DROP TABLE IF EXISTS `QRTZ_SIMPROP_TRIGGERS`;
CREATE TABLE `QRTZ_SIMPROP_TRIGGERS` (
  `SCHED_NAME` varchar(120) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL,
  `TRIGGER_NAME` varchar(200) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL,
  `TRIGGER_GROUP` varchar(200) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL,
  `STR_PROP_1` varchar(512) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci DEFAULT NULL,
  `STR_PROP_2` varchar(512) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci DEFAULT NULL,
  `STR_PROP_3` varchar(512) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci DEFAULT NULL,
  `INT_PROP_1` int DEFAULT NULL,
  `INT_PROP_2` int DEFAULT NULL,
  `LONG_PROP_1` bigint DEFAULT NULL,
  `LONG_PROP_2` bigint DEFAULT NULL,
  `DEC_PROP_1` decimal(13,4) DEFAULT NULL,
  `DEC_PROP_2` decimal(13,4) DEFAULT NULL,
  `BOOL_PROP_1` varchar(1) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci DEFAULT NULL,
  `BOOL_PROP_2` varchar(1) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci DEFAULT NULL,
  PRIMARY KEY (`SCHED_NAME`,`TRIGGER_NAME`,`TRIGGER_GROUP`) USING BTREE,
  CONSTRAINT `QRTZ_SIMPROP_TRIGGERS_ibfk_1` FOREIGN KEY (`SCHED_NAME`, `TRIGGER_NAME`, `TRIGGER_GROUP`) REFERENCES `QRTZ_TRIGGERS` (`SCHED_NAME`, `TRIGGER_NAME`, `TRIGGER_GROUP`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb3 ROW_FORMAT=DYNAMIC;

-- ----------------------------
-- Records of QRTZ_SIMPROP_TRIGGERS
-- ----------------------------
BEGIN;
COMMIT;

-- ----------------------------
-- Table structure for QRTZ_TRIGGERS
-- ----------------------------
DROP TABLE IF EXISTS `QRTZ_TRIGGERS`;
CREATE TABLE `QRTZ_TRIGGERS` (
  `SCHED_NAME` varchar(120) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL,
  `TRIGGER_NAME` varchar(200) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL,
  `TRIGGER_GROUP` varchar(200) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL,
  `JOB_NAME` varchar(200) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL,
  `JOB_GROUP` varchar(200) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL,
  `DESCRIPTION` varchar(250) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci DEFAULT NULL,
  `NEXT_FIRE_TIME` bigint DEFAULT NULL,
  `PREV_FIRE_TIME` bigint DEFAULT NULL,
  `PRIORITY` int DEFAULT NULL,
  `TRIGGER_STATE` varchar(16) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL,
  `TRIGGER_TYPE` varchar(8) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL,
  `START_TIME` bigint NOT NULL,
  `END_TIME` bigint DEFAULT NULL,
  `CALENDAR_NAME` varchar(200) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci DEFAULT NULL,
  `MISFIRE_INSTR` smallint DEFAULT NULL,
  `JOB_DATA` blob,
  PRIMARY KEY (`SCHED_NAME`,`TRIGGER_NAME`,`TRIGGER_GROUP`) USING BTREE,
  KEY `IDX_QRTZ_T_J` (`SCHED_NAME`,`JOB_NAME`,`JOB_GROUP`) USING BTREE,
  KEY `IDX_QRTZ_T_JG` (`SCHED_NAME`,`JOB_GROUP`) USING BTREE,
  KEY `IDX_QRTZ_T_C` (`SCHED_NAME`,`CALENDAR_NAME`) USING BTREE,
  KEY `IDX_QRTZ_T_G` (`SCHED_NAME`,`TRIGGER_GROUP`) USING BTREE,
  KEY `IDX_QRTZ_T_STATE` (`SCHED_NAME`,`TRIGGER_STATE`) USING BTREE,
  KEY `IDX_QRTZ_T_N_STATE` (`SCHED_NAME`,`TRIGGER_NAME`,`TRIGGER_GROUP`,`TRIGGER_STATE`) USING BTREE,
  KEY `IDX_QRTZ_T_N_G_STATE` (`SCHED_NAME`,`TRIGGER_GROUP`,`TRIGGER_STATE`) USING BTREE,
  KEY `IDX_QRTZ_T_NEXT_FIRE_TIME` (`SCHED_NAME`,`NEXT_FIRE_TIME`) USING BTREE,
  KEY `IDX_QRTZ_T_NFT_ST` (`SCHED_NAME`,`TRIGGER_STATE`,`NEXT_FIRE_TIME`) USING BTREE,
  KEY `IDX_QRTZ_T_NFT_MISFIRE` (`SCHED_NAME`,`MISFIRE_INSTR`,`NEXT_FIRE_TIME`) USING BTREE,
  KEY `IDX_QRTZ_T_NFT_ST_MISFIRE` (`SCHED_NAME`,`MISFIRE_INSTR`,`NEXT_FIRE_TIME`,`TRIGGER_STATE`) USING BTREE,
  KEY `IDX_QRTZ_T_NFT_ST_MISFIRE_GRP` (`SCHED_NAME`,`MISFIRE_INSTR`,`NEXT_FIRE_TIME`,`TRIGGER_GROUP`,`TRIGGER_STATE`) USING BTREE,
  CONSTRAINT `QRTZ_TRIGGERS_ibfk_1` FOREIGN KEY (`SCHED_NAME`, `JOB_NAME`, `JOB_GROUP`) REFERENCES `QRTZ_JOB_DETAILS` (`SCHED_NAME`, `JOB_NAME`, `JOB_GROUP`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb3 ROW_FORMAT=DYNAMIC;

-- ----------------------------
-- Records of QRTZ_TRIGGERS
-- ----------------------------
BEGIN;
COMMIT;

-- ----------------------------
-- Table structure for schedule_job
-- ----------------------------
DROP TABLE IF EXISTS `schedule_job`;
CREATE TABLE `schedule_job` (
  `job_id` bigint NOT NULL AUTO_INCREMENT COMMENT '任务id',
  `bean_name` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT 'spring bean名称',
  `params` varchar(2000) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '参数',
  `cron_expression` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT 'cron表达式',
  `status` tinyint DEFAULT NULL COMMENT '任务状态  0：正常  1：暂停',
  `remark` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '备注',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  PRIMARY KEY (`job_id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci ROW_FORMAT=DYNAMIC COMMENT='定时任务';

-- ----------------------------
-- Records of schedule_job
-- ----------------------------
BEGIN;
INSERT INTO `schedule_job` (`job_id`, `bean_name`, `params`, `cron_expression`, `status`, `remark`, `create_time`) VALUES (1, 'testTask', 'renren', '0 0/30 * * * ?', 0, '参数测试', '2024-05-04 23:34:37');
COMMIT;

-- ----------------------------
-- Table structure for schedule_job_log
-- ----------------------------
DROP TABLE IF EXISTS `schedule_job_log`;
CREATE TABLE `schedule_job_log` (
  `log_id` bigint NOT NULL AUTO_INCREMENT COMMENT '任务日志id',
  `job_id` bigint NOT NULL COMMENT '任务id',
  `bean_name` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT 'spring bean名称',
  `params` varchar(2000) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '参数',
  `status` tinyint NOT NULL COMMENT '任务状态    0：成功    1：失败',
  `error` varchar(2000) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '失败信息',
  `times` int NOT NULL COMMENT '耗时(单位：毫秒)',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  PRIMARY KEY (`log_id`) USING BTREE,
  KEY `job_id` (`job_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci ROW_FORMAT=DYNAMIC COMMENT='定时任务日志';

-- ----------------------------
-- Records of schedule_job_log
-- ----------------------------
BEGIN;
COMMIT;

-- ----------------------------
-- Table structure for sys_captcha
-- ----------------------------
DROP TABLE IF EXISTS `sys_captcha`;
CREATE TABLE `sys_captcha` (
  `uuid` char(36) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT 'uuid',
  `code` varchar(6) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '验证码',
  `expire_time` datetime DEFAULT NULL COMMENT '过期时间',
  PRIMARY KEY (`uuid`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci ROW_FORMAT=DYNAMIC COMMENT='系统验证码';

-- ----------------------------
-- Records of sys_captcha
-- ----------------------------
BEGIN;
INSERT INTO `sys_captcha` (`uuid`, `code`, `expire_time`) VALUES ('00cc7fd3-9409-46b0-8a8d-a6c51c2ebd17', 'gywmf', NULL);
INSERT INTO `sys_captcha` (`uuid`, `code`, `expire_time`) VALUES ('034fb94a-c22d-4d27-95b1-6710c7fab8f3', 'n6n8f', NULL);
INSERT INTO `sys_captcha` (`uuid`, `code`, `expire_time`) VALUES ('03515554-10f7-4ce7-9f28-f430f878fb0a', '537g5', NULL);
INSERT INTO `sys_captcha` (`uuid`, `code`, `expire_time`) VALUES ('03df08cd-abef-4f14-9b59-df3c2e6915bb', '6dn73', NULL);
INSERT INTO `sys_captcha` (`uuid`, `code`, `expire_time`) VALUES ('063d9512-5e11-45d0-8954-671e0fb2629f', '882xp', NULL);
INSERT INTO `sys_captcha` (`uuid`, `code`, `expire_time`) VALUES ('0bd26ff2-6c35-41d3-9815-ad28f71350b3', 'x4n4e', NULL);
INSERT INTO `sys_captcha` (`uuid`, `code`, `expire_time`) VALUES ('0cb7d2da-99c4-4cda-822f-64b291ac8f9e', 'nebmg', NULL);
INSERT INTO `sys_captcha` (`uuid`, `code`, `expire_time`) VALUES ('0cc845c0-6ac5-4f73-8774-6d64829cf113', 'nyx7w', NULL);
INSERT INTO `sys_captcha` (`uuid`, `code`, `expire_time`) VALUES ('0fa02f69-8993-42e1-a39b-207f156651fb', 'nfbw2', NULL);
INSERT INTO `sys_captcha` (`uuid`, `code`, `expire_time`) VALUES ('16bb68f4-d26f-4e35-9b66-881cc1c1c064', '86n7x', NULL);
INSERT INTO `sys_captcha` (`uuid`, `code`, `expire_time`) VALUES ('172fafdd-977b-4b50-a06f-0ff97e2d9e81', 'yxged', NULL);
INSERT INTO `sys_captcha` (`uuid`, `code`, `expire_time`) VALUES ('1b498e35-1eb4-4a76-83f4-adf2681dd696', '8f4yc', NULL);
INSERT INTO `sys_captcha` (`uuid`, `code`, `expire_time`) VALUES ('1c6e524a-b47e-4deb-86db-c3e618871dcb', '8w76f', NULL);
INSERT INTO `sys_captcha` (`uuid`, `code`, `expire_time`) VALUES ('1c85bc04-9b82-4f47-951c-64c9071821bf', 'fnfb4', NULL);
INSERT INTO `sys_captcha` (`uuid`, `code`, `expire_time`) VALUES ('1c8c1042-2537-4552-97ab-830846805ceb', 'pmd44', NULL);
INSERT INTO `sys_captcha` (`uuid`, `code`, `expire_time`) VALUES ('1e2fd8de-ca12-422c-b5bf-c2c95522ae59', 'gceae', NULL);
INSERT INTO `sys_captcha` (`uuid`, `code`, `expire_time`) VALUES ('1fe97844-fa1d-4221-8480-572edb12232f', 'cy7np', NULL);
INSERT INTO `sys_captcha` (`uuid`, `code`, `expire_time`) VALUES ('208183eb-3307-4f8e-bb0b-b082925b59a9', '4e6c8', NULL);
INSERT INTO `sys_captcha` (`uuid`, `code`, `expire_time`) VALUES ('21376b74-3f83-48c4-81c9-8e3d81ac01c4', '5ce3d', NULL);
INSERT INTO `sys_captcha` (`uuid`, `code`, `expire_time`) VALUES ('21c7baff-97b4-4435-8d7a-88e941df9c5c', '4nwcc', NULL);
INSERT INTO `sys_captcha` (`uuid`, `code`, `expire_time`) VALUES ('21cfc502-aecf-464a-bce5-cf5f5ad8fd03', 'gffed', NULL);
INSERT INTO `sys_captcha` (`uuid`, `code`, `expire_time`) VALUES ('2231c7e7-b21f-4488-85fc-ca2a96bb70c6', '6xxdf', NULL);
INSERT INTO `sys_captcha` (`uuid`, `code`, `expire_time`) VALUES ('2326ef8a-ddf5-4aef-8915-33631516f223', 'ennbw', NULL);
INSERT INTO `sys_captcha` (`uuid`, `code`, `expire_time`) VALUES ('23afd280-2879-438a-afc5-0ed821d0f225', '5m4e8', NULL);
INSERT INTO `sys_captcha` (`uuid`, `code`, `expire_time`) VALUES ('25436eb6-a6d0-490d-94ca-45902218289f', 'nnwx3', NULL);
INSERT INTO `sys_captcha` (`uuid`, `code`, `expire_time`) VALUES ('26021749-c49a-4a51-83bc-082dde76eba3', '7x4xy', NULL);
INSERT INTO `sys_captcha` (`uuid`, `code`, `expire_time`) VALUES ('29d4b5dd-6c54-445b-9403-62532216626d', 'bnbxx', NULL);
INSERT INTO `sys_captcha` (`uuid`, `code`, `expire_time`) VALUES ('2b55b622-c159-494c-8716-08abbfe9c542', '2dw48', NULL);
INSERT INTO `sys_captcha` (`uuid`, `code`, `expire_time`) VALUES ('2d9b8fb3-b254-4f08-8f1d-d220389e622a', 'abcny', NULL);
INSERT INTO `sys_captcha` (`uuid`, `code`, `expire_time`) VALUES ('30f8271e-02b9-4ee1-8b83-38f02c6f68e3', '5dd4d', NULL);
INSERT INTO `sys_captcha` (`uuid`, `code`, `expire_time`) VALUES ('331747af-ee85-4d40-8728-8c1d11ed881b', 'a2a8m', NULL);
INSERT INTO `sys_captcha` (`uuid`, `code`, `expire_time`) VALUES ('34f973e3-61bc-4531-860a-d38711985b01', 'da8cy', NULL);
INSERT INTO `sys_captcha` (`uuid`, `code`, `expire_time`) VALUES ('3567da11-f3b8-4c14-8887-b562dd402d9d', 'p7ef8', NULL);
INSERT INTO `sys_captcha` (`uuid`, `code`, `expire_time`) VALUES ('359fabbf-ca2d-4f90-95a0-6171d76bc7eb', '5ndwb', NULL);
INSERT INTO `sys_captcha` (`uuid`, `code`, `expire_time`) VALUES ('36f4bee3-3dba-4664-a8be-8cf8a1762c9f', 'gdgp2', NULL);
INSERT INTO `sys_captcha` (`uuid`, `code`, `expire_time`) VALUES ('3a582e7d-79e7-4066-896c-e57bb6849199', 'n2pcn', NULL);
INSERT INTO `sys_captcha` (`uuid`, `code`, `expire_time`) VALUES ('3a8c1406-c1ce-4666-8c2b-27aee71ee830', 'wm826', NULL);
INSERT INTO `sys_captcha` (`uuid`, `code`, `expire_time`) VALUES ('3a911d74-02d4-40aa-846f-aaac96f42a84', 'gnyxd', NULL);
INSERT INTO `sys_captcha` (`uuid`, `code`, `expire_time`) VALUES ('3e0d92af-fd1f-47af-86d8-ddd98c926ca6', 'f86bm', NULL);
INSERT INTO `sys_captcha` (`uuid`, `code`, `expire_time`) VALUES ('3f886555-3c22-4a70-8790-22ccfc8949ee', 'nnmm4', NULL);
INSERT INTO `sys_captcha` (`uuid`, `code`, `expire_time`) VALUES ('4013f0a4-9829-4c5e-9888-caf83ff26acc', 'b8pnw', NULL);
INSERT INTO `sys_captcha` (`uuid`, `code`, `expire_time`) VALUES ('40e2c424-d281-4796-8715-e593c61ee631', 'w65n7', NULL);
INSERT INTO `sys_captcha` (`uuid`, `code`, `expire_time`) VALUES ('40ed8931-acb5-41fa-8d92-feddc5996cab', 'c25aw', NULL);
INSERT INTO `sys_captcha` (`uuid`, `code`, `expire_time`) VALUES ('428a4da6-53e9-43dc-8fac-cc62665e5457', 'axdbd', NULL);
INSERT INTO `sys_captcha` (`uuid`, `code`, `expire_time`) VALUES ('43a0a69c-19f8-425a-8e6e-cccdeb9d7035', 'bw8y6', NULL);
INSERT INTO `sys_captcha` (`uuid`, `code`, `expire_time`) VALUES ('43f4b1aa-f432-4e94-a450-eee12c4ce138', 'cwgef', NULL);
INSERT INTO `sys_captcha` (`uuid`, `code`, `expire_time`) VALUES ('4506754d-93e8-4047-9e2f-d2fc9295aa0f', 'bxcam', NULL);
INSERT INTO `sys_captcha` (`uuid`, `code`, `expire_time`) VALUES ('45b73537-f23f-4a48-afa1-e9d7b6dc3bcf', 'ew3g7', NULL);
INSERT INTO `sys_captcha` (`uuid`, `code`, `expire_time`) VALUES ('48087cb4-83b9-4d68-8dc7-2fb61f1a42cc', 'f26yn', NULL);
INSERT INTO `sys_captcha` (`uuid`, `code`, `expire_time`) VALUES ('4a0786da-2e09-4708-83c6-628aeaa0a6c0', 'n33nb', NULL);
INSERT INTO `sys_captcha` (`uuid`, `code`, `expire_time`) VALUES ('50aa6656-121e-4f0e-804f-29352f7ce7ec', '6mc33', NULL);
INSERT INTO `sys_captcha` (`uuid`, `code`, `expire_time`) VALUES ('522ef5cf-ef0e-4d22-976d-421af46caf55', '8d3dd', NULL);
INSERT INTO `sys_captcha` (`uuid`, `code`, `expire_time`) VALUES ('56482b82-b77f-4c58-81a1-6e6617d54a6d', '66f57', NULL);
INSERT INTO `sys_captcha` (`uuid`, `code`, `expire_time`) VALUES ('590f9a3d-0235-4ecc-a2ff-a5026624bcc2', 'cxda2', NULL);
INSERT INTO `sys_captcha` (`uuid`, `code`, `expire_time`) VALUES ('59ca8221-d7d6-4e08-9fcd-8dd4e4180291', 'dpf4y', NULL);
INSERT INTO `sys_captcha` (`uuid`, `code`, `expire_time`) VALUES ('59ef9598-0a61-485a-8a72-0d49f7df4979', '5yawf', NULL);
INSERT INTO `sys_captcha` (`uuid`, `code`, `expire_time`) VALUES ('5afb71ec-1ac0-4c5e-8637-027c01ac8408', '44fnp', NULL);
INSERT INTO `sys_captcha` (`uuid`, `code`, `expire_time`) VALUES ('5b4da665-996a-47d6-9640-7740a9f51390', 'agben', NULL);
INSERT INTO `sys_captcha` (`uuid`, `code`, `expire_time`) VALUES ('5de757d3-f7de-4ef1-92c5-e018cfb842c5', '7m3cd', NULL);
INSERT INTO `sys_captcha` (`uuid`, `code`, `expire_time`) VALUES ('5ff471ad-a02b-416e-987a-f5788e3b8b0a', '553g6', NULL);
INSERT INTO `sys_captcha` (`uuid`, `code`, `expire_time`) VALUES ('62359a8e-ee3b-4da5-b7e3-0824eca0194d', 'cge87', NULL);
INSERT INTO `sys_captcha` (`uuid`, `code`, `expire_time`) VALUES ('641396ac-a6ca-4f87-97a4-7aa5bc3dba0b', '8neda', NULL);
INSERT INTO `sys_captcha` (`uuid`, `code`, `expire_time`) VALUES ('65291aed-0fb8-4433-8201-e69e9e0f4a38', 'cf3xc', NULL);
INSERT INTO `sys_captcha` (`uuid`, `code`, `expire_time`) VALUES ('6635b2e5-eb21-4a4b-b2e6-2e28e57aee9c', '2dxwd', NULL);
INSERT INTO `sys_captcha` (`uuid`, `code`, `expire_time`) VALUES ('66db9559-1ce8-465b-83ae-c4b69d22ea4c', 'x42y8', NULL);
INSERT INTO `sys_captcha` (`uuid`, `code`, `expire_time`) VALUES ('682fe092-1192-4d04-8971-79bcfda3ca17', '4f8gy', NULL);
INSERT INTO `sys_captcha` (`uuid`, `code`, `expire_time`) VALUES ('690559bf-9c86-40b8-8837-91d7e0dd40fb', 'px3nw', NULL);
INSERT INTO `sys_captcha` (`uuid`, `code`, `expire_time`) VALUES ('6a667b13-eab4-4975-953c-2847ff486ddc', '28py4', NULL);
INSERT INTO `sys_captcha` (`uuid`, `code`, `expire_time`) VALUES ('6bdf2102-4999-486c-87ef-4fc96fe0657c', 'bd4p7', NULL);
INSERT INTO `sys_captcha` (`uuid`, `code`, `expire_time`) VALUES ('6c5fd47f-69d4-4314-89ab-80948037f8ed', '2cnc7', NULL);
INSERT INTO `sys_captcha` (`uuid`, `code`, `expire_time`) VALUES ('71ad09f6-b38e-4c56-aa49-5130938d15e3', 'd5xmn', NULL);
INSERT INTO `sys_captcha` (`uuid`, `code`, `expire_time`) VALUES ('7378a06a-34dd-4976-8a9c-0d7c826dcf95', '4cmge', NULL);
INSERT INTO `sys_captcha` (`uuid`, `code`, `expire_time`) VALUES ('74ac43df-33af-4425-8956-c8a38f35e7e7', 'p38n5', NULL);
INSERT INTO `sys_captcha` (`uuid`, `code`, `expire_time`) VALUES ('75a96af6-9462-45dd-8c8f-566cdd52169c', 'a8x7b', NULL);
INSERT INTO `sys_captcha` (`uuid`, `code`, `expire_time`) VALUES ('7c0cd374-ffa1-4bec-827a-08691ebc229d', 'w8cmn', NULL);
INSERT INTO `sys_captcha` (`uuid`, `code`, `expire_time`) VALUES ('7ceb0b4a-395e-43bd-86b3-b36e04bd8a38', '27fwp', NULL);
INSERT INTO `sys_captcha` (`uuid`, `code`, `expire_time`) VALUES ('7e1ae329-41a4-4d84-b45a-dd16fce7cbfe', 'md6x3', NULL);
INSERT INTO `sys_captcha` (`uuid`, `code`, `expire_time`) VALUES ('7ee48c67-09a6-4063-9714-7fee1cc5f599', '37cp7', NULL);
INSERT INTO `sys_captcha` (`uuid`, `code`, `expire_time`) VALUES ('805d6df5-5900-4f76-81d7-ca22b7d5b0b7', '8d24p', NULL);
INSERT INTO `sys_captcha` (`uuid`, `code`, `expire_time`) VALUES ('81d92a2f-787a-4fab-85a8-b23754771d12', '2cnxw', NULL);
INSERT INTO `sys_captcha` (`uuid`, `code`, `expire_time`) VALUES ('88d1e325-7594-4f59-b98f-141b8e202d85', 'bcwey', NULL);
INSERT INTO `sys_captcha` (`uuid`, `code`, `expire_time`) VALUES ('8996f43c-3252-4687-814a-a9f01f755f71', '4nnbe', NULL);
INSERT INTO `sys_captcha` (`uuid`, `code`, `expire_time`) VALUES ('8c632eb2-5f09-4ea5-866c-5ccf6fa32e9b', 'nax3x', NULL);
INSERT INTO `sys_captcha` (`uuid`, `code`, `expire_time`) VALUES ('8e479740-1b0a-49cc-a137-61dc1284be06', '2naa2', NULL);
INSERT INTO `sys_captcha` (`uuid`, `code`, `expire_time`) VALUES ('905ef6a9-128e-4ced-8e28-e759c6c67aef', 'bw38d', NULL);
INSERT INTO `sys_captcha` (`uuid`, `code`, `expire_time`) VALUES ('92eb0459-1173-42a0-81b7-f39be6f5c549', 'f4ngd', NULL);
INSERT INTO `sys_captcha` (`uuid`, `code`, `expire_time`) VALUES ('9674e1cc-6aed-4ec2-89a5-883453e6026f', '3mn7p', NULL);
INSERT INTO `sys_captcha` (`uuid`, `code`, `expire_time`) VALUES ('97091735-a3fc-45cf-8725-040103b4a9e7', 'ng7m2', NULL);
INSERT INTO `sys_captcha` (`uuid`, `code`, `expire_time`) VALUES ('97c0ed4fc71441af8880d9dcc3ed0494', 'a4maf', NULL);
INSERT INTO `sys_captcha` (`uuid`, `code`, `expire_time`) VALUES ('989cf65a-5cdd-44ab-8f17-3a601fdb505a', 'f258n', NULL);
INSERT INTO `sys_captcha` (`uuid`, `code`, `expire_time`) VALUES ('99b4ec28-f212-4b62-8b16-9985e94c6df4', 'b5xe6', NULL);
INSERT INTO `sys_captcha` (`uuid`, `code`, `expire_time`) VALUES ('99b8fc6c-54d9-4622-b797-ebb1b8be3d9b', '425yb', NULL);
INSERT INTO `sys_captcha` (`uuid`, `code`, `expire_time`) VALUES ('99cf8ea2-d0de-4fa0-9253-02908d03ed9a', 'yd5p6', NULL);
INSERT INTO `sys_captcha` (`uuid`, `code`, `expire_time`) VALUES ('9a8f5a5d-e78f-4131-8320-ff546f75812a', 'yn58g', NULL);
INSERT INTO `sys_captcha` (`uuid`, `code`, `expire_time`) VALUES ('9b120928-155f-4b62-bf28-22f84f1e2f3b', '72emy', NULL);
INSERT INTO `sys_captcha` (`uuid`, `code`, `expire_time`) VALUES ('9b65c85f-f8f2-4cfe-accd-edf24069cc14', 'n342e', NULL);
INSERT INTO `sys_captcha` (`uuid`, `code`, `expire_time`) VALUES ('9b893965-9f09-4fc9-8ae8-36caf43c7eaa', '7fnda', NULL);
INSERT INTO `sys_captcha` (`uuid`, `code`, `expire_time`) VALUES ('9cc40d2c-233f-484b-89e5-586bd8e546e4', 'fwfyg', NULL);
INSERT INTO `sys_captcha` (`uuid`, `code`, `expire_time`) VALUES ('9ee3ae87-fc66-49c8-84bd-0db6b6d86821', 'gybnd', NULL);
INSERT INTO `sys_captcha` (`uuid`, `code`, `expire_time`) VALUES ('a188b272-284a-4a7f-a818-5e2ade3e72df', '5ymm4', NULL);
INSERT INTO `sys_captcha` (`uuid`, `code`, `expire_time`) VALUES ('a1e1f5f4-0de6-494b-824d-7d71ea53c160', 'fcpw8', NULL);
INSERT INTO `sys_captcha` (`uuid`, `code`, `expire_time`) VALUES ('a5067a1c-a5f1-48bc-b19c-7f49f9e6ebf4', '25bgg', NULL);
INSERT INTO `sys_captcha` (`uuid`, `code`, `expire_time`) VALUES ('a6da322c-b145-4150-90f9-9ec5707f6ab5', '6d5w3', NULL);
INSERT INTO `sys_captcha` (`uuid`, `code`, `expire_time`) VALUES ('a72df748-b1fc-40c3-8c53-96c469e3c815', '7ea8m', NULL);
INSERT INTO `sys_captcha` (`uuid`, `code`, `expire_time`) VALUES ('ab541d50-7b3c-4310-8096-a7f2b8a1e796', 'nwpng', NULL);
INSERT INTO `sys_captcha` (`uuid`, `code`, `expire_time`) VALUES ('acfc842f-d478-4477-84c4-0e1165e2b0de', 'w8npe', NULL);
INSERT INTO `sys_captcha` (`uuid`, `code`, `expire_time`) VALUES ('ad6ee833-2e1c-4a63-874d-897942d5613f', 'c4a2y', NULL);
INSERT INTO `sys_captcha` (`uuid`, `code`, `expire_time`) VALUES ('af5543fa-794f-4a19-8d8b-e969a2c8afda', 'cfnxe', NULL);
INSERT INTO `sys_captcha` (`uuid`, `code`, `expire_time`) VALUES ('af938932-899b-4004-83f3-3600deaf2ca5', '54d7n', NULL);
INSERT INTO `sys_captcha` (`uuid`, `code`, `expire_time`) VALUES ('b1ef6325-be80-4c79-8150-158906f5f873', 'xe65p', NULL);
INSERT INTO `sys_captcha` (`uuid`, `code`, `expire_time`) VALUES ('b2d12d43-ce3d-4123-af69-0f4e5a2a1187', 'efn36', NULL);
INSERT INTO `sys_captcha` (`uuid`, `code`, `expire_time`) VALUES ('b3e4380d-e9ee-44db-83da-f3fcd6864c69', '4m28x', NULL);
INSERT INTO `sys_captcha` (`uuid`, `code`, `expire_time`) VALUES ('b3f80318-efd8-4f8d-8806-ee2f4fc58169', '82f62', NULL);
INSERT INTO `sys_captcha` (`uuid`, `code`, `expire_time`) VALUES ('b48718ee-0bfa-470a-8a20-07a05e3fbc29', '7pbcd', NULL);
INSERT INTO `sys_captcha` (`uuid`, `code`, `expire_time`) VALUES ('b6c48d46-89a0-4578-9961-ba3d1490136c', 'epn3m', NULL);
INSERT INTO `sys_captcha` (`uuid`, `code`, `expire_time`) VALUES ('b6d606ba-db1b-4c7f-849e-de57edec9f97', 'nnwgx', NULL);
INSERT INTO `sys_captcha` (`uuid`, `code`, `expire_time`) VALUES ('bb24b2bb-3660-4540-986e-58565954572d', '67wp5', NULL);
INSERT INTO `sys_captcha` (`uuid`, `code`, `expire_time`) VALUES ('bc7f47a8-30d8-4020-bc3c-00d5ebb7fa96', '8nnxp', NULL);
INSERT INTO `sys_captcha` (`uuid`, `code`, `expire_time`) VALUES ('bd19f06c-153c-4038-9308-0369b954204f', 'g4wd4', NULL);
INSERT INTO `sys_captcha` (`uuid`, `code`, `expire_time`) VALUES ('bdf1c1d9-f1ed-447e-a7d7-93c4fbada862', 'd5en5', NULL);
INSERT INTO `sys_captcha` (`uuid`, `code`, `expire_time`) VALUES ('bdf1d06c-b8a8-49b0-8c63-49324677436b', 'a3564', NULL);
INSERT INTO `sys_captcha` (`uuid`, `code`, `expire_time`) VALUES ('bdf92da8-b594-4a8f-9424-112283b40470', 'b8466', NULL);
INSERT INTO `sys_captcha` (`uuid`, `code`, `expire_time`) VALUES ('c329f306-5fdf-45e0-8b13-1d4e00475774', 'namdw', NULL);
INSERT INTO `sys_captcha` (`uuid`, `code`, `expire_time`) VALUES ('c611faac-e5b2-49a9-8891-38fa7b29c059', 'c7y56', NULL);
INSERT INTO `sys_captcha` (`uuid`, `code`, `expire_time`) VALUES ('c8bf4e1f-0d99-46ee-a351-1d7b86592469', 'bfwy3', NULL);
INSERT INTO `sys_captcha` (`uuid`, `code`, `expire_time`) VALUES ('c981525c-0690-41b0-8404-981a35b57a06', '83x57', NULL);
INSERT INTO `sys_captcha` (`uuid`, `code`, `expire_time`) VALUES ('cada7d3f-e61a-4d9e-a534-2f1cd3496cf0', 'd6w6m', NULL);
INSERT INTO `sys_captcha` (`uuid`, `code`, `expire_time`) VALUES ('ce84e6ac-101c-4fb3-9dd6-cbf7ffd585d1', '2ycfm', NULL);
INSERT INTO `sys_captcha` (`uuid`, `code`, `expire_time`) VALUES ('d0856515-8273-4db6-8e8e-2d524bfb2ed1', 'f2ebb', NULL);
INSERT INTO `sys_captcha` (`uuid`, `code`, `expire_time`) VALUES ('d0f38337-cfdd-4711-8b61-9f5683a5bcc5', '7c8pg', NULL);
INSERT INTO `sys_captcha` (`uuid`, `code`, `expire_time`) VALUES ('d1d20452-ae88-4876-868d-94bad5a47604', 'n3f7p', NULL);
INSERT INTO `sys_captcha` (`uuid`, `code`, `expire_time`) VALUES ('d35f1ceb-393c-4d96-8fd5-1745d44c596a', 'w6nde', NULL);
INSERT INTO `sys_captcha` (`uuid`, `code`, `expire_time`) VALUES ('d6f1ea64-7a94-4fe3-866c-d902942602fd', '346pf', NULL);
INSERT INTO `sys_captcha` (`uuid`, `code`, `expire_time`) VALUES ('d75f7c50-e84e-4aac-8c23-fc149e85b5b4', '4ny3m', NULL);
INSERT INTO `sys_captcha` (`uuid`, `code`, `expire_time`) VALUES ('d80995ac-4b0b-4009-a69d-cdd84f3803bb', '46w84', NULL);
INSERT INTO `sys_captcha` (`uuid`, `code`, `expire_time`) VALUES ('d9bec8bd-cac7-4048-97ef-a9327278d372', 'p3gdn', NULL);
INSERT INTO `sys_captcha` (`uuid`, `code`, `expire_time`) VALUES ('db22e765-100b-460f-af6e-c1fa8bc61422', '32nny', NULL);
INSERT INTO `sys_captcha` (`uuid`, `code`, `expire_time`) VALUES ('dc5af588-53fc-4656-af04-311d93e104ca', '2f2p6', NULL);
INSERT INTO `sys_captcha` (`uuid`, `code`, `expire_time`) VALUES ('dcfb7c2a-e747-422e-8a7e-c56349798a0f', 'm6b86', NULL);
INSERT INTO `sys_captcha` (`uuid`, `code`, `expire_time`) VALUES ('dd66f94b-afeb-427b-8dde-f6328dc50e4d', 'pwbe7', NULL);
INSERT INTO `sys_captcha` (`uuid`, `code`, `expire_time`) VALUES ('de862152-dd8d-4a01-9b0f-010bf1b129df', 'p8nfc', NULL);
INSERT INTO `sys_captcha` (`uuid`, `code`, `expire_time`) VALUES ('dec59533-3847-4c7c-a98b-f83c1bf8455d', 'n23ye', NULL);
INSERT INTO `sys_captcha` (`uuid`, `code`, `expire_time`) VALUES ('e3c08c98-4a64-45af-ab99-bb197cac3d17', 'nmx7w', NULL);
INSERT INTO `sys_captcha` (`uuid`, `code`, `expire_time`) VALUES ('e78675cb-eef5-4506-a14d-84a8ee6b598d', '3c3nc', NULL);
INSERT INTO `sys_captcha` (`uuid`, `code`, `expire_time`) VALUES ('ea941c29-0af8-450e-8cb3-3a151fcf3b96', 'w8dmc', NULL);
INSERT INTO `sys_captcha` (`uuid`, `code`, `expire_time`) VALUES ('ea9b1ddc-791f-4a32-b703-d504550bd3fd', 'dm4xd', NULL);
INSERT INTO `sys_captcha` (`uuid`, `code`, `expire_time`) VALUES ('ee81c633-be19-46a8-96b9-b543adfbf5d2', 'c7c22', NULL);
INSERT INTO `sys_captcha` (`uuid`, `code`, `expire_time`) VALUES ('f24a998e-b346-4c03-94ee-6442b86c82d0', 'y8yaw', NULL);
INSERT INTO `sys_captcha` (`uuid`, `code`, `expire_time`) VALUES ('f620dc38-7fac-4a5a-baaf-45273e8da125', 'ygdcy', NULL);
INSERT INTO `sys_captcha` (`uuid`, `code`, `expire_time`) VALUES ('fa5236a6-10b7-4c71-9c0e-cf4509c3c9e3', 'ww6pf', NULL);
INSERT INTO `sys_captcha` (`uuid`, `code`, `expire_time`) VALUES ('fce5faea-25c8-4ee7-8676-18aa0799379d', 'fmc2n', NULL);
COMMIT;

-- ----------------------------
-- Table structure for sys_config
-- ----------------------------
DROP TABLE IF EXISTS `sys_config`;
CREATE TABLE `sys_config` (
  `id` int NOT NULL AUTO_INCREMENT,
  `param_key` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT 'key',
  `param_value` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT 'value',
  `status` tinyint DEFAULT '1' COMMENT '状态   0：隐藏   1：显示',
  `remark` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE KEY `param_key` (`param_key`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci ROW_FORMAT=DYNAMIC COMMENT='系统配置信息表';

-- ----------------------------
-- Records of sys_config
-- ----------------------------
BEGIN;
COMMIT;

-- ----------------------------
-- Table structure for sys_log
-- ----------------------------
DROP TABLE IF EXISTS `sys_log`;
CREATE TABLE `sys_log` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `username` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '用户名',
  `operation` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '用户操作',
  `method` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '请求方法',
  `params` varchar(5000) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '请求参数',
  `time` bigint NOT NULL COMMENT '执行时长(毫秒)',
  `ip` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT 'IP地址',
  `create_date` datetime DEFAULT NULL COMMENT '创建时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci ROW_FORMAT=DYNAMIC COMMENT='系统日志';

-- ----------------------------
-- Records of sys_log
-- ----------------------------
BEGIN;
COMMIT;

-- ----------------------------
-- Table structure for sys_menu
-- ----------------------------
DROP TABLE IF EXISTS `sys_menu`;
CREATE TABLE `sys_menu` (
  `menu_id` int NOT NULL AUTO_INCREMENT,
  `parent_id` int NOT NULL DEFAULT '0' COMMENT '父菜单ID，一级菜单为0',
  `name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '菜单名称',
  `url` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '菜单URL',
  `perms` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '授权(多个用逗号分隔，如：user:list,user:create)',
  `type` int NOT NULL DEFAULT '0' COMMENT '类型   0：目录   1：菜单   2：按钮',
  `icon` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL DEFAULT '' COMMENT '菜单图标',
  `order_num` int NOT NULL DEFAULT '0' COMMENT '排序',
  PRIMARY KEY (`menu_id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=33 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci ROW_FORMAT=DYNAMIC COMMENT='菜单管理';

-- ----------------------------
-- Records of sys_menu
-- ----------------------------
BEGIN;
INSERT INTO `sys_menu` (`menu_id`, `parent_id`, `name`, `url`, `perms`, `type`, `icon`, `order_num`) VALUES (1, 0, '系统管理', '', '', 0, 'system', 0);
INSERT INTO `sys_menu` (`menu_id`, `parent_id`, `name`, `url`, `perms`, `type`, `icon`, `order_num`) VALUES (2, 1, '管理员列表', '/sys/user', '', 1, 'admin', 1);
INSERT INTO `sys_menu` (`menu_id`, `parent_id`, `name`, `url`, `perms`, `type`, `icon`, `order_num`) VALUES (3, 1, '角色管理', '/sys/role', '', 1, 'role', 2);
INSERT INTO `sys_menu` (`menu_id`, `parent_id`, `name`, `url`, `perms`, `type`, `icon`, `order_num`) VALUES (4, 1, '菜单管理', '/sys/menu', '', 1, 'menu', 3);
INSERT INTO `sys_menu` (`menu_id`, `parent_id`, `name`, `url`, `perms`, `type`, `icon`, `order_num`) VALUES (5, 1, 'SQL监控', '/druid/sql.html', '', 1, 'sql', 4);
INSERT INTO `sys_menu` (`menu_id`, `parent_id`, `name`, `url`, `perms`, `type`, `icon`, `order_num`) VALUES (6, 1, '定时任务', '/job/schedule', '', 1, 'job', 5);
INSERT INTO `sys_menu` (`menu_id`, `parent_id`, `name`, `url`, `perms`, `type`, `icon`, `order_num`) VALUES (7, 6, '查看', '', 'sys:schedule:list,sys:schedule:info', 2, '', 0);
INSERT INTO `sys_menu` (`menu_id`, `parent_id`, `name`, `url`, `perms`, `type`, `icon`, `order_num`) VALUES (8, 6, '新增', '', 'sys:schedule:save', 2, '', 0);
INSERT INTO `sys_menu` (`menu_id`, `parent_id`, `name`, `url`, `perms`, `type`, `icon`, `order_num`) VALUES (9, 6, '修改', '', 'sys:schedule:update', 2, '', 0);
INSERT INTO `sys_menu` (`menu_id`, `parent_id`, `name`, `url`, `perms`, `type`, `icon`, `order_num`) VALUES (10, 6, '删除', '', 'sys:schedule:delete', 2, '', 0);
INSERT INTO `sys_menu` (`menu_id`, `parent_id`, `name`, `url`, `perms`, `type`, `icon`, `order_num`) VALUES (11, 6, '暂停', '', 'sys:schedule:pause', 2, '', 0);
INSERT INTO `sys_menu` (`menu_id`, `parent_id`, `name`, `url`, `perms`, `type`, `icon`, `order_num`) VALUES (12, 6, '恢复', '', 'sys:schedule:resume', 2, '', 0);
INSERT INTO `sys_menu` (`menu_id`, `parent_id`, `name`, `url`, `perms`, `type`, `icon`, `order_num`) VALUES (13, 6, '立即执行', '', 'sys:schedule:run', 2, '', 0);
INSERT INTO `sys_menu` (`menu_id`, `parent_id`, `name`, `url`, `perms`, `type`, `icon`, `order_num`) VALUES (14, 6, '日志列表', '', 'sys:schedule:log', 2, '', 0);
INSERT INTO `sys_menu` (`menu_id`, `parent_id`, `name`, `url`, `perms`, `type`, `icon`, `order_num`) VALUES (15, 2, '查看', '', 'sys:user:list,sys:user:info', 2, '', 0);
INSERT INTO `sys_menu` (`menu_id`, `parent_id`, `name`, `url`, `perms`, `type`, `icon`, `order_num`) VALUES (16, 2, '新增', '', 'sys:user:save,sys:role:select', 2, '', 0);
INSERT INTO `sys_menu` (`menu_id`, `parent_id`, `name`, `url`, `perms`, `type`, `icon`, `order_num`) VALUES (17, 2, '修改', '', 'sys:user:update,sys:role:select', 2, '', 0);
INSERT INTO `sys_menu` (`menu_id`, `parent_id`, `name`, `url`, `perms`, `type`, `icon`, `order_num`) VALUES (18, 2, '删除', '', 'sys:user:delete', 2, '', 0);
INSERT INTO `sys_menu` (`menu_id`, `parent_id`, `name`, `url`, `perms`, `type`, `icon`, `order_num`) VALUES (19, 3, '查看', '', 'sys:role:list,sys:role:info', 2, '', 0);
INSERT INTO `sys_menu` (`menu_id`, `parent_id`, `name`, `url`, `perms`, `type`, `icon`, `order_num`) VALUES (20, 3, '新增', '', 'sys:role:save,sys:menu:list', 2, '', 0);
INSERT INTO `sys_menu` (`menu_id`, `parent_id`, `name`, `url`, `perms`, `type`, `icon`, `order_num`) VALUES (21, 3, '修改', '', 'sys:role:update,sys:menu:list', 2, '', 0);
INSERT INTO `sys_menu` (`menu_id`, `parent_id`, `name`, `url`, `perms`, `type`, `icon`, `order_num`) VALUES (22, 3, '删除', '', 'sys:role:delete', 2, '', 0);
INSERT INTO `sys_menu` (`menu_id`, `parent_id`, `name`, `url`, `perms`, `type`, `icon`, `order_num`) VALUES (23, 4, '查看', '', 'sys:menu:list,sys:menu:info', 2, '', 0);
INSERT INTO `sys_menu` (`menu_id`, `parent_id`, `name`, `url`, `perms`, `type`, `icon`, `order_num`) VALUES (24, 4, '新增', '', 'sys:menu:save,sys:menu:select', 2, '', 0);
INSERT INTO `sys_menu` (`menu_id`, `parent_id`, `name`, `url`, `perms`, `type`, `icon`, `order_num`) VALUES (25, 4, '修改', '', 'sys:menu:update,sys:menu:select', 2, '', 0);
INSERT INTO `sys_menu` (`menu_id`, `parent_id`, `name`, `url`, `perms`, `type`, `icon`, `order_num`) VALUES (26, 4, '删除', '', 'sys:menu:delete', 2, '', 0);
INSERT INTO `sys_menu` (`menu_id`, `parent_id`, `name`, `url`, `perms`, `type`, `icon`, `order_num`) VALUES (27, 1, '参数管理', 'sys/config', 'sys:config:list,sys:config:info,sys:config:save,sys:config:update,sys:config:delete', 1, 'config', 6);
INSERT INTO `sys_menu` (`menu_id`, `parent_id`, `name`, `url`, `perms`, `type`, `icon`, `order_num`) VALUES (29, 1, '系统日志', 'sys/log', 'sys:log:list', 1, 'log', 7);
INSERT INTO `sys_menu` (`menu_id`, `parent_id`, `name`, `url`, `perms`, `type`, `icon`, `order_num`) VALUES (30, 1, '文件上传', 'oss/oss', 'sys:oss:all', 1, 'oss', 6);
INSERT INTO `sys_menu` (`menu_id`, `parent_id`, `name`, `url`, `perms`, `type`, `icon`, `order_num`) VALUES (31, 0, '商品系统', '', '', 0, '', 0);
INSERT INTO `sys_menu` (`menu_id`, `parent_id`, `name`, `url`, `perms`, `type`, `icon`, `order_num`) VALUES (32, 31, '分类管理', 'product/category', 'pms:cat:list', 0, '', 0);
COMMIT;

-- ----------------------------
-- Table structure for sys_oss
-- ----------------------------
DROP TABLE IF EXISTS `sys_oss`;
CREATE TABLE `sys_oss` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `url` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT 'URL地址',
  `create_date` datetime DEFAULT NULL COMMENT '创建时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci ROW_FORMAT=DYNAMIC COMMENT='文件上传';

-- ----------------------------
-- Records of sys_oss
-- ----------------------------
BEGIN;
COMMIT;

-- ----------------------------
-- Table structure for sys_role
-- ----------------------------
DROP TABLE IF EXISTS `sys_role`;
CREATE TABLE `sys_role` (
  `role_id` int NOT NULL AUTO_INCREMENT,
  `role_name` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '角色名称',
  `remark` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL DEFAULT '' COMMENT '备注',
  `insert_user` int NOT NULL DEFAULT '0' COMMENT '创建者ID',
  `insert_time` timestamp NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`role_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci ROW_FORMAT=DYNAMIC COMMENT='角色';

-- ----------------------------
-- Records of sys_role
-- ----------------------------
BEGIN;
COMMIT;

-- ----------------------------
-- Table structure for sys_role_menu
-- ----------------------------
DROP TABLE IF EXISTS `sys_role_menu`;
CREATE TABLE `sys_role_menu` (
  `id` int NOT NULL AUTO_INCREMENT,
  `role_id` int NOT NULL COMMENT '角色ID',
  `menu_id` int NOT NULL COMMENT '菜单ID',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci ROW_FORMAT=DYNAMIC COMMENT='角色与菜单对应关系';

-- ----------------------------
-- Records of sys_role_menu
-- ----------------------------
BEGIN;
COMMIT;

-- ----------------------------
-- Table structure for sys_user
-- ----------------------------
DROP TABLE IF EXISTS `sys_user`;
CREATE TABLE `sys_user` (
  `user_id` int NOT NULL AUTO_INCREMENT,
  `username` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '用户名',
  `password` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '密码',
  `salt` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '盐',
  `email` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL DEFAULT '' COMMENT '邮箱',
  `mobile` varchar(13) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL DEFAULT '' COMMENT '手机号',
  `status` tinyint NOT NULL DEFAULT '0' COMMENT '状态  0：禁用   1：正常',
  `insert_user` int DEFAULT '0' COMMENT '创建者ID',
  `insert_time` timestamp NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`user_id`) USING BTREE,
  UNIQUE KEY `username` (`username`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci ROW_FORMAT=DYNAMIC COMMENT='系统用户';

-- ----------------------------
-- Records of sys_user
-- ----------------------------
BEGIN;
INSERT INTO `sys_user` (`user_id`, `username`, `password`, `salt`, `email`, `mobile`, `status`, `insert_user`, `insert_time`) VALUES (1, 'admin', '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', 'YzcmCZNvbXocrsz9dm8e', 'root@renren.io', '13612345678', 1, 1, '2016-11-11 11:11:11');
COMMIT;

-- ----------------------------
-- Table structure for sys_user_role
-- ----------------------------
DROP TABLE IF EXISTS `sys_user_role`;
CREATE TABLE `sys_user_role` (
  `id` int NOT NULL AUTO_INCREMENT,
  `user_id` int NOT NULL COMMENT '用户ID',
  `role_id` int NOT NULL COMMENT '角色ID',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci ROW_FORMAT=DYNAMIC COMMENT='用户与角色对应关系';

-- ----------------------------
-- Records of sys_user_role
-- ----------------------------
BEGIN;
COMMIT;

SET FOREIGN_KEY_CHECKS = 1;
