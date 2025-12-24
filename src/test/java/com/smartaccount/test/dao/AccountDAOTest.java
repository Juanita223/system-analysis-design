package com.smartaccount.test.dao;

import com.smartaccount.dao.AccountDAO;
import com.smartaccount.dao.impl.AccountDAOImpl;
import com.smartaccount.model.Account;
import com.smartaccount.util.DatabaseUtil;
import org.junit.jupiter.api.*;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * AccountDAO测试类
 * 测试账户数据访问层的各项功能
 */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class AccountDAOTest {

    private AccountDAO accountDAO;
    private Connection connection;

    @BeforeAll
    void setUpAll() throws SQLException {
        // 初始化数据库连接
        connection = DatabaseUtil.getConnection();
        accountDAO = new AccountDAOImpl();
    }

    @BeforeEach
    void setUp() throws SQLException {
        // 清理测试数据
        connection.createStatement().executeUpdate("DELETE FROM accounts WHERE id LIKE 'TEST%'");
    }

    @AfterEach
    void tearDown() throws SQLException {
        // 清理测试数据
        connection.createStatement().executeUpdate("DELETE FROM accounts WHERE id LIKE 'TEST%'");
    }

    @AfterAll
    void tearDownAll() throws SQLException {
        if (connection != null && !connection.isClosed()) {
            connection.close();
        }
    }

    @Test
    @Order(1)
    void testInsertAccount() throws SQLException {
        // 准备测试数据
        Account account = new Account();
        account.setId("TEST001");
        account.setName("测试现金科目");
        account.setType("ASSET");
        account.setParentId(null);
        account.setBalance(10000.0f);
        account.setCreatedAt(new Date());
        account.setUpdatedAt(new Date());

        // 执行插入
        int result = accountDAO.add(account);

        // 验证结果
        assertEquals(1, result, "插入应该返回1");

        // 验证数据是否插入成功
        Account inserted = accountDAO.getById("TEST001");
        assertNotNull(inserted, "插入的账户应该能被查询到");
        assertEquals("TEST001", inserted.getId());
        assertEquals("测试现金科目", inserted.getName());
        assertEquals("ASSET", inserted.getType());
        assertEquals(10000.0f, inserted.getBalance(), 0.001);
    }

    @Test
    @Order(2)
    void testInsertDuplicateAccount() throws SQLException {
        // 先插入一个账户
        Account account = new Account();
        account.setId("TEST002");
        account.setName("测试银行科目");
        account.setType("ASSET");
        account.setParentId(null);
        account.setBalance(20000.0f);
        account.setCreatedAt(new Date());
        account.setUpdatedAt(new Date());

        accountDAO.add(account);

        // 尝试插入重复ID的账户
        Account duplicate = new Account();
        duplicate.setId("TEST002");  // 重复ID
        duplicate.setName("重复科目");
        duplicate.setType("LIABILITY");
        duplicate.setParentId(null);
        duplicate.setBalance(0.0f);
        duplicate.setCreatedAt(new Date());
        duplicate.setUpdatedAt(new Date());

        // 验证插入失败
        assertThrows(SQLException.class, () -> {
            accountDAO.add(duplicate);
        }, "插入重复ID应该抛出SQLException");
    }

    @Test
    @Order(3)
    void testUpdateAccount() throws SQLException {
        // 先插入一个账户
        Account account = new Account();
        account.setId("TEST003");
        account.setName("原始科目名称");
        account.setType("ASSET");
        account.setParentId(null);
        account.setBalance(5000.0f);
        account.setCreatedAt(new Date());
        account.setUpdatedAt(new Date());

        accountDAO.add(account);

        // 修改账户信息
        account.setName("修改后的科目名称");
        account.setBalance(15000.0f);
        account.setUpdatedAt(new Date());

        // 执行更新
        int result = accountDAO.update(account);

        // 验证结果
        assertEquals(1, result, "更新应该返回1");

        // 验证数据是否更新成功
        Account updated = accountDAO.getById("TEST003");
        assertNotNull(updated, "更新的账户应该能被查询到");
        assertEquals("修改后的科目名称", updated.getName());
        assertEquals(15000.0f, updated.getBalance(), 0.001);
    }

    @Test
    @Order(4)
    void testDeleteAccount() throws SQLException {
        // 先插入一个账户
        Account account = new Account();
        account.setId("TEST004");
        account.setName("待删除科目");
        account.setType("ASSET");
        account.setParentId(null);
        account.setBalance(0.0f);
        account.setCreatedAt(new Date());
        account.setUpdatedAt(new Date());

        accountDAO.add(account);

        // 验证账户存在
        assertNotNull(accountDAO.getById("TEST004"));

        // 执行删除
        int result = accountDAO.deleteById("TEST004");

        // 验证结果
        assertEquals(1, result, "删除应该返回1");

        // 验证数据是否删除成功
        Account deleted = accountDAO.getById("TEST004");
        assertNull(deleted, "删除的账户应该查询不到");
    }

    @Test
    @Order(5)
    void testFindById() throws SQLException {
        // 先插入一个账户
        Account account = new Account();
        account.setId("TEST005");
        account.setName("查找测试科目");
        account.setType("LIABILITY");
        account.setParentId(null);
        account.setBalance(-5000.0f);
        account.setCreatedAt(new Date());
        account.setUpdatedAt(new Date());

        accountDAO.add(account);

        // 执行查询
        Account found = accountDAO.getById("TEST005");

        // 验证结果
        assertNotNull(found, "应该能找到插入的账户");
        assertEquals("TEST005", found.getId());
        assertEquals("查找测试科目", found.getName());
        assertEquals("LIABILITY", found.getType());
        assertEquals(-5000.0f, found.getBalance(), 0.001);
    }

    @Test
    @Order(6)
    void testFindByIdNotFound() throws SQLException {
        // 查询不存在的账户
        Account found = accountDAO.getById("NONEXISTENT");
        assertNull(found, "查询不存在的账户应该返回null");
    }

    @Test
    @Order(7)
    void testFindAll() throws SQLException {
        // 插入多个测试账户
        for (int i = 1; i <= 5; i++) {
            Account account = new Account();
            account.setId("TEST00" + i);
            account.setName("测试科目" + i);
            account.setType("ASSET");
            account.setParentId(null);
            account.setBalance(1000.0f * i);
            account.setCreatedAt(new Date());
            account.setUpdatedAt(new Date());
            accountDAO.add(account);
        }

        // 查询所有账户
        List<Account> accounts = accountDAO.listAll();

        // 验证结果
        assertNotNull(accounts, "查询结果不应为null");
        assertTrue(accounts.size() >= 5, "应该至少有5个账户");
    }

    @Test
    @Order(8)
    void testFindByType() throws SQLException {
        // 插入不同类型的账户
        Account asset = new Account();
        asset.setId("TEST010");
        asset.setName("资产科目");
        asset.setType("ASSET");
        asset.setParentId(null);
        asset.setBalance(10000.0f);
        asset.setCreatedAt(new Date());
        asset.setUpdatedAt(new Date());
        accountDAO.add(asset);

        Account liability = new Account();
        liability.setId("TEST011");
        liability.setName("负债科目");
        liability.setType("LIABILITY");
        liability.setParentId(null);
        liability.setBalance(-5000.0f);
        liability.setCreatedAt(new Date());
        liability.setUpdatedAt(new Date());
        accountDAO.add(liability);

        // 查询资产类型账户
        List<Account> assets = accountDAO.getByType("ASSET");
        assertNotNull(assets, "查询结果不应为null");
        assertTrue(assets.stream().anyMatch(a -> "TEST010".equals(a.getId())),
                  "应该包含插入的资产账户");

        // 查询负债类型账户
        List<Account> liabilities = accountDAO.getByType("LIABILITY");
        assertNotNull(liabilities, "查询结果不应为null");
        assertTrue(liabilities.stream().anyMatch(a -> "TEST011".equals(a.getId())),
                  "应该包含插入的负债账户");
    }

    @Test
    @Order(9)
    void testFindByParentId() throws SQLException {
        // 插入父账户
        Account parent = new Account();
        parent.setId("TEST020");
        parent.setName("父级科目");
        parent.setType("ASSET");
        parent.setParentId(null);
        parent.setBalance(0.0f);
        parent.setCreatedAt(new Date());
        parent.setUpdatedAt(new Date());
        accountDAO.add(parent);

        // 插入子账户
        Account child = new Account();
        child.setId("TEST021");
        child.setName("子级科目");
        child.setType("ASSET");
        child.setParentId("TEST020");
        child.setBalance(5000.0f);
        child.setCreatedAt(new Date());
        child.setUpdatedAt(new Date());
        accountDAO.add(child);

        // 查询子账户
        List<Account> children = accountDAO.getByParentId("TEST020");
        assertNotNull(children, "查询结果不应为null");
        assertTrue(children.stream().anyMatch(a -> "TEST021".equals(a.getId())),
                  "应该包含插入的子账户");
    }

    @Test
    @Order(10)
    void testCount() throws SQLException {
        // 获取初始数量
        long initialCount = accountDAO.countByParentId(null);

        // 插入测试数据
        Account account = new Account();
        account.setId("TEST030");
        account.setName("计数测试科目");
        account.setType("ASSET");
        account.setParentId(null);
        account.setBalance(0.0f);
        account.setCreatedAt(new Date());
        account.setUpdatedAt(new Date());
        accountDAO.add(account);

        // 验证数量增加
        long finalCount = accountDAO.countByParentId(null);
        assertEquals(initialCount + 1, finalCount, "插入后账户数量应该增加1");
    }
}