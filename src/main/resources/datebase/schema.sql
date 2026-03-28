-- =====================================================
-- RBAC系统数据库表结构
-- 数据库：H2
-- 教学点：
-- 1. 多对多关系设计：使用中间表实现
-- 2. 外键约束：保证数据完整性
-- 3. 索引优化：提高查询性能
-- 4. 级联删除：自动清理关联数据
-- =====================================================

-- =====================================================
-- 创建用户表
-- =====================================================
CREATE TABLE IF NOT EXISTS users (
                                     id BIGINT AUTO_INCREMENT PRIMARY KEY,
                                     username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    email VARCHAR(100) NOT NULL UNIQUE,
    enabled BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
    );

-- 为username创建索引，提高登录查询性能
CREATE INDEX IF NOT EXISTS idx_users_username ON users(username);

-- 为email创建索引，提高邮箱查询性能
CREATE INDEX IF NOT EXISTS idx_users_email ON users(email);

-- =====================================================
-- 创建角色表
-- =====================================================
CREATE TABLE IF NOT EXISTS roles (
                                     id BIGINT AUTO_INCREMENT PRIMARY KEY,
                                     name VARCHAR(50) NOT NULL UNIQUE,
    description VARCHAR(255),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
    );

-- 为name创建索引
CREATE INDEX IF NOT EXISTS idx_roles_name ON roles(name);

-- =====================================================
-- 创建权限表
-- =====================================================
CREATE TABLE IF NOT EXISTS permissions (
                                           id BIGINT AUTO_INCREMENT PRIMARY KEY,
                                           name VARCHAR(100) NOT NULL UNIQUE,
    description VARCHAR(255),
    resource VARCHAR(50) NOT NULL,
    action VARCHAR(50) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    -- 确保同一资源的同一操作唯一
    CONSTRAINT uk_resource_action UNIQUE (resource, action)
    );

-- 为name创建索引
CREATE INDEX IF NOT EXISTS idx_permissions_name ON permissions(name);

-- 为resource和action创建复合索引
CREATE INDEX IF NOT EXISTS idx_permissions_resource_action ON permissions(resource, action);

-- =====================================================
-- 创建用户-角色关联表（多对多关系）
-- =====================================================
CREATE TABLE IF NOT EXISTS user_role (
                                         user_id BIGINT NOT NULL,
                                         role_id BIGINT NOT NULL,
    -- 联合主键：一个用户不能重复拥有同一角色
                                         PRIMARY KEY (user_id, role_id),
    -- 外键约束：关联到users表
    CONSTRAINT fk_user_role_user FOREIGN KEY (user_id)
    REFERENCES users(id) ON DELETE CASCADE,
    -- 外键约束：关联到roles表
    CONSTRAINT fk_user_role_role FOREIGN KEY (role_id)
    REFERENCES roles(id) ON DELETE CASCADE
    );

-- 为user_id创建索引
CREATE INDEX IF NOT EXISTS idx_user_role_user_id ON user_role(user_id);

-- 为role_id创建索引
CREATE INDEX IF NOT EXISTS idx_user_role_role_id ON user_role(role_id);

-- =====================================================
-- 创建角色-权限关联表（多对多关系）
-- =====================================================
CREATE TABLE IF NOT EXISTS role_permission (
                                               role_id BIGINT NOT NULL,
                                               permission_id BIGINT NOT NULL,
    -- 联合主键：一个角色不能重复拥有同一权限
                                               PRIMARY KEY (role_id, permission_id),
    -- 外键约束：关联到roles表
    CONSTRAINT fk_role_permission_role FOREIGN KEY (role_id)
    REFERENCES roles(id) ON DELETE CASCADE,
    -- 外键约束：关联到permissions表
    CONSTRAINT fk_role_permission_permission FOREIGN KEY (permission_id)
    REFERENCES permissions(id) ON DELETE CASCADE
    );

-- 为role_id创建索引
CREATE INDEX IF NOT EXISTS idx_role_permission_role_id ON role_permission(role_id);

-- 为permission_id创建索引
CREATE INDEX IF NOT EXISTS idx_role_permission_permission_id ON role_permission(permission_id);