package cn.edu.swu.rbac.controller;

import cn.edu.swu.rbac.controllertest.RoleController;
import cn.edu.swu.rbac.dto.response.ApiResponse;
import cn.edu.swu.rbac.mapper.PermissionMapper;
import cn.edu.swu.rbac.mapper.RoleMapper;
import cn.edu.swu.rbac.mapper.RolePermissionMapper;
import cn.edu.swu.rbac.model.Role;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.time.LocalDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.BDDMockito.given;

@SpringBootTest
@DisplayName("角色控制器认证授权测试")
class RoleControllerAuthTest {

    @Autowired
    private RoleController roleController;

    @MockitoBean
    private RoleMapper roleMapper;

    @MockitoBean
    private PermissionMapper permissionMapper;

    @MockitoBean
    private RolePermissionMapper rolePermissionMapper;

    private Role testRole;

    @BeforeEach
    void setUp() {
        testRole = Role.builder()
                .id(1L)
                .name("ADMIN")
                .description("Administrator role")
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        SecurityContextHolder.clearContext();
    }

    @Test
    @DisplayName("获取角色列表 - 无权限应抛出异常")
    void testGetRoles_WithoutPermission_ShouldThrowException() {
        List<SimpleGrantedAuthority> authorities = Collections.singletonList(
                new SimpleGrantedAuthority("role:create")
        );
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken("testuser", "password", authorities)
        );

        assertThrows(AccessDeniedException.class, () ->
            roleController.getRoles()
        );
    }

    @Test
    @DisplayName("获取角色列表 - 有权限应成功")
    void testGetRoles_WithPermission_ShouldSucceed() {
        List<SimpleGrantedAuthority> authorities = Collections.singletonList(
                new SimpleGrantedAuthority("role:read")
        );
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken("testuser", "password", authorities)
        );

        given(roleMapper.selectAllWithPermissions()).willReturn(Collections.emptyList());

        ApiResponse<?> response = roleController.getRoles();

        assertNotNull(response);
        assertTrue(response.isSuccess());
    }

    @Test
    @DisplayName("获取角色详情 - 无权限应抛出异常")
    void testGetRoleById_WithoutPermission_ShouldThrowException() {
        List<SimpleGrantedAuthority> authorities = Collections.singletonList(
                new SimpleGrantedAuthority("role:update")
        );
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken("testuser", "password", authorities)
        );

        assertThrows(AccessDeniedException.class, () ->
            roleController.getRoleById(1L)
        );
    }

    @Test
    @DisplayName("获取角色详情 - 有权限应成功")
    void testGetRoleById_WithPermission_ShouldSucceed() {
        List<SimpleGrantedAuthority> authorities = Collections.singletonList(
                new SimpleGrantedAuthority("role:read")
        );
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken("testuser", "password", authorities)
        );

        given(roleMapper.selectWithPermissions(1L)).willReturn(testRole);

        ApiResponse<?> response = roleController.getRoleById(1L);

        assertNotNull(response);
        assertTrue(response.isSuccess());
    }

    @Test
    @DisplayName("创建角色 - 无权限应抛出异常")
    void testCreateRole_WithoutPermission_ShouldThrowException() {
        List<SimpleGrantedAuthority> authorities = Collections.singletonList(
                new SimpleGrantedAuthority("role:read")
        );
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken("testuser", "password", authorities)
        );

        Map<String, String> request = new HashMap<>();
        request.put("name", "ROLE_MANAGER");
        request.put("description", "Manager role");

        assertThrows(AccessDeniedException.class, () ->
            roleController.createRole(request)
        );
    }

    @Test
    @DisplayName("创建角色 - 有权限应成功")
    void testCreateRole_WithPermission_ShouldSucceed() {
        List<SimpleGrantedAuthority> authorities = Collections.singletonList(
                new SimpleGrantedAuthority("role:create")
        );
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken("testuser", "password", authorities)
        );

        Map<String, String> request = new HashMap<>();
        request.put("name", "ROLE_MANAGER");
        request.put("description", "Manager role");

        ApiResponse<?> response = roleController.createRole(request);

        assertNotNull(response);
        assertTrue(response.isSuccess());
    }

    @Test
    @DisplayName("分配权限 - 无权限应抛出异常")
    void testAssignPermissions_WithoutPermission_ShouldThrowException() {
        List<SimpleGrantedAuthority> authorities = Collections.singletonList(
                new SimpleGrantedAuthority("role:read")
        );
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken("testuser", "password", authorities)
        );

        Map<String, List<Long>> request = new HashMap<>();
        request.put("permissionIds", Arrays.asList(1L, 2L));

        assertThrows(AccessDeniedException.class, () ->
            roleController.assignPermissions(1L, request)
        );
    }

    @Test
    @DisplayName("分配权限 - 有权限应成功")
    void testAssignPermissions_WithPermission_ShouldSucceed() {
        List<SimpleGrantedAuthority> authorities = Collections.singletonList(
                new SimpleGrantedAuthority("role:update")
        );
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken("testuser", "password", authorities)
        );

        given(roleMapper.selectById(1L)).willReturn(testRole);

        Map<String, List<Long>> request = new HashMap<>();
        request.put("permissionIds", Arrays.asList(1L, 2L));

        ApiResponse<String> response = roleController.assignPermissions(1L, request);

        assertNotNull(response);
        assertTrue(response.isSuccess());
    }

    @Test
    @DisplayName("获取角色权限 - 无权限应抛出异常")
    void testGetRolePermissions_WithoutPermission_ShouldThrowException() {
        List<SimpleGrantedAuthority> authorities = Collections.singletonList(
                new SimpleGrantedAuthority("role:update")
        );
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken("testuser", "password", authorities)
        );

        assertThrows(AccessDeniedException.class, () ->
            roleController.getRolePermissions(1L)
        );
    }

    @Test
    @DisplayName("获取角色权限 - 有权限应成功")
    void testGetRolePermissions_WithPermission_ShouldSucceed() {
        List<SimpleGrantedAuthority> authorities = Collections.singletonList(
                new SimpleGrantedAuthority("role:read")
        );
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken("testuser", "password", authorities)
        );

        given(roleMapper.selectById(1L)).willReturn(testRole);
        given(permissionMapper.selectByRole(1L)).willReturn(Collections.emptyList());

        ApiResponse<?> response = roleController.getRolePermissions(1L);

        assertNotNull(response);
        assertTrue(response.isSuccess());
    }

    @Test
    @DisplayName("删除角色 - 无权限应抛出异常")
    void testDeleteRole_WithoutPermission_ShouldThrowException() {
        List<SimpleGrantedAuthority> authorities = Collections.singletonList(
                new SimpleGrantedAuthority("role:read")
        );
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken("testuser", "password", authorities)
        );

        assertThrows(AccessDeniedException.class, () ->
            roleController.deleteRole(1L)
        );
    }

    @Test
    @DisplayName("删除角色 - 有权限应成功")
    void testDeleteRole_WithPermission_ShouldSucceed() {
        List<SimpleGrantedAuthority> authorities = Collections.singletonList(
                new SimpleGrantedAuthority("role:delete")
        );
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken("testuser", "password", authorities)
        );

        given(roleMapper.selectById(1L)).willReturn(testRole);

        ApiResponse<String> response = roleController.deleteRole(1L);

        assertNotNull(response);
        assertTrue(response.isSuccess());
    }

    @Test
    @DisplayName("多权限组合 - 拥有所有角色权限应正常工作")
    void testMultiplePermissions_ShouldWorkCorrectly() {
        List<SimpleGrantedAuthority> authorities = Arrays.asList(
                new SimpleGrantedAuthority("role:read"),
                new SimpleGrantedAuthority("role:create"),
                new SimpleGrantedAuthority("role:update"),
                new SimpleGrantedAuthority("role:delete")
        );
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken("admin", "password", authorities)
        );

        given(roleMapper.selectAllWithPermissions()).willReturn(Collections.emptyList());

        ApiResponse<?> response = roleController.getRoles();

        assertNotNull(response);
        assertTrue(response.isSuccess());
    }
}
