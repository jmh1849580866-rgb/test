# RBAC 角色访问控制系统

## 项目简介

基于 Spring Boot + MyBatis + Spring Security + JWT 的角色访问控制（Role-Based Access Control）系统，实现用户权限管理和安全认证功能。

本项目为大二综合设计训练项目，旨在通过实际开发掌握企业级应用开发的核心技术栈。

## 技术栈

- **后端框架**：Spring Boot 4.0.3
- **持久层框架**：MyBatis
- **数据库**：H2 Database（开发环境）
- **安全认证**：Spring Security + JWT
- **开发语言**：Java 21
- **构建工具**：Gradle
- **其他工具**：Lombok

##  快速开始

### 环境要求

- ✅ JDK 21 或更高版本
- ✅ IDEA 2025.1+（推荐）
- ✅ Gradle 9.3.1+（或使用项目自带的 gradlew）

### 运行项目

#### 使用 IDEA

1. 用 IDEA 打开项目根目录
2. 等待 Gradle 自动同步完成
3. 找到 `backend/src/main/java/cn/edu/swu/rbac/DemoApplication.java`
4. 右键 → Run 'DemoApplication'

### 访问应用

- **应用端口**：http://localhost:8080
- **H2 控制台**：http://localhost:8080/h2-console

### H2 控制台配置信息

启动项目后，可以通过浏览器访问 H2 控制台查看数据库数据：

- **JDBC URL**: `jdbc:h2:mem:rbacdb`
- **用户名**: `root`
- **密码**: `123`
- **驱动类**: `org.h2.Driver`

## 测试账户信息

系统预置了以下测试账户（密码均为 `password123`）：

| 用户名   | 密码        | 角色       | 权限说明                     |
|----------|-------------|------------|------------------------------|
| admin    | password123 | ROLE_ADMIN | 管理员，拥有系统全部权限     |
| user     | password123 | ROLE_USER  | 普通用户，拥有基本查看权限   |
| guest    | password123 | ROLE_GUEST | 访客，只有只读权限           |
| disabled | password123 | -          | 禁用账户（用于测试禁用功能） |

### 权限说明

- **管理员 (ROLE_ADMIN)**: 拥有所有权限（user/role/permission/system 的 create/read/update/delete）
- **普通用户 (ROLE_USER)**: 拥有查看权限（user:read, role:read, permission:read）
- **访客 (ROLE_GUEST)**: 仅拥有只读权限（action=read 的权限）


