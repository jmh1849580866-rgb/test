package cn.edu.swu.rbac.mapper;

import cn.edu.swu.rbac.model.User;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

/**
 * User Mapper 动态SQL测试
 * 教学点：
 * 1. 测试动态条件查询（<if>标签）
 * 2. 测试分页查询（LIMIT + OFFSET）
 * 3. 测试批量查询（<foreach>标签）
 * 4. 验证SQL注入防护
 */
@SpringBootTest
@Transactional
class UserMapperDynamicTest {

    @Autowired
    private UserMapper userMapper;

    @Test
    void testSelectByCondition_OnlyUsername() {
        // 测试1：只传用户名
        Map<String, Object> params = new HashMap<>();
        params.put("username", "admin");

        List<User> users = userMapper.selectByCondition(params);
        assertNotNull(users, "用户列表不能为null");
        assertFalse(users.isEmpty(), "应该能找到admin用户");
        assertTrue(users.stream().allMatch(u -> u.getUsername().contains("admin")),
                "所有结果应该包含admin");
    }

    @Test
    void testSelectByCondition_UsernameAndEnabled() {
        // 测试2：传用户名和状态
        Map<String, Object> params = new HashMap<>();
        params.put("username", "admin");
        params.put("enabled", true);

        List<User> users = userMapper.selectByCondition(params);
        assertNotNull(users, "用户列表不能为null");
        assertFalse(users.isEmpty(), "应该能找到启用的admin用户");
        assertTrue(users.stream().allMatch(u ->
                        u.getUsername().contains("admin") && u.isEnabled()),
                "所有结果应该包含admin且启用");
    }

    @Test
    void testSelectByCondition_NoConditions() {
        // 测试3：不传条件，查询所有
        Map<String, Object> params = new HashMap<>();

        List<User> users = userMapper.selectByCondition(params);
        assertNotNull(users, "用户列表不能为null");
        assertTrue(users.size() >= 4, "至少应该有4个用户（admin, user, guest, disabled）");
    }

    @Test
    void testSelectByCondition_WithEmail() {
        // 测试4：按邮箱模糊查询
        Map<String, Object> params = new HashMap<>();
        params.put("email", "@swu.edu.cn");

        List<User> users = userMapper.selectByCondition(params);
        assertNotNull(users, "用户列表不能为null");
        assertTrue(users.size() >= 4, "至少应该有4个swu邮箱用户");
        assertTrue(users.stream().allMatch(u -> u.getEmail().contains("@swu.edu.cn")),
                "所有用户邮箱应该包含@swu.edu.cn");
    }

    @Test
    void testSelectByPage_BasicPagination() {
        // 测试基本分页
        Map<String, Object> params = new HashMap<>();
        params.put("offset", 0);
        params.put("pageSize", 2);
        params.put("orderBy", "created_at");
        params.put("orderDirection", "DESC");

        List<User> users = userMapper.selectByPage(params);
        assertNotNull(users, "用户列表不能为null");
        assertTrue(users.size() <= 2, "分页数量不能超过2");

        int total = userMapper.countUsers(params);
        assertTrue(total >= 4, "总用户数应该至少4个");
    }

    @Test
    void testSelectByPage_WithCondition() {
        // 测试带条件的分页
        Map<String, Object> params = new HashMap<>();
        params.put("offset", 0);
        params.put("pageSize", 10);
        params.put("username", "admin");
        params.put("orderBy", "username");
        params.put("orderDirection", "ASC");

        List<User> users = userMapper.selectByPage(params);
        assertNotNull(users, "用户列表不能为null");
        assertTrue(users.size() <= 10, "分页数量不能超过10");
        assertTrue(users.stream().allMatch(u -> u.getUsername().contains("admin")),
                "所有结果应该包含admin");

        // 验证排序
        for (int i = 0; i < users.size() - 1; i++) {
            assertTrue(users.get(i).getUsername().compareTo(users.get(i + 1).getUsername()) <= 0,
                    "应该按username升序排列");
        }
    }

    @Test
    void testSelectByPage_Offsets() {
        // 测试不同的offset
        Map<String, Object> params1 = new HashMap<>();
        params1.put("offset", 0);
        params1.put("pageSize", 2);

        Map<String, Object> params2 = new HashMap<>();
        params2.put("offset", 2);
        params2.put("pageSize", 2);

        List<User> page1 = userMapper.selectByPage(params1);
        List<User> page2 = userMapper.selectByPage(params2);

        assertNotNull(page1, "第1页不能为null");
        assertNotNull(page2, "第2页不能为null");

        // 验证没有重复用户
        Set<Long> ids1 = new HashSet<>();
        page1.forEach(u -> ids1.add(u.getId()));

        Set<Long> ids2 = new HashSet<>();
        page2.forEach(u -> ids2.add(u.getId()));

        ids1.retainAll(ids2); // 求交集
        assertTrue(ids1.isEmpty(), "两页不应该有重复用户");
    }

    @Test
    void testCountUsers() {
        // 测试统计总数
        Map<String, Object> params = new HashMap<>();

        int total = userMapper.countUsers(params);
        assertTrue(total >= 4, "总用户数应该至少4个");

        // 带条件的统计
        Map<String, Object> paramsWithCondition = new HashMap<>();
        paramsWithCondition.put("enabled", true);

        int enabledCount = userMapper.countUsers(paramsWithCondition);
        assertTrue(enabledCount >= 3, "启用用户数应该至少3个");
        assertTrue(enabledCount <= total, "启用用户数应该小于等于总数");
    }

    @Test
    void testSelectByIds() {
        // 测试批量查询
        List<Long> ids = Arrays.asList(1L, 2L, 3L);
        List<User> users = userMapper.selectByIds(ids);

        assertNotNull(users, "用户列表不能为null");
        assertEquals(3, users.size(), "应该返回3个用户");

        // 验证ID正确
        Set<Long> returnedIds = new HashSet<>();
        users.forEach(u -> returnedIds.add(u.getId()));

        assertTrue(returnedIds.contains(1L), "应该包含ID=1的用户");
        assertTrue(returnedIds.contains(2L), "应该包含ID=2的用户");
        assertTrue(returnedIds.contains(3L), "应该包含ID=3的用户");
    }

    @Test
    void testSelectByIds_EmptyList() {
        // 测试空列表
        List<User> users = userMapper.selectByIds(Collections.emptyList());
        assertNotNull(users, "用户列表不能为null");
        assertTrue(users.isEmpty(), "应该返回空列表");
    }

    @Test
    void testSelectByIds_SingleId() {
        // 测试单个ID
        List<Long> ids = Collections.singletonList(1L);
        List<User> users = userMapper.selectByIds(ids);

        assertNotNull(users, "用户列表不能为null");
        assertEquals(1, users.size(), "应该返回1个用户");
        assertEquals(1L, users.get(0).getId(), "用户ID应该是1");
    }

    @Test
    void testSQLInjectionPrevention() {
        // 测试SQL注入防护
        // 使用预编译参数（#{}），恶意输入会被当作字符串处理
        String maliciousInput = "admin' OR '1'='1";

        Map<String, Object> params = new HashMap<>();
        params.put("username", maliciousInput);

        List<User> users = userMapper.selectByCondition(params);

        // 应该返回空结果，而不是所有用户
        assertTrue(users.isEmpty() || users.stream()
                        .allMatch(u -> u.getUsername().contains("'")),
                "应该防止SQL注入，返回空结果或字面匹配");
    }

    @Test
    void testDynamicOrderBy() {
        // 测试不同的排序方式
        Map<String, Object> params = new HashMap<>();
        params.put("offset", 0);
        params.put("pageSize", 10);

        // 按username升序
        params.put("orderBy", "username");
        params.put("orderDirection", "ASC");
        List<User> ascUsers = userMapper.selectByPage(params);

        // 按username降序
        params.put("orderBy", "username");
        params.put("orderDirection", "DESC");
        List<User> descUsers = userMapper.selectByPage(params);

        assertNotNull(ascUsers, "升序列表不能为null");
        assertNotNull(descUsers, "降序列表不能为null");

        // 验证排序方向相反
        if (ascUsers.size() > 1 && descUsers.size() > 1) {
            String firstAsc = ascUsers.get(0).getUsername();
            String firstDesc = descUsers.get(0).getUsername();
            assertNotEquals(firstAsc, firstDesc, "升序和降序的第一个元素应该不同");
        }
    }
}
