package cn.edu.swu.rbac.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * JWT配置类
 * 从application.yaml中读取JWT相关配置
 *
 * 教学点：
 * 1. @ConfigurationProperties - 类型安全的配置绑定
 * 2. @Component - 注册为Spring Bean
 * 3. 配置外部化 - 将配置从代码中分离
 */
@Data
@Component
@ConfigurationProperties(prefix = "jwt")
public class JwtConfig {

    /**
     * JWT密钥（用于签名验证）
     * 必须至少256位（32字节）长
     */
    private String secret;

    /**
     * JWT过期时间（毫秒）
     * 默认24小时
     */
    private Long expiration;

    /**
     * JWT请求头名称
     * 默认：Authorization
     */
    private String header;

    /**
     * JWT token前缀
     * 默认：Bearer
     */
    private String prefix;
}
