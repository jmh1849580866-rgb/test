package cn.edu.swu.rbac.mapper;

import org.apache.ibatis.annotations.*;

import java.util.List;

/**
 * 角色-权限关联表Mapper
 * 处理多对多关系的关联表操作
 *
 * 教学点：
 * 1. 关联表的CRUD操作
 * 2. 权限分配和回收
 * 3. 批量操作的实现
 */
@Mapper
public interface RolePermissionMapper {

    /**
     * 为角色分配权限
     */
    @Insert("INSERT INTO role_permission (role_id, permission_id) " +
            "VALUES (#{roleId}, #{permissionId})")
    int insert(@Param("roleId") Long roleId, @Param("permissionId") Long permissionId);

    /**
     * 批量为角色分配权限
     * 使用动态SQL的foreach实现批量插入
     * 在XML文件中实现
     */
    int batchInsert(@Param("roleId") Long roleId, @Param("permissionIds") List<Long> permissionIds);

    /**
     * 删除角色的指定权限
     */
    @Delete("DELETE FROM role_permission WHERE role_id = #{roleId} AND permission_id = #{permissionId}")
    int delete(@Param("roleId") Long roleId, @Param("permissionId") Long permissionId);

    /**
     * 删除角色的所有权限
     */
    @Delete("DELETE FROM role_permission WHERE role_id = #{roleId}")
    int deleteByRoleId(@Param("roleId") Long roleId);

    /**
     * 删除权限的所有角色关联
     */
    @Delete("DELETE FROM role_permission WHERE permission_id = #{permissionId}")
    int deleteByPermissionId(@Param("permissionId") Long permissionId);

    /**
     * 查询角色拥有的所有权限ID
     */
    @Select("SELECT permission_id FROM role_permission WHERE role_id = #{roleId}")
    List<Long> selectPermissionIdsByRoleId(@Param("roleId") Long roleId);

    /**
     * 查询拥有指定权限的所有角色ID
     */
    @Select("SELECT role_id FROM role_permission WHERE permission_id = #{permissionId}")
    List<Long> selectRoleIdsByPermissionId(@Param("permissionId") Long permissionId);

    /**
     * 检查角色是否拥有指定权限
     */
    @Select("SELECT COUNT(*) FROM role_permission " +
            "WHERE role_id = #{roleId} AND permission_id = #{permissionId}")
    int exists(@Param("roleId") Long roleId, @Param("permissionId") Long permissionId);

    /**
     * 统计角色拥有的权限数量
     */
    @Select("SELECT COUNT(*) FROM role_permission WHERE role_id = #{roleId}")
    int countByRoleId(@Param("roleId") Long roleId);

    /**
     * 统计权限分配的角色数量
     */
    @Select("SELECT COUNT(*) FROM role_permission WHERE permission_id = #{permissionId}")
    int countByPermissionId(@Param("permissionId") Long permissionId);
}
