package cn.edu.swu.rbac.enums;

public enum ResourceType {
    /**
     * 用户资源
     */
    USER("user"),

    /**
     * 角色资源
     */
    ROLE("role"),

    /**
     * 权限资源
     */
    PERMISSION("permission"),

    /**
     * 系统资源
     */
    SYSTEM("system");

    private final String value;

    ResourceType(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }
}