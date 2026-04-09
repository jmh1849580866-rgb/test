package cn.edu.swu.rbac.exception;

/**
 * 权限不足异常
 * 当用户没有执行操作的权限时抛出
 */
public class PermissionDeniedException extends RuntimeException {

    public PermissionDeniedException(String message) {
        super(message);
    }

    public PermissionDeniedException(String permission, String username) {
        super(String.format("用户 %s 没有权限: %s", username, permission));
    }
}
