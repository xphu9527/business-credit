
-- 创建数据库
CREATE DATABASE IF NOT EXISTS le_sheng_business
CHARACTER SET utf8mb4
COLLATE utf8mb4_unicode_ci;

-- 使用数据库
USE le_sheng_business;

-- ============================================
-- 礼品卡信用管理系统 DDL
-- ============================================

-- 礼品卡主表
CREATE TABLE IF NOT EXISTS credit_info (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    credit_no VARCHAR(64) NOT NULL UNIQUE COMMENT '礼品卡编号',
    type_code VARCHAR(32) NOT NULL COMMENT '礼品卡类型编码',
    card_name VARCHAR(128) COMMENT '礼品卡名称',
    user_id BIGINT COMMENT '所属用户ID',
    status int(2) NOT NULL DEFAULT 0 COMMENT '状态：0-未激活 1-已激活',
    remark VARCHAR(128)  NULL COMMENT '备注',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    -- 索引优化
    INDEX idx_credit_no (credit_no),
    INDEX idx_user_id (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='礼品卡主表';

-- ============================================
-- 认证授权相关表 DDL
-- ============================================

-- 系统用户表
CREATE TABLE IF NOT EXISTS sys_user (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    username VARCHAR(64) NOT NULL COMMENT '用户名',
    password VARCHAR(128) NOT NULL COMMENT '密码(BCrypt加密)',
    nickname VARCHAR(64) COMMENT '昵称',
    email VARCHAR(128) COMMENT '邮箱',
    phone VARCHAR(20) COMMENT '手机号',
    status INT NOT NULL DEFAULT 0 COMMENT '状态：0正常 1禁用',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    UNIQUE INDEX uk_username (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='系统用户表';

-- 系统角色表
CREATE TABLE IF NOT EXISTS sys_role (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    role_code VARCHAR(32) NOT NULL COMMENT '角色编码',
    role_name VARCHAR(64) COMMENT '角色名称',
    description VARCHAR(256) COMMENT '描述',
    status INT NOT NULL DEFAULT 0 COMMENT '状态：0正常 1禁用',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    UNIQUE INDEX uk_role_code (role_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='系统角色表';

-- 用户角色关联表
CREATE TABLE IF NOT EXISTS sys_user_role (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    role_id BIGINT NOT NULL COMMENT '角色ID',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    UNIQUE INDEX uk_user_role (user_id, role_id),
    INDEX idx_role_id (role_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户角色关联表';

-- 令牌黑名单表
CREATE TABLE IF NOT EXISTS token_blacklist (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    token_hash VARCHAR(64) NOT NULL COMMENT 'Token的SHA-256哈希',
    user_id BIGINT COMMENT '用户ID',
    expire_time DATETIME NOT NULL COMMENT 'Token原始过期时间',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_token_hash (token_hash),
    INDEX idx_expire_time (expire_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='令牌黑名单表';

-- API Key表
CREATE TABLE IF NOT EXISTS sys_api_key (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    api_key VARCHAR(64) NOT NULL COMMENT 'API Key值',
    key_name VARCHAR(64) COMMENT '描述名称',
    user_id BIGINT NOT NULL COMMENT '关联用户ID',
    status INT NOT NULL DEFAULT 0 COMMENT '状态：0正常 1禁用',
    expire_time DATETIME COMMENT '过期时间(NULL=永不过期)',
    last_used_time DATETIME COMMENT '最后使用时间',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    UNIQUE INDEX uk_api_key (api_key),
    INDEX idx_user_id (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='API Key表';

-- 初始化默认角色数据
INSERT INTO sys_role (role_code, role_name, description) VALUES
('ADMIN', '管理员', '系统管理员，拥有全部权限'),
('USER', '普通用户', '普通用户，拥有基本权限'),
('OPERATOR', '操作员', '操作员，拥有业务操作权限')
ON DUPLICATE KEY UPDATE role_name = VALUES(role_name);