package com.smartaccount.test.dao;

import com.smartaccount.dao.TransactionDAO;
import com.smartaccount.dao.impl.TransactionDAOImpl;
import com.smartaccount.model.Transaction;
import com.smartaccount.util.DatabaseUtil;
import org.junit.jupiter.api.*;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * TransactionDAO测试类
 * 测试交易数据访问层的各项功能
 */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class TransactionDAOTest {

    private TransactionDAO transactionDAO;
    private Connection connection;

    @BeforeAll
    void setUpAll() throws SQLException {
        connection = DatabaseUtil.getConnection();
        transactionDAO = new TransactionDAOImpl();
    }

    @BeforeEach
    void setUp() throws SQLException {
        // 清理测试数据
        connection.createStatement().executeUpdate("DELETE FROM transactions WHERE description LIKE 'TEST%'");
    }

    @AfterEach
    void tearDown() throws SQLException {
        connection.createStatement().executeUpdate("DELETE FROM transactions WHERE description LIKE 'TEST%'");
    }

    @AfterAll
    void tearDownAll() throws SQLException {
        if (connection != null && !connection.isClosed()) {
            connection.close();
        }
    }

    @Test
    @Order(1)
    void testInsertTransaction() throws SQLException {
        // 准备测试数据
        Transaction transaction = new Transaction();
        transaction.setId("TEST_TXN_001");
        transaction.setBookId("BOOK001");
        transaction.setDate(new Date());
        transaction.setDescription("测试交易");
        transaction.setCreatedAt(new Date());
        transaction.setUpdatedAt(new Date());

        // 执行插入
        int result = transactionDAO.add(transaction);

        // 验证结果
        assertEquals(1, result, "插入应该返回1");

        // 验证数据是否插入成功
        Transaction inserted = transactionDAO.getById("TEST_TXN_001");
        assertNotNull(inserted, "插入的交易应该能被查询到");
        assertEquals("TEST_TXN_001", inserted.getId());
        assertEquals("测试交易", inserted.getDescription());
    }

    @Test
    @Order(2)
    void testInsertDuplicateTransaction() throws SQLException {
        // 先插入一个交易
        Transaction transaction = new Transaction();
        transaction.setId("TEST_TXN_002");
        transaction.setBookId("BOOK001");
        transaction.setDate(new Date());
        transaction.setDescription("重复测试交易");
        transaction.setCreatedAt(new Date());
        transaction.setUpdatedAt(new Date());

        transactionDAO.add(transaction);

        // 尝试插入重复ID的交易
        Transaction duplicate = new Transaction();
        duplicate.setId("TEST_TXN_002");  // 重复ID
        duplicate.setBookId("BOOK001");
        duplicate.setDate(new Date());
        duplicate.setDescription("重复交易");
        duplicate.setCreatedAt(new Date());
        duplicate.setUpdatedAt(new Date());

        // 验证插入失败
        assertThrows(SQLException.class, () -> {
            transactionDAO.add(duplicate);
        }, "插入重复ID应该抛出SQLException");
    }

    @Test
    @Order(3)
    void testUpdateTransaction() throws SQLException {
        // 先插入一个交易
        Transaction transaction = new Transaction();
        transaction.setId("TEST_TXN_003");
        transaction.setBookId("BOOK001");
        transaction.setDate(new Date());
        transaction.setDescription("原始描述");
        transaction.setCreatedAt(new Date());
        transaction.setUpdatedAt(new Date());

        transactionDAO.add(transaction);

        // 修改交易信息
        transaction.setDescription("修改后的描述");
        transaction.setUpdatedAt(new Date());

        // 执行更新
        int result = transactionDAO.update(transaction);

        // 验证结果
        assertEquals(1, result, "更新应该返回1");

        // 验证数据是否更新成功
        Transaction updated = transactionDAO.getById("TEST_TXN_003");
        assertNotNull(updated, "更新的交易应该能被查询到");
        assertEquals("修改后的描述", updated.getDescription());
    }

    @Test
    @Order(4)
    void testDeleteTransaction() throws SQLException {
        // 先插入一个交易
        Transaction transaction = new Transaction();
        transaction.setId("TEST_TXN_004");
        transaction.setBookId("BOOK001");
        transaction.setDate(new Date());
        transaction.setDescription("待删除交易");
        transaction.setCreatedAt(new Date());
        transaction.setUpdatedAt(new Date());

        transactionDAO.add(transaction);

        // 验证交易存在
        assertNotNull(transactionDAO.getById("TEST_TXN_004"));

        // 执行删除
        int result = transactionDAO.deleteById("TEST_TXN_004");

        // 验证结果
        assertEquals(1, result, "删除应该返回1");

        // 验证数据是否删除成功
        Transaction deleted = transactionDAO.getById("TEST_TXN_004");
        assertNull(deleted, "删除的交易应该查询不到");
    }

    @Test
    @Order(5)
    void testFindById() throws SQLException {
        // 先插入一个交易
        Transaction transaction = new Transaction();
        transaction.setId("TEST_TXN_005");
        transaction.setBookId("BOOK002");
        Date testDate = new Date();
        transaction.setDate(testDate);
        transaction.setDescription("查找测试交易");
        transaction.setCreatedAt(new Date());
        transaction.setUpdatedAt(new Date());

        transactionDAO.add(transaction);

        // 执行查询
        Transaction found = transactionDAO.getById("TEST_TXN_005");

        // 验证结果
        assertNotNull(found, "应该能找到插入的交易");
        assertEquals("TEST_TXN_005", found.getId());
        assertEquals("BOOK002", found.getBookId());
        assertEquals("查找测试交易", found.getDescription());
    }

    @Test
    @Order(6)
    void testFindByIdNotFound() throws SQLException {
        // 查询不存在的交易
        Transaction found = transactionDAO.getById("NONEXISTENT");
        assertNull(found, "查询不存在的交易应该返回null");
    }

    @Test
    @Order(7)
    void testFindAll() throws SQLException {
        // 插入多个测试交易
        for (int i = 1; i <= 5; i++) {
            Transaction transaction = new Transaction();
            transaction.setId("TEST_TXN_00" + i);
            transaction.setBookId("BOOK00" + i);
            transaction.setDate(new Date());
            transaction.setDescription("测试交易" + i);
            transaction.setCreatedAt(new Date());
            transaction.setUpdatedAt(new Date());
            transactionDAO.add(transaction);
        }

        // 查询所有交易
        List<Transaction> transactions = transactionDAO.listAll();

        // 验证结果
        assertNotNull(transactions, "查询结果不应为null");
        assertTrue(transactions.size() >= 5, "应该至少有5个交易");
    }

    @Test
    @Order(8)
    void testFindByBookId() throws SQLException {
        // 为特定账本插入多个交易
        String bookId = "BOOK_TEST";
        for (int i = 1; i <= 3; i++) {
            Transaction transaction = new Transaction();
            transaction.setId("TEST_TXN_BOOK_" + i);
            transaction.setBookId(bookId);
            transaction.setDate(new Date());
            transaction.setDescription("账本测试交易" + i);
            transaction.setCreatedAt(new Date());
            transaction.setUpdatedAt(new Date());
            transactionDAO.add(transaction);
        }

        // 插入其他账本的交易
        Transaction otherBook = new Transaction();
        otherBook.setId("TEST_TXN_OTHER");
        otherBook.setBookId("OTHER_BOOK");
        otherBook.setDate(new Date());
        otherBook.setDescription("其他账本交易");
        otherBook.setCreatedAt(new Date());
        otherBook.setUpdatedAt(new Date());
        transactionDAO.add(otherBook);

        // 查询特定账本的交易
        List<Transaction> bookTransactions = transactionDAO.listByBookId(bookId);

        // 验证结果
        assertNotNull(bookTransactions, "查询结果不应为null");
        assertEquals(3, bookTransactions.size(), "应该返回3个交易");
        assertTrue(bookTransactions.stream().allMatch(t -> bookId.equals(t.getBookId())),
                  "所有交易都应该属于指定账本");
    }

    @Test
    @Order(9)
    void testFindByDateRange() throws SQLException {
        Date startDate = new Date(System.currentTimeMillis() - 24 * 60 * 60 * 1000); // 昨天
        Date endDate = new Date(); // 今天
        Date outOfRangeDate = new Date(startDate.getTime() - 24 * 60 * 60 * 1000); // 前天

        // 插入日期范围内的交易
        Transaction inRange1 = new Transaction();
        inRange1.setId("TEST_TXN_DATE_1");
        inRange1.setBookId("BOOK001");
        inRange1.setDate(new Date((startDate.getTime() + endDate.getTime()) / 2)); // 中间时间
        inRange1.setDescription("范围内交易1");
        inRange1.setCreatedAt(new Date());
        inRange1.setUpdatedAt(new Date());
        transactionDAO.add(inRange1);

        Transaction inRange2 = new Transaction();
        inRange2.setId("TEST_TXN_DATE_2");
        inRange2.setBookId("BOOK001");
        inRange2.setDate(startDate);
        inRange2.setDescription("范围内交易2");
        inRange2.setCreatedAt(new Date());
        inRange2.setUpdatedAt(new Date());
        transactionDAO.add(inRange2);

        // 插入日期范围外的交易
        Transaction outOfRange = new Transaction();
        outOfRange.setId("TEST_TXN_DATE_3");
        outOfRange.setBookId("BOOK001");
        outOfRange.setDate(outOfRangeDate);
        outOfRange.setDescription("范围外交易");
        outOfRange.setCreatedAt(new Date());
        outOfRange.setUpdatedAt(new Date());
        transactionDAO.add(outOfRange);

        // 查询日期范围内的交易
        List<Transaction> rangeTransactions = transactionDAO.listByDateRange(startDate, endDate);

        // 验证结果
        assertNotNull(rangeTransactions, "查询结果不应为null");
        assertEquals(2, rangeTransactions.size(), "应该返回2个范围内的交易");
        assertTrue(rangeTransactions.stream().noneMatch(t -> outOfRangeDate.equals(t.getDate())),
                  "不应该包含范围外的交易");
    }

    @Test
    @Order(10)
    void testCount() throws SQLException {
        // 获取初始数量
        long initialCount = transactionDAO.countByBookId(null);

        // 插入测试数据
        Transaction transaction = new Transaction();
        transaction.setId("TEST_TXN_COUNT");
        transaction.setBookId("BOOK_COUNT");
        transaction.setDate(new Date());
        transaction.setDescription("计数测试交易");
        transaction.setCreatedAt(new Date());
        transaction.setUpdatedAt(new Date());
        transactionDAO.add(transaction);

        // 验证数量增加
        long finalCount = transactionDAO.countByBookId(null);
        assertEquals(initialCount + 1, finalCount, "插入后交易数量应该增加1");
    }
}