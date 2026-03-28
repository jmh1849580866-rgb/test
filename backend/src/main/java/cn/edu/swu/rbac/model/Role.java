package cn.edu.swu.rbac.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

/**
 * 角色实体类
 * 表示系统中的一个角色，角色拥有多个权限
 *
 * 教学点：
 * 1. 角色层次结构：通过角色名称前缀 ROLE_ 来区分角色类型
 * 2. 命名约定：ROLE_USER, ROLE_ADMIN, ROLE_GUEST
 * 3. 多对多关系：
 *    - 与 User 多对多（通过 users 字段）
 *    - 与 Permission 多对多（通过 permissions 字段）
 * 4. JSON序列化控制：@JsonIgnore 避免循环引用
 * 5. equals() 和 hashCode()：基于 id 字段，用于在集合中去重
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Role {

    /**
     * 角色ID（主键）
     */
    private Long id;

    /**
     * 角色名称（唯一）
     * 命名约定：ROLE_XXX，例如：ROLE_USER, ROLE_ADMIN, ROLE_GUEST
     */
    @NotBlank(message = "角色名称不能为空")
    @Size(max = 50, message = "角色名称长度不能超过50个字符")
    private String name;

    /**
     * 角色描述
     */
    @Size(max = 255, message = "角色描述长度不能超过255个字符")
    private String description;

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
     * 拥有此角色的用户集合（多对多关系）
     * 使用 @JsonIgnore 避免序列化时的循环引用
     */
    @JsonIgnore
    @Builder.Default
    private Set<User> users = new HashSet<>();

    /**
     * 此角色拥有的权限集合（多对多关系）
     * 使用 @JsonIgnore 避免序列化时的循环引用
     */
    @JsonIgnore
    @Builder.Default
    private Set<Permission> permissions = new HashSet<>();

    /**
     * 更新 updatedAt 字段
     * 在持久化之前调用此方法更新时间戳
     */
    public void preUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    /**
     * 添加权限到角色
     *
     * @param permission 要添加的权限
     * @return true 如果添加成功，false 如果权限已存在
     */
    public boolean addPermission(Permission permission) {
        if (this.permissions == null) {
            this.permissions = new HashSet<>();
        }
        return this.permissions.add(permission);
    }

    /**
     * 从角色移除权限
     *
     * @param permission 要移除的权限
     * @return true 如果移除成功，false 如果权限不存在
     */
    public boolean removePermission(Permission permission) {
        if (this.permissions == null) {
            return false;
        }
        return this.permissions.remove(permission);
    }

    /**
     * 检查角色是否拥有指定权限
     *
     * @param permissionName 权限名称
     * @return true 如果角色拥有此权限
     */
    public boolean hasPermission(String permissionName) {
        if (this.permissions == null) {
            return false;
        }
        return this.permissions.stream()
                .anyMatch(permission -> permission.getName().equals(permissionName));
    }

    /**
     * 添加用户到角色
     *
     * @param user 要添加的用户
     * @return true 如果添加成功，false 如果用户已存在
     */
    public boolean addUser(User user) {
        if (this.users == null) {
            this.users = new HashSet<>();
        }
        return this.users.add(user);
    }

    /**
     * 从角色移除用户
     *
     * @param user 要移除的用户
     * @return true 如果移除成功，false 如果用户不存在
     */
    public boolean removeUser(User user) {
        if (this.users == null) {
            return false;
        }
        return this.users.remove(user);
    }
}
