# 项目综合设计 - 周进度报告
## 基本信息

| 项目 | 内容                                        <br/> |
|-----|--------------------------------------------|
| **报告周次** | 第4周                                        |
| **报告日期** | 2026年3月26日                                 |
| **团队名称** |                                            |
| **项目主题** |                                            |
| **报告人姓名** | 简民浩                                        |
| **报告人学号** | 222023320082029                            |
| **报告人角色** |                                            |
| **本周Git提交次数** | 7 次                                        |
| **本周代码行数** | 约 700 行 |

---

## 一、本周工作总结

### 1.1 完成的功能/任务

请列出本周完成的主要功能模块或任务，建议使用表格形式：

| 任务编号  | 任务描述   | 完成度  | 负责人 | 备注   |
|-------|--------|------|-----|------|
| T-4-1 | 项目初始化  | 100% | 简民浩 | 已完成  |
| T-4-2 | 数据库设计与配置 | 100% | 简民浩 |      |
| T-4-3 | 实体类设计  | 100% | 简民浩 |      |
| T-4-4 |     枚举类设计   | 100% | 简民浩 | 能够推送 |
| T-4-5 |单元测试  | 100% | 简民浩 | 运行成功 |
| T-4-6 | 在H2控制台中执行多表关联查询  | 100% | 简民浩 | 查询成功 |


**完成度说明**：
- `100%`：实体类，数据库设计以及测试类完成编写并成功运行，H2数据库成功查询
---

### 1.2 技术实现要点

针对本周完成的主要功能，描述其技术实现方式（至少填写2项）：

#### 功能1：数据库设计与配置

**实现思路**：
- 创建schema.sql，含users、roles、permissions、user_role、role_permission
- 创建data.sql插入5个权限（user:create、user:read、user:update、user:delete）
- 配置application.yaml：配置H2数据库（内存模式） 启用H2控制台 配置SQL自动初始化 配置MyBatis（驼峰命名转换、日志）
  **关键代码片段**（配置）
```bash
# 数据源配置 - H2 数据库配置
  datasource:
    url: jdbc:h2:mem:rbacdb
    driver-class-name: org.h2.Driver
    username: root
    password: 123

  # H2 控制台配置
  h2:
    console:
      enabled: true
      path: /h2-console

   # SQL初始化配置
  sql:
    init:
      mode: always
      schema-locations: classpath:database/schema.sql
      data-locations: classpath:database/data.sql

# MyBatis配置
mybatis:
  # Mapper XML文件位置
  mapper-locations: classpath:mapper/*.xml
  # 实体类别名包路径
  type-aliases-package: cn.edu.swu.rbac.model
  configuration:
    # 驼峰命名转换（下划线转驼峰）
    map-underscore-to-camel-case: true
    # 启用MyBatis日志（SQL执行日志）
    log-impl: org.apache.ibatis.logging.stdout.StdOutImpl

```
**遇到的难点及解决**：
- 难点：许多配置缺少依赖无法解析
- 解决方案：缺少依赖包，问ai或搜索找寻依赖包

---

#### 功能2：实体类设计

**实现思路**：
- 根据创建的数据库设计三个实体类：User、Role、Permission
- 用lombok注解简化代码
- 添加验证注解：@NotBlank、@Email、@Size
- 密码字段使用@JsonIgnore
- 多对多关系实现：实现Set<Role> roles，Set<User> users和Set<Permission> permissions


**关键代码片段**：
```java
/**
 * 用户拥有的角色集合（多对多关系）
 * 使用 @JsonIgnore 避免序列化时的循环引用
 */
@JsonIgnore
@Builder.Default
private Set<Role> roles = new HashSet<>();
/**
 * 拥有此角色的用户集合（多对多关系）
 * 使用 @JsonIgnore 避免序列化时的循环引用
 */
@JsonIgnore
@Builder.Default
private Set<User> users = new HashSet<>();

/**
 * 此角色拥有的权限集合（多对多关系）
 * 使用 @JsonIgnore 避免序列化时的循环引用
 */
@JsonIgnore
@Builder.Default
private Set<Permission> permissions = new HashSet<>();

```

**遇到的难点及解决**：
- 难点：关系的处理，流程处理
- 解决方案：根据老师的注解去理解
- --
#### 功能3：枚举类设计
**实现思路**：
- PermissionAction枚举：CREATE("create")，READ("read")，UPDATE("update")，DELETE("delete") ，CONFIG("config")
- ResourceType枚举：USER("user")，ROLE("role")，PERMISSION("permission")，SYSTEM("system")
---
#### 功能4：单元测试
**实现思路**：
- testUserBuilder：测试Lombok @Builder功能 验证对象创建是否正确
- testUserRoleManagement：测试用户角色管理功能
- testGetPermissions：测试获取权限功能
- **关键代码片段**：
```bash
// 创建角色并添加权限
        Role userRole = Role.builder()
                .name("ROLE_USER")
                .build();
        userRole.addPermission(userRead);
        userRole.addPermission(roleRead);

        // 创建用户并添加角色
        User user = User.builder()
                .username("testuser")
                .build();
        user.addRole(userRole);

        // 测试getPermissions
        Set<String> permissions = user.getPermissions();
        assertTrue(permissions.contains("user:read"));
        assertTrue(permissions.contains("role:read"));
        assertEquals(2, permissions.size());

        // 测试hasPermission
        assertTrue(user.hasPermission("user:read"));
        assertTrue(user.hasPermission("role:read"));
        assertFalse(user.hasPermission("user:create"));
```
- **启动截图**：
![启动截图.png](启动截图.png)
- **多表关联查询截图1**：
![多表关联查询1.png](%E5%A4%9A%E8%A1%A8%E5%85%B3%E8%81%94%E6%9F%A5%E8%AF%A21.png)
- **多表关联查询截图2**：
![多表关联查询2.png](%E5%A4%9A%E8%A1%A8%E5%85%B3%E8%81%94%E6%9F%A5%E8%AF%A22.png)
- **测试截图**：
![测试截图.png](%E6%B5%8B%E8%AF%95%E6%88%AA%E5%9B%BE.png)
- **运行测试截图**：
![运行测试.png](%E8%BF%90%E8%A1%8C%E6%B5%8B%E8%AF%95.png)
## 二、技术收获与学习心得

### 2.1 本周学到的技术知识点

请列出本周通过项目实践学到的新技术、新工具、新概念（至少 3 项）：

1. **[Lombok 框架]**：Java 代码简化工具
   - 学习场景：在编写 User、Role、Permission 实体类时
   - 掌握程度：□ 了解 &nbsp; □ 熟悉 &nbsp; √ 掌握 &nbsp; □ 精通
   - 学习心得：@Data、@Builder、@NoArgsConstructor 等注解可以自动生成 getter/setter、构造器等方法，大幅减少代码。@Builder 模式，让对象创建更加灵活，@JsonIgnore 避免了序列化时的循环引用问题

2. **[Jakarta Validation]**：参数校验框架
   - 学习场景：在实体类字段验证时使用
   - 掌握程度：□ 了解 &nbsp; √ 熟悉 &nbsp; □ 掌握 &nbsp; □ 精通
   - 学习心得：通过@NotBlank、@Email、@Size 等注解可以实现参数校验，配合自定义错误消息非常实用。例如@Size(min = 3, max = 50, message = "用户名长度必须在 3-50 个字符之间")，既规范了输入又提供了友好的提示

3. **[Stream API 与函数式编程]**：Java 8 集合处理
   - 学习场景：在实现 User.getPermissions()方法时
   - 掌握程度：□ 了解 &nbsp; □ 熟悉 &nbsp; √ 掌握 &nbsp; □ 精通
   - 学习心得：stream().flatMap().map().collect()的链式调用。flatMap 可以将嵌套的集合"摊平"，比如在获取用户权限时，将多个角色的权限合并成一个 Set，自动去重，代码既简洁又高效

4. **[RBAC 权限模型]**：基于角色的访问控制设计
   - 学习场景：在设计整个数据库和实体类结构时
   - 掌握程度：√ 了解 &nbsp; □ 熟悉 &nbsp; □ 掌握 &nbsp; □ 精通
   - 学习心得：理解了用户 - 角色 - 权限三层模型的核心思想。通过 user_role 和 role_permission 两个关联表实现多对多关系，采用 resource:action 命名模式（如 user:create）让权限管理更加规范和清晰

5. **[H2 内存数据库]**：开发测试数据库
   - 学习场景：在配置数据库环境时
   - 掌握程度：□ 了解 &nbsp; √ 熟悉 &nbsp; □ 掌握 &nbsp; □ 精通
   - 学习心得：H2 数据库非常方便开发和测试，内存模式无需安装，通过 H2 控制台可以直观地查看表结构和执行 SQL 查询。配置jdbc:h2:mem:rbacdb即可使用，结合 schema.sql 和 data.sql 实现自动初始化

---


### 2.2 代码质量改进

本周在代码规范、重构、优化方面做了哪些工作？

- [√] 遵循阿里巴巴Java编码规范（或前端编码规范）
- [√] 对代码进行了重构，提升了可读性/可维护性
- [√] 优化了数据库查询性能
- [√] 优化了前端页面加载速度
- [√] 添加了必要的单元测试


**具体说明**：
- 格式和命名符合规范
- 逻辑清晰，注解明确

---

## 三、遇到的问题与解决方案
### 3.1 技术问题记录

| 问题编号 | 问题描述 | 影响范围 | 解决状态 | 解决方案 | 参考链接 |
|---------|---------|---------|---------|---------|---------|
| P-4-1 | Gradle 依赖包无法识别 | 项目编译 | ✅ 已解决 | 手动添加缺少的依赖到 build.gradle，刷新 Gradle | - |
| P-4-2 | 实体类多对多关系导致循环引用 | JSON 序列化 | ✅ 已解决 | 在 roles、users、permissions 字段上添加@JsonIgnore 注解 | - |
| P-4-3 | 数据库表初始化失败 | 数据加载 | ✅ 已解决 | 检查 schema.sql 语法，确保外键约束正确 | - |
| P-4-4 | H2 控制台无法访问 | 数据库调试 | ✅ 已解决 | 在 application.yaml 中启用 h2.console.enabled=true | - |

---

### 3.2典型问题深度分析（至少1个）

选择本周遇到的1个典型问题，进行深度分析：

**问题描述**：在调整项目结构的时候，src 包移动到 backend 下时出现运行错误，依赖包无法识别，配置项失效，尝试了多种方法，均无果。


**问题分析**：
项目目录结构调整后，Gradle 构建工具和 IDEA 都没有及时"反应过来"，还在按旧的路径找文件，导致所有依赖和配置都失效了


**解决过程**：
1. 尝试 1：手动刷新 Gradle 项目（结果：部分依赖识别，但仍有问题）
2. 尝试 2：清理 IDEA 缓存并重启（结果：有所改善，但配置仍未生效）
3. 最终方案：删除.idea 文件夹，让 IDEA 重新导入项目，同时刷新 Gradle 依赖


**经验总结**：
- 项目结构最好在开发初期就规划好，后期不要大改
- 移动目录后记得刷新 Gradle 和重启 IDEA
- 遇到问题一步步排查：先看 Gradle 配置，再检查 IDE 设置
- 逐步分析，结合 AI 一点点排除
---


## 四、下周工作计划

### 4.1 计划完成的任务

| 任务编号 | 任务描述           | 预计完成度 | 负责人 | 优先级 |
|---------|----------------|-------|-----|-----|
| T-4-1 | 创建Mapper接口并使用注解实现CRUD    | 100%  | 简民浩 | 高   |
| T-4-2 | 编写XML映射文件处理复杂查询| 100%  | 简民浩 | 高   |
| T-4-3 |        处理一对多和多对多关系映射        | 100%  | 简民浩 | 高   |
| T-4-4 |          实现分页查询      | 100%  | 简民浩 | 中   |

**优先级说明**：
- 高：核心功能，必须完成
- 中：重要功能，尽量完成
- 低：锦上添花，可适当延后

---

### 4.2 需要提前准备的知识/技术

为了完成下周的任务，需要学习哪些内容？

1. [MyBatis数据访问层]：______RBAC的技术栈______________
    - 学习资源：https://gitee.com/gethug/springboot-rabc-demo/blob/master/backend/docs/05-MyBatis%E6%95%B0%E6%8D%AE%E8%AE%BF%E9%97%AE%E5%B1%82.md
2. [MyBatis 动态SQL]：______RBAC的技术栈______________
   - 学习资源：MyBatis官方文档中的动态SQL章节

---

## 五、个人贡献声明（重要）

### 5.1 本周个人工作量统计

| 工作类型 | 具体内容       | 工作量估计（小时） |
|---------|------------|-----------|
| 需求分析 | 分析数据库模型和需求 | 0.5       | __     |
| 数据库设计 | 设计数据库表结构   | 0.5       |       |
| 后端开发 | 创建模型类      | 1         |         |       |
| 前端开发 | 无          | 0         |
| 测试与调试 | user类测试    | 1         |
| 文档编写 | 报告文档       | 1         |
| 代码审查 | 代码功能检查     | 0.5       |
| 其他 | 无          | 0         |
| **合计** |            | **4.5小时** |

---

### 5.2 本周个人贡献亮点

请列出1-3个你认为自己本周做得最好的地方：

1. 完成了 RBAC 核心数据模型设计，包括 5 张数据库表和完整的实体类

2. 代码规范，所有字段和方法都加了详细注释，方便后续维护

3. 遇到 Gradle 和 IDEA 配置问题时没有放弃，通过一步步排查最终解决

---

### 5.3 本周自我评价

| 评价维度 | 自我评分（1-5分） | 说明                           |
|---------|------------|------------------------------|
| 代码质量 | 5 分        | 5分=代码规范、可读性强、有注释；1分=代码混乱、难以理解 |
| 工作效率 | 5 分        | 5分=按时完成任务且质量高；1分=经常拖延、进度落后   |
| 团队协作 | 5 分        | 5分=积极沟通、主动帮助队友；1分=沟通不畅、各自为战  |
| 学习能力 | 5 分        | 5分=快速掌握新技术、举一反三；1分=遇到困难就停滞   |
| **综合评分** | **5 分**    | 平均分                          |

**改进计划**：严格按照开发流程

---

## 六、团队协作评价（仅组长填写）

### 6.1 本周团队整体进展

**团队目标完成情况**：
- 本周计划完成任务数：____ 个
- 实际完成任务数：____ 个
- 完成率：_____ %

**团队协作状态**：
- [ ] 协作顺畅，进度正常
- [ ] 有少量沟通问题，但不影响进度
- [ ] 协作存在问题，影响进度

**存在问题与改进措施**：
-

---

### 6.2 团队成员贡献评价

| 成员姓名 | 本周贡献 | 主要工作内容 | 协作态度 | 评分（1-5分） |
|---------|---------|-------------|---------|--------------|
| 张三 | 高/中/低 | | 优秀/良好/一般 | |
| 李四 | 高/中/低 | | 优秀/良好/一般 | |
| 王五 | 高/中/低 | | 优秀/良好/一般 | |

**本周最佳贡献者**：____________________

**需要改进的成员**：____________________（请说明原因和改进建议）

---

## 七、对课程/老师的建议

### 7.1 本周课程内容反馈

| 评价维度 | 评分（1-5分） | 说明 |
|---------|----------|------|
| 课程内容难度 | 3分       | 5分=太难 &nbsp; 3分=适中 &nbsp; 1分=太简单 |
| 课程内容实用性 | 5 分      | 5分=非常实用 &nbsp; 1分=不实用 |
| 课堂教学效果 | 5分       | 5分=效果好 &nbsp; 1分=效果差 |

**建议**：
无
---

### 7.2 需要老师帮助的问题

1. 目前暂无，部分问题已在ai帮助下解决
---

## 附录：参考资料

列出本周参考的重要技术文档、教程、博客等：

1. [Spring Boot官方文档 - 数据访问](https://spring.io/guides/gs/accessing-data-mysql/)
2. [MyBatis 官方文档 - 关联查询](https://mybatis.org/mybatis-3/zh/sqlmap-xml.html#Result_Maps)
3. [Lombok 特性指南](https://projectlombok.org/features/all)

---

**报告人签名**：简民浩

**提交日期**：2026年3月28日

---

## 教师评语（由教师填写）

| 评价项目 | 评分 | 评语 |
|---------|------|------|
| 工作量饱满度 | ___/20 | |
| 技术深度 | ___/20 | |
| 代码质量 | ___/20 | |
| 报告质量 | ___/20 | |
| 团队协作 | ___/20 | |
| **总分** | **___/100** | |

**教师签名**：____________________

**评定日期**：YYYY年MM月DD日
