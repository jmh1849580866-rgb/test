

# RBAC 角色访问控制系统

## 项目简介

基于 Spring Boot + MyBatis + Spring Security + JWT 的角色访问控制（Role-Based Access Control）系统，实现用户权限管理和安全认证功能。

本项目为大二综合设计训练项目，旨在通过实际开发掌握企业级应用开发的核心技术栈。

## 技术栈

| 类别 | 技术 |
|------|------|
| 后端框架 | Spring Boot 4.0.3 |
| 持久层框架 | MyBatis |
| 数据库 | H2 Database（开发环境） |
| 安全认证 | Spring Security + JWT |
| 开发语言 | Java 21 |
| 构建工具 | Gradle |
| 其他工具 | Lombok |

## 项目结构

```
├── backend/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/cn/edu/swu/rbac/
│   │   │   │   ├── Application.java          # 应用入口
│   │   │   │   ├── controller/               # 控制器层
│   │   │   │   │   └── HelloWorldController.java
│   │   │   │   ├── enums/                    # 枚举定义
│   │   │   │   │   ├── PermissionAction.java
│   │   │   │   │   └── ResourceType.java
│   │   │   │   └── model/                   # 数据模型
│   │   │   │       ├── Permission.java       # 权限实体
│   │   │   │       ├── Role.java             # 角色实体
│   │   │   │       └── User.java             # 用户实体
│   │   │   └── resources/
│   │   │       ├── application.yaml          # 应用配置
│   │   │       └── database/                 # 数据库脚本
│   │   │           ├── data.sql              # 初始化数据
│   │   │           └── schema.sql            # 数据库架构
│   │   └── test/                             # 测试代码
│   └── build.gradle                          # Gradle 构建配置
├── gradle/wrapper/                           # Gradle 包装器
├── gradlew                                   # Linux/Mac 启动脚本
├── gradlew.bat                               # Windows 启动脚本
└── settings.gradle                          # Gradle 设置
```

## 核心数据模型

### User（用户）
- `id`: 用户ID
- `username`: 用户名
- `password`: 密码
- `enabled`: 账户启用状态
- `roles`: 所属角色集合

### Role（角色）
- `id`: 角色ID
- `name`: 角色名称
- `permissions`: 权限集合
- `users`: 所属用户集合

### Permission（权限）
- `id`: 权限ID
- `name`: 权限名称
- `resource`: 资源类型
- `action`: 操作类型
- `roles`: 所属角色集合

### 权限命名规范
权限名称格式：`{resource}:{action}`，例如 `user:read`、`user:write`

## 快速开始

### 环境要求
- JDK 21 或更高版本
- Gradle 8.x

### 运行项目

```bash
# 使用 Gradle  wrapper 运行
./gradlew bootRun

# 或使用 Gradle 直接运行
gradle bootRun
```

### 访问示例
```
GET http://localhost:8080/hello
```

## 主要功能

- **用户管理**：创建、修改、删除用户，分配角色
- **角色管理**：创建角色，分配权限
- **权限管理**：定义资源和操作权限
- **安全认证**：基于 JWT 的无状态认证
- **权限验证**：基于 Spring Security 的接口访问控制

## 数据库

项目使用 H2 内存数据库，数据库脚本位于 `backend/src/main/resources/database/` 目录：
- `schema.sql`: 创建数据库表结构
- `data.sql`: 初始化示例数据

## 测试

```bash
# 运行所有测试
./gradlew test
```

## 许可证

本项目仅供学习参考使用。