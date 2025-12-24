package com.smartaccount.test.service;

import com.smartaccount.dao.AccountDAO;
import com.smartaccount.dao.SplitDAO;
import com.smartaccount.dao.TransactionDAO;
import com.smartaccount.dao.impl.AccountDAOImpl;
import com.smartaccount.dao.impl.SplitDAOImpl;
import com.smartaccount.dao.impl.TransactionDAOImpl;
import com.smartaccount.exception.ServiceException;
import com.smartaccount.model.Account;
import com.smartaccount.model.Split;
import com.smartaccount.model.Transaction;
import com.smartaccount.service.TransactionService;
import com.smartaccount.service.impl.TransactionServiceImpl;
import org.junit.jupiter.api.*;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * TransactionService测试类
 * 测试交易服务层的业务逻辑
 */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class TransactionServiceTest {

    private TransactionService transactionService;
    private TransactionDAO mockTransactionDAO;
    private SplitDAO mockSplitDAO;
    private AccountDAO mockAccountDAO;
    private Connection connection;

    @BeforeAll
    void setUpAll() {
        // 使用Mock对象进行单元测试
        mockTransactionDAO = mock(TransactionDAOImpl.class);
        mockSplitDAO = mock(SplitDAOImpl.class);
        mockAccountDAO = mock(AccountDAOImpl.class);

        transactionService = new TransactionServiceImpl();
        // 通过反射设置私有字段（实际项目中应该通过依赖注入）
        try {
            java.lang.reflect.Field txnField = transactionService.getClass().getDeclaredField("transactionDAO");
            txnField.setAccessible(true);
            txnField.set(transactionService, mockTransactionDAO);

            java.lang.reflect.Field splitField = transactionService.getClass().getDeclaredField("splitDAO");
            splitField.setAccessible(true);
            splitField.set(transactionService, mockSplitDAO);

            java.lang.reflect.Field accField = transactionService.getClass().getDeclaredField("accountDAO");
            accField.setAccessible(true);
            accField.set(transactionService, mockAccountDAO);
        } catch (Exception e) {
            fail("Failed to inject mock dependencies: " + e.getMessage());
        }
    }

    @BeforeEach
    void setUp() {
        // 重置Mock对象
        reset(mockTransactionDAO, mockSplitDAO, mockAccountDAO);
    }

    @Test
    @Order(1)
    void testCreateTransactionWithBalancedSplits() throws Exception {
        // 准备测试数据
        Transaction transaction = new Transaction();
        transaction.setId("TEST_TXN_001");
        transaction.setBookId("BOOK001");
        transaction.setDescription("平衡交易测试");

        List<Split> splits = Arrays.asList(
            createSplit("SPLIT001", "ACC001", 1000.0f),
            createSplit("SPLIT002", "ACC002", -1000.0f)
        );

        // 模拟DAO行为
        when(mockTransactionDAO.add(transaction)).thenReturn(1);
        when(mockSplitDAO.add(any(Split.class))).thenReturn(1);

        // 执行测试
        boolean result = transactionService.createTransaction(transaction, splits);

        // 验证结果
        assertTrue(result, "平衡交易应该创建成功");
        verify(mockTransactionDAO, times(1)).add(transaction);
        verify(mockSplitDAO, times(2)).add(any(Split.class));
    }

    @Test
    @Order(2)
    void testCreateTransactionWithUnbalancedSplits() throws Exception {
        // 准备测试数据 - 不平衡的分录
        Transaction transaction = new Transaction();
        transaction.setId("TEST_TXN_002");
        transaction.setBookId("BOOK001");
        transaction.setDescription("不平衡交易测试");

        List<Split> splits = Arrays.asList(
            createSplit("SPLIT003", "ACC001", 1000.0f),
            createSplit("SPLIT004", "ACC002", -800.0f)  // 不平衡
        );

        // 执行测试
        ServiceException exception = assertThrows(ServiceException.class, () -> {
            transactionService.createTransaction(transaction, splits);
        }, "不平衡交易应该抛出ServiceException");

        assertEquals("交易分录不平衡", exception.getMessage());
        verify(mockTransactionDAO, never()).add(any(Transaction.class));
        verify(mockSplitDAO, never()).add(any(Split.class));
    }

    @Test
    @Order(3)
    void testCreateTransactionWithEmptySplits() throws Exception {
        // 准备测试数据 - 空分录列表
        Transaction transaction = new Transaction();
        transaction.setId("TEST_TXN_003");
        transaction.setBookId("BOOK001");
        transaction.setDescription("空分录测试");

        List<Split> splits = Collections.emptyList();

        // 执行测试
        ServiceException exception = assertThrows(ServiceException.class, () -> {
            transactionService.createTransaction(transaction, splits);
        }, "空分录交易应该抛出ServiceException");

        assertEquals("交易必须包含至少两个分录", exception.getMessage());
        verify(mockTransactionDAO, never()).add(any(Transaction.class));
        verify(mockSplitDAO, never()).add(any(Split.class));
    }

    @Test
    @Order(4)
    void testCreateTransactionWithInvalidAccount() throws Exception {
        // 准备测试数据
        Transaction transaction = new Transaction();
        transaction.setId("TEST_TXN_004");
        transaction.setBookId("BOOK001");
        transaction.setDescription("无效账户测试");

        List<Split> splits = Arrays.asList(
            createSplit("SPLIT005", "INVALID_ACC", 1000.0f),
            createSplit("SPLIT006", "ACC002", -1000.0f)
        );

        // 模拟账户不存在
        when(mockAccountDAO.getById("INVALID_ACC")).thenReturn(null);
        when(mockAccountDAO.getById("ACC002")).thenReturn(new Account());

        // 执行测试
        ServiceException exception = assertThrows(ServiceException.class, () -> {
            transactionService.createTransaction(transaction, splits);
        }, "无效账户应该抛出ServiceException");

        assertTrue(exception.getMessage().contains("账户不存在"));
        verify(mockTransactionDAO, never()).add(any(Transaction.class));
    }

    @Test
    @Order(5)
    void testUpdateTransactionWithBalancedSplits() throws Exception {
        // 准备测试数据
        Transaction transaction = new Transaction();
        transaction.setId("TEST_TXN_005");
        transaction.setBookId("BOOK001");
        transaction.setDescription("更新平衡交易测试");

        List<Split> splits = Arrays.asList(
            createSplit("SPLIT007", "ACC001", 2000.0f),
            createSplit("SPLIT008", "ACC002", -2000.0f)
        );

        // 模拟DAO行为
        when(mockTransactionDAO.existsById("TEST_TXN_005")).thenReturn(true);
        when(mockTransactionDAO.update(transaction)).thenReturn(1);
        when(mockSplitDAO.listByTransactionId("TEST_TXN_005")).thenReturn(new ArrayList<>());
        when(mockSplitDAO.add(any(Split.class))).thenReturn(1);

        // 执行测试
        boolean result = transactionService.updateTransaction(transaction, splits);

        // 验证结果
        assertTrue(result, "平衡交易更新应该成功");
        verify(mockTransactionDAO, times(1)).existsById("TEST_TXN_005");
        verify(mockTransactionDAO, times(1)).update(transaction);
    }

    @Test
    @Order(6)
    void testUpdateNonExistentTransaction() throws Exception {
        // 准备测试数据
        Transaction transaction = new Transaction();
        transaction.setId("NONEXISTENT_TXN");
        transaction.setBookId("BOOK001");
        transaction.setDescription("更新不存在交易测试");

        List<Split> splits = Arrays.asList(
            createSplit("SPLIT009", "ACC001", 1000.0f),
            createSplit("SPLIT010", "ACC002", -1000.0f)
        );

        // 模拟交易不存在
        when(mockTransactionDAO.existsById("NONEXISTENT_TXN")).thenReturn(false);

        // 执行测试
        ServiceException exception = assertThrows(ServiceException.class, () -> {
            transactionService.updateTransaction(transaction, splits);
        }, "更新不存在的交易应该抛出ServiceException");

        assertEquals("交易不存在", exception.getMessage());
        verify(mockTransactionDAO, never()).update(any(Transaction.class));
    }

    @Test
    @Order(7)
    void testDeleteTransaction() throws Exception {
        String transactionId = "TEST_TXN_006";

        // 模拟DAO行为
        when(mockTransactionDAO.existsById(transactionId)).thenReturn(true);
        when(mockSplitDAO.listByTransactionId(transactionId)).thenReturn(new ArrayList<>());
        when(mockTransactionDAO.deleteById(transactionId)).thenReturn(1);

        // 执行测试
        boolean result = transactionService.deleteTransaction(transactionId);

        // 验证结果
        assertTrue(result, "删除交易应该成功");
        verify(mockTransactionDAO, times(1)).existsById(transactionId);
        verify(mockTransactionDAO, times(1)).deleteById(transactionId);
    }

    @Test
    @Order(8)
    void testDeleteNonExistentTransaction() throws Exception {
        String transactionId = "NONEXISTENT_TXN";

        // 模拟交易不存在
        when(mockTransactionDAO.existsById(transactionId)).thenReturn(false);

        // 执行测试
        ServiceException exception = assertThrows(ServiceException.class, () -> {
            transactionService.deleteTransaction(transactionId);
        }, "删除不存在的交易应该抛出ServiceException");

        assertEquals("交易不存在", exception.getMessage());
        verify(mockTransactionDAO, never()).deleteById(anyString());
    }

    @Test
    @Order(9)
    void testGetTransactionWithSplits() throws Exception {
        String transactionId = "TEST_TXN_007";

        // 准备测试数据
        Transaction transaction = new Transaction();
        transaction.setId(transactionId);
        transaction.setBookId("BOOK001");
        transaction.setDescription("测试交易");

        List<Split> splits = Arrays.asList(
            createSplit("SPLIT011", "ACC001", 1000.0f),
            createSplit("SPLIT012", "ACC002", -1000.0f)
        );

        // 模拟DAO行为
        when(mockTransactionDAO.getById(transactionId)).thenReturn(transaction);
        when(mockSplitDAO.listByTransactionId(transactionId)).thenReturn(splits);

        // 执行测试
        Map<String, Object> result = transactionService.getTransactionWithSplits(transactionId);

        // 验证结果
        assertNotNull(result, "返回结果不应为null");
        assertEquals(transaction, result.get("transaction"));
        assertEquals(splits, result.get("splits"));
        verify(mockTransactionDAO, times(1)).getById(transactionId);
        verify(mockSplitDAO, times(1)).listByTransactionId(transactionId);
    }

    @Test
    @Order(10)
    void testGetNonExistentTransactionWithSplits() throws Exception {
        String transactionId = "NONEXISTENT_TXN";

        // 模拟交易不存在
        when(mockTransactionDAO.getById(transactionId)).thenReturn(null);

        // 执行测试
        ServiceException exception = assertThrows(ServiceException.class, () -> {
            transactionService.getTransactionWithSplits(transactionId);
        }, "获取不存在的交易应该抛出ServiceException");

        assertEquals("交易不存在", exception.getMessage());
        verify(mockTransactionDAO, times(1)).getById(transactionId);
        verify(mockSplitDAO, never()).listByTransactionId(anyString());
    }

    // 辅助方法：创建Split对象
    private Split createSplit(String id, String accountId, float amount) {
        Split split = new Split();
        split.setId(id);
        split.setAccountId(accountId);
        split.setAmount(amount);
        split.setPrice(amount);
        split.setMemo("测试分录");
        return split;
    }
}