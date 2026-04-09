package cn.edu.swu.rbac.exception;

/**
 * 用户未找到异常
 * 当查询的用户不存在时抛出
 */
public class UserNotFoundException extends RuntimeException {

    public UserNotFoundException(String message) {
        super(message);
    }

    public UserNotFoundException(Long userId) {
        super("用户未找到: " + userId);
    }

    public UserNotFoundException(String fieldName, Object fieldValue) {
        super(String.format("用户未找到: %s = %s", fieldName, fieldValue));
    }
}
