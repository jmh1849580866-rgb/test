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