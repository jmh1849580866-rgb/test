package cn.edu.swu.rbac.security.services;

import cn.edu.swu.rbac.model.Permission;
import cn.edu.swu.rbac.model.Role;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 自定义UserDetails实现
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CustomUserDetails implements UserDetails {

    /**
     * 用户ID
     */
    private Long id;

    /**
     * 用户名
     */
    private String username;

    /**
     * 密码
     */
    private String password;

    /**
     * 邮箱
     */
    private String email;

    /**
     * 账户是否启用
     */
    private boolean enabled;

    /**
     * 用户角色集合
     */
    private Set<Role> roles;

    /**
     * 用户权限集合（从角色中提取）
     */
    private Set<Permission> permissions;

    /**
     * 获取用户权限
     *
     * 教学点：
     * 1. 权限格式：ROLE_XXX（角色）和 permission:name（权限）
     * 2. 角色权限：Spring Security要求角色权限以 ROLE_ 开头
     * 3. 操作权限：直接使用权限名称
     *
     * @return 权限集合
     */
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        Set<GrantedAuthority> authorities = new HashSet<>();

        // 添加角色权限（ROLE_前缀）
        if (roles != null) {
            Set<GrantedAuthority> roleAuthorities = roles.stream()
                    .map(role -> new SimpleGrantedAuthority("ROLE_" + role.getName()))
                    .collect(Collectors.toSet());
            authorities.addAll(roleAuthorities);
        }

        // 添加操作权限（直接使用权限名称）
        if (permissions != null) {
            Set<GrantedAuthority> permissionAuthorities = permissions.stream()
                    .map(permission -> new SimpleGrantedAuthority(permission.getName()))
                    .collect(Collectors.toSet());
            authorities.addAll(permissionAuthorities);
        }

        return authorities;
    }

    /**
     * 获取密码
     */
    @Override
    public String getPassword() {
        return password;
    }

    /**
     * 获取用户名
     */
    @Override
    public String getUsername() {
        return username;
    }

    /**
     * 账户是否未过期
     * 简化实现：返回true
     */
    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    /**
     * 账户是否未锁定
     * 简化实现：返回true
     */
    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    /**
     * 凭证（密码）是否未过期
     * 简化实现：返回true
     */
    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    /**
     * 账户是否启用
     */
    @Override
    public boolean isEnabled() {
        return enabled;
    }

    /**
     * 静态工厂方法：从User实体构建CustomUserDetails
     *
     * 教学点：
     * - 从User实体转换为UserDetails
     * - 收集用户的所有权限
     */
    public static CustomUserDetails create(cn.edu.swu.rbac.model.User user) {
        // 收集所有权限（通过角色间接获取）
        Set<Permission> allPermissions = new HashSet<>();
        if (user.getRoles() != null) {
            user.getRoles().forEach(role -> {
                if (role.getPermissions() != null) {
                    allPermissions.addAll(role.getPermissions());
                }
            });
        }

        return new CustomUserDetails(
                user.getId(),
                user.getUsername(),
                user.getPassword(),
                user.getEmail(),
                user.isEnabled(),
                user.getRoles(),
                allPermissions
        );
    }
}
