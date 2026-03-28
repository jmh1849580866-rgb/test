package cn.edu.swu.rbac.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

/**
 * 用户实体类
 * 表示系统中的一个用户
 *
 * 教学点：
 * 1. 密码安全：密码字段使用 @JsonIgnore，避免在序列化时泄露
 * 2. 验证注解：@NotBlank, @Email, @Size 用于数据验证
 * 3. 多对多关系：与 Role 实体建立多对多关系
 * 4. Lombok使用：@Data, @Builder, @NoArgsConstructor, @AllArgsConstructor
 * 5. 业务方法：getPermissions() 用于获取用户的所有权限
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class User {

    /**
     * 用户ID（主键）
     */
    private Long id;

    /**
     * 用户名（唯一）
     */
    @NotBlank(message = "用户名不能为空")
    @Size(min = 3, max = 50, message = "用户名长度必须在3-50个字符之间")
    private String username;

    /**
     * 密码（加密存储）
     * 使用 @JsonIgnore 避免在序列化响应时泄露密码
     */
    @JsonIgnore
    @NotBlank(message = "密码不能为空")
    @Size(min = 6, max = 100, message = "密码长度必须在6-100个字符之间")
    private String password;

    /**
     * 邮箱（唯一）
     */
    @NotBlank(message = "邮箱不能为空")
    @Email(message = "邮箱格式不正确")
    @Size(max = 100, message = "邮箱长度不能超过100个字符")
    private String email;

    /**
     * 账户是否启用
     * true: 启用，false: 禁用
     */
    @Builder.Default
    private boolean enabled = true;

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
     * 用户拥有的角色集合（多对多关系）
     * 使用 @JsonIgnore 避免序列化时的循环引用
     */
    @JsonIgnore
    @Builder.Default
    private Set<Role> roles = new HashSet<>();

    // ==================== 业务方法 ====================

    /**
     * 添加角色到用户
     *
     * @param role 要添加的角色
     * @return true 如果添加成功，false 如果角色已存在
     */
    public boolean addRole(Role role) {
        if (this.roles == null) {
            this.roles = new HashSet<>();
        }
        return this.roles.add(role);
    }

    /**
     * 从用户移除角色
     *
     * @param role 要移除的角色
     * @return true 如果移除成功，false 如果角色不存在
     */
    public boolean removeRole(Role role) {
        if (this.roles == null) {
            return false;
        }
        return this.roles.remove(role);
    }

    /**
     * 检查用户是否拥有指定角色
     *
     * @param roleName 角色名称
     * @return true 如果用户拥有此角色
     */
    public boolean hasRole(String roleName) {
        if (this.roles == null) {
            return false;
        }
        return this.roles.stream()
                .anyMatch(role -> role.getName().equals(roleName));
    }

    /**
     * 获取用户的所有角色名称
     *
     * @return 角色名称集合
     */
    public Set<String> getRoleNames() {
        if (this.roles == null) {
            return Set.of();
        }
        return this.roles.stream()
                .map(Role::getName)
                .collect(java.util.stream.Collectors.toSet());
    }

    /**
     * 获取用户的所有权限
     * 通过用户的角色间接获取所有权限
     *
     * 接下来的链式调用是代码的灵魂：
     *  A. this.roles.stream()
     *    将角色列表转换成“流水线”。假设你现在有 2 个角色：[Admin, Editor]。
     *  B. .flatMap(role -> role.getPermissions().stream())
     *    是最关键的一步。
     *    背景：每个 Role 对象内部通常包含一个权限集合 List<Permission>。
     *    逻辑：它把每个角色的权限流“摊平”并合并成一个大的流。
     *    形象理解：
     *       Admin 有权限 [P1, P2]
     *       Editor 有权限 [P2, P3]
     *       执行完 flatMap 后，你得到一个包含 [P1, P2, P2, P3] 的单一流水线。
     *  C. .map(Permission::getName)
     *    逻辑：提取。
     *    操作：将流中的 Permission 对象转换为它们的字符串名称（如 "USER_READ", "FILE_DELETE"）。
     *    状态：此时流里变成了字符串：["P1", "P2", "P2", "P3"]。
     *  D. .collect(java.util.stream.Collectors.toSet())
     *    逻辑：收集与去重。
     *  操作：将流中的所有字符串收集到一个 Set 集合中。
     *  结果：因为 Set 的特性是不允许重复，最终你会得到 {"P1", "P2", "P3"}。
     *
     * @return 权限名称集合
     */
    public Set<String> getPermissions() {
        if (this.roles == null) {
            return Set.of();
        }
        return this.roles.stream()
                .flatMap(role -> role.getPermissions().stream())
                .map(Permission::getName)
                .collect(java.util.stream.Collectors.toSet());
    }

    /**
     * 检查用户是否拥有指定权限
     *
     * @param permissionName 权限名称
     * @return true 如果用户拥有此权限
     */
    public boolean hasPermission(String permissionName) {
        return getPermissions().contains(permissionName);
    }

    /**
     * 更新 updatedAt 字段
     * 在持久化之前调用此方法更新时间戳
     */
    public void preUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
}