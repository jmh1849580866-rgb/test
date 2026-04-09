package cn.edu.swu.rbac.service;

import cn.edu.swu.rbac.dto.request.UserLoginRequest;
import cn.edu.swu.rbac.dto.request.UserRegisterRequest;

/**
 * 认证服务接口
 * 处理用户注册、登录、token刷新等认证相关操作
 *
 * 教学点：
 * 1. 服务层接口定义
 * 2. 业务逻辑抽象
 * 3. DTO模式：使用请求DTO接收数据
 */
public interface AuthService {

    /**
     * 用户登录
     * 验证用户名和密码，返回JWT token
     *
     * 教学点：
     * - 认证流程：验证凭证 -> 生成token
     * - 使用AuthenticationManager进行认证
     * - 成功后生成JWT返回
     *
     * @param loginRequest 登录请求（用户名、密码）
     * @return JWT token
     */
    String login(UserLoginRequest loginRequest);

    /**
     * 用户注册
     * 创建新用户账户
     *
     * 教学点：
     * - 验证用户名和邮箱是否已存在
     * - 密码加密（BCrypt）
     * - 分配默认角色
     * - 事务管理
     *
     * @param registerRequest 注册请求（用户名、密码、邮箱）
     * @return 注册成功的用户ID
     */
    Long register(UserRegisterRequest registerRequest);

    /**
     * 刷新JWT token
     * 使用有效的token获取新的token
     *
     * 教学点：
     * - 验证旧token
     * - 生成新token
     * - 延长会话时间
     *
     * @param oldToken 旧的JWT token
     * @return 新的JWT token
     */
    String refreshToken(String oldToken);

    /**
     * 获取当前登录用户的信息
     *
     * 教学点：
     * - 从SecurityContext获取认证信息
     * - 加载用户详细信息
     *
     * @return 当前用户信息
     */
    Object getCurrentUser();
}
