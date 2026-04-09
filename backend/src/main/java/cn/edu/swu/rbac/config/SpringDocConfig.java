package cn.edu.swu.rbac.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * SpringDoc OpenAPI配置
 *
 * 教学点：
 * 1. OpenAPI 3.0规范配置
 * 2. JWT Bearer认证配置
 * 3. API文档元数据设置
 */
@Configuration
public class SpringDocConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        // 定义JWT认证方案
        final String securitySchemeName = "bearerAuth";

        return new OpenAPI()
                // API基本信息
                .info(new Info()
                        .title("RBAC系统API文档")
                        .description("基于Spring Boot的角色访问控制系统")
                        .version("v1.0.0")
                        .contact(new Contact()
                                .name("西南大学")
                                .email("admin@swu.edu.cn")
                                .url("https://www.swu.edu.cn"))
                        .license(new License()
                                .name("MIT License")
                                .url("https://opensource.org/licenses/MIT")))
                // 安全配置：JWT认证
                .addSecurityItem(new SecurityRequirement()
                        .addList(securitySchemeName))
                .components(new Components()
                        .addSecuritySchemes(securitySchemeName,
                                new SecurityScheme()
                                        .name(securitySchemeName)
                                        .type(SecurityScheme.Type.HTTP)
                                        .scheme("bearer")
                                        .bearerFormat("JWT")
                                        .description("请输入JWT token，无需添加'Bearer'前缀")
                        )
                );
    }
}