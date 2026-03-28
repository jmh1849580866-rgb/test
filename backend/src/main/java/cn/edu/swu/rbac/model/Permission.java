package cn.edu.swu.rbac.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

/**
 * 权限实体类
 * 表示系统中的一个权限，采用 resource:action 模式进行权限粒度控制
 *
 * 教学点：
 * 1. 权限粒度设计：resource:action 模式
 * 2. Lombok注解使用：@Data, @Builder, @NoArgsConstructor, @AllArgsConstructor
 * 3. 验证注解：@NotBlank, @NotNull, @Size
 * 4. 多对多关系：通过 roles 字段与 Role 实体建立多对多关系
 * 5. JSON忽略：@JsonIgnore 避免序列化时的循环引用
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Permission {

    /**
     * 权限ID（主键）
     */
    private Long id;

    /**
     * 权限名称（唯一）
     * 格式：resource:action，例如：user:read, user:write, user:delete
     */
    @NotBlank(message = "权限名称不能为空")
    @Size(max = 100, message = "权限名称长度不能超过100个字符")
    private String name;

    /**
     * 权限描述
     */
    @Size(max = 255, message = "权限描述长度不能超过255个字符")
    private String description;

    /**
     * 资源类型
     * 例如：USER, ROLE, PERMISSION, SYSTEM
     */
    @NotNull(message = "资源类型不能为空")
    private String resource;

    /**
     * 操作类型
     * 例如：CREATE, READ, UPDATE, DELETE
     */
    @NotNull(message = "操作类型不能为空")
    private String action;

    /**
     * 创建时间
     */
    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();

    /**
     * 更新时间
     */
    private LocalDateTime updatedAt;

    /**
     * 拥有此权限的角色集合（多对多关系）
     * 使用 @JsonIgnore 避免序列化时的循环引用
     */
    @JsonIgnore
    @Builder.Default
    private Set<Role> roles = new HashSet<>();

    /**
     * 更新 updatedAt 字段
     * 在持久化之前调用此方法更新时间戳
     */
    public void preUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    /**
     * 构建权限名称（resource:action 格式）
     * 这是一个辅助方法，用于生成标准的权限名称
     *
     * @param resource 资源类型
     * @param action   操作类型
     * @return 权限名称字符串
     */
    public static String buildPermissionName(String resource, String action) {
        return resource.toLowerCase() + ":" + action.toLowerCase();
    }
}
