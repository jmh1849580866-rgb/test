# 项目综合设计 - 周进度报告
## 基本信息
| 项目 | 内容                          |
|-----|-----------------------------|
| **报告周次** | 第7周                         |
| **报告日期** | 2026年4月14日                  |
| **团队名称** | 无                           |
| **项目主题** | RBAC 权限系统——JWT 安全机制实现 |
| **报告人姓名** | 简民浩                         |
| **报告人学号** | 222023320082029             |
| **报告人角色** | □ 组长 ☑ 组员                   |
| **本周Git提交次数** | 4 次                         |
| **本周代码行数** | 约 2000 行                    |
---
## 一、本周工作总结
### 1.1 完成的功能/任务
| 任务编号  | 任务描述   | 完成度  | 负责人 | 备注   |
|-------|--------|------|-----|------|
| T-7-1 | 实现 JWT 登录接口 /api/auth/login | 100% | 简民浩 | 已完成 |
| T-7-2 | 实现 JwtTokenProvider 工具类 | 100% | 简民浩 | 已完成 |
| T-7-3 | 实现 JwtAuthenticationFilter 过滤器 | 100% | 简民浩 | 已完成 |
| T-7-4 | 实现 CustomUserDetailsService 用户详情服务 | 100% | 简民浩 | 已完成 |
| T-7-5 | 完成 Spring Security 配置 | 100% | 简民浩 | 已完成 |
| T-7-6 | 实现密码加密与全局异常处理 | 100% | 简民浩 | 已完成 |
| T-7-7 | 完成接口权限控制与单元测试 | 100% | 简民浩 | 测试通过 |
**完成度说明**：
- `100%`：完成 JWT 登录认证、无状态认证、过滤器、权限拦截、密码加密，所有接口完成认证保护，单元测试全部通过。
- ![测试成功截图.png](%E6%B5%8B%E8%AF%95%E6%88%90%E5%8A%9F%E6%88%AA%E5%9B%BE.png)
---
### 1.2 技术实现要点
#### 功能1：JWT 登录接口实现
**实现思路**：接收用户名密码，通过 AuthenticationManager 认证，成功后生成 JWT Token 返回。
**关键代码片段**
```bash
 @PostMapping("/login")
@Operation(
        summary = "用户登录",
        description = "使用用户名和密码登录系统。登录成功后返回JWT token，后续请求需要在请求头中携带此token。"
)
@ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
                responseCode = "200",
                description = "登录成功，返回JWT token",
                content = @Content(schema = @Schema(implementation = ApiResponse.class))
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
                responseCode = "401",
                description = "用户名或密码错误",
                content = @Content
        )
})
```
**遇到的难点及解决**：
- 难点：登录成功后无法正确获取用户权限生成 Token
- 解决方案：通过 CustomUserDetailsService 加载完整用户与权限信息

#### 功能2：JwtTokenProvider 工具类
**实现思路**：实现 Token 生成、验证、解析、获取用户名、获取认证信息。
**关键代码片段**
```java
 public String generateToken(Authentication authentication) {
    String username = authentication.getName();

    List<String> authorities = authentication.getAuthorities().stream()
            .map(GrantedAuthority::getAuthority)
            .collect(Collectors.toList());

    Date now = new Date();
    Date expiryDate = new Date(now.getTime() + jwtConfig.getExpiration());

    return Jwts.builder()
            .subject(username)
            .claim("authorities", authorities)
            .issuedAt(now)
            .expiration(expiryDate)
            .signWith(secretKey)
            .compact();
}
```
**遇到的难点及解决**：
- 难点：Token 权限解析异常
- 解决方案：正确将权限存入 claims，并在解析时重新构建 Authentication

#### 功能3：JWT 认证过滤器
**实现思路**：继承 OncePerRequestFilter，从请求头提取 Token，验证通过后设置认证上下文。
**关键代码片段**
```java
@Slf4j
@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtTokenProvider jwtTokenProvider;
    private final JwtConfig jwtConfig;

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {
        try {
            String jwt = extractJwtFromRequest(request);

            if (StringUtils.hasText(jwt) && jwtTokenProvider.validateToken(jwt)) {
                Authentication authentication = jwtTokenProvider.getAuthentication(jwt);

                SecurityContextHolder.getContext().setAuthentication(authentication);

                log.debug("Set Authentication for user: {}", authentication.getName());
            }
        } catch (Exception ex) {
            log.error("Could not set user authentication in security context", ex);
        }

        filterChain.doFilter(request, response);
    }

    private String extractJwtFromRequest(HttpServletRequest request) {
        String bearerToken = request.getHeader(jwtConfig.getHeader());

        if (StringUtils.hasText(bearerToken) && bearerToken.startsWith(jwtConfig.getPrefix() + " ")) {
            return bearerToken.substring(jwtConfig.getPrefix().length() + 1);
        }

        return null;
    }
}
```
**遇到的难点及解决**：
- 难点：过滤器不生效
- 解决方案：在 SecurityConfig 中正确添加在 UsernamePasswordAuthenticationFilter 之前

#### 功能4：Spring Security 配置
**实现思路**：关闭 CSRF，设置无状态会话，配置公开接口，添加过滤器与异常处理器。
**关键代码片段**
```java
 @Bean
public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
    http
            .cors(cors -> cors.configurationSource(corsConfigurationSource()))
            .csrf(csrf -> csrf.disable())
            .authenticationProvider(authenticationProvider())
            .authorizeHttpRequests(auth -> auth
                    // 公开端点：认证、H2控制台、Swagger UI
                    .requestMatchers(
                            "/api/auth/**",
                            "/h2-console/**",
                            "/error",
                            "/swagger-ui/**",
                            "/swagger-ui.html",
                            "/v3/api-docs/**",
                            "/swagger-resources/**",
                            "/webjars/**",
                            "/api-docs/**"
                    ).permitAll()
                    // 管理员端点
                    .requestMatchers("/api/admin/**").hasRole("ADMIN")
                    // 其他请求需要认证
                    .anyRequest().authenticated()
            )
            .exceptionHandling(exception -> exception
                    .authenticationEntryPoint(jwtAuthenticationEntryPoint)
                    .accessDeniedHandler(jwtAccessDeniedHandler)
            )
            .sessionManagement(session -> session
                    .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            )
            .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

    http.headers(headers -> headers.frameOptions(frame -> frame.sameOrigin()));

    return http.build();
}
```
**遇到的难点及解决**：
- 难点：接口依然可以匿名访问
- 解决方案：移除旧 permitAll，配置 anyRequest().authenticated()

---
## 二、技术收获与学习心得
### 2.1 本周学到的技术知识点
1. **[JWT 认证机制]**
    - 学习场景：用户登录、无状态认证
    - 掌握程度：□ 了解  √ 熟悉  □ 掌握  □ 精通
    - 学习心得：理解 JWT 结构、签名、过期机制，掌握前后端分离认证模式。

2. **[Spring Security 安全框架]**
    - 学习场景：接口权限控制、登录认证
    - 掌握程度：□ 了解  √ 熟悉  □ 掌握  □ 精通
    - 学习心得：掌握 Security 流程、过滤器链、上下文、UserDetails 等核心组件。

3. **[BCrypt 密码加密]**
    - 学习场景：用户注册、密码验证
    - 掌握程度：□ 了解  √ 熟悉  □ 掌握  □ 精通
    - 学习心得：使用 BCrypt 单向加密，数据库不存储明文密码，更安全。

4. **[无状态会话]**
    - 学习场景：RESTful API 认证
    - 掌握程度：□ 了解  √ 熟悉  □ 掌握  □ 精通
    - 学习心得：服务端不存储 Session，全部依赖 JWT，适合分布式部署。

5. **[接口权限控制]**
    - 学习场景：受保护接口访问
    - 掌握程度：□ 了解  √ 熟悉  □ 掌握  □ 精通
    - 学习心得：实现登录拦截、权限不足、未授权统一返回格式。

---
### 2.2 代码质量改进
- [√] 遵循阿里巴巴Java编码规范
- [√] 对代码进行了重构，提升了可读性/可维护性
- [√] 优化了数据库查询性能
- [] 优化了前端页面加载速度
- [√] 添加了必要的单元测试
  **具体说明**：
- 安全相关类职责清晰，分层明确
- 统一异常返回格式，便于前端处理
- 密码加密存储，安全性提升
- JWT 配置从配置文件读取，不硬编码
- 完成 JWT、登录、权限拦截相关测试用例

---
## 三、遇到的问题与解决方案
### 3.1 技术问题记录
| 问题编号  | 问题描述 | 影响范围 | 解决状态 | 解决方案 |
|-------|--------|------|-----|------|
| P-7-1 | JWT 过滤器不生效，无法解析 Token | 全部接口 | ✅ 已解决 | 正确配置过滤器顺序与请求头提取规则 |
| P-7-2 | 登录成功但权限无法注入 | 权限控制 | ✅ 已解决 | 完善 CustomUserDetails 权限集合 |
| P-7-3 | Security 配置后接口依然公开 | 认证失效 | ✅ 已解决 | 移除旧 permitAll，配置正确认证规则 |
| P-7-4 | Token 解析报错签名异常 | JWT 功能 | ✅ 已解决 | 保证密钥长度足够且配置一致 |
| P-7-5 | 未登录访问不返回 401 | 异常处理 | ✅ 已解决 | 实现 JwtAuthenticationEntryPoint |

### 3.2 典型问题深度分析
**问题描述**：JWT 过滤器配置后，请求不进入过滤器，接口依然可以匿名访问。
**问题分析**：
1. 配置顺序错误，未加在指定过滤器之前
2. 请求头格式或前缀错误

 **解决过程**：
1. 在 SecurityConfig 中使用 addFilterBefore 加入链
2. 统一 Bearer 前缀格式
**经验总结**：Spring Security 过滤器顺序非常关键，配置错误会直接导致认证失效。
---
## 四、下周工作计划
### 4.1 计划完成的任务
| 任务编号  | 任务描述           | 预计完成度 | 负责人 | 优先级 |
|-------|----------------|-------|-----|-----|
| T-8-1 | 完善管理员接口 | 100%  | 简民浩 | 高   |
| T-8-2 | 完成系统整体联调与测试 | 100%  | 简民浩 | 高   |

### 4.2 需要提前准备的知识/技术
1. [ 测试REST API]
2. [验证系统功能]
3. [Swagger 权限认证配置]
---
## 五、个人贡献声明
### 5.1 本周个人工作量统计
| 工作类型 | 具体内容       | 工作量估计（小时） |
|---------|------------|-----------|
| 需求分析 | JWT 安全机制需求梳理 | 1 |
| 后端开发 | JWT、Security、登录、过滤器 | 7 |
| 测试调试 | 单元测试与接口调试 | 3 |
| 文档编写 | 报告与注释 | 1 |
| 其他 | 资料查阅与问题排查 | 1 |
| **合计** |            | **13 小时** |

### 5.2 本周个人贡献亮点
1. 完整实现 JWT 登录认证体系，支持无状态访问。
2. 完成 Spring Security 全套配置，实现接口保护与权限拦截。
3. 统一异常返回，密码加密存储，系统安全性大幅提升。

### 5.3 本周自我评价
| 评价维度 | 自我评分（1-5分） | 说明 |
|---------|------------|------------------------------|
| 代码质量 | 5 分        | 结构清晰、注释完整 |
| 工作效率 | 5 分        | 按时完成任务 |
| 团队协作 | 5 分        | 独立完成、沟通顺畅 |
| 学习能力 | 5 分        | 快速掌握 Spring Security + JWT |
| **综合评分** | **5 分**    |  |

**改进计划**：继续学习 @PreAuthorize 细粒度权限控制与动态权限。

---
## 六、对课程/老师的建议
### 6.1 本周课程内容反馈
| 评价维度 | 评分（1-5分） | 说明 |
|---------|----------|------|
| 课程内容难度 | 5分       | 内容较难，理解成本高 |
| 课程内容实用性 | 5 分      | 非常实用 |
| 课堂教学效果 | 5分       | 效果好 |
**建议**：
希望能多讲解有关测试的测试方法，并给出示例代码。

### 6.2 需要老师帮助的问题
1. 希望讲解 XML 文件红色警告不影响运行但无法消除的解决方案。
---
## 附录：参考资料
1. [Spring Security 官方文档](sslocal://flow/file_open?url=https%3A%2F%2Fdocs.spring.io%2Fspring-security%2Freference%2Findex.html&flow_extra=eyJsaW5rX3R5cGUiOiJjb2RlX2ludGVycHJldGVyIn0=)
2. [JJWT 官方文档](sslocal://flow/file_open?url=https%3A%2F%2Fgithub.com%2Fjwtk%2Fjjwt&flow_extra=eyJsaW5rX3R5cGUiOiJjb2RlX2ludGVycHJldGVyIn0=)
3. [JWT 入门教程 - 阮一峰](sslocal://flow/file_open?url=https%3A%2F%2Fwww.ruanyifeng.com%2Fblog%2F2018%2F07%2Fjson_web_token-tutorial.html&flow_extra=eyJsaW5rX3R5cGUiOiJjb2RlX2ludGVycHJldGVyIn0=)
4. 第7周教程：07-JWT安全机制实现.md
---
**报告人签名**：简民浩
**提交日期**：2026年4月14日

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