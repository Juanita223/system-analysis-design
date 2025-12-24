package com.smartaccount.test.service;

import com.smartaccount.dao.AccountDAO;
import com.smartaccount.dao.impl.AccountDAOImpl;
import com.smartaccount.exception.ServiceException;
import com.smartaccount.model.Account;
import com.smartaccount.service.AccountService;
import com.smartaccount.service.impl.AccountServiceImpl;
import org.junit.jupiter.api.*;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * AccountService测试类
 * 测试账户服务层的业务逻辑
 */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class AccountServiceTest {

    private AccountService accountService;
    private AccountDAO mockAccountDAO;

    @BeforeAll
    void setUpAll() {
        // 使用Mock对象进行单元测试
        mockAccountDAO = mock(AccountDAOImpl.class);

        accountService = new AccountServiceImpl();
        // 通过反射设置私有字段
        try {
            java.lang.reflect.Field accField = accountService.getClass().getDeclaredField("accountDAO");
            accField.setAccessible(true);
            accField.set(accountService, mockAccountDAO);
        } catch (Exception e) {
            fail("Failed to inject mock dependencies: " + e.getMessage());
        }
    }

    @BeforeEach
    void setUp() {
        // 重置Mock对象
        reset(mockAccountDAO);
    }

    @Test
    @Order(1)
    void testCreateValidAccount() throws Exception {
        // 准备有效的账户数据
        Account account = createAccount("1001", "现金", "ASSET", null, 1000.0f);

        // 模拟DAO行为
        when(mockAccountDAO.getById("1001")).thenReturn(null); // 账户不存在
        when(mockAccountDAO.add(account)).thenReturn(1);

        // 执行测试
        boolean result = accountService.addAccount(account);

        // 验证结果
        assertTrue(result, "有效账户应该创建成功");
        verify(mockAccountDAO, times(1)).getById("1001");
        verify(mockAccountDAO, times(1)).add(account);
    }

    @Test
    @Order(2)
    void testCreateDuplicateAccount() throws Exception {
        // 准备重复的账户数据
        Account account = createAccount("1001", "现金", "ASSET", null, 1000.0f);

        // 模拟账户已存在
        when(mockAccountDAO.getById("1001")).thenReturn(account);

        // 执行测试
        ServiceException exception = assertThrows(ServiceException.class, () -> {
            accountService.addAccount(account);
        }, "重复账户应该抛出ServiceException");

        assertEquals("账户ID已存在", exception.getMessage());
        verify(mockAccountDAO, times(1)).getById("1001");
        verify(mockAccountDAO, never()).add(any(Account.class));
    }

    @Test
    @Order(3)
    void testCreateAccountWithInvalidType() throws Exception {
        // 准备无效类型的账户
        Account account = createAccount("1002", "无效账户", "INVALID_TYPE", null, 1000.0f);

        // 执行测试
        ServiceException exception = assertThrows(ServiceException.class, () -> {
            accountService.addAccount(account);
        }, "无效类型账户应该抛出ServiceException");

        assertTrue(exception.getMessage().contains("无效的账户类型"));
        verify(mockAccountDAO, never()).getById(anyString());
        verify(mockAccountDAO, never()).add(any(Account.class));
    }

    @Test
    @Order(4)
    void testCreateAccountWithInvalidId() throws Exception {
        // 准备无效ID的账户（空ID）
        Account account = createAccount("", "空ID账户", "ASSET", null, 1000.0f);

        // 执行测试
        ServiceException exception = assertThrows(ServiceException.class, () -> {
            accountService.addAccount(account);
        }, "空ID账户应该抛出ServiceException");

        assertTrue(exception.getMessage().contains("账户ID不能为空"));
        verify(mockAccountDAO, never()).getById(anyString());
        verify(mockAccountDAO, never()).add(any(Account.class));
    }

    @Test
    @Order(5)
    void testCreateAccountWithInvalidParent() throws Exception {
        // 准备引用不存在的父账户
        Account account = createAccount("1003", "子账户", "ASSET", "9999", 1000.0f);

        // 模拟父账户不存在
        when(mockAccountDAO.getById("9999")).thenReturn(null);

        // 执行测试
        ServiceException exception = assertThrows(ServiceException.class, () -> {
            accountService.addAccount(account);
        }, "引用不存在父账户应该抛出ServiceException");

        assertTrue(exception.getMessage().contains("父账户不存在"));
        verify(mockAccountDAO, times(1)).getById("9999");
        verify(mockAccountDAO, never()).add(any(Account.class));
    }

    @Test
    @Order(6)
    void testUpdateExistingAccount() throws Exception {
        // 准备更新数据
        Account account = createAccount("1001", "更新后的现金", "ASSET", null, 2000.0f);

        // 模拟账户存在
        when(mockAccountDAO.getById("1001")).thenReturn(account);
        when(mockAccountDAO.update(account)).thenReturn(1);

        // 执行测试
        boolean result = accountService.updateAccount(account);

        // 验证结果
        assertTrue(result, "更新现有账户应该成功");
        verify(mockAccountDAO, times(1)).getById("1001");
        verify(mockAccountDAO, times(1)).update(account);
    }

    @Test
    @Order(7)
    void testUpdateNonExistentAccount() throws Exception {
        // 准备更新数据
        Account account = createAccount("9999", "不存在的账户", "ASSET", null, 1000.0f);

        // 模拟账户不存在
        when(mockAccountDAO.getById("9999")).thenReturn(null);

        // 执行测试
        ServiceException exception = assertThrows(ServiceException.class, () -> {
            accountService.updateAccount(account);
        }, "更新不存在账户应该抛出ServiceException");

        assertEquals("账户不存在", exception.getMessage());
        verify(mockAccountDAO, times(1)).getById("9999");
        verify(mockAccountDAO, never()).update(any(Account.class));
    }

    @Test
    @Order(8)
    void testDeleteAccountWithoutTransactions() throws Exception {
        String accountId = "1001";

        // 模拟账户存在且无交易
        when(mockAccountDAO.getById(accountId)).thenReturn(new Account());
        when(mockAccountDAO.hasTransactions(accountId)).thenReturn(false);
        when(mockAccountDAO.deleteById(accountId)).thenReturn(1);

        // 执行测试
        boolean result = accountService.deleteAccount(accountId);

        // 验证结果
        assertTrue(result, "删除无交易账户应该成功");
        verify(mockAccountDAO, times(1)).getById(accountId);
        verify(mockAccountDAO, times(1)).hasTransactions(accountId);
        verify(mockAccountDAO, times(1)).deleteById(accountId);
    }

    @Test
    @Order(9)
    void testDeleteAccountWithTransactions() throws Exception {
        String accountId = "1001";

        // 模拟账户存在但有交易
        when(mockAccountDAO.getById(accountId)).thenReturn(new Account());
        when(mockAccountDAO.hasTransactions(accountId)).thenReturn(true);

        // 执行测试
        ServiceException exception = assertThrows(ServiceException.class, () -> {
            accountService.deleteAccount(accountId);
        }, "删除有交易账户应该抛出ServiceException");

        assertTrue(exception.getMessage().contains("账户存在交易记录，无法删除"));
        verify(mockAccountDAO, times(1)).getById(accountId);
        verify(mockAccountDAO, times(1)).hasTransactions(accountId);
        verify(mockAccountDAO, never()).deleteById(anyString());
    }

    @Test
    @Order(10)
    void testDeleteAccountWithChildren() throws Exception {
        String accountId = "1001";

        // 模拟账户存在且有子账户
        when(mockAccountDAO.getById(accountId)).thenReturn(new Account());
        when(mockAccountDAO.hasTransactions(accountId)).thenReturn(false);
        when(mockAccountDAO.hasChildren(accountId)).thenReturn(true);

        // 执行测试
        ServiceException exception = assertThrows(ServiceException.class, () -> {
            accountService.deleteAccount(accountId);
        }, "删除有子账户的账户应该抛出ServiceException");

        assertTrue(exception.getMessage().contains("账户存在子账户，无法删除"));
        verify(mockAccountDAO, times(1)).getById(accountId);
        verify(mockAccountDAO, times(1)).hasTransactions(accountId);
        verify(mockAccountDAO, times(1)).hasChildren(accountId);
        verify(mockAccountDAO, never()).deleteById(anyString());
    }

    @Test
    @Order(11)
    void testGetAccountHierarchy() throws Exception {
        // 准备层次结构数据
        Account parent = createAccount("1", "资产", "ASSET", null, 0.0f);
        Account child1 = createAccount("11", "流动资产", "ASSET", "1", 10000.0f);
        Account child2 = createAccount("12", "非流动资产", "ASSET", "1", 20000.0f);
        Account grandchild = createAccount("111", "现金", "ASSET", "11", 5000.0f);

        // 模拟DAO行为
        when(mockAccountDAO.getByParentId(null)).thenReturn(Arrays.asList(parent));
        when(mockAccountDAO.getByParentId("1")).thenReturn(Arrays.asList(child1, child2));
        when(mockAccountDAO.getByParentId("11")).thenReturn(Arrays.asList(grandchild));
        when(mockAccountDAO.getByParentId("12")).thenReturn(Collections.emptyList());
        when(mockAccountDAO.getByParentId("111")).thenReturn(Collections.emptyList());

        // 执行测试
        List<Account> hierarchy = accountService.getAccountHierarchy();

        // 验证结果
        assertNotNull(hierarchy, "账户层次结构不应为null");
        assertEquals(4, hierarchy.size(), "应该返回所有账户");

        // 验证层次顺序（父节点先于子节点）
        Account firstAccount = hierarchy.get(0);
        assertEquals("1", firstAccount.getId(), "第一层账户应该在前");

        // 验证所有账户都被包含
        Set<String> accountIds = new HashSet<>();
        hierarchy.forEach(acc -> accountIds.add(acc.getId()));
        assertTrue(accountIds.containsAll(Arrays.asList("1", "11", "12", "111")),
                  "应该包含所有账户ID");
    }

    @Test
    @Order(12)
    void testValidateAccountStructure() throws Exception {
        // 测试有效账户
        Account validAccount = createAccount("1001", "有效账户", "ASSET", null, 1000.0f);
        assertDoesNotThrow(() -> {
            accountService.validateAccount(validAccount);
        }, "有效账户应该通过验证");

        // 测试无效账户类型
        Account invalidTypeAccount = createAccount("1002", "无效类型", "INVALID", null, 1000.0f);
        assertThrows(ServiceException.class, () -> {
            accountService.validateAccount(invalidTypeAccount);
        }, "无效类型账户应该验证失败");

        // 测试空ID
        Account emptyIdAccount = createAccount("", "空ID", "ASSET", null, 1000.0f);
        assertThrows(ServiceException.class, () -> {
            accountService.validateAccount(emptyIdAccount);
        }, "空ID账户应该验证失败");

        // 测试空名称
        Account emptyNameAccount = createAccount("1003", "", "ASSET", null, 1000.0f);
        assertThrows(ServiceException.class, () -> {
            accountService.validateAccount(emptyNameAccount);
        }, "空名称账户应该验证失败");
    }

    @Test
    @Order(13)
    void testGetAccountsByType() throws Exception {
        List<Account> assetAccounts = Arrays.asList(
            createAccount("1001", "现金", "ASSET", null, 1000.0f),
            createAccount("1002", "银行存款", "ASSET", null, 5000.0f)
        );

        // 模拟DAO行为
        when(mockAccountDAO.getByType("ASSET")).thenReturn(assetAccounts);

        // 执行测试
        List<Account> result = accountService.getAccountsByType("ASSET");

        // 验证结果
        assertNotNull(result, "结果不应为null");
        assertEquals(2, result.size(), "应该返回2个资产账户");
        verify(mockAccountDAO, times(1)).getByType("ASSET");
    }

    // 辅助方法：创建Account对象
    private Account createAccount(String id, String name, String type, String parentId, float balance) {
        Account account = new Account();
        account.setId(id);
        account.setName(name);
        account.setType(type);
        account.setParentId(parentId);
        account.setBalance(balance);
        return account;
    }
}