package cn.edu.swu.rbac.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Set;

/**
 * 角色响应DTO
 * 用于返回角色信息给客户端
 *
 * 教学点：
 * 1. DTO模式：分离响应数据和实体模型
 * 2. 关联数据：包含角色的权限信息
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RoleResponse {

    /**
     * 角色ID
     */
    private Long id;

    /**
     * 角色名称
     */
    private String name;

    /**
     * 角色描述
     */
    private String description;

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    private LocalDateTime updatedAt;

    /**
     * 角色拥有的权限列表
     */
    private Set<PermissionResponse> permissions;
}
