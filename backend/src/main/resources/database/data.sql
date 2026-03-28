-- =====================================================
-- RBAC系统初始化数据
-- 教学点：
-- 1. 种子数据：用于开发和测试的初始数据
-- 2. 权限设计：resource:action 模式
-- 3. 角色层次：管理员、普通用户、访客
-- 4. 密码加密：使用BCrypt（密码都是 "password123"）
-- =====================================================

-- =====================================================
-- 插入权限数据
-- 采用 resource:action 模式
-- =====================================================
INSERT INTO permissions (name, description, resource, action) VALUES
-- 用户管理权限
('user:create', '创建用户', 'user', 'create'),
('user:read', '查看用户', 'user', 'read'),
('user:update', '更新用户', 'user', 'update'),
('user:delete', '删除用户', 'user', 'delete'),

-- 角色管理权限
('role:create', '创建角色', 'role', 'create'),
('role:read', '查看角色', 'role', 'read'),
('role:update', '更新角色', 'role', 'update'),
('role:delete', '删除角色', 'role', 'delete'),

-- 权限管理权限
('permission:create', '创建权限', 'permission', 'create'),
('permission:read', '查看权限', 'permission', 'read'),
('permission:update', '更新权限', 'permission', 'update'),
('permission:delete', '删除权限', 'permission', 'delete'),

-- 系统管理权限
('system:config', '系统配置管理', 'system', 'config');

-- =====================================================
-- 插入角色数据
-- =====================================================
INSERT INTO roles (name, description) VALUES
                                          ('ROLE_ADMIN', '管理员，拥有系统全部权限'),
                                          ('ROLE_USER', '普通用户，拥有基本权限'),
                                          ('ROLE_GUEST', '访客，只有只读权限');

-- =====================================================
-- 分配权限给角色
-- =====================================================

-- 管理员拥有所有权限
INSERT INTO role_permission (role_id, permission_id)
SELECT (SELECT id FROM roles WHERE name = 'ROLE_ADMIN'), id FROM permissions;

-- 普通用户拥有查看和部分更新权限
INSERT INTO role_permission (role_id, permission_id)
SELECT (SELECT id FROM roles WHERE name = 'ROLE_USER'), id
FROM permissions
WHERE name IN ('user:read', 'role:read', 'permission:read');

-- 访客只有只读权限
INSERT INTO role_permission (role_id, permission_id)
SELECT (SELECT id FROM roles WHERE name = 'ROLE_GUEST'), id
FROM permissions
WHERE action = 'read';

-- =====================================================
-- 插入测试用户
-- 密码都是 "password123"（BCrypt加密后的值）
-- =====================================================
INSERT INTO users (username, password, email, enabled) VALUES
-- 管理员账户
('admin', '$2a$10$N9qo8uLOickgx2ZMRZoMye1j50KGjM5q6jZW.UuCtGFP.VfVCWHnK', 'admin@swu.edu.cn', TRUE),
-- 普通用户账户
('user', '$2a$10$N9qo8uLOickgx2ZMRZoMye1j50KGjM5q6jZW.UuCtGFP.VfVCWHnK', 'user@swu.edu.cn', TRUE),
-- 访客账户
('guest', '$2a$10$N9qo8uLOickgx2ZMRZoMye1j50KGjM5q6jZW.UuCtGFP.VfVCWHnK', 'guest@swu.edu.cn', TRUE),
-- 禁用账户（用于测试）
('disabled', '$2a$10$N9qo8uLOickgx2ZMRZoMye1j50KGjM5q6jZW.UuCtGFP.VfVCWHnK', 'disabled@swu.edu.cn', FALSE);

-- =====================================================
-- 分配角色给用户
-- =====================================================

-- admin 用户拥有 ROLE_ADMIN 角色
INSERT INTO user_role (user_id, role_id)
VALUES ((SELECT id FROM users WHERE username = 'admin'),
        (SELECT id FROM roles WHERE name = 'ROLE_ADMIN'));

-- user 用户拥有 ROLE_USER 角色
INSERT INTO user_role (user_id, role_id)
VALUES ((SELECT id FROM users WHERE username = 'user'),
        (SELECT id FROM roles WHERE name = 'ROLE_USER'));

-- guest 用户拥有 ROLE_GUEST 角色
INSERT INTO user_role (user_id, role_id)
VALUES ((SELECT id FROM users WHERE username = 'guest'),
        (SELECT id FROM roles WHERE name = 'ROLE_GUEST'));

-- =====================================================
-- 测试账户信息说明
-- =====================================================
-- 用户名: admin, 密码: password123 (管理员)
-- 用户名: user, 密码: password123 (普通用户)
-- 用户名: guest, 密码: password123 (访客)
-- 用户名: disabled, 密码: password123 (禁用账户)