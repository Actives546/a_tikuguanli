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

-- 角色表
CREATE TABLE IF NOT EXISTS role (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '角色ID',
    name VARCHAR(50) NOT NULL COMMENT '角色名称',
    code VARCHAR(50) NOT NULL COMMENT '角色编码',
    description VARCHAR(255) COMMENT '角色描述',
    status INT DEFAULT 1 COMMENT '状态：0禁用 1启用',
    sort INT DEFAULT 0 COMMENT '排序',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted INT DEFAULT 0 COMMENT '逻辑删除：0未删除 1已删除',
    UNIQUE KEY uk_code (code),
    KEY idx_deleted (deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色表';

-- 菜单表
CREATE TABLE IF NOT EXISTS menu (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '菜单ID',
    parent_id BIGINT DEFAULT 0 COMMENT '父菜单ID，0表示顶级菜单',
    name VARCHAR(50) NOT NULL COMMENT '菜单名称',
    path VARCHAR(255) COMMENT '路由路径',
    component VARCHAR(255) COMMENT '组件路径',
    icon VARCHAR(50) COMMENT '图标',
    type INT DEFAULT 1 COMMENT '类型：1目录 2菜单 3按钮',
    permission VARCHAR(100) COMMENT '权限标识',
    sort INT DEFAULT 0 COMMENT '排序',
    status INT DEFAULT 1 COMMENT '状态：0禁用 1启用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted INT DEFAULT 0 COMMENT '逻辑删除：0未删除 1已删除',
    KEY idx_parent_id (parent_id),
    KEY idx_deleted (deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='菜单表';

-- 用户角色关联表
CREATE TABLE IF NOT EXISTS user_role (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT 'ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    role_id BIGINT NOT NULL COMMENT '角色ID',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    UNIQUE KEY uk_user_role (user_id, role_id),
    KEY idx_user_id (user_id),
    KEY idx_role_id (role_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户角色关联表';

-- 角色菜单关联表
CREATE TABLE IF NOT EXISTS role_menu (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT 'ID',
    role_id BIGINT NOT NULL COMMENT '角色ID',
    menu_id BIGINT NOT NULL COMMENT '菜单ID',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    UNIQUE KEY uk_role_menu (role_id, menu_id),
    KEY idx_role_id (role_id),
    KEY idx_menu_id (menu_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色菜单关联表';

-- 题目分类表
CREATE TABLE IF NOT EXISTS question_category (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '分类ID',
    parent_id BIGINT DEFAULT 0 COMMENT '父分类ID，0表示顶级分类',
    name VARCHAR(100) NOT NULL COMMENT '分类名称',
    description VARCHAR(255) COMMENT '分类描述',
    sort INT DEFAULT 0 COMMENT '排序',
    status INT DEFAULT 1 COMMENT '状态：0禁用 1启用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted INT DEFAULT 0 COMMENT '逻辑删除：0未删除 1已删除',
    KEY idx_parent_id (parent_id),
    KEY idx_deleted (deleted),
    UNIQUE KEY uk_parent_name (parent_id, name, deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='题目分类表';

-- 题目表
CREATE TABLE IF NOT EXISTS question (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '题目ID',
    category_id BIGINT NOT NULL COMMENT '分类ID',
    title TEXT NOT NULL COMMENT '题目标题（富文本）',
    type VARCHAR(20) NOT NULL DEFAULT 'SINGLE' COMMENT '题目类型：SINGLE单选题 MULTIPLE多选题 JUDGE判断题 FILL填空题 ESSAY简答题',
    options TEXT COMMENT '选项（JSON格式）',
    answer TEXT COMMENT '答案',
    analysis TEXT COMMENT '解析（富文本）',
    difficulty INT DEFAULT 3 COMMENT '难度：1简单 2较易 3中等 4较难 5困难',
    score DECIMAL(10,2) DEFAULT 1.00 COMMENT '分值',
    sort INT DEFAULT 0 COMMENT '排序',
    status INT DEFAULT 1 COMMENT '状态：0禁用 1启用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted INT DEFAULT 0 COMMENT '逻辑删除：0未删除 1已删除',
    KEY idx_category_id (category_id),
    KEY idx_deleted (deleted),
    KEY idx_type (type),
    KEY idx_difficulty (difficulty),
    KEY idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='题目表';

-- =============================================
-- 初始数据
-- 用户名: admin 密码: 123456
-- 注意：以下密码是使用BCrypt加密的"123456"
-- =============================================

-- 清空表
SET FOREIGN_KEY_CHECKS = 0;
TRUNCATE TABLE user;
TRUNCATE TABLE role;
TRUNCATE TABLE menu;
TRUNCATE TABLE user_role;
TRUNCATE TABLE role_menu;
TRUNCATE TABLE question_category;
TRUNCATE TABLE question;
SET FOREIGN_KEY_CHECKS = 1;

-- 插入角色
INSERT INTO role (id, name, code, description, status, sort, create_time, update_time, deleted) VALUES 
(1, '超级管理员', 'SUPER_ADMIN', '拥有所有权限', 1, 1, NOW(), NOW(), 0),
(2, '普通管理员', 'ADMIN', '拥有部分管理权限', 1, 2, NOW(), NOW(), 0),
(3, '普通用户', 'USER', '普通用户权限', 1, 3, NOW(), NOW(), 0);

-- 插入菜单
-- 首页
INSERT INTO menu (id, parent_id, name, path, component, icon, type, permission, sort, status, create_time, update_time, deleted) VALUES 
(1, 0, '首页', '/home', 'Home', 'HomeFilled', 2, '', 1, 1, NOW(), NOW(), 0);

-- 题库管理
INSERT INTO menu (id, parent_id, name, path, component, icon, type, permission, sort, status, create_time, update_time, deleted) VALUES 
(2, 0, '题库管理', '/question', NULL, 'Document', 1, '', 2, 1, NOW(), NOW(), 0),
(3, 2, '题目列表', '/question/list', 'question/QuestionList', 'List', 2, 'question:list', 1, 1, NOW(), NOW(), 0),
(4, 2, '题目分类', '/question/category', 'question/Category', 'Folder', 2, 'question:category', 2, 1, NOW(), NOW(), 0);

-- 试卷管理
INSERT INTO menu (id, parent_id, name, path, component, icon, type, permission, sort, status, create_time, update_time, deleted) VALUES 
(5, 0, '试卷管理', '/paper', NULL, 'Tickets', 1, '', 3, 1, NOW(), NOW(), 0),
(6, 5, '试卷列表', '/paper/list', 'paper/PaperList', 'List', 2, 'paper:list', 1, 1, NOW(), NOW(), 0),
(7, 5, '试卷分类', '/paper/category', 'paper/Category', 'Folder', 2, 'paper:category', 2, 1, NOW(), NOW(), 0);

-- 系统管理
INSERT INTO menu (id, parent_id, name, path, component, icon, type, permission, sort, status, create_time, update_time, deleted) VALUES 
(8, 0, '系统管理', '/system', NULL, 'Setting', 1, '', 4, 1, NOW(), NOW(), 0),
(9, 8, '用户管理', '/system/user', 'system/User', 'User', 2, 'system:user', 1, 1, NOW(), NOW(), 0),
(10, 8, '角色管理', '/system/role', 'system/Role', 'Avatar', 2, 'system:role', 2, 1, NOW(), NOW(), 0),
(11, 8, '菜单管理', '/system/menu', 'system/Menu', 'Menu', 2, 'system:menu', 3, 1, NOW(), NOW(), 0);

-- 插入用户 (密码: 123456)
INSERT INTO user (id, username, password, nickname, phone, status, create_time, update_time, deleted) VALUES 
(1, 'admin', '$2a$10$Eqvwri9BskMuP/TbB3KqJ.dn1vjL.8mHs8lE9lBOsl7iAt6Z5EH', '管理员', '13800138000', 1, NOW(), NOW(), 0),
(2, 'user', '$2a$10$Eqvwri9BskMuP/TbB3KqJ.dn1vjL.8mHs8lE9lBOsl7iAt6Z5EH', '测试用户', '13800138001', 1, NOW(), NOW(), 0);

-- 插入用户角色关联
INSERT INTO user_role (user_id, role_id, create_time) VALUES 
(1, 1, NOW()),
(2, 3, NOW());

-- 插入角色菜单关联（超级管理员拥有所有菜单）
INSERT INTO role_menu (role_id, menu_id, create_time) VALUES 
(1, 1, NOW()),
(1, 2, NOW()),
(1, 3, NOW()),
(1, 4, NOW()),
(1, 5, NOW()),
(1, 6, NOW()),
(1, 7, NOW()),
(1, 8, NOW()),
(1, 9, NOW()),
(1, 10, NOW()),
(1, 11, NOW()),
(2, 1, NOW()),
(2, 2, NOW()),
(2, 3, NOW()),
(2, 4, NOW()),
(2, 5, NOW()),
(2, 6, NOW()),
(2, 7, NOW()),
(2, 8, NOW()),
(2, 9, NOW()),
(2, 10, NOW()),
(3, 1, NOW()),
(3, 2, NOW()),
(3, 3, NOW()),
(3, 5, NOW()),
(3, 6, NOW());

-- 插入题目分类初始数据
INSERT INTO question_category (id, parent_id, name, description, sort, status, create_time, update_time, deleted) VALUES 
(1, 0, '单选题', '单选类型题目', 1, 1, NOW(), NOW(), 0),
(2, 0, '多选题', '多选类型题目', 2, 1, NOW(), NOW(), 0),
(3, 0, '判断题', '判断类型题目', 3, 1, NOW(), NOW(), 0),
(4, 0, '填空题', '填空类型题目', 4, 1, NOW(), NOW(), 0),
(5, 1, '语文单选题', '语文科目单选题', 1, 1, NOW(), NOW(), 0),
(6, 1, '数学单选题', '数学科目单选题', 2, 1, NOW(), NOW(), 0),
(7, 5, '阅读理解', '语文阅读理解类题目', 1, 1, NOW(), NOW(), 0),
(8, 5, '古诗词', '语文古诗词类题目', 2, 1, NOW(), NOW(), 0);
