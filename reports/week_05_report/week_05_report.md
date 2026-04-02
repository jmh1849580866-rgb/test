# 项目综合设计 - 周进度报告
## 基本信息
| 项目 | 内容              |
|-----|-----------------|
| **报告周次** | 第5周             |
| **报告日期** | 2026年4月3日       |
| **团队名称** | 无               |
| **项目主题** | RBAC 权限系统       |
| **报告人姓名** | 简民浩             |
| **报告人学号** | 222023320082029 |
| **报告人角色** | □ 组长 ☑ 组员       |
| **本周Git提交次数** | 6 次             |
| **本周代码行数** | 约 2000 行        |
---
## 一、本周工作总结
### 1.1 完成的功能/任务
| 任务编号  | 任务描述   | 完成度  | 负责人 | 备注   |
|-------|--------|------|-----|------|
| T-6-1 | 编写RoleMapper接口注解式CRUD | 100% | 简民浩 | 测试通过 |
| T-6-2 | 实现RoleMapper.xml多表关联查询 | 100% | 简民浩 | 测试通过 |
| T-6-3 | 完成PermissionMapper接口与XML映射 | 100% | 简民浩 | 测试通过 |
| T-6-4 | 实现UserMapper动态SQL | 100% | 简民浩 | 测试通过 |
| T-6-5 | 编写UserRoleMapper注解与批量操作XML | 100% | 简民浩 | 测试通过 |
| T-6-6 | 运行所有Mapper单元测试 | 100% | 简民浩 | 全部通过 |
**完成度说明**：
- `100%`：完成所有Mapper层接口注解、XML映射文件编写，实现CRUD、多表关联、动态SQL、分页、批量操作，运行单元测试全部通过
![测试成功截图.png](%E6%B5%8B%E8%AF%95%E6%88%90%E5%8A%9F%E6%88%AA%E5%9B%BE.png)
---
### 1.2 技术实现要点
#### 功能1：Mapper接口注解式CRUD实现
**实现思路**：基于MyBatis注解完成单表增删改查，插入方法配置自增主键回显，查询方法通过@Param指定参数名，使用#{参数}做预编译占位符防SQL注入。
**关键代码片段**（配置）
```java
   /**
 * 插入角色
 */
@Insert("INSERT INTO roles (name, description) " +
        "VALUES (#{name}, #{description})")
@Options(useGeneratedKeys = true, keyProperty = "id")
int insert(Role role);

/**
 * 根据ID更新角色
 */
@Update("UPDATE roles SET " +
        "name = #{name}, " +
        "description = #{description}, " +
        "updated_at = CURRENT_TIMESTAMP " +
        "WHERE id = #{id}")
int updateById(Role role);
```
**遇到的难点及解决**：
- 难点：插入后自增主键无法回显到实体类
- 解决方案：添加@Options(useGeneratedKeys = true, keyProperty = "id")注解指定主键属性

#### 功能2：多表关联查询XML实现
**实现思路**：通过LEFT JOIN实现表关联，利用MyBatis已定义的ResultMap完成实体类与查询结果的映射，通过列别名匹配实体类字段，处理一对多/多对多关系数据封装。
**关键代码片段**：
```bash
  <resultMap id="RoleWithPermissionsResultMap" type="cn.edu.swu.rbac.model.Role" extends="BaseResultMap">
        <collection property="permissions" ofType="cn.edu.swu.rbac.model.Permission">
            <id column="permission_id" property="id"/>
            <result column="permission_name" property="name"/>
            <result column="permission_description" property="description"/>
            <result column="permission_resource" property="resource"/>
            <result column="permission_action" property="action"/>
            <result column="permission_created_at" property="createdAt"/>
            <result column="permission_updated_at" property="updatedAt"/>
        </collection>
    </resultMap>
    
     <!--
    根据用户ID查询角色
    -->
    <select id="selectByUser" resultMap="BaseResultMap">
        SELECT r.*
        FROM roles r
                 INNER JOIN user_role ur ON r.id = ur.role_id
        WHERE ur.user_id = #{userId}
        ORDER BY r.id
    </select>
```
**遇到的难点及解决**：
- 难点：多表关联时字段名冲突导致映射失败
- 解决方案：为关联表字段添加别名，保证与ResultMap中column属性一致

#### 功能3：UserMapper动态SQL实现
**实现思路**：使用<where>、<if>标签实现动态条件查询，<choose>标签完成动态排序，LIMIT+OFFSET实现分页，<foreach>标签处理批量IN查询。
**关键代码片段**：
```bash
 <!--
    动态查询用户（带条件过滤）
    - <where> 自动处理WHERE关键字和AND前缀
    - <if> 条件判断
    -->
    <select id="selectByCondition" resultMap="BaseResultMap" parameterType="map">
        SELECT * FROM users
        <where>
            <!-- 用户名模糊查询 -->
            <if test="username != null and username != ''">
                AND username LIKE CONCAT('%', #{username}, '%')
            </if>
            <!-- 邮箱模糊查询 -->
            <if test="email != null and email != ''">
                AND email LIKE CONCAT('%', #{email}, '%')
            </if>
            <!-- 账户状态 -->
            <if test="enabled != null">
                AND enabled = #{enabled}
            </if>
            <!-- 创建时间范围 -->
            <if test="startDate != null">
                AND created_at &gt;= #{startDate}
            </if>
            <if test="endDate != null">
                AND created_at &lt;= #{endDate}
            </if>
        </where>
        ORDER BY created_at DESC
    </select>

```
**遇到的难点及解决**：
- 难点：<foreach>标签批量操作时参数遍历与SQL拼接错误
- 解决方案：正确配置collection、item、separator属性，结合@Param注解指定集合参数名

#### 功能4: 批量插入/删除XML实现
**实现思路**：基于MyBatis<foreach>标签遍历集合参数，拼接批量SQL语句，减少数据库交互次数提升效率，实现用户-角色关联关系的批量新增与删除。
**关键代码片段**：
```bash
<!--
UserRoleMapper XML映射文件
教学点：
1. 批量插入 - 使用foreach实现批量操作
2. 动态SQL - foreach的使用
3. 性能优化 - 批量操作减少数据库往返
-->
<mapper namespace="cn.edu.swu.rbac.mapper.UserRoleMapper">

    <!--
    批量为用户分配角色
    教学点：
    - foreach循环实现批量插入
    - item: 循环变量名
    - collection: 要遍历的集合
    - separator: 分隔符
    -->
    <insert id="batchInsert">
        INSERT INTO user_role (user_id, role_id)
        VALUES
        <foreach collection="roleIds" item="roleId" separator=",">
            (#{userId}, #{roleId})
        </foreach>
    </insert>
```
**遇到的难点及解决**：
- 难点：批量插入时数据库字段与实体类属性不匹配
- 解决方案：核对XML中SQL字段名与数据库表结构，保证一一对应
---
## 二、技术收获与学习心得
### 2.1 本周学到的技术知识点
1. **[MyBatis注解式开发]**：MyBatis单表操作方式
   - 学习场景：编写RoleMapper、PermissionMapper单表CRUD时
   - 掌握程度：□ 了解 &nbsp; √ 熟悉 &nbsp; □ 掌握 &nbsp; □ 精通
   - 学习心得：@Select/@Insert/@Update/@Delete注解可快速实现单表操作，@Options注解能配置自增主键、缓存等特性，@Param注解解决多参数绑定问题，相比XML更简洁高效，适合简单的单表操作。
2. **[MyBatis XML映射文件]**：复杂SQL处理
   - 学习场景：实现多表关联、批量操作时
   - 掌握程度：□ 了解 &nbsp; √ 熟悉 &nbsp; □ 掌握 &nbsp; □ 精通
   - 学习心得：XML映射文件适合处理复杂SQL，通过ResultMap可灵活配置实体类与数据库表的映射关系，解决字段名不一致、一对多/多对多关系映射问题，namespace属性必须与Mapper接口全类名一致，保证接口与XML的绑定。
3. **[MyBatis动态SQL]**：灵活构建SQL语句
   - 学习场景：编写UserMapper条件查询、分页、批量查询时
   - 掌握程度：□ 了解 &nbsp; □ 熟悉 &nbsp; √ 掌握 &nbsp; □ 精通
   - 学习心得：<where>标签可自动处理AND/OR前缀，避免WHERE 1=1的冗余写法；<if>标签实现条件判断，<choose>标签完成多选一逻辑；<foreach>标签支持集合遍历，可实现IN查询、批量插入；动态SQL让SQL语句能根据业务需求灵活调整，提升代码的复用性和扩展性。
4. **[MyBatis多表关联查询]**：关系型数据处理
   - 学习场景：实现用户-角色-权限多表关联查询时
   - 掌握程度：□ 了解 &nbsp; √ 熟悉 &nbsp; □ 掌握 &nbsp; □ 精通
   - 学习心得：通过LEFT JOIN/INNER JOIN实现表关联，查询多对多关系时需借助中间关联表，结合ResultMap的<collection>标签可将关联数据封装为集合属性，实现实体类的嵌套映射，相比多次单表查询，多表关联查询减少了数据库交互次数。
5. **[MyBatis分页实现]**：基础分页方案
   - 学习场景：编写UserMapper分页查询时
   - 掌握程度：□ 了解 &nbsp; √ 熟悉 &nbsp; □ 掌握 &nbsp; □ 精通
   - 学习心得：基于MySQL的LIMIT和OFFSET关键字实现分页，通过动态SQL拼接分页参数，先查询总记录数再查询分页数据，保证分页的准确性，该方式是MyBatis基础分页方案，简单易用，适合小型项目开发。
---
### 2.2 代码质量改进
本周在代码规范、重构、优化方面做了哪些工作？
- [√] 遵循阿里巴巴Java编码规范（或前端编码规范）
- [√] 对代码进行了重构，提升了可读性/可维护性
- [√] 优化了数据库查询性能
- [  ] 优化了前端页面加载速度
- [√] 添加了必要的单元测试
  **具体说明**：
- Mapper接口方法名（如selectById、insert、updateById），命名语义化；
- XML文件中SQL语句格式化排版，添加必要注释，关键查询语句添加列别名；
- 采用批量操作替代多次单条操作，减少数据库连接次数；多表关联查询替代多次单表查询，提升查询效率；
- 为每个Mapper接口编写对应的单元测试，覆盖增删改查、异常场景，保证代码正确性。
---
## 三、遇到的问题与解决方案
### 3.1 技术问题记录
| 问题编号 | 问题描述                             | 影响范围                        | 解决状态 | 解决方案                                          | 参考链接                  |
|---------|----------------------------------|-----------------------------|---------|-----------------------------------------------|-----------------------|
| P-6-1 | 插入数据后自增主键无法回显到实体类                | RoleMapper/PermissionMapper功能 | ✅ 已解决 | 在插入方法上添加@Option                               | MyBatis官方文档-注解配置      |
| P-6-2 | 多表关联查询时字段名冲突导致映射失败               | 所有关联查询功能                    | ✅ 已解决 | 为关联表字段添加别名，保证与ResultMap的column属性一致            | MyBatis官方文档-ResultMap |
| P-6-3 | <foreach>标签批量操作时提示参数未找到          | UserMapper/UserRoleMapper批量操作 | ✅ 已解决 | 正确配置<foreach>的collection属性                    | MyBatis官方文档-动态SQL     |
| P-6-4 | 数据查询语句无法解析                       | 所有查询                        | ✅ 已解决 | 数据库配置                                         | Hdatabase             |
| P-6-5 | 单元测试时报错"Invalid bound statement" | 所有Mapper测试                  | ✅ 已解决 | 核对XML文件namespace与Mapper接口全类名、XML中id与接口方法名的一致性 | MyBatis常见问题排查         |
--
### 3.2典型问题深度分析（至少1个）
**问题描述**：在编写UserMapper的selectByIds方法时，使用<foreach>标签实现IN查询，运行测试时报错“Parameter 'ids' not found”，多次检查参数名仍无法解决。
**问题分析**：
1. 可能大概未使用@Param注解指定参数名；
2. MyBatis默认无法识别集合类型的参数名；
3. 未考虑MyBatis对无注解多参数/集合参数的默认命名规则，导致参数绑定失败。

**解决过程**：
1. 尝试 1：修改<foreach>标签的collection属性为"list"（MyBatis对List集合的默认命名），测试成功，但可读性差；
2. 尝试 2：在Mapper接口方法参数上添加@Param("ids")注解，即List<User> selectByIds(@Param("ids") List<Long> ids)，保持<foreach>标签collection="ids"，测试成功，且语义化更强；
3. 最终方案：采用方式2，通过@Param注解显式指定集合参数名，保证代码的可读性和可维护性。

**经验总结**：
- MyBatis中Mapper接口方法的集合/数组类型参数，必须通过@Param注解显式指定参数名，避免依赖默认命名；
- 编写XML映射文件时，参数名需与接口@Param注解或实体类属性名严格一致；
- 遇到参数绑定问题，优先检查@Param注解、XML中参数名、方法参数名三者的一致性。
---
## 四、下周工作计划
### 4.1 计划完成的任务
| 任务编号 | 任务描述           | 预计完成度 | 负责人 | 优先级 |
|---------|----------------|-------|-----|-----|
| T-7-1 | 编写Service层接口及实现类 | 100%  | 简民浩 | 高   |
| T-7-2 | 创建Controller并处理HTTP请求 | 100%  | 简民浩 | 高   |
| T-7-3 | 编写Service层单元测试 | 100%  | 简民浩 | 高   |
| T-7-4 | 处理Service层异常情况 | 100%  | 简民浩 | 中   |
**优先级说明**：
- 高：核心功能，必须完成
- 中：重要功能，尽量完成
- 低：锦上添花，可适当延后
---
### 4.2 需要提前准备的知识/技术
为了完成下周的任务，需要学习哪些内容？
1. [Spring Boot Service层开发]：RBAC权限系统技术栈
   - 学习资源：Spring Boot官方文档-业务层开发
2. [RESTful API设计]：RESTful API设计原则
   - 学习资源：老师发布的学习文档
3. [Spring 声明式事务]：保证数据操作一致性
   - 学习资源：Spring官方文档-事务管理
---
## 五、个人贡献声明（重要）
### 5.1 本周个人工作量统计
| 工作类型 | 具体内容       | 工作量估计（小时） |
|---------|------------|-----------|
| 需求分析 | 分析Mapper层开发需求 | 1         |
| 后端开发 | 编写Mapper接口及XML映射 | 6         |
| 前端开发 | 无          | 0         |
| 测试与调试 | 编写并运行Mapper单元测试 | 3         |
| 文档编写 | 报告文档及代码注释 | 1         |
| 代码审查 | 代码规范与功能检查     | 1         |
| 其他 | 技术资料查阅     | 2         |
| **合计** |            | **14小时** |
---
### 5.2 本周个人贡献亮点
请列出1-3个你认为自己本周做得最好的地方：
1. 完成了RBAC权限系统Mapper层全量开发，实现注解式CRUD、多表关联、动态SQL、分页、批量操作等所有功能，单元测试全部通过；
2. 代码遵循规范，Mapper接口命名语义化，XML文件SQL排版整洁、注释完善，便于后续维护和扩展；
3. 遇到MyBatis参数绑定、动态SQL、映射失败等问题时，能结合官方文档和调试日志自主排查解决，积累了问题排查经验。
---
### 5.3 本周自我评价
| 评价维度 | 自我评分（1-5分） | 说明                           |
|---------|------------|------------------------------|
| 代码质量 | 4 分        | 5分=代码规范、可读性强、有注释；1分=代码混乱、难以理解 |
| 工作效率 | 4 分        | 5分=按时完成任务且质量高；1分=经常拖延、进度落后   |
| 团队协作 | 5 分        | 5分=积极沟通、主动帮助队友；1分=沟通不畅、各自为战  |
| 学习能力 | 5 分        | 5分=快速掌握新技术、举一反三；1分=遇到困难就停滞   |
| **综合评分** | **4.5 分**    | 平均分                          |
**改进计划**：
1. 优化XML中SQL语句，减少不必要的字段查询，提升查询性能；
2. 学习MyBatis缓存机制，为高频查询添加缓存，减少数据库访问；
3. 提升代码编写速度，合理规划开发时间，进一步提高工作效率。
---
## 六、对课程/老师的建议
### 6.1 本周课程内容反馈
| 评价维度 | 评分（1-5分） | 说明 |
|---------|----------|------|
| 课程内容难度 | 4分       | 5分=太难 &nbsp; 3分=适中 &nbsp; 1分=太简单 |
| 课程内容实用性 | 5 分      | 5分=非常实用 &nbsp; 1分=不实用 |
| 课堂教学效果 | 5分       | 5分=效果好 &nbsp; 1分=效果差 |
**建议**：
希望老师在改报告和作业后可以给出详细评判，方便我们改正错误，提升能力。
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
**提交日期**：2026年4月3日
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