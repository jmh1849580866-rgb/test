package cn.edu.swu.rbac.controllertest;

import cn.edu.swu.rbac.dto.response.ApiResponse;
import cn.edu.swu.rbac.dto.response.UserResponse;
import cn.edu.swu.rbac.mapper.PermissionMapper;
import cn.edu.swu.rbac.mapper.UserMapper;
import cn.edu.swu.rbac.mapper.UserRoleMapper;
import cn.edu.swu.rbac.model.User;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 用户管理控制器
 * 处理用户CRUD操作
 *
 * 教学点：
 * 1. RESTful API设计
 * 2. 受保护端点（需要认证）
 * 3. 方法级安全：@PreAuthorize
 * 4. 分页查询
 * 5. HTTP状态码使用
 */
@Slf4j
@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserMapper userMapper;
    private final UserRoleMapper userRoleMapper;
    private final PermissionMapper permissionMapper;

    /**
     * 获取所有用户列表（分页）
     * GET /api/users?page=0&size=10
     *
     * 教学点：
     * - 需要 user:read 权限
     * - 分页参数：page和size
     * - 排序参数：orderBy和orderDirection
     *
     * @param page          页码（从0开始）
     * @param size          每页大小
     * @param orderBy       排序字段
     * @param orderDirection 排序方向（ASC/DESC）
     * @return 用户列表
     */
    @GetMapping
    @PreAuthorize("hasAuthority('user:read')")
    public ApiResponse<Map<String, Object>> getUsers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String orderBy,
            @RequestParam(required = false) String orderDirection
    ) {
        log.info("Get users list request - page: {}, size: {}", page, size);

        // 构建分页参数
        Map<String, Object> params = new HashMap<>();
        params.put("offset", page * size);
        params.put("pageSize", size);
        if (orderBy != null) {
            params.put("orderBy", orderBy);
        }
        if (orderDirection != null) {
            params.put("orderDirection", orderDirection);
        }

        // 查询用户列表
        List<User> users = userMapper.selectByPage(params);

        // 查询总用户数
        int total = userMapper.countUsers(params);

        // 转换为响应DTO
        List<UserResponse> userResponses = users.stream()
                .map(this::convertToUserResponse)
                .collect(Collectors.toList());

        // 构建分页响应
        Map<String, Object> response = new HashMap<>();
        response.put("users", userResponses);
        response.put("total", total);
        response.put("page", page);
        response.put("size", size);

        return ApiResponse.success(response);
    }

    /**
     * 根据ID获取用户信息
     * GET /api/users/{id}
     *
     * 教学点：
     * - 需要 user:read 权限
     * - 路径变量：@PathVariable
     *
     * @param id 用户ID
     * @return 用户信息
     */
    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('user:read')")
    public ApiResponse<UserResponse> getUserById(@PathVariable Long id) {
        log.info("Get user by id: {}", id);

        User user = userMapper.selectById(id);
        if (user == null) {
            return ApiResponse.notFound("用户未找到");
        }

        // 加载用户的角色和权限
        User userWithRoles = userMapper.selectWithRoles(id);
        Set<String> permissions = permissionMapper.selectByUser(id).stream()
                .map(cn.edu.swu.rbac.model.Permission::getName)
                .collect(Collectors.toSet());

        UserResponse response = convertToUserResponse(user);
        response.setRoles(userWithRoles != null ? userWithRoles.getRoleNames() : Set.of());
        response.setPermissions(permissions);

        return ApiResponse.success(response);
    }

    /**
     * 获取当前用户信息
     * GET /api/users/me
     *
     * 教学点：
     * - 需要认证（无需特定权限）
     * - 从SecurityContext获取当前用户
     *
     * @return 当前用户信息
     */
    @GetMapping("/me")
    public ApiResponse<UserResponse> getCurrentUser() {
        log.info("Get current user request");

        // 从SecurityContext获取认证信息
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();

        // 查询用户信息
        User user = userMapper.selectByUsernameWithRoles(username);
        if (user == null) {
            return ApiResponse.notFound("用户未找到");
        }

        // 加载用户的权限
        Set<String> permissions = permissionMapper.selectByUser(user.getId()).stream()
                .map(cn.edu.swu.rbac.model.Permission::getName)
                .collect(Collectors.toSet());

        UserResponse response = convertToUserResponse(user);
        response.setRoles(user.getRoleNames());
        response.setPermissions(permissions);

        return ApiResponse.success(response);
    }

    /**
     * 为用户分配角色
     * POST /api/users/{id}/roles
     *
     * 教学点：
     * - 需要 user:update 权限
     * - 请求体：{"roleIds": [1, 2]}
     *
     * @param id      用户ID
     * @param request 角色ID列表
     * @return 操作结果
     */
    @PostMapping("/{id}/roles")
    @PreAuthorize("hasAuthority('user:update')")
    public ApiResponse<String> assignRoles(
            @PathVariable Long id,
            @RequestBody Map<String, List<Long>> request
    ) {
        log.info("Assign roles to user: {}", id);

        // 检查用户是否存在
        User user = userMapper.selectById(id);
        if (user == null) {
            return ApiResponse.notFound("用户未找到");
        }

        // 获取角色ID列表
        List<Long> roleIds = request.get("roleIds");
        if (roleIds == null || roleIds.isEmpty()) {
            return ApiResponse.badRequest("角色ID列表不能为空");
        }

        // 删除用户的所有现有角色
        userRoleMapper.deleteByUserId(id);

        // 批量分配新角色
        userRoleMapper.batchInsert(id, roleIds);

        return ApiResponse.success("角色分配成功");
    }

    /**
     * 删除用户
     * DELETE /api/users/{id}
     *
     * 教学点：
     * - 需要 user:delete 权限
     * - 返回204无内容状态码
     *
     * @param id 用户ID
     * @return 操作结果
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('user:delete')")
    public ApiResponse<String> deleteUser(@PathVariable Long id) {
        log.info("Delete user: {}", id);

        // 检查用户是否存在
        User user = userMapper.selectById(id);
        if (user == null) {
            return ApiResponse.notFound("用户未找到");
        }

        // 删除用户（级联删除user_role关联表数据）
        userMapper.deleteById(id);

        return ApiResponse.success("用户删除成功");
    }

    /**
     * 转换User实体为UserResponse DTO
     */
    private UserResponse convertToUserResponse(User user) {
        return UserResponse.builder()
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .enabled(user.isEnabled())
                .createdAt(user.getCreatedAt())
                .updatedAt(user.getUpdatedAt())
                .roles(user.getRoleNames())
                .permissions(Set.of())  // 权限需要单独加载
                .build();
    }
}
