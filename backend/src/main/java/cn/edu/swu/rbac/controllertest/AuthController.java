package cn.edu.swu.rbac.controllertest;

import cn.edu.swu.rbac.dto.request.UserLoginRequest;
import cn.edu.swu.rbac.dto.request.UserRegisterRequest;
import cn.edu.swu.rbac.dto.response.ApiResponse;
import cn.edu.swu.rbac.dto.response.LoginResponse;
import cn.edu.swu.rbac.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 认证控制器
 * 处理用户注册、登录、token刷新等认证相关操作
 *
 * 教学点：
 * 1. RESTful API设计
 * 2. 公开端点 vs 受保护端点
 * 3. 请求验证：@Valid
 * 4. 统一响应格式
 * 5. HTTP状态码使用
 */
@Slf4j
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Tag(name = "认证接口", description = "用户注册、登录、登出等认证相关操作")
public class AuthController {

    private final AuthService authService;

    /**
     * 用户注册
     * POST /api/auth/register
     *
     * 教学点：
     * - 公开端点（无需认证）
     * - 使用@Valid进行参数验证
     * - 返回201创建成功状态码
     *
     * @param registerRequest 注册请求
     * @return 用户ID
     */
    @PostMapping("/register")
    @Operation(
            summary = "用户注册",
            description = "创建新用户账户。注册成功后，用户默认获得 ROLE_USER 角色和基本权限。"
    )
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = "注册成功",
                    content = @Content(schema = @Schema(implementation = ApiResponse.class))
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "400",
                    description = "请求参数验证失败",
                    content = @Content
            )
    })
    public ApiResponse<Map<String, Long>> register(@Valid @RequestBody UserRegisterRequest registerRequest) {
        log.info("User registration request: {}", registerRequest.getUsername());

        Long userId = authService.register(registerRequest);

        return ApiResponse.success("注册成功", Map.of("userId", userId));
    }

    /**
     * 用户登录
     * POST /api/auth/login
     *
     * 教学点：
     * - 公开端点（无需认证）
     * - 返回JWT token供后续请求使用
     * - 认证失败返回401
     *
     * @param loginRequest 登录请求
     * @return JWT token
     */
    @PostMapping("/login")
    @Operation(
            summary = "用户登录",
            description = "使用用户名和密码登录系统。登录成功后返回JWT token，后续请求需要在请求头中携带此token。"
    )
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = "登录成功，返回JWT token",
                    content = @Content(schema = @Schema(implementation = ApiResponse.class))
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "401",
                    description = "用户名或密码错误",
                    content = @Content
            )
    })
    public ApiResponse<LoginResponse> login(@Valid @RequestBody UserLoginRequest loginRequest) {
        log.info("User login request: {}", loginRequest.getUsername());

        String token = authService.login(loginRequest);

        // 构建登录响应
        LoginResponse response = LoginResponse.builder()
                .token(token)
                .type("Bearer")
                .username(loginRequest.getUsername())
                .build();

        return ApiResponse.success("登录成功", response);
    }

    /**
     * 刷新JWT token
     * POST /api/auth/refresh
     *
     * 教学点：
     * - 公开端点（但需要有效的旧token）
     * - 延长会话时间
     *
     * @param oldToken 旧的JWT token
     * @return 新的JWT token
     */
    @PostMapping("/refresh")
    @Operation(
            summary = "刷新JWT token",
            description = "使用有效的旧token获取新的token，延长会话时间。需要在Authorization请求头中携带旧token。"
    )
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = "刷新成功，返回新token",
                    content = @Content(schema = @Schema(implementation = ApiResponse.class))
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "401",
                    description = "旧token无效或已过期",
                    content = @Content
            )
    })
    public ApiResponse<Map<String, String>> refreshToken(@RequestHeader("Authorization") String oldToken) {
        log.info("Token refresh request");

        // 去除 "Bearer " 前缀
        if (oldToken.startsWith("Bearer ")) {
            oldToken = oldToken.substring(7);
        }

        String newToken = authService.refreshToken(oldToken);

        return ApiResponse.success("Token刷新成功", Map.of("token", newToken));
    }

    /**
     * 获取当前登录用户的信息
     * GET /api/auth/me
     *
     * 教学点：
     * - 受保护端点（需要认证）
     * - 从SecurityContext获取当前用户信息
     * - 需要在请求头中携带JWT token
     *
     * @return 当前用户信息
     */
    @GetMapping("/me")
    public ApiResponse<Object> getCurrentUser() {
        log.info("Get current user info request");

        Object userInfo = authService.getCurrentUser();

        return ApiResponse.success(userInfo);
    }
}
