package cn.edu.swu.rbac.controller;

import cn.edu.swu.rbac.dto.response.ApiResponse;
import cn.edu.swu.rbac.mapper.PermissionMapper;
import cn.edu.swu.rbac.mapper.RoleMapper;
import cn.edu.swu.rbac.mapper.RolePermissionMapper;
import cn.edu.swu.rbac.model.Permission;
import cn.edu.swu.rbac.model.Role;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.time.LocalDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;

@SpringBootTest
@DisplayName("角色控制器测试")
class RoleControllerTest {

    @Autowired
    private RoleController roleController;

    @MockitoBean
    private RoleMapper roleMapper;

    @MockitoBean
    private PermissionMapper permissionMapper;

    @MockitoBean
    private RolePermissionMapper rolePermissionMapper;

    private Role testRole;
    private List<Role> roles;

    @BeforeEach
    void setUp() {
        testRole = Role.builder()
                .id(1L)
                .name("ROLE_ADMIN")
                .description("管理员")
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .permissions(new HashSet<>())
                .build();

        Role role2 = Role.builder()
                .id(2L)
                .name("ROLE_USER")
                .description("普通用户")
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .permissions(new HashSet<>())
                .build();

        roles = Arrays.asList(testRole, role2);

        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken("admin", "password123",
                        Arrays.asList(
                                new SimpleGrantedAuthority("role:read"),
                                new SimpleGrantedAuthority("role:create"),
                                new SimpleGrantedAuthority("role:update"),
                                new SimpleGrantedAuthority("role:delete")
                        ))
        );
    }

    @Test
    @DisplayName("获取所有角色 - 成功场景")
    void testGetRoles_Success() {
        given(roleMapper.selectAllWithPermissions()).willReturn(roles);

        ApiResponse<?> response = roleController.getRoles();

        assertNotNull(response);
        assertTrue(response.isSuccess());
        assertEquals(200, response.getCode());
    }

    @Test
    @DisplayName("根据ID获取角色 - 成功场景")
    void testGetRoleById_Success() {
        given(roleMapper.selectWithPermissions(1L)).willReturn(testRole);

        ApiResponse<?> response = roleController.getRoleById(1L);

        assertNotNull(response);
        assertTrue(response.isSuccess());
        assertEquals(200, response.getCode());
    }

    @Test
    @DisplayName("根据ID获取角色 - 失败场景：角色不存在")
    void testGetRoleById_NotFound() {
        given(roleMapper.selectWithPermissions(9999L)).willReturn(null);

        ApiResponse<?> response = roleController.getRoleById(9999L);

        assertNotNull(response);
        assertFalse(response.isSuccess());
        assertEquals(404, response.getCode());
    }

    @Test
    @DisplayName("创建角色 - 成功场景")
    void testCreateRole_Success() {
        Map<String, String> request = new HashMap<>();
        request.put("name", "ROLE_MANAGER");
        request.put("description", "经理角色");

        ApiResponse<?> response = roleController.createRole(request);

        assertNotNull(response);
        assertTrue(response.isSuccess());
        assertEquals(200, response.getCode());
    }

    @Test
    @DisplayName("分配权限 - 成功场景")
    void testAssignPermissions_Success() {
        given(roleMapper.selectById(1L)).willReturn(testRole);

        Map<String, List<Long>> request = new HashMap<>();
        request.put("permissionIds", Arrays.asList(1L, 2L));

        ApiResponse<String> response = roleController.assignPermissions(1L, request);

        assertNotNull(response);
        assertTrue(response.isSuccess());
        assertEquals(200, response.getCode());
    }

    @Test
    @DisplayName("分配权限 - 失败场景：角色不存在")
    void testAssignPermissions_RoleNotFound() {
        given(roleMapper.selectById(9999L)).willReturn(null);

        Map<String, List<Long>> request = new HashMap<>();
        request.put("permissionIds", Arrays.asList(1L));

        ApiResponse<String> response = roleController.assignPermissions(9999L, request);

        assertNotNull(response);
        assertFalse(response.isSuccess());
        assertEquals(404, response.getCode());
    }

    @Test
    @DisplayName("分配权限 - 参数验证：权限ID为空")
    void testAssignPermissions_EmptyPermissionIds() {
        given(roleMapper.selectById(1L)).willReturn(testRole);

        Map<String, List<Long>> request = new HashMap<>();
        request.put("permissionIds", Collections.emptyList());

        ApiResponse<String> response = roleController.assignPermissions(1L, request);

        assertNotNull(response);
        assertFalse(response.isSuccess());
        assertEquals(400, response.getCode());
    }

    @Test
    @DisplayName("获取角色权限 - 成功场景")
    void testGetRolePermissions_Success() {
        given(roleMapper.selectById(1L)).willReturn(testRole);
        given(permissionMapper.selectByRole(1L)).willReturn(Collections.emptyList());

        ApiResponse<?> response = roleController.getRolePermissions(1L);

        assertNotNull(response);
        assertTrue(response.isSuccess());
        assertEquals(200, response.getCode());
    }

    @Test
    @DisplayName("获取角色权限 - 失败场景：角色不存在")
    void testGetRolePermissions_RoleNotFound() {
        given(roleMapper.selectById(9999L)).willReturn(null);

        ApiResponse<?> response = roleController.getRolePermissions(9999L);

        assertNotNull(response);
        assertFalse(response.isSuccess());
        assertEquals(404, response.getCode());
    }

    @Test
    @DisplayName("删除角色 - 成功场景")
    void testDeleteRole_Success() {
        given(roleMapper.selectById(1L)).willReturn(testRole);

        ApiResponse<String> response = roleController.deleteRole(1L);

        assertNotNull(response);
        assertTrue(response.isSuccess());
        assertEquals(200, response.getCode());
    }

    @Test
    @DisplayName("删除角色 - 失败场景：角色不存在")
    void testDeleteRole_NotFound() {
        given(roleMapper.selectById(9999L)).willReturn(null);

        ApiResponse<String> response = roleController.deleteRole(9999L);

        assertNotNull(response);
        assertFalse(response.isSuccess());
        assertEquals(404, response.getCode());
    }
}
