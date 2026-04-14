package cn.edu.swu.rbac.controllertest;

import cn.edu.swu.rbac.dto.response.ApiResponse;
import cn.edu.swu.rbac.dto.response.PermissionResponse;
import cn.edu.swu.rbac.mapper.PermissionMapper;
import cn.edu.swu.rbac.model.Permission;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 权限管理控制器
 * 处理权限查询操作
 *
 * 教学点：
 * 1. RESTful API设计
 * 2. 只读端点（权限通常由系统初始化）
 * 3. 方法级安全：@PreAuthorize
 */
@Slf4j
@RestController
@RequestMapping("/api/permissions")
@RequiredArgsConstructor
public class PermissionController {

    private final PermissionMapper permissionMapper;

    /**
     * 获取所有权限列表
     * GET /api/permissions
     *
     * 教学点：
     * - 需要 permission:read 权限
     * - 按资源和操作排序
     *
     * @return 权限列表
     */
    @GetMapping
    @PreAuthorize("hasAuthority('permission:read')")
    public ApiResponse<List<PermissionResponse>> getPermissions() {
        log.info("Get all permissions request");

        // 查询所有权限
        List<Permission> permissions = permissionMapper.selectAll();

        // 转换为响应DTO
        List<PermissionResponse> permissionResponses = permissions.stream()
                .map(this::convertToPermissionResponse)
                .collect(Collectors.toList());

        return ApiResponse.success(permissionResponses);
    }

    /**
     * 根据ID获取权限信息
     * GET /api/permissions/{id}
     *
     * @param id 权限ID
     * @return 权限信息
     */
    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('permission:read')")
    public ApiResponse<PermissionResponse> getPermissionById(@PathVariable Long id) {
        log.info("Get permission by id: {}", id);

        Permission permission = permissionMapper.selectById(id);
        if (permission == null) {
            return ApiResponse.notFound("权限未找到");
        }

        PermissionResponse response = convertToPermissionResponse(permission);
        return ApiResponse.success(response);
    }

    /**
     * 根据资源类型获取权限列表
     * GET /api/permissions/by-resource?resource=user
     *
     * 教学点：
     * - 查询参数：@RequestParam
     * - 按资源类型过滤
     *
     * @param resource 资源类型（user, role, permission, system）
     * @return 权限列表
     */
    @GetMapping("/by-resource")
    @PreAuthorize("hasAuthority('permission:read')")
    public ApiResponse<List<PermissionResponse>> getPermissionsByResource(
            @RequestParam String resource
    ) {
        log.info("Get permissions by resource: {}", resource);

        // 查询所有权限
        List<Permission> allPermissions = permissionMapper.selectAll();

        // 过滤指定资源的权限
        List<PermissionResponse> permissionResponses = allPermissions.stream()
                .filter(p -> p.getResource().equalsIgnoreCase(resource))
                .map(this::convertToPermissionResponse)
                .collect(Collectors.toList());

        return ApiResponse.success(permissionResponses);
    }

    /**
     * 获取权限统计信息
     * GET /api/permissions/stats
     *
     * 教学点：
     * - 聚合查询
     * - 统计信息
     *
     * @return 权限统计
     */
    @GetMapping("/stats")
    @PreAuthorize("hasAuthority('permission:read')")
    public ApiResponse<Map<String, Object>> getPermissionStats() {
        log.info("Get permission statistics request");

        // 查询所有权限
        List<Permission> permissions = permissionMapper.selectAll();

        // 统计各资源类型的权限数量
        Map<String, Long> stats = permissions.stream()
                .collect(Collectors.groupingBy(
                        Permission::getResource,
                        Collectors.counting()
                ));

        Map<String, Object> response = Map.of(
                "total", permissions.size(),
                "byResource", stats
        );

        return ApiResponse.success(response);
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
