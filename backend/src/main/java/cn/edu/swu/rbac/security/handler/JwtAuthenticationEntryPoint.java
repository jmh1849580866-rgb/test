package cn.edu.swu.rbac.security.handler;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import java.io.IOException;

/**
 * JWT认证入口点
 * 处理未认证的请求（401 Unauthorized）
 *
 * 教学点：
 * 1. AuthenticationEntryPoint - 处理认证异常
 * 2. 未认证场景：用户未登录或token无效
 * 3. 统一的错误响应格式
 */
@Slf4j
@Component
public class JwtAuthenticationEntryPoint implements AuthenticationEntryPoint {

    /**
     * 处理认证异常
     *
     * 教学点：
     * - 返回401状态码
     * - 提供统一的错误响应
     * - 记录日志
     *
     * @param request       HTTP请求
     * @param response      HTTP响应
     * @param authException 认证异常
     */
    @Override
    public void commence(
            HttpServletRequest request,
            HttpServletResponse response,
            AuthenticationException authException
    ) throws IOException, ServletException {
        log.error("Unauthorized error: {}", authException.getMessage());

        // 设置响应状态码为401（未授权）
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType("application/json;charset=UTF-8");

        // 返回JSON格式的错误信息
        String jsonResponse = "{" +
                "\"success\": false," +
                "\"code\": 401," +
                "\"message\": \"未授权，请先登录\"," +
                "\"error\": \"UNAUTHORIZED\"" +
                "}";

        response.getWriter().write(jsonResponse);
    }
}
