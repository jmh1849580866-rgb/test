package cn.edu.swu.rbac.service;

import cn.edu.swu.rbac.mapper.PermissionMapper;
import cn.edu.swu.rbac.mapper.RoleMapper;
import cn.edu.swu.rbac.model.Permission;
import cn.edu.swu.rbac.model.Role;
import cn.edu.swu.rbac.security.jwt.JwtTokenProvider;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.HashSet;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.BDDMockito.given;

@SpringBootTest
@DisplayName("角色服务测试")
class RoleServiceTest {

    @Autowired
    private AuthService authService;

    @MockitoBean
    private RoleMapper roleMapper;

    @MockitoBean
    private PermissionMapper permissionMapper;

    @MockitoBean
    private JwtTokenProvider jwtTokenProvider;

    private Role testRole;
    private Permission testPermission;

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

        testRole = Role.builder()
                .id(1L)
                .name("ROLE_ADMIN")
                .description("管理员")
                .permissions(new HashSet<>(Arrays.asList(testPermission)))
                .build();
    }

    @Test
    @DisplayName("刷新Token - 成功场景")
    void testRefreshToken_Success() {
        String oldToken = "old-token";
        String newToken = "new-token";

        Authentication auth = new UsernamePasswordAuthenticationToken("admin", "password");
        given(jwtTokenProvider.validateToken(oldToken)).willReturn(true);
        given(jwtTokenProvider.getAuthentication(oldToken)).willReturn(auth);
        given(jwtTokenProvider.generateToken(auth)).willReturn(newToken);

        String result = authService.refreshToken(oldToken);

        assertNotNull(result);
        assertEquals(newToken, result);
    }

    @Test
    @DisplayName("刷新Token - 失败场景：Token无效")
    void testRefreshToken_InvalidToken() {
        String invalidToken = "invalid-token";

        given(jwtTokenProvider.validateToken(invalidToken)).willReturn(false);

        assertThrows(IllegalArgumentException.class, () -> {
            authService.refreshToken(invalidToken);
        });
    }
}
