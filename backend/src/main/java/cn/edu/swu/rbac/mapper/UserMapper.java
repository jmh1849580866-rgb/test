package cn.edu.swu.rbac.mapper;

import cn.edu.swu.rbac.model.User;
import org.apache.ibatis.annotations.*;

import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * 用户Mapper接口
 * 演示MyBatis的各种使用方式
 *
 * 教学点：
 * 1. 简单CRUD使用注解方式
 * 2. 复杂查询使用XML方式
 * 3. 动态SQL的使用
 * 4. 分页查询的实现
 */
@Mapper
public interface UserMapper {

    /**
     * 插入用户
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
     * 更新密码（单独的方法）
     */
    @Update("UPDATE users SET " +
            "password = #{password}, " +
            "updated_at = CURRENT_TIMESTAMP " +
            "WHERE id = #{id}")
    int updatePassword(@Param("id") Long id, @Param("password") String password);

    /**
     * 根据ID删除用户
     * 注意：由于外键约束，级联删除user_role关联表数据
     */
    @Delete("DELETE FROM users WHERE id = #{id}")
    int deleteById(@Param("id") Long id);

    /**
     * 根据ID查询用户
     * 简单查询使用注解方式
     */
    @Select("SELECT * FROM users WHERE id = #{id}")
    User selectById(@Param("id") Long id);

    /**
     * 根据用户名查询用户
     * 用于登录认证
     */
    @Select("SELECT * FROM users WHERE username = #{username}")
    User selectByUsername(@Param("username") String username);

    /**
     * 根据邮箱查询用户
     */
    @Select("SELECT * FROM users WHERE email = #{email}")
    User selectByEmail(@Param("email") String email);

    /**
     * 查询所有用户
     */
    @Select("SELECT * FROM users ORDER BY created_at DESC")
    List<User> selectAll();

    /**
     * 根据ID查询用户及其角色信息
     * 使用XML方式实现，演示resultMap的collection映射
     */
    User selectWithRoles(@Param("id") Long id);

    /**
     * 根据用户名查询用户及其角色信息
     * 用于登录时加载用户的权限信息
     */
    User selectByUsernameWithRoles(@Param("username") String username);

    /**
     * 动态查询用户（带条件过滤）
     * 使用XML方式实现，演示动态SQL的使用
     *
     * 教学点：
     * - <if> 条件判断
     * - <where> 自动处理WHERE关键字
     * - <choose> 多条件选择
     */
    List<User> selectByCondition(Map<String, Object> params);

    /**
     * 分页查询用户
     * 使用XML方式实现，演示分页参数的使用
     *
     * 教学点：
     * - LIMIT和OFFSET的使用
     * - 动态排序
     */
    List<User> selectByPage(Map<String, Object> params);

    /**
     * 统计用户数量（用于分页）
     */
    int countUsers(Map<String, Object> params);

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


}
