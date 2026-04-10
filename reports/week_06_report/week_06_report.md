# 项目综合设计 - 周进度报告
## 基本信息
| 项目 | 内容                          |
|-----|-----------------------------|
| **报告周次** | 第6周                         |
| **报告日期** | 2026年4月10日                  |
| **团队名称** | 无                           |
| **项目主题** | RBAC 权限系统——RESTful API 完整实现 |
| **报告人姓名** | 简民浩                         |
| **报告人学号** | 222023320082029             |
| **报告人角色** | □ 组长 ☑ 组员                   |
| **本周Git提交次数** | 3 次                         |
| **本周代码行数** | 约 3500 行                    |
---
## 一、本周工作总结
### 1.1 完成的功能/任务
| 任务编号  | 任务描述   | 完成度  | 负责人 | 备注   |
|-------|--------|------|-----|------|
| T-6-1 | 编写 Service 层接口及实现类 | 100% | 简民浩 | 已完成 |
| T-6-2 | 编写 Controller 层 RESTful API | 100% | 简民浩 | 已完成 |
| T-6-3 | 实现用户模块接口 | 100% | 简民浩 | 已完成 |
| T-6-4 | 实现角色模块接口 | 100% | 简民浩 | 已完成 |
| T-6-5 | 实现权限模块接口 | 100% | 简民浩 | 已完成 |
| T-6-6 | 编写单元测试并全部通过 | 100% | 简民浩 | 已完成 |
**完成度说明**：
- `100%`：完成用户、角色、权限、认证四大模块 RESTful API 开发，实现统一返回格式、分页查询、异常处理，所有单元测试通过。
![测试成功.png](%E6%B5%8B%E8%AF%95%E6%88%90%E5%8A%9F.png)
---
### 1.2 技术实现要点
#### 功能1：统一返回封装 ApiResponse
**实现思路**：使用统一返回对象包装接口结果，保证前后端数据格式一致。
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
- 难点：返回格式混乱，前端难以统一处理
- 解决方案：使用 ApiResponse 封装 success、code、message、data

#### 功能2：Service 层业务实现
**实现思路**：Service 调用 Mapper，完成业务逻辑、参数校验、异常处理。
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
- 难点：用户不存在时未做判断
- 解决方案：查询为空时抛出异常，统一返回 404

#### 功能3：Controller 层 RESTful API
**实现思路**：按模块编写控制器，提供 GET/DELETE 标准接口，添加 Swagger 注解。
**关键代码片段**
```bash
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
    *
    * 教学点：
    * - 需要 user:read 权限
    * - 分页参数：page和size
    * - 排序参数：orderBy和orderDirection
    *
    * @param page          页码（从0开始）
    * @param size          每页大小
    * @param orderBy       排序字段
    * @param orderDirection 排序方向（ASC/DESC）
    * @return 用户列表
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
```
**遇到的难点及解决**：
- 难点：分页参数与条件参数传递复杂
- 解决方案：使用 @RequestParam 接收可选参数，传入 Service 层处理


---
## 二、技术收获与学习心得
### 2.1 本周学到的技术知识点
1. **[RESTful API 设计]**
    - 学习场景：用户、角色、权限接口开发
    - 掌握程度：□ 了解  √ 熟悉  □ 掌握  □ 精通
    - 学习心得：掌握资源命名、请求方法、状态码规范，接口结构清晰统一。

2. **[Spring Boot 三层架构]**
    - 学习场景：Controller → Service → Mapper
    - 掌握程度：□ 了解  √ 熟悉  □ 掌握  □ 精通
    - 学习心得：理解各层职责，代码结构更清晰、易于维护。

3. **[统一返回与全局异常]**
    - 学习场景：接口标准化
    - 掌握程度：□ 了解  √ 熟悉  □ 掌握  □ 精通
    - 学习心得：统一返回格式与异常处理，提升系统健壮性。

4. **[Swagger 接口文档]**
    - 学习场景：接口测试与文档生成
    - 掌握程度：□ 了解  √ 熟悉  □ 掌握  □ 精通
    - 学习心得：使用注解自动生成可在线测试的接口文档。

---
### 2.2 代码质量改进
- [√] 遵循阿里巴巴Java编码规范
- [√] 对代码进行了重构，提升了可读性/可维护性
- [√] 优化了数据库查询性能
- [ ] 优化了前端页面加载速度
- [√] 添加了必要的单元测试

**具体说明**：
- 接口命名规范、包结构清晰
- 统一返回体、统一异常处理
- 为所有接口添加 Swagger 注解
- 编写正向、反向测试用例，保证接口稳定

---
## 三、遇到的问题与解决方案
### 3.1 技术问题记录
| 问题编号  | 问题描述 | 影响范围 | 解决状态 | 解决方案 |
|-------|--------|------|-----|------|
| P-6-1 | 接口返回格式不统一 | 全部接口 | ✅ 已解决 | 使用 ApiResponse 统一封装 |
| P-6-2 | 查询结果为空未处理 | 用户/角色详情 | ✅ 已解决 | 判断 null 并返回 404 |
| P-6-3 | Swagger 文档不完整 | 接口文档 | ✅ 已解决 | 补全 @Operation 等注解 |

### 3.2 典型问题深度分析
**问题描述**：单元测试都成功，但是总体测试失败
**问题分析**：可能与数据库占用有关，数据库事务并发问题
**解决过程**：
1. 尝试每一个都事务注解
2. 尝试进行数据库分离
3. 尝试分开测试
   **经验总结**：像这种多测试一起的，很容易造成数据库并发问题

---
## 四、下周工作计划
### 4.1 计划完成的任务
| 任务编号 | 任务描述           | 预计完成度 | 负责人 | 优先级 |
|---------|----------------|-------|-----|-----|
| T-7-1 | 实现 JWT 登录认证 | 100%  | 简民浩 | 高   |
| T-7-2 | 完成接口权限拦截 | 100%  | 简民浩 | 高   |
| T-7-3 | 实现用户更新、角色分配 | 100%  | 简民浩 | 中   |
| T-7-4 | 系统整体联调 | 100%  | 简民浩 | 中   |

### 4.2 需要提前准备的知识/技术
1. [Spring Security + JWT]：权限认证
2. [拦截器与过滤器]：接口权限控制

---
## 五、个人贡献声明
### 5.1 本周个人工作量统计
| 工作类型 | 具体内容       | 工作量估计（小时） |
|---------|------------|-----------|
| 需求分析 | 接口设计与规划 | 1         |
| 后端开发 | Service + Controller 开发 | 6         |
| 测试调试 | 单元测试与调试 | 3         |
| 文档编写 | 报告与接口注释 | 1         |
| 其他 | 资料查阅 | 1         |
| **合计** |            | **12 小时** |

### 5.2 本周个人贡献亮点
1. 完成 RBAC 全套 RESTful API，结构标准规范。
2. 统一返回格式、异常处理，代码可维护性强。
3. 所有接口均通过测试与 Swagger 验证。

### 5.3 本周自我评价
| 评价维度 | 自我评分（1-5分） | 说明 |
|---------|------------|------------------------------|
| 代码质量 | 5 分        | 规范、注释完整 |
| 工作效率 | 5 分        | 按时完成任务 |
| 团队协作 | 5 分        | 独立完成、沟通顺畅 |
| 学习能力 | 5 分        | 快速掌握 API 开发 |
| **综合评分** | **5 分**    |  |

**改进计划**：学习 Spring Security 权限控制，完善登录认证。

---
## 六、对课程/老师的建议
### 6.1 本周课程内容反馈
| 评价维度 | 评分（1-5分） | 说明 |
|---------|----------|------|
| 课程内容难度 | 4分       | 5分=太难 &nbsp; 3分=适中 &nbsp; 1分=太简单 |
| 课程内容实用性 | 5 分      | 5分=非常实用 &nbsp; 1分=不实用 |
| 课堂教学效果 | 5分       | 5分=效果好 &nbsp; 1分=效果差 |
**建议**：
希望下周讲解 **JWT + 权限拦截** 的完整实现流程，这个方面不太明白
---
### 6.2 需要老师帮助的问题
1. 我的映射xml出现红色警告，虽然不影响运行，但我强迫症想解决，解决不了
---
## 附录：参考资料
列出本周参考的重要技术文档、教程、博客等：
1. [MyBatis 官方文档 - 注解开发](https://mybatis.org/mybatis-3/zh/java-api.html)
2. [MyBatis 官方文档 - 动态SQL](https://mybatis.org/mybatis-3/zh/dynamic-sql.html)
3. [MyBatis 官方文档 - 结果映射](https://mybatis.org/mybatis-3/zh/result-maps.html)
4. [Spring Boot 整合 MyBatis 实战教程](https://blog.csdn.net/weixin_45081575/article/details/128989336)
5. [MyBatis 常见问题及解决方案汇总](https://www.cnblogs.com/liuyangfirst/p/11270216.html)
---
**报告人签名**：简民浩
**提交日期**：2026年4月10日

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