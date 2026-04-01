package cn.edu.swu.rbac.mapper;

import cn.edu.swu.rbac.model.Role;
import org.apache.ibatis.annotations.*;

import java.util.List;

/**
 * 角色Mapper接口
 * 演示注解方式和XML方式混合使用
 *
 * 教学点：
 * 1. 简单CRUD使用注解方式
 * 2. 复杂关联查询使用XML方式
 * 3. MyBatis的resultMap处理对象关系
 */
@Mapper
public interface RoleMapper {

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

    /**
     * 根据ID删除角色
     * 注意：由于外键约束，级联删除关联表数据
     */
    @Delete("DELETE FROM roles WHERE id = #{id}")
    int deleteById(@Param("id") Long id);

    /**
     * 根据ID查询角色
     * 简单查询使用注解方式
     */
    @Select("SELECT * FROM roles WHERE id = #{id}")
    Role selectById(@Param("id") Long id);

    /**
     * 根据名称查询角色
     */
    @Select("SELECT * FROM roles WHERE name = #{name}")
    Role selectByName(@Param("name") String name);

    /**
     * 查询所有角色
     */
    @Select("SELECT * FROM roles ORDER BY id")
    List<Role> selectAll();

    /**
     * 根据用户ID查询角色
     * 复杂查询使用XML方式实现
     */
    List<Role> selectByUser(@Param("userId") Long userId);

    /**
     * 根据ID查询角色及其权限信息
     * 使用XML方式实现，演示resultMap的collection映射
     */
    Role selectWithPermissions(@Param("id") Long id);

    /**
     * 查询所有角色及其权限信息
     * 使用XML方式实现，演示N+1查询问题和解决方案
     */
    List<Role> selectAllWithPermissions();
}
