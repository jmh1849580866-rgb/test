package cn.edu.swu.rbac.mapper;

import cn.edu.swu.rbac.model.Permission;
import org.apache.ibatis.annotations.*;
import org.apache.ibatis.mapping.StatementType;

import java.util.List;

/**
 * 权限Mapper接口
 * 使用注解方式实现简单的CRUD操作
 *
 * 教学点：
 * 1. MyBatis注解：@Select, @Insert, @Update, @Delete
 * 2. 参数绑定：@Param 注解
 * 3. 主键回填：@Options(useGeneratedKeys=true)
 * 4. Mapper接口定义：无需实现类，MyBatis自动生成代理
 */
@Mapper
public interface PermissionMapper {

    /**
     * 插入权限
     * 使用注解方式实现简单的插入操作
     *
     * 教学点：
     * - @Options(useGeneratedKeys=true) 返回自动生成的主键
     * - @KeyProperty 指定主键字段
     */
    @Insert("INSERT INTO permissions (name, description, resource, action) " +
            "VALUES (#{name}, #{description}, #{resource}, #{action})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Permission permission);

    /**
     * 根据ID更新权限
     */
    @Update("UPDATE permissions SET " +
            "name = #{name}, " +
            "description = #{description}, " +
            "resource = #{resource}, " +
            "action = #{action}, " +
            "updated_at = CURRENT_TIMESTAMP " +
            "WHERE id = #{id}")
    int updateById(Permission permission);

    /**
     * 根据ID删除权限
     */
    @Delete("DELETE FROM permissions WHERE id = #{id}")
    int deleteById(@Param("id") Long id);

    /**
     * 根据ID查询权限
     */
    @Select("SELECT * FROM permissions WHERE id = #{id}")
    Permission selectById(@Param("id") Long id);

    /**
     * 根据名称查询权限
     */
    @Select("SELECT * FROM permissions WHERE name = #{name}")
    Permission selectByName(@Param("name") String name);

    /**
     * 查询所有权限
     */
    @Select("SELECT * FROM permissions ORDER BY resource, action")
    List<Permission> selectAll();

    /**
     * 根据角色ID查询权限
     * 复杂查询使用XML方式实现（在PermissionMapper.xml中）
     *
     * 教学点：注解方式和XML方式混合使用
     */
    List<Permission> selectByRole(@Param("roleId") Long roleId);

    /**
     * 根据用户ID查询所有权限（通过用户的角色）
     * 复杂嵌套查询使用XML方式实现
     */
    List<Permission> selectByUser(@Param("userId") Long userId);
}
