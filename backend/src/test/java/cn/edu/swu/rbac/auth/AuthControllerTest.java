package cn.edu.swu.rbac.auth;

import cn.edu.swu.rbac.controllertest.AuthController;
import cn.edu.swu.rbac.dto.request.UserLoginRequest;
import cn.edu.swu.rbac.dto.request.UserRegisterRequest;
import cn.edu.swu.rbac.dto.response.ApiResponse;
import cn.edu.swu.rbac.service.AuthService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.doThrow;

@SpringBootTest
@DisplayName("认证控制器测试")
class AuthControllerTest {

    @Autowired
    private AuthController authController;

    @MockitoBean
    private AuthService authService;

    private UserRegisterRequest validRegisterRequest;
    private UserLoginRequest validLoginRequest;

    @BeforeEach
    void setUp() {
        validRegisterRequest = UserRegisterRequest.builder()
                .username("testuser")
                .password("password123")
                .confirmPassword("password123")
                .email("test@example.com")
                .build();

        validLoginRequest = UserLoginRequest.builder()
                .username("admin")
                .password("password123")
                .build();
    }

    @Test
    @DisplayName("用户注册 - 成功场景")
    void testRegister_Success() {
        given(authService.register(any(UserRegisterRequest.class))).willReturn(1L);

        ApiResponse<Map<String, Long>> response = authController.register(validRegisterRequest);

        assertNotNull(response);
        assertTrue(response.isSuccess());
        assertEquals(200, response.getCode());
        assertEquals("注册成功", response.getMessage());
        assertEquals(1L, response.getData().get("userId"));
    }

    @Test
    @DisplayName("用户注册 - 失败场景：用户名已存在")
    void testRegister_UsernameAlreadyExists() {
        doThrow(new RuntimeException("用户名已存在")).when(authService).register(any(UserRegisterRequest.class));

        assertThrows(RuntimeException.class, () -> {
            authController.register(validRegisterRequest);
        });
    }

    @Test
    @DisplayName("用户登录 - 成功场景")
    void testLogin_Success() {
        String token = "eyJhbGciOiJIUzI1NiJ9.test";
        given(authService.login(any(UserLoginRequest.class))).willReturn(token);

        ApiResponse<?> response = authController.login(validLoginRequest);

        assertNotNull(response);
        assertTrue(response.isSuccess());
        assertEquals(200, response.getCode());
        assertEquals("登录成功", response.getMessage());
    }

    @Test
    @DisplayName("用户登录 - 失败场景：用户名或密码错误")
    void testLogin_InvalidCredentials() {
        doThrow(new RuntimeException("用户名或密码错误")).when(authService).login(any(UserLoginRequest.class));

        assertThrows(RuntimeException.class, () -> {
            authController.login(validLoginRequest);
        });
    }

    @Test
    @DisplayName("刷新Token - 成功场景")
    void testRefreshToken_Success() {
        String oldToken = "Bearer eyJhbGciOiJIUzI1NiJ9.old";
        String newToken = "eyJhbGciOiJIUzI1NiJ9.new";
        given(authService.refreshToken(anyString())).willReturn(newToken);

        ApiResponse<Map<String, String>> response = authController.refreshToken(oldToken);

        assertNotNull(response);
        assertTrue(response.isSuccess());
        assertEquals(200, response.getCode());
        assertEquals("Token刷新成功", response.getMessage());
        assertEquals(newToken, response.getData().get("token"));
    }

    @Test
    @DisplayName("刷新Token - 失败场景：Token无效")
    void testRefreshToken_InvalidToken() {
        String oldToken = "Bearer invalid-token";
        doThrow(new RuntimeException("Token无效")).when(authService).refreshToken(anyString());

        assertThrows(RuntimeException.class, () -> {
            authController.refreshToken(oldToken);
        });
    }

    @Test
    @DisplayName("获取当前用户信息 - 成功场景")
    void testGetCurrentUser_Success() {
        Map<String, Object> userInfo = Map.of(
                "id", 1,
                "username", "admin",
                "email", "admin@swu.edu.cn"
        );
        given(authService.getCurrentUser()).willReturn(userInfo);

        ApiResponse<Object> response = authController.getCurrentUser();

        assertNotNull(response);
        assertTrue(response.isSuccess());
        assertEquals(200, response.getCode());
        assertNotNull(response.getData());
    }
}
