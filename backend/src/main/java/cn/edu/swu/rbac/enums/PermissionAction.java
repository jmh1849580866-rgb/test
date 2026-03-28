package cn.edu.swu.rbac.enums;


public enum PermissionAction {
    /**
     * 创建资源
     */
    CREATE("create"),

    /**
     * 读取/查看资源
     */
    READ("read"),

    /**
     * 更新资源
     */
    UPDATE("update"),

    /**
     * 删除资源
     */
    DELETE("delete"),

    /**
     * 系统配置
     */
    CONFIG("config");

    private final String value;

    PermissionAction(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }
}