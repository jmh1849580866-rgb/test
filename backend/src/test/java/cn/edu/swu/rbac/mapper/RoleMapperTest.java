package cn.edu.swu.rbac.mapper;

import cn.edu.swu.rbac.model.Role;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Role Mapper 单元测试
 * 教学点：
 * 1. @SpringBootTest: 启动完整Spring上下文进行集成测试
 * 2. @Transactional: 测试后回滚，避免污染数据库
 * 3. 测试覆盖：CRUD基本操作 + 关联查询
 */
@SpringBootTest
@Transactional
class RoleMapperTest {

    @Autowired
    private RoleMapper roleMapper;

    @Test
    void testInsert() {
        Role role = Role.builder()
                .name("TEST_ROLE")
                .description("测试角色")
                .build();
        int result = roleMapper.insert(role);
        assertEquals(1, result, "插入应该返回1");
        assertNotNull(role.getId(), "自增ID应该被赋值");
        assertTrue(role.getId() > 0, "ID应该大于0");
    }

    @Test
    void testSelectById() {
        Role role = roleMapper.selectById(1L);
        assertNotNull(role, "ID=1的角色应该存在");
        assertNotNull(role.getName(), "角色名不能为null");
    }

    @Test
    void testSelectByName() {
        Role role = roleMapper.selectByName("ROLE_ADMIN");
        assertNotNull(role, "ROLE_ADMIN应该存在");
        assertEquals("ROLE_ADMIN", role.getName(), "角色名应该匹配");
    }

    @Test
    void testSelectAll() {
        List<Role> roles = roleMapper.selectAll();
        assertNotNull(roles, "角色列表不能为null");
        assertTrue(roles.size() >= 3, "至少应该有3个角色（ADMIN, USER, GUEST）");
    }

    @Test
    void testUpdateById() {
        // 先插入一个角色
        Role role = Role.builder()
                .name("UPDATE_TEST")
                .description("原始描述")
                .build();
        roleMapper.insert(role);

        // 更新角色
        role.setDescription("更新后的描述");
        int result = roleMapper.updateById(role);
        assertEquals(1, result, "更新应该返回1");

        // 验证更新结果
        Role updated = roleMapper.selectById(role.getId());
        assertEquals("更新后的描述", updated.getDescription(), "描述应该被更新");
    }

    @Test
    void testDeleteById() {
        // 先插入一个角色
        Role role = Role.builder()
                .name("DELETE_TEST")
                .description("待删除角色")
                .build();
        roleMapper.insert(role);

        // 删除角色
        Long roleId = role.getId();
        int result = roleMapper.deleteById(roleId);
        assertEquals(1, result, "删除应该返回1");

        // 验证删除结果
        Role deleted = roleMapper.selectById(roleId);
        assertNull(deleted, "删除后角色应该不存在");
    }

    @Test
    void testSelectByUser() {
        // 根据data.sql，admin用户应该有ROLE_ADMIN角色
        List<Role> roles = roleMapper.selectByUser(1L);
        assertNotNull(roles, "角色列表不能为null");
        assertFalse(roles.isEmpty(), "admin用户应该有角色");

        // 验证角色名
        boolean hasAdminRole = roles.stream()
                .anyMatch(role -> "ROLE_ADMIN".equals(role.getName()));
        assertTrue(hasAdminRole, "admin用户应该有ROLE_ADMIN角色");
    }

    @Test
    void testSelectWithPermissions() {
        // ROLE_ADMIN应该有所有权限
        Role role = roleMapper.selectWithPermissions(1L);
        assertNotNull(role, "角色应该存在");
        assertNotNull(role.getPermissions(), "权限集合不能为null");
        assertFalse(role.getPermissions().isEmpty(), "ROLE_ADMIN应该有权限");

        // 验证权限数量（根据data.sql，应该有14个权限）
        assertTrue(role.getPermissions().size() >= 13,
                "ROLE_ADMIN应该有至少13个权限");
    }
}
