package cn.edu.swu.rbac.controllertest;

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
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.time.LocalDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.BDDMockito.given;

@SpringBootTest
@DisplayName("用户控制器测试")
class UserControllerTest {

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
                .username("admin")
                .email("admin@swu.edu.cn")
                .enabled(true)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        List<SimpleGrantedAuthority> authorities = Arrays.asList(
                new SimpleGrantedAuthority("user:read"),
                new SimpleGrantedAuthority("user:update"),
                new SimpleGrantedAuthority("user:delete")
        );

        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken("admin", "password123", authorities)
        );
    }

    @Test
    @DisplayName("获取用户列表 - 成功场景")
    void testGetUsers_Success() {
        List<User> users = Arrays.asList(testUser);
        given(userMapper.selectByPage(anyMap())).willReturn(users);
        given(userMapper.countUsers(anyMap())).willReturn(1);

        ApiResponse<Map<String, Object>> response = userController.getUsers(0, 10, null, null);

        assertNotNull(response);
        assertTrue(response.isSuccess());
        assertEquals(200, response.getCode());
        assertNotNull(response.getData());
    }

    @Test
    @DisplayName("根据ID获取用户 - 成功场景")
    void testGetUserById_Success() {
        given(userMapper.selectById(1L)).willReturn(testUser);
        given(userMapper.selectWithRoles(1L)).willReturn(testUser);
        given(permissionMapper.selectByUser(1L)).willReturn(Collections.emptyList());

        ApiResponse<?> response = userController.getUserById(1L);

        assertNotNull(response);
        assertTrue(response.isSuccess());
        assertEquals(200, response.getCode());
    }

    @Test
    @DisplayName("根据ID获取用户 - 失败场景：用户不存在")
    void testGetUserById_NotFound() {
        given(userMapper.selectById(9999L)).willReturn(null);

        ApiResponse<?> response = userController.getUserById(9999L);

        assertNotNull(response);
        assertFalse(response.isSuccess());
        assertEquals(404, response.getCode());
    }

    @Test
    @DisplayName("获取当前用户信息 - 成功场景")
    void testGetCurrentUser_Success() {
        given(userMapper.selectByUsernameWithRoles("admin")).willReturn(testUser);
        given(permissionMapper.selectByUser(1L)).willReturn(Collections.emptyList());

        ApiResponse<?> response = userController.getCurrentUser();

        assertNotNull(response);
        assertTrue(response.isSuccess());
        assertEquals(200, response.getCode());
    }

    @Test
    @DisplayName("获取当前用户信息 - 失败场景：用户不存在")
    void testGetCurrentUser_NotFound() {
        given(userMapper.selectByUsernameWithRoles("admin")).willReturn(null);

        ApiResponse<?> response = userController.getCurrentUser();

        assertNotNull(response);
        assertFalse(response.isSuccess());
        assertEquals(404, response.getCode());
    }

    @Test
    @DisplayName("分配角色 - 成功场景")
    void testAssignRoles_Success() {
        given(userMapper.selectById(1L)).willReturn(testUser);

        Map<String, List<Long>> request = new HashMap<>();
        request.put("roleIds", Arrays.asList(1L, 2L));

        ApiResponse<String> response = userController.assignRoles(1L, request);

        assertNotNull(response);
        assertTrue(response.isSuccess());
        assertEquals(200, response.getCode());
        assertEquals("操作成功", response.getMessage());
    }

    @Test
    @DisplayName("分配角色 - 失败场景：用户不存在")
    void testAssignRoles_UserNotFound() {
        given(userMapper.selectById(9999L)).willReturn(null);

        Map<String, List<Long>> request = new HashMap<>();
        request.put("roleIds", Arrays.asList(1L));

        ApiResponse<String> response = userController.assignRoles(9999L, request);

        assertNotNull(response);
        assertFalse(response.isSuccess());
        assertEquals(404, response.getCode());
    }

    @Test
    @DisplayName("分配角色 - 参数验证：角色ID为空")
    void testAssignRoles_EmptyRoleIds() {
        given(userMapper.selectById(1L)).willReturn(testUser);

        Map<String, List<Long>> request = new HashMap<>();
        request.put("roleIds", Collections.emptyList());

        ApiResponse<String> response = userController.assignRoles(1L, request);

        assertNotNull(response);
        assertFalse(response.isSuccess());
        assertEquals(400, response.getCode());
    }

    @Test
    @DisplayName("删除用户 - 成功场景")
    void testDeleteUser_Success() {
        given(userMapper.selectById(1L)).willReturn(testUser);

        ApiResponse<String> response = userController.deleteUser(1L);

        assertNotNull(response);
        assertTrue(response.isSuccess());
        assertEquals(200, response.getCode());
        assertEquals("操作成功", response.getMessage());
    }

    @Test
    @DisplayName("删除用户 - 失败场景：用户不存在")
    void testDeleteUser_NotFound() {
        given(userMapper.selectById(9999L)).willReturn(null);

        ApiResponse<String> response = userController.deleteUser(9999L);

        assertNotNull(response);
        assertFalse(response.isSuccess());
        assertEquals(404, response.getCode());
    }
}
