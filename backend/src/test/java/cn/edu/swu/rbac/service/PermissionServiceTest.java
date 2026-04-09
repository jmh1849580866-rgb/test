package cn.edu.swu.rbac.service;

import cn.edu.swu.rbac.mapper.PermissionMapper;
import cn.edu.swu.rbac.mapper.UserMapper;
import cn.edu.swu.rbac.model.Permission;
import cn.edu.swu.rbac.model.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.BDDMockito.given;

@SpringBootTest
@DisplayName("权限服务测试")
class PermissionServiceTest {

    @Autowired
    private AuthService authService;

    @MockitoBean
    private UserMapper userMapper;

    @MockitoBean
    private PermissionMapper permissionMapper;

    private Permission testPermission1;
    private Permission testPermission2;

    @BeforeEach
    void setUp() {
        testPermission1 = Permission.builder()
                .id(1L)
                .name("user:read")
                .description("查看用户")
                .resource("user")
                .action("read")
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        testPermission2 = Permission.builder()
                .id(2L)
                .name("user:create")
                .description("创建用户")
                .resource("user")
                .action("create")
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
    }


    @DisplayName("获取当前用户 - 未认证")
    void testGetCurrentUser_NotAuthenticated() {
        SecurityContextHolder.clearContext();

        assertThrows(IllegalStateException.class, () -> {
            authService.getCurrentUser();
        });
    }

    @Test
    @DisplayName("获取当前用户 - 用户不存在")
    void testGetCurrentUser_UserNotFound() {
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken("admin", "password123")
        );

        given(userMapper.selectByUsernameWithRoles("admin")).willReturn(null);

        assertThrows(IllegalStateException.class, () -> {
            authService.getCurrentUser();
        });
    }
}
