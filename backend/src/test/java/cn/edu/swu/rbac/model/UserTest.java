package cn.edu.swu.rbac.model;

import org.junit.jupiter.api.Test;
import java.time.LocalDateTime;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class UserTest {

    @Test
    void testUserBuilder() {
        // 测试Lombok @Builder
        User user = User.builder()
                .id(1L)
                .username("testuser")
                .password("password123")
                .email("test@example.com")
                .enabled(true)
                .createdAt(LocalDateTime.now())
                .build();

        assertNotNull(user);
        assertEquals("testuser", user.getUsername());
        assertEquals("test@example.com", user.getEmail());
        assertTrue(user.isEnabled());
    }

    @Test
    void testUserRoleManagement() {
        // 创建用户和角色
        User user = User.builder()
                .username("testuser")
                .build();

        Role adminRole = Role.builder()
                .name("ROLE_ADMIN")
                .description("管理员")
                .build();

        Role userRole = Role.builder()
                .name("ROLE_USER")
                .description("普通用户")
                .build();

        // 测试添加角色
        assertTrue(user.addRole(adminRole));
        assertTrue(user.addRole(userRole));
        assertEquals(2, user.getRoles().size());

        // 测试重复添加
        assertFalse(user.addRole(adminRole));
        assertEquals(2, user.getRoles().size());

        // 测试hasRole方法
        assertTrue(user.hasRole("ROLE_ADMIN"));
        assertTrue(user.hasRole("ROLE_USER"));
        assertFalse(user.hasRole("ROLE_GUEST"));
    }

    @Test
    void testGetPermissions() {
        // 创建权限
        Permission userRead = Permission.builder()
                .name("user:read")
                .resource("user")
                .action("read")
                .build();

        Permission roleRead = Permission.builder()
                .name("role:read")
                .resource("role")
                .action("read")
                .build();

        // 创建角色并添加权限
        Role userRole = Role.builder()
                .name("ROLE_USER")
                .build();
        userRole.addPermission(userRead);
        userRole.addPermission(roleRead);

        // 创建用户并添加角色
        User user = User.builder()
                .username("testuser")
                .build();
        user.addRole(userRole);

        // 测试getPermissions
        Set<String> permissions = user.getPermissions();
        assertTrue(permissions.contains("user:read"));
        assertTrue(permissions.contains("role:read"));
        assertEquals(2, permissions.size());

        // 测试hasPermission
        assertTrue(user.hasPermission("user:read"));
        assertTrue(user.hasPermission("role:read"));
        assertFalse(user.hasPermission("user:create"));
    }
}