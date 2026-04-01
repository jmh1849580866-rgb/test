package cn.edu.swu.rbac.mapper;

import cn.edu.swu.rbac.model.Role;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * UserRole Mapper 单元测试
 * 教学点：
 * 1. 测试关联表的基本操作
 * 2. 测试批量插入性能
 * 3. 测试级联删除
 */
@SpringBootTest
@Transactional
class UserRoleMapperTest {

    @Autowired
    private UserRoleMapper userRoleMapper;

    @Autowired
    private RoleMapper roleMapper;

    @Test
    void testInsert() {
        // 插入用户-角色关联（使用存在的用户ID=1）
        // 注意：由于data.sql中已经给user_id=1分配了role_id=1，所以这里会违反唯一约束
        // 我们应该使用DELETE先删除，或者测试其他用户
        int result = userRoleMapper.insert(2L, 1L);
        assertEquals(1, result, "插入应该返回1");
    }

    @Test
    void testBatchInsert() {
        // 批量插入（使用存在的用户ID=2）
        // 先删除已有的关联
        userRoleMapper.deleteByUserId(2L);

        Long userId = 2L;
        List<Long> roleIds = Arrays.asList(1L, 2L, 3L);

        int result = userRoleMapper.batchInsert(userId, roleIds);
        assertEquals(3, result, "批量插入应该返回3");

        // 验证：通过RoleMapper查询用户角色
        List<Role> roles = roleMapper.selectByUser(userId);
        assertEquals(3, roles.size(), "用户应该有3个角色");
    }

    @Test
    void testBatchInsert_EmptyList() {
        // 测试空列表会报SQL语法错误，这是正常的
        // VALUES后面不能没有值
        assertThrows(Exception.class, () -> {
            userRoleMapper.batchInsert(1L, Arrays.asList());
        }, "空列表应该抛出SQL异常");
    }

    @Test
    void testBatchInsert_SingleRole() {
        // 测试单个角色
        int result = userRoleMapper.batchInsert(2L, Arrays.asList(3L));
        assertEquals(1, result, "单个角色应该返回1");
    }

    @Test
    void testDeleteByUserId() {
        // 先给用户3添加多个角色
        userRoleMapper.deleteByUserId(3L); // 先清理
        userRoleMapper.insert(3L, 1L);
        userRoleMapper.insert(3L, 2L);

        // 删除用户的所有角色
        int result = userRoleMapper.deleteByUserId(3L);
        assertEquals(2, result, "应该删除2条记录");

        // 验证：查询用户角色应该为空
        List<Role> roles = roleMapper.selectByUser(3L);
        assertTrue(roles.isEmpty(), "删除后用户不应该有角色");
    }

    @Test
    void testDeleteByRoleId() {
        // 先给用户3添加多个角色
        userRoleMapper.deleteByUserId(3L); // 先清理
        userRoleMapper.insert(3L, 1L);
        userRoleMapper.insert(3L, 2L);
        userRoleMapper.insert(3L, 3L);

        // 删除角色ID=2的所有用户关联
        int result = userRoleMapper.deleteByRoleId(2L);

        // 验证：至少应该删除一条记录
        assertTrue(result >= 1, "应该至少删除1条记录");
    }

    @Test
    void testDeleteByUserAndRole() {
        // 先给用户3添加多个角色
        userRoleMapper.deleteByUserId(3L); // 先清理
        userRoleMapper.insert(3L, 1L);
        userRoleMapper.insert(3L, 2L);

        // 删除特定的用户-角色关联
        int result = userRoleMapper.deleteByUserAndRole(3L, 1L);
        assertEquals(1, result, "应该删除1条记录");

        // 验证：用户应该还有角色2
        List<Role> roles = roleMapper.selectByUser(3L);
        assertEquals(1, roles.size(), "用户应该还有1个角色");
        assertEquals(2L, roles.get(0).getId(), "剩余角色ID应该是2");
    }

    @Test
    void testBatchInsertPerformance() {
        // 性能测试：批量插入 vs 单条插入
        userRoleMapper.deleteByUserId(1L); // 先清理
        userRoleMapper.deleteByUserId(2L); // 先清理

        Long userId1 = 1L;
        Long userId2 = 2L;

        List<Long> roleIds = Arrays.asList(1L, 2L, 3L);

        // 批量插入
        long batchStart = System.nanoTime();
        userRoleMapper.batchInsert(userId1, roleIds);
        long batchTime = System.nanoTime() - batchStart;

        // 单条插入
        long singleStart = System.nanoTime();
        for (Long roleId : roleIds) {
            userRoleMapper.insert(userId2, roleId);
        }
        long singleTime = System.nanoTime() - singleStart;

        // 批量插入通常更快（虽然在这个小测试中差异可能不明显）
        System.out.println("批量插入耗时: " + batchTime / 1_000_000 + "ms");
        System.out.println("单条插入耗时: " + singleTime / 1_000_000 + "ms");

        // 验证结果相同
        List<Role> roles1 = roleMapper.selectByUser(userId1);
        List<Role> roles2 = roleMapper.selectByUser(userId2);
        assertEquals(roles1.size(), roles2.size(), "两种方式结果数量应该相同");
    }

    @Test
    void testDuplicateInsert() {
        // 测试重复插入
        userRoleMapper.deleteByUserId(1L); // 先清理
        Long userId = 1L;
        Long roleId = 3L;

        // 第一次插入
        userRoleMapper.insert(userId, roleId);

        // 第二次插入相同记录（应该违反唯一约束）
        assertThrows(Exception.class, () -> {
            userRoleMapper.insert(userId, roleId);
        }, "重复插入应该抛出异常");
    }
}
