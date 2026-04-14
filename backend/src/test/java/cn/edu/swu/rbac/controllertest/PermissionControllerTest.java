package cn.edu.swu.rbac.controllertest;

import cn.edu.swu.rbac.dto.response.ApiResponse;
import cn.edu.swu.rbac.mapper.PermissionMapper;
import cn.edu.swu.rbac.model.Permission;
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
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.BDDMockito.given;

@SpringBootTest
@DisplayName("权限控制器测试")
class PermissionControllerTest {

    @Autowired
    private PermissionController permissionController;

    @MockitoBean
    private PermissionMapper permissionMapper;

    private Permission testPermission;
    private List<Permission> permissions;

    @BeforeEach
    void setUp() {
        testPermission = Permission.builder()
                .id(1L)
                .name("user:read")
                .description("查看用户")
                .resource("user")
                .action("read")
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        Permission permission2 = Permission.builder()
                .id(2L)
                .name("user:create")
                .description("创建用户")
                .resource("user")
                .action("create")
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        permissions = Arrays.asList(testPermission, permission2);

        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken("admin", "password123",
                        Collections.singletonList(new SimpleGrantedAuthority("permission:read")))
        );
    }

    @Test
    @DisplayName("获取所有权限 - 成功场景")
    void testGetPermissions_Success() {
        given(permissionMapper.selectAll()).willReturn(permissions);

        ApiResponse<?> response = permissionController.getPermissions();

        assertNotNull(response);
        assertTrue(response.isSuccess());
        assertEquals(200, response.getCode());
    }

    @Test
    @DisplayName("根据ID获取权限 - 成功场景")
    void testGetPermissionById_Success() {
        given(permissionMapper.selectById(1L)).willReturn(testPermission);

        ApiResponse<?> response = permissionController.getPermissionById(1L);

        assertNotNull(response);
        assertTrue(response.isSuccess());
        assertEquals(200, response.getCode());
    }

    @Test
    @DisplayName("根据ID获取权限 - 失败场景：权限不存在")
    void testGetPermissionById_NotFound() {
        given(permissionMapper.selectById(9999L)).willReturn(null);

        ApiResponse<?> response = permissionController.getPermissionById(9999L);

        assertNotNull(response);
        assertFalse(response.isSuccess());
        assertEquals(404, response.getCode());
    }

    @Test
    @DisplayName("根据资源类型获取权限 - 成功场景")
    void testGetPermissionsByResource_Success() {
        given(permissionMapper.selectAll()).willReturn(permissions);

        ApiResponse<?> response = permissionController.getPermissionsByResource("user");

        assertNotNull(response);
        assertTrue(response.isSuccess());
        assertEquals(200, response.getCode());
    }

    @Test
    @DisplayName("获取权限统计信息 - 成功场景")
    void testGetPermissionStats_Success() {
        given(permissionMapper.selectAll()).willReturn(permissions);

        ApiResponse<Map<String, Object>> response = permissionController.getPermissionStats();

        assertNotNull(response);
        assertTrue(response.isSuccess());
        assertEquals(200, response.getCode());
        assertNotNull(response.getData());
        assertEquals(2, response.getData().get("total"));
    }
}
