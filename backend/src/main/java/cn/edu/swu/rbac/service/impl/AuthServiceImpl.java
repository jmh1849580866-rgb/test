package cn.edu.swu.rbac.service.impl;

import cn.edu.swu.rbac.dto.request.UserLoginRequest;
import cn.edu.swu.rbac.dto.request.UserRegisterRequest;
import cn.edu.swu.rbac.mapper.PermissionMapper;
import cn.edu.swu.rbac.mapper.RoleMapper;
import cn.edu.swu.rbac.mapper.UserMapper;
import cn.edu.swu.rbac.mapper.UserRoleMapper;
import cn.edu.swu.rbac.model.Role;
import cn.edu.swu.rbac.model.User;
import cn.edu.swu.rbac.security.jwt.JwtTokenProvider;
import cn.edu.swu.rbac.security.services.CustomUserDetails;
import cn.edu.swu.rbac.service.AuthService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.Set;

/**
 * 认证服务实现
 * 处理用户注册、登录、token刷新等操作
 *
 * 教学点：
 * 1. 业务逻辑层的实现
 * 2. 认证流程的实现
 * 3. 事务管理：@Transactional
 * 4. 密码加密：BCrypt
 * 5. JWT token生成
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final AuthenticationManager authenticationManager;
    private final UserMapper userMapper;
    private final RoleMapper roleMapper;
    private final UserRoleMapper userRoleMapper;
    private final PermissionMapper permissionMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;

    /**
     * 用户登录
     *
     * 教学点：
     * 1. 使用AuthenticationManager进行认证
     * 2. 认证成功后生成JWT token
     * 3. 认证失败会抛出异常
     *
     * @param loginRequest 登录请求
     * @return JWT token
     */
    @Override
    public String login(UserLoginRequest loginRequest) {
        log.info("User login attempt: {}", loginRequest.getUsername());

        // 1. 创建认证token（包含用户名和密码）
        Authentication authenticationToken = new UsernamePasswordAuthenticationToken(
                loginRequest.getUsername(),
                loginRequest.getPassword()
        );

        // 2. 使用AuthenticationManager进行认证
        // - 验证用户名是否存在
        // - 验证密码是否正确
        // - 加载用户的权限信息
        // - 认证失败会抛出BadCredentialsException
        Authentication authentication = authenticationManager.authenticate(authenticationToken);

        // 3. 将认证信息设置到SecurityContext
        // 这样后续的代码就可以访问当前用户的认证信息
        SecurityContextHolder.getContext().setAuthentication(authentication);

        // 4. 生成JWT token
        String token = jwtTokenProvider.generateToken(authentication);

        log.info("User logged in successfully: {}", loginRequest.getUsername());
        return token;
    }

    /**
     * 用户注册
     *
     * 教学点：
     * 1. 验证用户名和邮箱是否已存在
     * 2. 密码加密（BCrypt）
     * 3. 分配默认角色（ROLE_USER）
     * 4. 事务管理：@Transactional确保数据一致性
     *
     * @param registerRequest 注册请求
     * @return 新用户的ID
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long register(UserRegisterRequest registerRequest) {
        log.info("User registration attempt: {}", registerRequest.getUsername());

        // 1. 验证密码和确认密码是否匹配
        if (!registerRequest.getPassword().equals(registerRequest.getConfirmPassword())) {
            throw new IllegalArgumentException("密码和确认密码不匹配");
        }

        // 2. 检查用户名是否已存在
        User existingUser = userMapper.selectByUsername(registerRequest.getUsername());
        if (existingUser != null) {
            throw new IllegalArgumentException("用户名已存在");
        }

        // 3. 检查邮箱是否已存在
        existingUser = userMapper.selectByEmail(registerRequest.getEmail());
        if (existingUser != null) {
            throw new IllegalArgumentException("邮箱已被使用");
        }

        // 4. 创建新用户
        User user = User.builder()
                .username(registerRequest.getUsername())
                // 使用BCrypt加密密码
                .password(passwordEncoder.encode(registerRequest.getPassword()))
                .email(registerRequest.getEmail())
                .enabled(true)  // 新用户默认启用
                .roles(new HashSet<>())
                .build();

        // 5. 保存用户到数据库
        userMapper.insert(user);
        log.info("User created with ID: {}", user.getId());

        // 6. 为新用户分配默认角色（ROLE_USER）
        Role defaultRole = roleMapper.selectByName("ROLE_USER");
        if (defaultRole == null) {
            throw new IllegalStateException("默认角色 ROLE_USER 不存在");
        }

        // 7. 保存用户-角色关联
        userRoleMapper.insert(user.getId(), defaultRole.getId());
        log.info("Default role ROLE_USER assigned to user: {}", user.getUsername());

        return user.getId();
    }

    /**
     * 刷新JWT token
     *
     * 教学点：
     * 1. 验证旧token是否有效
     * 2. 从旧token中提取用户信息
     * 3. 生成新token
     *
     * @param oldToken 旧的JWT token
     * @return 新的JWT token
     */
    @Override
    public String refreshToken(String oldToken) {
        log.info("Token refresh attempt");

        // 1. 验证旧token
        if (!jwtTokenProvider.validateToken(oldToken)) {
            throw new IllegalArgumentException("无效的token");
        }

        // 2. 从旧token中获取认证信息
        Authentication authentication = jwtTokenProvider.getAuthentication(oldToken);

        // 3. 生成新token
        String newToken = jwtTokenProvider.generateToken(authentication);

        log.info("Token refreshed successfully for user: {}", authentication.getName());
        return newToken;
    }

    /**
     * 获取当前登录用户的信息
     *
     * 教学点：
     * 1. 从SecurityContext获取当前认证信息
     * 2. 从数据库加载完整的用户信息
     * 3. 加载用户的权限信息
     *
     * @return 当前用户信息
     */
    @Override
    public Object getCurrentUser() {
        // 1. 从SecurityContext获取认证信息
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated()) {
            throw new IllegalStateException("用户未登录");
        }

        // 2. 获取用户名
        String username = authentication.getName();

        // 3. 从数据库加载用户信息（包含角色）
        User user = userMapper.selectByUsernameWithRoles(username);

        if (user == null) {
            throw new IllegalStateException("用户不存在: " + username);
        }

        // 4. 加载用户的权限
        Set<cn.edu.swu.rbac.model.Permission> permissions = new HashSet<>(
                permissionMapper.selectByUser(user.getId())
        );

        // 5. 为角色设置权限
        for (Role role : user.getRoles()) {
            Set<cn.edu.swu.rbac.model.Permission> rolePermissions = new HashSet<>(
                    permissionMapper.selectByRole(role.getId())
            );
            role.setPermissions(rolePermissions);
        }

        // 6. 构建返回对象（不包含密码）
        return CustomUserDetails.builder()
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .enabled(user.isEnabled())
                .roles(user.getRoles())
                .permissions(permissions)
                .build();
    }
}
