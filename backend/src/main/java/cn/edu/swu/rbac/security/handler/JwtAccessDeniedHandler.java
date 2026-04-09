package cn.edu.swu.rbac.security.handler;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

/**
 * JWT访问拒绝处理器
 * 处理已认证但权限不足的请求（403 Forbidden）
 *
 * 教学点：
 * 1. AccessDeniedHandler - 处理授权异常
 * 2. 权限不足场景：用户已登录但缺少必要权限
 * 3. 统一的错误响应格式
 */
@Slf4j
@Component
public class JwtAccessDeniedHandler implements AccessDeniedHandler {

    /**
     * 处理访问拒绝异常
     *
     * 教学点：
     * - 返回403状态码
     * - 提供统一的错误响应
     * - 记录日志
     *
     * @param request               HTTP请求
     * @param response              HTTP响应
     * @param accessDeniedException 访问拒绝异常
     */
    @Override
    public void handle(
            HttpServletRequest request,
            HttpServletResponse response,
            AccessDeniedException accessDeniedException
    ) throws IOException, ServletException {
        log.error("Access denied: {}", accessDeniedException.getMessage());

        // 设置响应状态码为403（禁止访问）
        response.setStatus(HttpServletResponse.SC_FORBIDDEN);
        response.setContentType("application/json;charset=UTF-8");

        // 返回JSON格式的错误信息
        String jsonResponse = "{" +
                "\"success\": false," +
                "\"code\": 403," +
                "\"message\": \"权限不足，无法访问此资源\"," +
                "\"error\": \"ACCESS_DENIED\"" +
                "}";

        response.getWriter().write(jsonResponse);
    }
}
