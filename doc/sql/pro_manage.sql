/*
 Navicat Premium Dump SQL

 Source Server         : localhost
 Source Server Type    : MySQL
 Source Server Version : 80042 (8.0.42)
 Source Host           : localhost:3306
 Source Schema         : pro_manage

 Target Server Type    : MySQL
 Target Server Version : 80042 (8.0.42)
 File Encoding         : 65001

 Date: 12/01/2026 13:59:06
*/

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for project
-- ----------------------------
DROP TABLE IF EXISTS `project`;
CREATE TABLE `project`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '项目ID',
  `name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '项目名称',
  `description` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '项目描述',
  `cover` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '项目封面',
  `status` tinyint NULL DEFAULT 0 COMMENT '状态：0-未开始，1-进行中，2-已完成，3-已归档',
  `priority` tinyint NULL DEFAULT 1 COMMENT '优先级：1-低，2-中，3-高',
  `owner_id` bigint NOT NULL COMMENT '负责人ID',
  `start_time` date NULL DEFAULT NULL COMMENT '开始时间',
  `end_time` date NULL DEFAULT NULL COMMENT '截止时间',
  `deposit` decimal(10, 2) NULL DEFAULT NULL COMMENT '定金',
  `total_amount` decimal(10, 2) NULL DEFAULT NULL COMMENT '总金额',
  `progress` int NULL DEFAULT 0 COMMENT '进度百分比',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `create_by` bigint NULL DEFAULT NULL COMMENT '创建人',
  `update_by` bigint NULL DEFAULT NULL COMMENT '更新人',
  `deleted` tinyint NULL DEFAULT 0 COMMENT '逻辑删除',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_owner_id`(`owner_id` ASC) USING BTREE,
  INDEX `idx_status`(`status` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 8 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '项目表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of project
-- ----------------------------
INSERT INTO `project` VALUES (1, '12', '12', NULL, 2, 3, 1, '2026-01-08', '2026-01-09', 5000.00, 10000.00, 100, '2026-01-09 22:38:55', '2026-01-09 23:08:48', 1, 1, 1);
INSERT INTO `project` VALUES (2, '私域直播平台', '私域直播平台', NULL, 2, 2, 1, '2026-01-06', '2026-01-30', 29000.00, 58000.00, 100, '2026-01-09 23:06:57', '2026-01-12 12:48:38', 1, 1, 0);
INSERT INTO `project` VALUES (3, '酒店小程序开发', '酒店小程序开发', NULL, 0, 1, 1, '2025-12-31', '2026-01-30', 18000.00, 18000.00, 0, '2026-01-09 23:08:27', '2026-01-09 23:13:43', 1, 1, 0);
INSERT INTO `project` VALUES (4, '论文降重小程序项目', '论文降重小程序项目', NULL, 0, 2, 1, '2025-12-31', '2026-01-30', 5000.00, 12000.00, 0, '2026-01-09 23:09:34', '2026-01-09 23:09:34', 1, 1, 0);
INSERT INTO `project` VALUES (5, '多商户电商平台', '多商户电商平台', NULL, 0, 2, 1, '2026-01-08', '2026-01-30', 2000.00, 18000.00, 0, '2026-01-09 23:10:12', '2026-01-09 23:10:12', 1, 1, 0);
INSERT INTO `project` VALUES (6, '人才库小程序', '人才库小程序', NULL, 1, 3, 1, '2025-12-31', '2026-01-30', 5000.00, 8500.00, 50, '2026-01-09 23:10:45', '2026-01-12 12:50:10', 1, 1, 0);
INSERT INTO `project` VALUES (7, 'SEO网站开发', 'SEO网站开发', NULL, 1, 2, 1, '2026-01-10', '2026-01-16', 12500.00, 12500.00, 0, '2026-01-10 20:29:14', '2026-01-12 13:41:21', 1, 2, 0);

-- ----------------------------
-- Table structure for project_member
-- ----------------------------
DROP TABLE IF EXISTS `project_member`;
CREATE TABLE `project_member`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `project_id` bigint NOT NULL COMMENT '项目ID',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `role` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT 'member' COMMENT '角色：owner-负责人，admin-管理员，member-成员',
  `commission_rate` decimal(5, 2) NULL DEFAULT 0.00 COMMENT '提成比例(%)',
  `commission_amount` decimal(10, 2) NULL DEFAULT 0.00 COMMENT '提成金额',
  `payment_status` tinyint NULL DEFAULT 0 COMMENT '打款状态：0-未打款，1-已打款',
  `payment_time` datetime NULL DEFAULT NULL COMMENT '打款时间',
  `payment_remark` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '打款备注',
  `join_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '加入时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_project_user`(`project_id` ASC, `user_id` ASC) USING BTREE,
  INDEX `idx_project_id`(`project_id` ASC) USING BTREE,
  INDEX `idx_user_id`(`user_id` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 10 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '项目成员表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of project_member
-- ----------------------------
INSERT INTO `project_member` (`id`, `project_id`, `user_id`, `role`, `join_time`) VALUES
                                                                                      (2, 2, 1, 'owner', '2026-01-09 23:06:57'),
                                                                                      (3, 3, 1, 'owner', '2026-01-09 23:08:27'),
                                                                                      (4, 4, 1, 'owner', '2026-01-09 23:09:34'),
                                                                                      (5, 5, 1, 'owner', '2026-01-09 23:10:12'),
                                                                                      (6, 6, 1, 'owner', '2026-01-09 23:10:45'),
                                                                                      (7, 7, 1, 'owner', '2026-01-10 20:29:14'),
                                                                                      (8, 7, 2, 'member', '2026-01-12 13:23:36'),
                                                                                      (9, 6, 2, 'member', '2026-01-12 13:26:14');

-- ----------------------------
-- Table structure for sys_permission
-- ----------------------------
DROP TABLE IF EXISTS `sys_permission`;
CREATE TABLE `sys_permission`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '权限ID',
  `parent_id` bigint NULL DEFAULT 0 COMMENT '父级ID',
  `name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '权限名称',
  `type` tinyint NOT NULL COMMENT '类型：1-目录，2-菜单，3-按钮',
  `permission_code` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '权限编码',
  `path` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '路由路径',
  `component` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '组件路径',
  `icon` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '图标',
  `sort` int NULL DEFAULT 0 COMMENT '排序',
  `visible` tinyint NULL DEFAULT 1 COMMENT '是否显示：0-隐藏，1-显示',
  `status` tinyint NULL DEFAULT 1 COMMENT '状态：0-禁用，1-启用',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `create_by` bigint NULL DEFAULT NULL COMMENT '创建人',
  `update_by` bigint NULL DEFAULT NULL COMMENT '更新人',
  `deleted` tinyint NULL DEFAULT 0 COMMENT '逻辑删除',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 17 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '权限/菜单表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of sys_permission
-- ----------------------------
INSERT INTO `sys_permission` VALUES (1, 0, '仪表盘', 1, NULL, '/dashboard', 'dashboard/index', 'DashboardOutlined', 1, 1, 1, '2026-01-09 22:30:26', '2026-01-09 22:30:26', NULL, NULL, 0);
INSERT INTO `sys_permission` VALUES (2, 0, '项目管理', 1, NULL, '/project', NULL, 'ProjectOutlined', 2, 1, 1, '2026-01-09 22:30:26', '2026-01-09 22:30:26', NULL, NULL, 0);
INSERT INTO `sys_permission` VALUES (3, 0, '任务管理', 1, NULL, '/task', NULL, 'UnorderedListOutlined', 3, 1, 1, '2026-01-09 22:30:26', '2026-01-09 22:30:26', NULL, NULL, 0);
INSERT INTO `sys_permission` VALUES (4, 0, '数据统计', 1, NULL, '/statistics', NULL, 'BarChartOutlined', 4, 1, 1, '2026-01-09 22:30:26', '2026-01-09 22:30:26', NULL, NULL, 0);
INSERT INTO `sys_permission` VALUES (5, 0, '系统管理', 1, NULL, '/system', NULL, 'SettingsOutline', 5, 1, 1, '2026-01-09 22:30:26', '2026-01-09 22:30:26', NULL, NULL, 0);
INSERT INTO `sys_permission` VALUES (6, 2, '项目列表', 2, 'project:list', '/project/list', 'project/list', NULL, 1, 1, 1, '2026-01-09 22:30:26', '2026-01-09 22:30:26', NULL, NULL, 0);
INSERT INTO `sys_permission` VALUES (7, 2, '项目详情', 2, 'project:detail', '/project/detail/:id', 'project/detail', NULL, 2, 1, 1, '2026-01-09 22:30:26', '2026-01-09 22:30:26', NULL, NULL, 0);
INSERT INTO `sys_permission` VALUES (8, 3, '任务列表', 2, 'task:list', '/task/list', 'task/list', NULL, 1, 1, 1, '2026-01-09 22:30:26', '2026-01-09 22:30:26', NULL, NULL, 0);
INSERT INTO `sys_permission` VALUES (9, 3, '任务看板', 2, 'task:board', '/task/board', 'task/board', NULL, 2, 1, 1, '2026-01-09 22:30:26', '2026-01-09 22:30:26', NULL, NULL, 0);
INSERT INTO `sys_permission` VALUES (10, 3, '我的看板', 2, 'task:myboard', '/my-board', 'myBoard/index', NULL, 3, 1, 1, '2026-01-09 22:30:26', '2026-01-09 22:30:26', NULL, NULL, 0);
INSERT INTO `sys_permission` VALUES (11, 4, '项目统计', 2, 'statistics:project', '/statistics', 'statistics/index', NULL, 1, 1, 1, '2026-01-09 22:30:26', '2026-01-09 22:30:26', NULL, NULL, 0);
INSERT INTO `sys_permission` VALUES (12, 4, '工时统计', 2, 'statistics:workhours', '/work-hours', 'workHours/index', NULL, 2, 1, 1, '2026-01-09 22:30:26', '2026-01-09 22:30:26', NULL, NULL, 0);
INSERT INTO `sys_permission` VALUES (13, 4, '财务统计', 2, 'statistics:finance', '/finance', 'finance/index', NULL, 3, 1, 1, '2026-01-09 22:30:26', '2026-01-09 22:30:26', NULL, NULL, 0);
INSERT INTO `sys_permission` VALUES (14, 5, '用户管理', 2, 'system:user', '/system/user', 'system/user', NULL, 1, 1, 1, '2026-01-09 22:30:26', '2026-01-09 22:30:26', NULL, NULL, 0);
INSERT INTO `sys_permission` VALUES (15, 5, '角色管理', 2, 'system:role', '/system/role', 'system/role', NULL, 2, 1, 1, '2026-01-09 22:30:26', '2026-01-09 22:30:26', NULL, NULL, 0);
INSERT INTO `sys_permission` VALUES (16, 5, '菜单管理', 2, 'system:menu', '/system/menu', 'system/menu', NULL, 3, 1, 1, '2026-01-09 22:30:26', '2026-01-09 22:30:26', NULL, NULL, 0);

-- ----------------------------
-- Table structure for sys_role
-- ----------------------------
DROP TABLE IF EXISTS `sys_role`;
CREATE TABLE `sys_role`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '角色ID',
  `role_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '角色名称',
  `role_code` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '角色编码',
  `description` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '角色描述',
  `sort` int NULL DEFAULT 0 COMMENT '排序',
  `status` tinyint NULL DEFAULT 1 COMMENT '状态：0-禁用，1-启用',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `create_by` bigint NULL DEFAULT NULL COMMENT '创建人',
  `update_by` bigint NULL DEFAULT NULL COMMENT '更新人',
  `deleted` tinyint NULL DEFAULT 0 COMMENT '逻辑删除',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_role_code`(`role_code` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 4 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '角色表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of sys_role
-- ----------------------------
INSERT INTO `sys_role` VALUES (1, '超级管理员', 'admin', '系统超级管理员', 1, 1, '2026-01-09 22:30:26', '2026-01-09 22:30:26', NULL, NULL, 0);
INSERT INTO `sys_role` VALUES (2, '项目负责人', 'project_owner', '项目负责人', 2, 1, '2026-01-09 22:30:26', '2026-01-09 22:30:26', NULL, NULL, 0);
INSERT INTO `sys_role` VALUES (3, '普通成员', 'member', '普通成员', 3, 1, '2026-01-09 22:30:26', '2026-01-12 12:54:35', NULL, 1, 0);

-- ----------------------------
-- Table structure for sys_role_permission
-- ----------------------------
DROP TABLE IF EXISTS `sys_role_permission`;
CREATE TABLE `sys_role_permission`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `role_id` bigint NOT NULL COMMENT '角色ID',
  `permission_id` bigint NOT NULL COMMENT '权限ID',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_role_id`(`role_id` ASC) USING BTREE,
  INDEX `idx_permission_id`(`permission_id` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 27 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '角色权限关联表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of sys_role_permission
-- ----------------------------
INSERT INTO `sys_role_permission` VALUES (1, 1, 1);
INSERT INTO `sys_role_permission` VALUES (2, 1, 2);
INSERT INTO `sys_role_permission` VALUES (3, 1, 3);
INSERT INTO `sys_role_permission` VALUES (4, 1, 4);
INSERT INTO `sys_role_permission` VALUES (5, 1, 5);
INSERT INTO `sys_role_permission` VALUES (6, 1, 6);
INSERT INTO `sys_role_permission` VALUES (7, 1, 7);
INSERT INTO `sys_role_permission` VALUES (8, 1, 8);
INSERT INTO `sys_role_permission` VALUES (9, 1, 9);
INSERT INTO `sys_role_permission` VALUES (10, 1, 10);
INSERT INTO `sys_role_permission` VALUES (11, 1, 11);
INSERT INTO `sys_role_permission` VALUES (12, 1, 12);
INSERT INTO `sys_role_permission` VALUES (13, 1, 13);
INSERT INTO `sys_role_permission` VALUES (14, 1, 14);
INSERT INTO `sys_role_permission` VALUES (15, 1, 15);
INSERT INTO `sys_role_permission` VALUES (16, 1, 16);
INSERT INTO `sys_role_permission` VALUES (17, 3, 3);
INSERT INTO `sys_role_permission` VALUES (18, 3, 8);
INSERT INTO `sys_role_permission` VALUES (19, 3, 9);
INSERT INTO `sys_role_permission` VALUES (20, 3, 10);
INSERT INTO `sys_role_permission` VALUES (21, 3, 11);
INSERT INTO `sys_role_permission` VALUES (22, 3, 12);
INSERT INTO `sys_role_permission` VALUES (23, 3, 2);
INSERT INTO `sys_role_permission` VALUES (24, 3, 6);
INSERT INTO `sys_role_permission` VALUES (25, 3, 7);
INSERT INTO `sys_role_permission` VALUES (26, 3, 1);

-- ----------------------------
-- Table structure for sys_user
-- ----------------------------
DROP TABLE IF EXISTS `sys_user`;
CREATE TABLE `sys_user`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '用户ID',
  `username` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '用户名',
  `password` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '密码',
  `nickname` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '昵称',
  `avatar` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '头像',
  `email` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '邮箱',
  `phone` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '手机号',
  `gender` tinyint NULL DEFAULT 0 COMMENT '性别：0-未知，1-男，2-女',
  `status` tinyint NULL DEFAULT 1 COMMENT '状态：0-禁用，1-启用',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `create_by` bigint NULL DEFAULT NULL COMMENT '创建人',
  `update_by` bigint NULL DEFAULT NULL COMMENT '更新人',
  `deleted` tinyint NULL DEFAULT 0 COMMENT '逻辑删除',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_username`(`username` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 4 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '用户表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of sys_user
-- ----------------------------
INSERT INTO `sys_user` VALUES (1, 'admin', '$2a$10$0JKTpp9MPuRlLUmMY58iculJtvjMX4Q3.xvV8pX.s.VwdkLj4RcRW', '超级管理员', NULL, NULL, NULL, 0, 1, '2026-01-09 22:30:26', '2026-01-09 22:44:07', NULL, NULL, 0);
INSERT INTO `sys_user` VALUES (2, 'test', '$2a$10$0JKTpp9MPuRlLUmMY58iculJtvjMX4Q3.xvV8pX.s.VwdkLj4RcRW', 'test', NULL, '111@qq.com', '18888888888', 0, 1, '2026-01-09 23:35:30', '2026-01-11 00:23:01', 1, 1, 0);
INSERT INTO `sys_user` VALUES (3, 'mars', '$2a$10$nptQk1tqgI26z/VwWBpEY.v5YRj4LpSKxr7R4HO9TBY37cvXToh3m', 'mars', NULL, NULL, NULL, 0, 1, '2026-01-12 13:57:44', '2026-01-12 13:57:44', 1, 1, 0);

-- ----------------------------
-- Table structure for sys_user_role
-- ----------------------------
DROP TABLE IF EXISTS `sys_user_role`;
CREATE TABLE `sys_user_role`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `role_id` bigint NOT NULL COMMENT '角色ID',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_user_id`(`user_id` ASC) USING BTREE,
  INDEX `idx_role_id`(`role_id` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 4 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '用户角色关联表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of sys_user_role
-- ----------------------------
INSERT INTO `sys_user_role` VALUES (1, 1, 1);
INSERT INTO `sys_user_role` VALUES (2, 2, 3);
INSERT INTO `sys_user_role` VALUES (3, 3, 3);

-- ----------------------------
-- Table structure for task
-- ----------------------------
DROP TABLE IF EXISTS `task`;
CREATE TABLE `task`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '任务ID',
  `project_id` bigint NOT NULL COMMENT '所属项目ID',
  `parent_id` bigint NULL DEFAULT 0 COMMENT '父任务ID',
  `title` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '任务标题',
  `description` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '任务描述',
  `status` tinyint NULL DEFAULT 0 COMMENT '状态：0-待处理，1-进行中，2-已完成，3-已延期',
  `priority` tinyint NULL DEFAULT 1 COMMENT '优先级：1-低，2-中，3-高',
  `assignee_id` bigint NULL DEFAULT NULL COMMENT '负责人ID',
  `start_time` date NULL DEFAULT NULL COMMENT '开始时间',
  `end_time` date NULL DEFAULT NULL COMMENT '截止时间',
  `estimated_hours` decimal(10, 2) NULL DEFAULT NULL COMMENT '预估工时',
  `actual_hours` decimal(10, 2) NULL DEFAULT NULL COMMENT '实际工时',
  `sort` int NULL DEFAULT 0 COMMENT '排序',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `create_by` bigint NULL DEFAULT NULL COMMENT '创建人',
  `update_by` bigint NULL DEFAULT NULL COMMENT '更新人',
  `deleted` tinyint NULL DEFAULT 0 COMMENT '逻辑删除',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_project_id`(`project_id` ASC) USING BTREE,
  INDEX `idx_assignee_id`(`assignee_id` ASC) USING BTREE,
  INDEX `idx_status`(`status` ASC) USING BTREE,
  INDEX `idx_parent_id`(`parent_id` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 11 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '任务表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of task
-- ----------------------------
INSERT INTO `task` VALUES (1, 1, 0, '用户管理', '12', 2, 2, NULL, NULL, '2026-01-09', NULL, NULL, 0, '2026-01-09 22:39:14', '2026-01-09 23:08:47', 1, 1, 1);
INSERT INTO `task` VALUES (2, 1, 0, '121', '121', 2, 3, NULL, NULL, '2026-01-12', NULL, NULL, 0, '2026-01-09 22:39:39', '2026-01-09 23:08:47', 1, 1, 1);
INSERT INTO `task` VALUES (3, 2, 0, '后台管理开发', '后台管理开发', 2, 3, 1, NULL, '2026-01-09', 1.00, 1.00, 0, '2026-01-09 23:07:21', '2026-01-12 12:41:20', 1, 1, 0);
INSERT INTO `task` VALUES (4, 6, 0, '小程序开发', '小程序开发', 2, 2, NULL, NULL, '2026-01-09', NULL, NULL, 0, '2026-01-09 23:12:13', '2026-01-09 23:12:13', 1, 1, 0);
INSERT INTO `task` VALUES (5, 6, 0, '后台管理开发', '后台管理开发', 0, 2, 1, NULL, '2026-01-09', 1.00, 1.00, 0, '2026-01-09 23:12:25', '2026-01-11 00:20:34', 1, 1, 0);
INSERT INTO `task` VALUES (6, 7, 0, '网站开发', '111', 1, 2, 1, NULL, '2026-01-16', 8.00, 6.00, 0, '2026-01-11 00:05:31', '2026-01-12 12:40:50', 1, 1, 0);
INSERT INTO `task` VALUES (7, 7, 0, '1', '1', 2, 2, 1, NULL, '2026-01-12', 1.00, 1.00, 0, '2026-01-11 00:14:24', '2026-01-11 00:21:01', 1, 1, 1);
INSERT INTO `task` VALUES (8, 7, 0, '11', '1', 0, 2, 2, NULL, '2026-01-10', 12.00, 12.00, 0, '2026-01-11 00:22:27', '2026-01-11 00:22:27', 1, 1, 0);
INSERT INTO `task` VALUES (9, 7, 0, '测试任务', '测试任务', 1, 2, 1, NULL, '2026-01-11', 1.00, 2.00, 0, '2026-01-12 12:40:22', '2026-01-12 12:40:38', 1, 1, 0);
INSERT INTO `task` VALUES (10, 7, 0, '112', '23', 0, 2, 2, NULL, '2026-01-16', 10.00, NULL, 0, '2026-01-12 13:41:21', '2026-01-12 13:41:21', 2, 2, 0);

-- ----------------------------
-- Table structure for task_comment
-- ----------------------------
DROP TABLE IF EXISTS `task_comment`;
CREATE TABLE `task_comment`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '评论ID',
  `task_id` bigint NOT NULL COMMENT '任务ID',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `content` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '评论内容',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint NULL DEFAULT 0 COMMENT '逻辑删除',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_task_id`(`task_id` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '任务评论表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of task_comment
-- ----------------------------

-- ----------------------------
-- Table structure for task_log
-- ----------------------------
DROP TABLE IF EXISTS `task_log`;
CREATE TABLE `task_log`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '日志ID',
  `task_id` bigint NOT NULL COMMENT '任务ID',
  `user_id` bigint NOT NULL COMMENT '操作用户ID',
  `action` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '操作类型',
  `content` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '操作内容',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_task_id`(`task_id` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '任务操作日志表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of task_log
-- ----------------------------

-- ----------------------------
-- Table structure for project_member_commission
-- ----------------------------
DROP TABLE IF EXISTS `project_member_commission`;
CREATE TABLE `project_member_commission`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `project_id` bigint NOT NULL COMMENT '项目ID',
  `project_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '项目名称',
  `user_id` bigint NOT NULL COMMENT '成员用户ID',
  `username` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '用户名',
  `nickname` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '昵称',
  `commission_rate` decimal(5, 2) NULL DEFAULT 0.00 COMMENT '提成比例(%)',
  `commission_amount` decimal(10, 2) NULL DEFAULT 0.00 COMMENT '提成金额',
  `payment_status` tinyint NULL DEFAULT 0 COMMENT '打款状态：0-未打款，1-已打款',
  `payment_time` datetime NULL DEFAULT NULL COMMENT '打款时间',
  `payment_remark` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '打款备注',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_project_id`(`project_id` ASC) USING BTREE,
  INDEX `idx_user_id`(`user_id` ASC) USING BTREE,
  INDEX `idx_payment_status`(`payment_status` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '项目成员提成表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of project_member_commission
-- ----------------------------

SET FOREIGN_KEY_CHECKS = 1;
