-- 社区报修管理系统数据库建表脚本
-- 字符集: utf8mb4，支持中文和emoji

-- 创建数据库（如果不存在）
CREATE DATABASE IF NOT EXISTS repair_db 
    DEFAULT CHARACTER SET utf8mb4 
    DEFAULT COLLATE utf8mb4_unicode_ci;

USE repair_db;

-- 用户表
DROP TABLE IF EXISTS `user`;
CREATE TABLE `user` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '用户ID',
    `username` VARCHAR(50) NOT NULL COMMENT '用户名/账号',
    `password` VARCHAR(255) NOT NULL COMMENT '密码（加密存储）',
    `phone` VARCHAR(20) DEFAULT NULL COMMENT '手机号',
    `real_name` VARCHAR(50) DEFAULT NULL COMMENT '真实姓名',
    `address` VARCHAR(255) DEFAULT NULL COMMENT '住址',
    `skills` VARCHAR(500) DEFAULT NULL COMMENT '技能列表，JSON数组格式',
    `role` VARCHAR(20) NOT NULL DEFAULT 'RESIDENT' COMMENT '角色: RESIDENT-居民, ADMIN-管理员, TECHNICIAN-维修人员',
    `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态: 0-禁用, 1-启用',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_username` (`username`),
    UNIQUE KEY `uk_phone` (`phone`),
    KEY `idx_role` (`role`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户表';

-- 技能类型表
DROP TABLE IF EXISTS `skill_type`;
CREATE TABLE `skill_type` (
    `id` INT NOT NULL AUTO_INCREMENT COMMENT '技能ID',
    `code` VARCHAR(50) NOT NULL COMMENT '技能代码',
    `name` VARCHAR(50) NOT NULL COMMENT '技能名称',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_code` (`code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='技能类型表';

-- 初始化技能类型数据
INSERT INTO `skill_type` (`code`, `name`) VALUES
    ('ELECTRICAL', '水电维修'),
    ('DOOR_WINDOW', '门窗维修'),
    ('PLUMBING', '管道维修'),
    ('APPLIANCE', '电器维修'),
    ('CONSTRUCTION', '土建维修'),
    ('OTHER', '其他');

-- 工单表
DROP TABLE IF EXISTS `work_order`;
CREATE TABLE `work_order` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '工单ID',
    `order_no` VARCHAR(32) NOT NULL COMMENT '工单号（唯一）',
    `resident_id` BIGINT NOT NULL COMMENT '报修居民ID',
    `technician_id` BIGINT DEFAULT NULL COMMENT '维修人员ID',
    `admin_id` BIGINT DEFAULT NULL COMMENT '派单管理员ID',
    `fault_type` VARCHAR(50) NOT NULL COMMENT '故障类型',
    `description` TEXT NOT NULL COMMENT '故障描述',
    `status` VARCHAR(20) NOT NULL DEFAULT 'PENDING' COMMENT '状态: PENDING-待派单, ASSIGNED-已派单, IN_PROGRESS-维修中, COMPLETED-已完成',
    `reject_reason` VARCHAR(500) DEFAULT NULL COMMENT '拒绝理由',
    `assigned_at` DATETIME DEFAULT NULL COMMENT '派单时间',
    `accepted_at` DATETIME DEFAULT NULL COMMENT '接单时间',
    `completed_at` DATETIME DEFAULT NULL COMMENT '完成时间',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_order_no` (`order_no`),
    KEY `idx_resident_id` (`resident_id`),
    KEY `idx_technician_id` (`technician_id`),
    KEY `idx_status` (`status`),
    KEY `idx_created_at` (`created_at`),
    KEY `idx_fault_type` (`fault_type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='工单表';

-- 工单图片表
DROP TABLE IF EXISTS `order_image`;
CREATE TABLE `order_image` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '图片ID',
    `order_id` BIGINT NOT NULL COMMENT '工单ID',
    `image_url` VARCHAR(500) NOT NULL COMMENT '图片URL',
    `image_type` VARCHAR(20) NOT NULL DEFAULT 'FAULT' COMMENT '图片类型: FAULT-故障图片, COMPLETION-完成图片',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_order_id` (`order_id`),
    KEY `idx_image_type` (`image_type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='工单图片表';

-- 评价表
DROP TABLE IF EXISTS `evaluation`;
CREATE TABLE `evaluation` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '评价ID',
    `order_id` BIGINT NOT NULL COMMENT '工单ID',
    `resident_id` BIGINT NOT NULL COMMENT '评价居民ID',
    `technician_id` BIGINT NOT NULL COMMENT '被评价维修人员ID',
    `rating` INT NOT NULL COMMENT '评分（1-5星）',
    `content` TEXT DEFAULT NULL COMMENT '评价内容',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_order_id` (`order_id`),
    KEY `idx_resident_id` (`resident_id`),
    KEY `idx_technician_id` (`technician_id`),
    KEY `idx_rating` (`rating`),
    KEY `idx_created_at` (`created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='评价表';

-- 工单状态日志表
DROP TABLE IF EXISTS `order_log`;
CREATE TABLE `order_log` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '日志ID',
    `order_id` BIGINT NOT NULL COMMENT '工单ID',
    `from_status` VARCHAR(20) DEFAULT NULL COMMENT '原状态',
    `to_status` VARCHAR(20) NOT NULL COMMENT '新状态',
    `operator_id` BIGINT NOT NULL COMMENT '操作人ID',
    `remark` VARCHAR(500) DEFAULT NULL COMMENT '备注',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_order_id` (`order_id`),
    KEY `idx_operator_id` (`operator_id`),
    KEY `idx_created_at` (`created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='工单状态日志表';

-- 公告表
DROP TABLE IF EXISTS `announcement`;
CREATE TABLE `announcement` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '公告ID',
    `title` VARCHAR(200) NOT NULL COMMENT '公告标题',
    `content` TEXT NOT NULL COMMENT '公告内容',
    `publisher_id` BIGINT NOT NULL COMMENT '发布人ID',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_publisher_id` (`publisher_id`),
    KEY `idx_created_at` (`created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='公告表';

-- 操作日志表
DROP TABLE IF EXISTS `operation_log`;
CREATE TABLE `operation_log` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '日志ID',
    `user_id` BIGINT DEFAULT NULL COMMENT '操作人ID',
    `module` VARCHAR(50) NOT NULL COMMENT '模块名称',
    `action` VARCHAR(50) NOT NULL COMMENT '操作类型',
    `params` TEXT DEFAULT NULL COMMENT '请求参数',
    `result` TEXT DEFAULT NULL COMMENT '操作结果',
    `ip` VARCHAR(50) DEFAULT NULL COMMENT 'IP地址',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_module` (`module`),
    KEY `idx_action` (`action`),
    KEY `idx_created_at` (`created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='操作日志表';

-- 验证码表
DROP TABLE IF EXISTS `verification_code`;
CREATE TABLE `verification_code` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '验证码ID',
    `phone` VARCHAR(20) NOT NULL COMMENT '手机号',
    `code` VARCHAR(10) NOT NULL COMMENT '验证码',
    `type` VARCHAR(20) NOT NULL DEFAULT 'PASSWORD_RESET' COMMENT '类型',
    `expired_at` DATETIME NOT NULL COMMENT '过期时间',
    `used` TINYINT NOT NULL DEFAULT 0 COMMENT '是否已使用: 0-未使用, 1-已使用',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_phone_type` (`phone`, `type`),
    KEY `idx_expired_at` (`expired_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='验证码表';

-- 初始化测试数据由 DataInitializer.java 在应用启动时自动创建
-- 测试账号:
-- 管理员: admin / admin123
-- 维修人员: tech001 / tech123, tech002 / tech123
-- 居民: resident001 / user123, resident002 / user123
