package cn.edu.swu.rbac.mapper;


import cn.edu.swu.rbac.model.Permission;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Permission Mapper 单元测试
 * 教学点：
 * 1. 测试多表关联查询
 * 2. 验证权限层级关系（用户→角色→权限）
 * 3. 测试权限的resource:action结构
 */
@SpringBootTest
@Transactional
class PermissionMapperTest {

    @Autowired
    private PermissionMapper permissionMapper;

    @Test
    void testInsert() {
        Permission permission = Permission.builder()
                .name("test:action")
                .resource("test")
                .action("action")
                .description("测试权限")
                .build();
        int result = permissionMapper.insert(permission);
        assertEquals(1, result, "插入应该返回1");
        assertNotNull(permission.getId(), "自增ID应该被赋值");
    }

    @Test
    void testSelectById() {
        Permission permission = permissionMapper.selectById(1L);
        assertNotNull(permission, "ID=1的权限应该存在");
        assertNotNull(permission.getResource(), "resource不能为null");
        assertNotNull(permission.getAction(), "action不能为null");
    }

    @Test
    void testSelectAll() {
        List<Permission> permissions = permissionMapper.selectAll();
        assertNotNull(permissions, "权限列表不能为null");
        assertTrue(permissions.size() >= 13, "至少应该有13个权限");

        // 验证排序：应该按resource和action排序
        for (int i = 0; i < permissions.size() - 1; i++) {
            Permission current = permissions.get(i);
            Permission next = permissions.get(i + 1);
            int compare = current.getResource().compareTo(next.getResource());
            if (compare == 0) {
                // 如果resource相同，比较action
                assertTrue(current.getAction().compareTo(next.getAction()) <= 0,
                        "应该按action升序排列");
            }
        }
    }

    @Test
    void testSelectByUser() {
        // 测试：查询用户ID=1（admin）的所有权限
        // admin拥有ROLE_ADMIN角色，应该有所有权限
        List<Permission> permissions = permissionMapper.selectByUser(1L);
        assertNotNull(permissions, "权限列表不能为null");
        assertTrue(permissions.size() >= 13, "管理员应该有至少13个权限");

        // 验证权限格式：resource:action
        permissions.forEach(permission -> {
            assertNotNull(permission.getName(), "权限名不能为null");
            assertNotNull(permission.getResource(), "resource不能为null");
            assertNotNull(permission.getAction(), "action不能为null");
        });
    }

    @Test
    void testSelectByRole() {
        // 测试：查询角色ID=1（ROLE_ADMIN）的所有权限
        List<Permission> permissions = permissionMapper.selectByRole(1L);
        assertNotNull(permissions, "权限列表不能为null");
        assertTrue(permissions.size() >= 13, "ROLE_ADMIN应该有至少13个权限");

        // 验证权限覆盖范围
        boolean hasUserCreate = permissions.stream()
                .anyMatch(p -> "user:create".equals(p.getName()));
        assertTrue(hasUserCreate, "应该有user:create权限");

        boolean hasSystemConfig = permissions.stream()
                .anyMatch(p -> "system:config".equals(p.getName()));
        assertTrue(hasSystemConfig, "应该有system:config权限");
    }

    @Test
    void testPermissionNamingConvention() {
        // 验证权限命名符合 resource:action 格式
        List<Permission> permissions = permissionMapper.selectAll();

        permissions.forEach(permission -> {
            String name = permission.getName();
            assertTrue(name.contains(":"), "权限名应该包含冒号分隔符");

            String[] parts = name.split(":");
            assertEquals(2, parts.length, "权限名应该格式为 resource:action");

            String expectedName = permission.getResource() + ":" + permission.getAction();
            assertEquals(expectedName, name,
                    "权限名应该等于resource:action的组合");
        });
    }

    @Test
    void testSelectByNormalUser() {
        // 测试：查询普通用户（user）的权限
        // 根据data.sql，普通用户只有read权限
        List<Permission> permissions = permissionMapper.selectByUser(2L);
        assertNotNull(permissions, "权限列表不能为null");

        // 验证只有read权限
        permissions.forEach(permission -> {
            assertEquals("read", permission.getAction(),
                    "普通用户应该只有read权限，实际: " + permission.getAction());
        });
    }
}
