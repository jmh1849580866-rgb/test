package cn.edu.swu.rbac.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 用户登录请求DTO
 *
 * 教学点：
 * 1. DTO模式：使用专门的请求对象接收客户端数据
 * 2. 验证注解：@NotBlank 确保必填字段
 * 3. Lombok使用：简化POJO代码
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserLoginRequest {

    /**
     * 用户名
     */
    @NotBlank(message = "用户名不能为空")
    private String username;

    /**
     * 密码
     */
    @NotBlank(message = "密码不能为空")
    private String password;
}
