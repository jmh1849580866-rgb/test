package cn.edu.swu.rbac.mapper;

import cn.edu.swu.rbac.model.User;
import org.apache.ibatis.annotations.*;

import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * 用户Mapper接口
 *
 * 教学点：
 * 1. @Mapper注解：标记为MyBatis Mapper接口
 * 2. 注解方式：简单CRUD使用注解
 * 3. XML方式：复杂查询使用XML
 */
@Mapper
public interface UserMapper {

    /**
     * 插入用户
     *
     * 教学点：
     * - @Insert: 插入注解
     * - #{属性名}: 参数占位符（预编译，防SQL注入）
     * - @Options: 配置选项
     *   - useGeneratedKeys: 使用数据库自动生成的主键
     *   - keyProperty: 主键属性名
     */
    @Insert("INSERT INTO users (username, password, email, enabled) " +
            "VALUES (#{username}, #{password}, #{email}, #{enabled})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(User user);

    /**
     * 根据ID更新用户
     */
    @Update("UPDATE users SET " +
            "username = #{username}, " +
            "email = #{email}, " +
            "enabled = #{enabled}, " +
            "updated_at = CURRENT_TIMESTAMP " +
            "WHERE id = #{id}")
    int updateById(User user);

    /**
     * 根据ID删除用户
     */
    @Delete("DELETE FROM users WHERE id = #{id}")
    int deleteById(@Param("id") Long id);

    /**
     * 根据ID查询用户
     */
    @Select("SELECT * FROM users WHERE id = #{id}")
    User selectById(@Param("id") Long id);

    /**
     * 根据用户名查询用户（用于登录）
     */
    @Select("SELECT * FROM users WHERE username = #{username}")
    User selectByUsername(@Param("username") String username);

    /**
     * 查询所有用户
     */
    @Select("SELECT * FROM users ORDER BY created_at DESC")
    List<User> selectAll();

    /**
     * 根据ID查询用户及其角色信息
     * 使用XML方式实现
     */
    User selectWithRoles(@Param("id") Long id);

    /**
     * 根据多个 ID 查询用户
     * 使用 XML 方式实现
     */
    default List<User> selectByIds(@Param("ids") List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return Collections.emptyList();
        }
        return selectByIdsInternal(ids);
    }

    /**
     * 内部方法：实际执行批量查询
     */
    List<User> selectByIdsInternal(@Param("ids") List<Long> ids);


    /**
     * 动态查询用户（带条件过滤）
     * 使用XML方式实现
     */
    List<User> selectByCondition(Map<String, Object> params);

    /**
     * 分页查询用户
     * 使用XML方式实现
     */
    List<User> selectByPage(Map<String, Object> params);

    /**
     * 统计用户数量（用于分页）
     */
    int countUsers(Map<String, Object> params);

}