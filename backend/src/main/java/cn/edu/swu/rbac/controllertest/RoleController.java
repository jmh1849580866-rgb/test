package cn.edu.swu.rbac.controllertest;

import cn.edu.swu.rbac.dto.response.ApiResponse;
import cn.edu.swu.rbac.dto.response.PermissionResponse;
import cn.edu.swu.rbac.dto.response.RoleResponse;
import cn.edu.swu.rbac.mapper.PermissionMapper;
import cn.edu.swu.rbac.mapper.RoleMapper;
import cn.edu.swu.rbac.mapper.RolePermissionMapper;
import cn.edu.swu.rbac.model.Permission;
import cn.edu.swu.rbac.model.Role;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 角色管理控制器
 * 处理角色CRUD操作
 *
 * 教学点：
 * 1. RESTful API设计
 * 2. 嵌套资源端点（角色-权限关系）
 * 3. 方法级安全：@PreAuthorize
 * 4. 资源层次设计
 */
@Slf4j
@RestController
@RequestMapping("/api/roles")
@RequiredArgsConstructor
public class RoleController {

    private final RoleMapper roleMapper;
    private final PermissionMapper permissionMapper;
    private final RolePermissionMapper rolePermissionMapper;

    /**
     * 获取所有角色列表
     * GET /api/roles
     *
     * 教学点：
     * - 需要 role:read 权限
     * - 返回所有角色及其权限
     *
     * @return 角色列表
     */
    @GetMapping
    @PreAuthorize("hasAuthority('role:read')")
    public ApiResponse<List<RoleResponse>> getRoles() {
        log.info("Get all roles request");

        // 查询所有角色（包含权限）
        List<Role> roles = roleMapper.selectAllWithPermissions();

        // 转换为响应DTO
        List<RoleResponse> roleResponses = roles.stream()
                .map(this::convertToRoleResponse)
                .collect(Collectors.toList());

        return ApiResponse.success(roleResponses);
    }

    /**
     * 根据ID获取角色信息
     * GET /api/roles/{id}
     *
     * @param id 角色ID
     * @return 角色信息
     */
    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('role:read')")
    public ApiResponse<RoleResponse> getRoleById(@PathVariable Long id) {
        log.info("Get role by id: {}", id);

        Role role = roleMapper.selectWithPermissions(id);
        if (role == null) {
            return ApiResponse.notFound("角色未找到");
        }

        RoleResponse response = convertToRoleResponse(role);
        return ApiResponse.success(response);
    }

    /**
     * 创建新角色
     * POST /api/roles
     *
     * 教学点：
     * - 需要 role:create 权限
     * - 请求体：{"name": "ROLE_MANAGER", "description": "经理角色"}
     *
     * @param request 角色信息
     * @return 创建的角色
     */
    @PostMapping
    @PreAuthorize("hasAuthority('role:create')")
    public ApiResponse<RoleResponse> createRole(@RequestBody Map<String, String> request) {
        log.info("Create role request: {}", request.get("name"));

        // 创建角色
        Role role = Role.builder()
                .name(request.get("name"))
                .description(request.get("description"))
                .build();

        roleMapper.insert(role);

        RoleResponse response = convertToRoleResponse(role);
        return ApiResponse.success("角色创建成功", response);
    }

    /**
     * 为角色分配权限
     * POST /api/roles/{id}/permissions
     *
     * 教学点：
     * - 需要 role:update 权限
     * - 嵌套资源端点设计
     * - 请求体：{"permissionIds": [1, 2, 3]}
     *
     * @param id      角色ID
     * @param request 权限ID列表
     * @return 操作结果
     */
    @PostMapping("/{id}/permissions")
    @PreAuthorize("hasAuthority('role:update')")
    public ApiResponse<String> assignPermissions(
            @PathVariable Long id,
            @RequestBody Map<String, List<Long>> request
    ) {
        log.info("Assign permissions to role: {}", id);

        // 检查角色是否存在
        Role role = roleMapper.selectById(id);
        if (role == null) {
            return ApiResponse.notFound("角色未找到");
        }

        // 获取权限ID列表
        List<Long> permissionIds = request.get("permissionIds");
        if (permissionIds == null || permissionIds.isEmpty()) {
            return ApiResponse.badRequest("权限ID列表不能为空");
        }

        // 删除角色的所有现有权限
        rolePermissionMapper.deleteByRoleId(id);

        // 批量分配新权限
        rolePermissionMapper.batchInsert(id, permissionIds);

        return ApiResponse.success("权限分配成功");
    }

    /**
     * 获取角色的所有权限
     * GET /api/roles/{id}/permissions
     *
     * 教学点：
     * - 嵌套资源查询
     * - 直接返回权限列表
     *
     * @param id 角色ID
     * @return 权限列表
     */
    @GetMapping("/{id}/permissions")
    @PreAuthorize("hasAuthority('role:read')")
    public ApiResponse<Set<PermissionResponse>> getRolePermissions(@PathVariable Long id) {
        log.info("Get permissions for role: {}", id);

        // 检查角色是否存在
        Role role = roleMapper.selectById(id);
        if (role == null) {
            return ApiResponse.notFound("角色未找到");
        }

        // 查询角色的权限
        List<Permission> permissions = permissionMapper.selectByRole(id);

        // 转换为响应DTO
        Set<PermissionResponse> permissionResponses = permissions.stream()
                .map(this::convertToPermissionResponse)
                .collect(Collectors.toSet());

        return ApiResponse.success(permissionResponses);
    }

    /**
     * 删除角色
     * DELETE /api/roles/{id}
     *
     * 教学点：
     * - 需要 role:delete 权限
     * - 级联删除role_permission关联表数据
     *
     * @param id 角色ID
     * @return 操作结果
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('role:delete')")
    public ApiResponse<String> deleteRole(@PathVariable Long id) {
        log.info("Delete role: {}", id);

        // 检查角色是否存在
        Role role = roleMapper.selectById(id);
        if (role == null) {
            return ApiResponse.notFound("角色未找到");
        }

        // 删除角色（级联删除role_permission和user_role关联表数据）
        roleMapper.deleteById(id);

        return ApiResponse.success("角色删除成功");
    }

    /**
     * 转换Role实体为RoleResponse DTO
     */
    private RoleResponse convertToRoleResponse(Role role) {
        Set<PermissionResponse> permissionResponses = Set.of();
        if (role.getPermissions() != null) {
            permissionResponses = role.getPermissions().stream()
                    .map(this::convertToPermissionResponse)
                    .collect(Collectors.toSet());
        }

        return RoleResponse.builder()
                .id(role.getId())
                .name(role.getName())
                .description(role.getDescription())
                .createdAt(role.getCreatedAt())
                .updatedAt(role.getUpdatedAt())
                .permissions(permissionResponses)
                .build();
    }

    /**
     * 转换Permission实体为PermissionResponse DTO
     */
    private PermissionResponse convertToPermissionResponse(Permission permission) {
        return PermissionResponse.builder()
                .id(permission.getId())
                .name(permission.getName())
                .description(permission.getDescription())
                .resource(permission.getResource())
                .action(permission.getAction())
                .createdAt(permission.getCreatedAt())
                .updatedAt(permission.getUpdatedAt())
                .build();
    }
}
