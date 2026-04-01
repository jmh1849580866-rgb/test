package cn.edu.swu.rbac.mapper;

import org.apache.ibatis.annotations.*;

import java.util.List;

/**
 * 用户-角色关联表Mapper
 * 处理多对多关系的关联表操作
 *
 * 教学点：
 * 1. 关联表的CRUD操作
 * 2. 多对多关系的维护
 * 3. 批量操作的实现
 */
@Mapper
public interface UserRoleMapper {

    /**
     * 为用户分配角色
     */
    @Insert("INSERT INTO user_role (user_id, role_id) " +
            "VALUES (#{userId}, #{roleId})")
    int insert(@Param("userId") Long userId, @Param("roleId") Long roleId);

    /**
     * 批量为用户分配角色
     * 使用动态SQL的foreach实现批量插入
     * 在XML文件中实现
     */
    int batchInsert(@Param("userId") Long userId, @Param("roleIds") List<Long> roleIds);

    /**
     * 删除用户的指定角色
     */
    int deleteByUserAndRole(@Param("userId") Long userId, @Param("roleId") Long roleId);

    /**
     * 删除用户的所有角色
     */
    @Delete("DELETE FROM user_role WHERE user_id = #{userId}")
    int deleteByUserId(@Param("userId") Long userId);

    /**
     * 删除角色的所有用户关联
     */
    @Delete("DELETE FROM user_role WHERE role_id = #{roleId}")
    int deleteByRoleId(@Param("roleId") Long roleId);

    /**
     * 查询用户拥有的所有角色ID
     */
    @Select("SELECT role_id FROM user_role WHERE user_id = #{userId}")
    List<Long> selectRoleIdsByUserId(@Param("userId") Long userId);

    /**
     * 查询拥有指定角色的所有用户ID
     */
    @Select("SELECT user_id FROM user_role WHERE role_id = #{roleId}")
    List<Long> selectUserIdsByRoleId(@Param("roleId") Long roleId);

    /**
     * 检查用户是否拥有指定角色
     */
    @Select("SELECT COUNT(*) FROM user_role " +
            "WHERE user_id = #{userId} AND role_id = #{roleId}")
    int exists(@Param("userId") Long userId, @Param("roleId") Long roleId);

    /**
     * 统计用户拥有的角色数量
     */
    @Select("SELECT COUNT(*) FROM user_role WHERE user_id = #{userId}")
    int countByUserId(@Param("userId") Long userId);

    /**
     * 统计角色关联的用户数量
     */
    @Select("SELECT COUNT(*) FROM user_role WHERE role_id = #{roleId}")
    int countByRoleId(@Param("roleId") Long roleId);
}
