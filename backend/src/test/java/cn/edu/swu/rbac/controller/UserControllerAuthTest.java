package cn.edu.swu.rbac.controller;

import cn.edu.swu.rbac.controllertest.UserController;
import cn.edu.swu.rbac.dto.response.ApiResponse;
import cn.edu.swu.rbac.mapper.PermissionMapper;
import cn.edu.swu.rbac.mapper.UserMapper;
import cn.edu.swu.rbac.mapper.UserRoleMapper;
import cn.edu.swu.rbac.model.User;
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
import static org.mockito.ArgumentMatchers.anyMap;
import static org.mockito.BDDMockito.given;

@SpringBootTest
@DisplayName("用户控制器认证授权测试")
class UserControllerAuthTest {

    @Autowired
    private UserController userController;

    @MockitoBean
    private UserMapper userMapper;

    @MockitoBean
    private UserRoleMapper userRoleMapper;

    @MockitoBean
    private PermissionMapper permissionMapper;

    private User testUser;

    @BeforeEach
    void setUp() {
        testUser = User.builder()
                .id(1L)
                .username("testuser")
                .email("test@swu.edu.cn")
                .enabled(true)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        SecurityContextHolder.clearContext();
    }

    @Test
    @DisplayName("获取用户列表 - 无权限应抛出异常")
    void testGetUsers_WithoutPermission_ShouldThrowException() {
        List<SimpleGrantedAuthority> authorities = Collections.singletonList(
                new SimpleGrantedAuthority("user:write")
        );
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken("testuser", "password", authorities)
        );

        assertThrows(AccessDeniedException.class, () ->
            userController.getUsers(0, 10, null, null)
        );
    }

    @Test
    @DisplayName("获取用户列表 - 有权限应成功")
    void testGetUsers_WithPermission_ShouldSucceed() {
        List<SimpleGrantedAuthority> authorities = Collections.singletonList(
                new SimpleGrantedAuthority("user:read")
        );
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken("testuser", "password", authorities)
        );

        given(userMapper.selectByPage(anyMap())).willReturn(Collections.emptyList());
        given(userMapper.countUsers(anyMap())).willReturn(0);

        ApiResponse<?> response = userController.getUsers(0, 10, null, null);

        assertNotNull(response);
        assertTrue(response.isSuccess());
    }

    @Test
    @DisplayName("获取用户详情 - 无权限应抛出异常")
    void testGetUserById_WithoutPermission_ShouldThrowException() {
        List<SimpleGrantedAuthority> authorities = Collections.singletonList(
                new SimpleGrantedAuthority("user:write")
        );
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken("testuser", "password", authorities)
        );

        assertThrows(AccessDeniedException.class, () ->
            userController.getUserById(1L)
        );
    }

    @Test
    @DisplayName("获取用户详情 - 有权限应成功")
    void testGetUserById_WithPermission_ShouldSucceed() {
        List<SimpleGrantedAuthority> authorities = Collections.singletonList(
                new SimpleGrantedAuthority("user:read")
        );
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken("testuser", "password", authorities)
        );

        given(userMapper.selectById(1L)).willReturn(testUser);
        given(userMapper.selectWithRoles(1L)).willReturn(testUser);
        given(permissionMapper.selectByUser(1L)).willReturn(Collections.emptyList());

        ApiResponse<?> response = userController.getUserById(1L);

        assertNotNull(response);
        assertTrue(response.isSuccess());
    }

    @Test
    @DisplayName("获取当前用户 - 未登录应抛出异常")
    void testGetCurrentUser_NotAuthenticated_ShouldThrowException() {
        SecurityContextHolder.clearContext();

        assertThrows(Exception.class, () ->
            userController.getCurrentUser()
        );
    }

    @Test
    @DisplayName("获取当前用户 - 已登录应成功")
    void testGetCurrentUser_Authenticated_ShouldSucceed() {
        List<SimpleGrantedAuthority> authorities = Collections.singletonList(
                new SimpleGrantedAuthority("ROLE_USER")
        );
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken("testuser", "password", authorities)
        );

        given(userMapper.selectByUsernameWithRoles("testuser")).willReturn(testUser);
        given(permissionMapper.selectByUser(1L)).willReturn(Collections.emptyList());

        ApiResponse<?> response = userController.getCurrentUser();

        assertNotNull(response);
        assertTrue(response.isSuccess());
    }

    @Test
    @DisplayName("分配角色 - 无权限应抛出异常")
    void testAssignRoles_WithoutPermission_ShouldThrowException() {
        List<SimpleGrantedAuthority> authorities = Collections.singletonList(
                new SimpleGrantedAuthority("user:read")
        );
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken("testuser", "password", authorities)
        );

        Map<String, List<Long>> request = new HashMap<>();
        request.put("roleIds", Arrays.asList(1L));

        assertThrows(AccessDeniedException.class, () ->
            userController.assignRoles(1L, request)
        );
    }

    @Test
    @DisplayName("分配角色 - 有权限应成功")
    void testAssignRoles_WithPermission_ShouldSucceed() {
        List<SimpleGrantedAuthority> authorities = Collections.singletonList(
                new SimpleGrantedAuthority("user:update")
        );
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken("testuser", "password", authorities)
        );

        given(userMapper.selectById(1L)).willReturn(testUser);

        Map<String, List<Long>> request = new HashMap<>();
        request.put("roleIds", Arrays.asList(1L, 2L));

        ApiResponse<String> response = userController.assignRoles(1L, request);

        assertNotNull(response);
        assertTrue(response.isSuccess());
    }

    @Test
    @DisplayName("删除用户 - 无权限应抛出异常")
    void testDeleteUser_WithoutPermission_ShouldThrowException() {
        List<SimpleGrantedAuthority> authorities = Collections.singletonList(
                new SimpleGrantedAuthority("user:read")
        );
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken("testuser", "password", authorities)
        );

        assertThrows(AccessDeniedException.class, () ->
            userController.deleteUser(1L)
        );
    }

    @Test
    @DisplayName("删除用户 - 有权限应成功")
    void testDeleteUser_WithPermission_ShouldSucceed() {
        List<SimpleGrantedAuthority> authorities = Collections.singletonList(
                new SimpleGrantedAuthority("user:delete")
        );
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken("testuser", "password", authorities)
        );

        given(userMapper.selectById(1L)).willReturn(testUser);

        ApiResponse<String> response = userController.deleteUser(1L);

        assertNotNull(response);
        assertTrue(response.isSuccess());
    }

    @Test
    @DisplayName("多权限组合 - 同时拥有多个权限应正常工作")
    void testMultiplePermissions_ShouldWorkCorrectly() {
        List<SimpleGrantedAuthority> authorities = Arrays.asList(
                new SimpleGrantedAuthority("user:read"),
                new SimpleGrantedAuthority("user:update"),
                new SimpleGrantedAuthority("user:delete")
        );
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken("admin", "password", authorities)
        );

        given(userMapper.selectByPage(anyMap())).willReturn(Collections.emptyList());
        given(userMapper.countUsers(anyMap())).willReturn(0);

        ApiResponse<?> response = userController.getUsers(0, 10, null, null);

        assertNotNull(response);
        assertTrue(response.isSuccess());
    }
}
