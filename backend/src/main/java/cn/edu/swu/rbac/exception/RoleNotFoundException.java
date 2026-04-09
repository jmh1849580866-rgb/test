package cn.edu.swu.rbac.exception;

/**
 * 角色未找到异常
 * 当查询的角色不存在时抛出
 */
public class RoleNotFoundException extends RuntimeException {

    public RoleNotFoundException(String message) {
        super(message);
    }

    public RoleNotFoundException(Long roleId) {
        super("角色未找到: " + roleId);
    }
}
