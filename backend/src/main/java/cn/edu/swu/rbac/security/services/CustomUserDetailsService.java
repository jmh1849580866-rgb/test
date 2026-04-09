package cn.edu.swu.rbac.security.services;

import cn.edu.swu.rbac.mapper.PermissionMapper;
import cn.edu.swu.rbac.mapper.UserMapper;
import cn.edu.swu.rbac.model.Permission;
import cn.edu.swu.rbac.model.Role;
import cn.edu.swu.rbac.model.User;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * 自定义UserDetailsService实现
 * 从数据库加载用户详情（包括角色和权限）
 *
 * 教学点：
 * 1. UserDetailsService接口 - Spring Security的核心接口
 * 2. 从数据库加载用户 - 使用MyBatis Mapper
 * 3. 加载用户的角色和权限 - 完整的用户信息
 * 4. 异常处理 - 用户不存在时抛出UsernameNotFoundException
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final UserMapper userMapper;
    private final PermissionMapper permissionMapper;

    /**
     * 根据用户名加载用户详情
     *
     * 教学点：
     * 1. 从数据库查询用户（包含角色信息）
     * 2. 如果用户不存在，抛出异常
     * 3. 加载用户的所有权限（通过角色）
     * 4. 构建CustomUserDetails对象
     *
     * @param username 用户名
     * @return UserDetails对象
     * @throws UsernameNotFoundException 如果用户不存在
     */
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        log.debug("Loading user details for username: {}", username);

        // 1. 从数据库查询用户（包含角色信息）
        User user = userMapper.selectByUsernameWithRoles(username);

        // 2. 检查用户是否存在
        if (user == null) {
            log.error("User not found: {}", username);
            throw new UsernameNotFoundException("User not found: " + username);
        }

        // 3. 加载用户的所有权限（通过角色）
        Set<Permission> permissions = new HashSet<>();
        if (user.getRoles() != null && !user.getRoles().isEmpty()) {
            // 从数据库直接加载用户的所有权限
            permissions.addAll(permissionMapper.selectByUser(user.getId()));

            // 为角色设置权限（确保数据一致性）
            for (Role role : user.getRoles()) {
                if (role.getPermissions() == null) {
                    role.setPermissions(new HashSet<>());
                }
                // 筛选出属于此角色的权限
                List<Permission> rolePermissions = permissionMapper.selectByRole(role.getId());
                role.getPermissions().addAll(rolePermissions);
            }
        }

        // 4. 构建UserDetails对象
        return CustomUserDetails.builder()
                .id(user.getId())
                .username(user.getUsername())
                .password(user.getPassword())
                .email(user.getEmail())
                .enabled(user.isEnabled())
                .roles(user.getRoles())
                .permissions(permissions)
                .build();
    }
}
