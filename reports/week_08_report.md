# 项目综合设计 - 周进度报告
## 基本信息
| 项目 | 内容              |
|-----|-----------------|
| **报告周次** | 第8周             |
| **报告日期** | 2026年4月22日      |
| **团队名称** | 无               |
| **项目主题** | 测试与验证           |
| **报告人姓名** | 简民浩             |
| **报告人学号** | 222023320082029 |
| **报告人角色** | □ 组长 ☑ 组员       |
| **本周Git提交次数** | 3 次             |
| **本周代码行数** | 约 1500 行        |

---

## 一、本周工作总结
### 1.1 完成的功能/任务
| 任务编号 | 任务描述 | 完成度 | 负责人 | 备注 |
|-------|--------|------|-----|------|
| T-6-1 | 编写Service层接口及实现类 | 100% | 简民浩 | 已完成 |
| T-6-2 | 编写Controller层RESTful API | 100% | 简民浩 | 已完成 |
| T-6-3 | 实现用户模块接口 | 100% | 简民浩 | 已完成 |
| T-6-4 | 实现角色模块接口 | 100% | 简民浩 | 已完成 |
| T-6-5 | 实现权限模块接口 | 100% | 简民浩 | 已完成 |
| T-6-6 | 编写单元测试并全部通过 | 100% | 简民浩 | 已完成 |
| T-6-7 | 编写API集成测试 | 100% | 简民浩 | 已完成 |
| T-6-8 | 完成安全测试与权限验证 | 100% | 简民浩 | 已完成 |
| T-6-9 | 执行基础性能测试 | 100% | 简民浩 | 已完成 |

**完成度说明**：
- `100%`：完成**单元测试、集成测试、API测试、安全测试**全流程验证，所有测试用例通过，系统功能稳定可用。
  

---

### 1.2 技术实现要点
#### 功能1：统一返回封装 ApiResponse
**实现思路**：使用统一返回对象包装接口结果，保证前后端数据格式一致，符合测试与验证标准化要求。
**关键代码片段**
```java
/**
 * 成功响应（带数据）
 */
public static <T> ApiResponse<T> success(T data) {
   return ApiResponse.<T>builder()
           .success(true)
           .code(200)
           .message("操作成功")
           .data(data)
           .build();
}
/**
 * 成功响应（自定义消息）
 */
public static <T> ApiResponse<T> success(String message, T data) {
   return ApiResponse.<T>builder()
           .success(true)
           .code(200)
           .message(message)
           .data(data)
           .build();
}
```
**遇到的难点及解决**：
- 难点：返回格式混乱，前端难以统一处理，测试断言困难
- 解决方案：使用 ApiResponse 封装 success、code、message、data，便于测试验证

#### 功能2：Service 层业务实现与单元测试
**实现思路**：Service 调用 Mapper，完成业务逻辑、参数校验、异常处理；使用 Mockito 模拟依赖，编写隔离性单元测试。
**关键代码片段**
```bash
// 5. 保存用户到数据库
userMapper.insert(user);
log.info("User created with ID: {}", user.getId());
// 6. 为新用户分配默认角色（ROLE_USER）
Role defaultRole = roleMapper.selectByName("ROLE_USER");
if (defaultRole == null) {
    throw new IllegalStateException("默认角色 ROLE_USER 不存在");
}
// 7. 保存用户-角色关联
userRoleMapper.insert(user.getId(), defaultRole.getId());
log.info("Default role ROLE_USER assigned to user: {}", user.getUsername());
```
**遇到的难点及解决**：
- 难点：用户不存在时未做判断，单元测试无法覆盖异常场景
- 解决方案：查询为空时抛出异常，统一返回 404，使用 Mockito 模拟空数据场景完成测试

#### 功能3：Controller 层 RESTful API 与集成测试
**实现思路**：按模块编写控制器，提供 GET/DELETE 标准接口，添加 Swagger 注解；使用 RestAssured 完成 API 集成测试。
**关键代码片段**
```java
@Slf4j
@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {
   private final UserMapper userMapper;
   private final UserRoleMapper userRoleMapper;
   private final PermissionMapper permissionMapper;

   /**
    * 获取所有用户列表（分页）
    * GET /api/users?page=0&size=10
    */
   @GetMapping
   @PreAuthorize("hasAuthority('user:read')")
   public ApiResponse<Map<String, Object>> getUsers(
           @RequestParam(defaultValue = "0") int page,
           @RequestParam(defaultValue = "10") int size,
           @RequestParam(required = false) String orderBy,
           @RequestParam(required = false) String orderDirection
   ) {
      log.info("Get users list request - page: {}, size: {}", page, size);
      // 构建分页参数
      Map<String, Object> params = new HashMap<>();
      params.put("offset", page * size);
      params.put("pageSize", size);
      if (orderBy != null) {
         params.put("orderBy", orderBy);
      }
      if (orderDirection != null) {
         params.put("orderDirection", orderDirection);
      }
      // 查询用户列表
      List<User> users = userMapper.selectByPage(params);
      // 查询总用户数
      int total = userMapper.countUsers(params);
      // 转换为响应DTO
      List<UserResponse> userResponses = users.stream()
              .map(this::convertToUserResponse)
              .collect(Collectors.toList());
      // 构建分页响应
      Map<String, Object> response = new HashMap<>();
      response.put("users", userResponses);
      response.put("total", total);
      response.put("page", page);
      response.put("size", size);
      return ApiResponse.success(response);
   }
}
```
**遇到的难点及解决**：
- 难点：分页参数与条件参数传递复杂，接口测试难以构造请求
- 解决方案：使用 @RequestParam 接收可选参数，传入 Service 层处理；使用 RestAssured 构造分页请求完成集成测试

#### 功能4：测试体系搭建（单元+集成+安全+性能）
**实现思路**：遵循测试金字塔策略，搭建**单元测试→集成测试→API测试→安全测试**完整验证体系。
**关键实现**：
1. 单元测试：使用 JUnit 5 + Mockito 测试 Service/实体类
2. 集成测试：使用 Spring Boot Test 测试 Mapper/Controller
3. API测试：使用 RestAssured 测试接口请求与响应
4. 安全测试：验证认证、授权、JWT过期场景
5. 性能测试：使用 Apache Bench 做基础并发压测

---

## 二、技术收获与学习心得
### 2.1 本周学到的技术知识点
1. **[测试金字塔与测试策略]**
    - 学习场景：项目全流程测试设计
    - 掌握程度：□ 了解  √ 熟悉  □ 掌握  □ 精通
    - 学习心得：理解单元测试、集成测试、E2E测试的层级与作用，掌握项目测试范围规划。

2. **[JUnit 5 + Mockito 单元测试]**
    - 学习场景：Service层、实体类测试
    - 掌握程度：□ 了解  √ 熟悉  □ 掌握  □ 精通
    - 学习心得：掌握Mock对象创建、行为指定、调用验证，实现无数据库依赖的隔离测试。

3. **[RestAssured API集成测试]**
    - 学习场景：REST接口功能验证
    - 掌握程度：□ 了解  √ 熟悉  □ 掌握  □ 精通
    - 学习心得：可自动化发送请求、校验状态码与响应体，提升接口测试效率。

4. **[安全测试与权限验证]**
    - 学习场景：认证、授权、JWT测试
    - 掌握程度：□ 了解  √ 熟悉  □ 掌握  □ 精通
    - 学习心得：掌握未授权访问、权限越权、Token过期等安全场景测试方法。

5. **[Spring Boot 三层架构]**
    - 学习场景：Controller → Service → Mapper
    - 掌握程度：□ 了解  √ 熟悉  □ 掌握  □ 精通
    - 学习心得：理解各层职责，代码结构更清晰、易于维护与测试。

6. **[统一返回与全局异常]**
    - 学习场景：接口标准化
    - 掌握程度：□ 了解  √ 熟悉  □ 掌握  □ 精通
    - 学习心得：统一返回格式与异常处理，提升系统健壮性与测试可断言性。

7. **[Swagger 接口文档]**
    - 学习场景：接口测试与文档生成
    - 掌握程度：□ 了解  √ 熟悉  □ 掌握  □ 精通
    - 学习心得：使用注解自动生成可在线测试的接口文档，辅助测试用例设计。

---

### 2.2 代码质量改进
- [√] 遵循阿里巴巴Java编码规范
- [√] 对代码进行了重构，提升了可读性/可维护性
- [√] 优化了数据库查询性能
- [ ] 优化了前端页面加载速度
- [√] 添加了必要的单元测试
- [√] 添加了API集成测试
- [√] 完成安全测试与权限校验

**具体说明**：
- 接口命名规范、包结构清晰，符合测试可维护要求
- 统一返回体、统一异常处理，便于测试断言
- 为所有接口添加 Swagger 注解，支持在线测试
- 编写正向、反向、异常测试用例，覆盖核心业务场景
- 完成认证授权、数据完整性、并发场景验证

---

## 三、遇到的问题与解决方案
### 3.1 技术问题记录
| 问题编号 | 问题描述 | 影响范围 | 解决状态 | 解决方案 |
|-------|--------|------|-----|------|
| P-6-1 | 接口返回格式不统一 | 全部接口、测试断言 | ✅ 已解决 | 使用 ApiResponse 统一封装 |
| P-6-2 | 查询结果为空未处理 | 用户/角色详情、测试 | ✅ 已解决 | 判断 null 并返回 404，完善异常测试 |
| P-6-3 | Swagger 文档不完整 | 接口测试、文档 | ✅ 已解决 | 补全 @Operation 等注解 |
| P-6-4 | 单元测试依赖数据库 | 测试隔离性、速度 | ✅ 已解决 | 使用 Mockito 模拟 Mapper 层 |
| P-6-5 | 多测试并发导致数据库冲突 | 整体测试通过率 | ✅ 已解决 | 事务隔离、测试用例独立、分离执行 |
| P-6-6 | 权限接口未验证 | 安全风险 | ✅ 已解决 | 补充安全测试，验证401/403场景 |

### 3.2 典型问题深度分析
**问题描述**：单元测试都成功，但是总体测试失败
**问题分析**：多测试用例并发执行，导致数据库事务冲突、数据污染，符合测试与验证章节提到的并发问题。
**解决过程**：
1. 为测试方法添加 `@Transactional` 实现自动回滚
2. 分离单元测试与集成测试执行任务
3. 优化测试数据准备与清理逻辑
   **经验总结**：多测试并发易引发数据库冲突，需做好**事务隔离、数据独立、用例解耦**。

---

## 四、下周工作计划
### 4.1 计划完成的任务
| 任务编号 | 任务描述 | 预计完成度 | 负责人 | 优先级 |
|---------|----------------|-------|-----|-----|
| T-7-1 | 实现 JWT 登录认证 | 100% | 简民浩 | 高 |
| T-7-2 | 完成接口权限拦截 | 100% | 简民浩 | 高 |
| T-7-3 | 实现用户更新、角色分配 | 100% | 简民浩 | 中 |
| T-7-4 | 系统整体联调 | 100% | 简民浩 | 中 |
| T-7-5 | 完善测试用例覆盖 | 100% | 简民浩 | 中 |

### 4.2 需要提前准备的知识/技术
1. [Spring Security + JWT]：权限认证与安全测试
2. [拦截器与过滤器]：接口权限控制
3. [测试覆盖率工具]：提升代码测试覆盖率

---

## 五、个人贡献声明
### 5.1 本周个人工作量统计
| 工作类型 | 具体内容 | 工作量估计（小时） |
|---------|------------|-----------|
| 需求分析 | 接口设计与测试规划 | 1 |
| 后端开发 | Service + Controller 开发 | 6 |
| 测试调试 | 单元/集成/API/安全测试 | 4 |
| 性能测试 | 基础压测与结果分析 | 1 |
| 文档编写 | 报告与接口注释 | 1 |
| 其他 | 资料查阅与问题解决 | 1 |
| **合计** | | **14 小时** |

### 5.2 本周个人贡献亮点
1. 完成 RBAC 全套 RESTful API，结构标准规范，满足测试与验证要求。
2. 搭建**单元+集成+API+安全+性能**完整测试体系，符合测试金字塔策略。
3. 统一返回格式、异常处理，代码可测试性与可维护性强。
4. 所有接口、功能、安全场景均通过测试验证。

### 5.3 本周自我评价
| 评价维度 | 自我评分（1-5分） | 说明 |
|---------|------------|------------------------------|
| 代码质量 | 5 分 | 规范、注释完整、可测试性高 |
| 工作效率 | 5 分 | 按时完成开发与全流程测试 |
| 团队协作 | 5 分 | 独立完成、沟通顺畅 |
| 学习能力 | 5 分 | 快速掌握测试体系与工具使用 |
| **综合评分** | **5 分** | |

**改进计划**：深入学习 Spring Security 权限控制，完善登录认证与安全测试覆盖。

---

## 六、对课程/老师的建议
### 6.1 本周课程内容反馈
| 评价维度 | 评分（1-5分） | 说明 |
|---------|----------|------|
| 课程内容难度 | 5分       | 5分=太难  3分=适中  1分=太简单 |
| 课程内容实用性 | 5 分      | 5分=非常实用  1分=不实用 |
| 课堂教学效果 | 5分       | 5分=效果好  1分=效果差 |

**建议**：
希望下周讲解 **JWT + 权限拦截 + 安全测试** 的完整实现流程，帮助更好完成认证与测试闭环。

### 6.2 需要老师帮助的问题
1. 我的映射xml出现红色警告，虽然不影响运行，但强迫症想解决，一直没找到原因。

---

## 附录：参考资料
1. [JUnit 5用户指南](https://junit.org/junit5/docs/current/user-guide/)
2. [Mockito文档](https://javadoc.io/doc/org.mockito/mockito-core/)
3. [RestAssured文档](https://rest-assured.io/)
4. [MyBatis 官方文档 - 注解开发](https://mybatis.org/mybatis-3/zh/java-api.html)
5. [Spring Boot 测试官方文档](https://spring.io/guides/gs/testing-web/)

---
**报告人签名**：简民浩
**提交日期**：2026年4月22日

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
