package cn.edu.swu.rbac.service;

import cn.edu.swu.rbac.dto.request.UserLoginRequest;
import cn.edu.swu.rbac.dto.request.UserRegisterRequest;
import cn.edu.swu.rbac.mapper.PermissionMapper;
import cn.edu.swu.rbac.mapper.RoleMapper;
import cn.edu.swu.rbac.mapper.UserMapper;
import cn.edu.swu.rbac.mapper.UserRoleMapper;
import cn.edu.swu.rbac.model.Role;
import cn.edu.swu.rbac.model.User;
import cn.edu.swu.rbac.security.jwt.JwtTokenProvider;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.util.HashSet;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doThrow;

@SpringBootTest
@DisplayName("用户服务测试")
class UserServiceTest {

    @Autowired
    private AuthService authService;

    @MockitoBean
    private AuthenticationManager authenticationManager;

    @MockitoBean
    private UserMapper userMapper;

    @MockitoBean
    private RoleMapper roleMapper;

    @MockitoBean
    private UserRoleMapper userRoleMapper;

    @MockitoBean
    private PermissionMapper permissionMapper;

    @MockitoBean
    private PasswordEncoder passwordEncoder;

    @MockitoBean
    private JwtTokenProvider jwtTokenProvider;

    private User testUser;
    private Role defaultRole;

    @BeforeEach
    void setUp() {
        testUser = User.builder()
                .id(1L)
                .username("testuser")
                .password("$2a$10$encodedPassword")
                .email("test@example.com")
                .enabled(true)
                .roles(new HashSet<>())
                .build();

        defaultRole = Role.builder()
                .id(2L)
                .name("ROLE_USER")
                .description("普通用户")
                .build();
    }

    @Test
    @DisplayName("用户登录 - 成功场景")
    void testLogin_Success() {
        UserLoginRequest loginRequest = UserLoginRequest.builder()
                .username("testuser")
                .password("password123")
                .build();

        Authentication auth = new UsernamePasswordAuthenticationToken("testuser", "password123");
        given(authenticationManager.authenticate(any(Authentication.class))).willReturn(auth);
        given(jwtTokenProvider.generateToken(any(Authentication.class))).willReturn("test-token");

        String token = authService.login(loginRequest);

        assertNotNull(token);
        assertEquals("test-token", token);
    }

    @Test
    @DisplayName("用户登录 - 失败场景：用户名或密码错误")
    void testLogin_InvalidCredentials() {
        UserLoginRequest loginRequest = UserLoginRequest.builder()
                .username("testuser")
                .password("wrong-password")
                .build();

        doThrow(new RuntimeException("Bad credentials"))
                .when(authenticationManager).authenticate(any(Authentication.class));

        assertThrows(RuntimeException.class, () -> {
            authService.login(loginRequest);
        });
    }

    @Test
    @DisplayName("用户注册 - 成功场景")
    void testRegister_Success() {
        UserRegisterRequest registerRequest = UserRegisterRequest.builder()
                .username("newuser")
                .password("password123")
                .confirmPassword("password123")
                .email("newuser@example.com")
                .build();

        given(userMapper.selectByUsername("newuser")).willReturn(null);
        given(userMapper.selectByEmail("newuser@example.com")).willReturn(null);
        given(passwordEncoder.encode("password123")).willReturn("$2a$10$encoded");
        given(roleMapper.selectByName("ROLE_USER")).willReturn(defaultRole);

        doAnswer(invocation -> {
            User user = invocation.getArgument(0);
            user.setId(1L);
            return 1;
        }).when(userMapper).insert(any(User.class));

        Long userId = authService.register(registerRequest);

        assertNotNull(userId);
        assertEquals(1L, userId);
    }

    @Test
    @DisplayName("用户注册 - 失败场景：密码不匹配")
    void testRegister_PasswordMismatch() {
        UserRegisterRequest registerRequest = UserRegisterRequest.builder()
                .username("newuser")
                .password("password123")
                .confirmPassword("different")
                .email("newuser@example.com")
                .build();

        assertThrows(IllegalArgumentException.class, () -> {
            authService.register(registerRequest);
        });
    }

    @Test
    @DisplayName("用户注册 - 失败场景：用户名已存在")
    void testRegister_UsernameExists() {
        UserRegisterRequest registerRequest = UserRegisterRequest.builder()
                .username("existing")
                .password("password123")
                .confirmPassword("password123")
                .email("new@example.com")
                .build();

        given(userMapper.selectByUsername("existing")).willReturn(testUser);

        assertThrows(IllegalArgumentException.class, () -> {
            authService.register(registerRequest);
        });
    }

    @Test
    @DisplayName("用户注册 - 失败场景：邮箱已被使用")
    void testRegister_EmailExists() {
        UserRegisterRequest registerRequest = UserRegisterRequest.builder()
                .username("newuser")
                .password("password123")
                .confirmPassword("password123")
                .email("existing@example.com")
                .build();

        given(userMapper.selectByUsername("newuser")).willReturn(null);
        given(userMapper.selectByEmail("existing@example.com")).willReturn(testUser);

        assertThrows(IllegalArgumentException.class, () -> {
            authService.register(registerRequest);
        });
    }
}
