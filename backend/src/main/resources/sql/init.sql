-- =============================================
-- 题库管理系统数据库初始化脚本
-- 执行此脚本前请确保MySQL服务已启动
-- =============================================

-- 创建数据库
CREATE DATABASE IF NOT EXISTS tikuguanli DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE tikuguanli;

-- 用户表
CREATE TABLE IF NOT EXISTS user (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '用户ID',
    username VARCHAR(50) NOT NULL COMMENT '用户名',
    password VARCHAR(255) NOT NULL COMMENT '密码（BCrypt加密）',
    nickname VARCHAR(50) COMMENT '昵称',
    phone VARCHAR(20) COMMENT '手机号',
    avatar VARCHAR(255) COMMENT '头像URL',
    status INT DEFAULT 1 COMMENT '状态：0禁用 1启用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted INT DEFAULT 0 COMMENT '逻辑删除：0未删除 1已删除',
    UNIQUE KEY uk_username (username),
    UNIQUE KEY uk_phone (phone),
    KEY idx_deleted (deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- =============================================
-- 初始测试账号
-- 用户名: admin
-- 密码: 123456
-- 
-- 注意：以下密码是使用BCrypt加密的"123456"
-- 如需修改密码，请使用BCryptPasswordEncoder加密
-- =============================================

-- 清空表（如果已存在数据）
TRUNCATE TABLE user;

-- 插入管理员账号 (密码: 123456)
INSERT INTO user (username, password, nickname, phone, status, create_time, update_time, deleted) VALUES 
('admin', '$2a$10$Eqvwri9BskMuP/TbB3KqJ.dn1vjL.8mHs8lE9lBOsl7iAt6Z5EH', '管理员', '13800138000', 1, NOW(), NOW(), 0);

-- 插入测试用户账号 (密码: 123456)
INSERT INTO user (username, password, nickname, phone, status, create_time, update_time, deleted) VALUES 
('user', '$2a$10$Eqvwri9BskMuP/TbB3KqJ.dn1vjL.8mHs8lE9lBOsl7iAt6Z5EH', '测试用户', '13800138001', 1, NOW(), NOW(), 0);
