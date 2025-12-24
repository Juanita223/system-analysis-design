package com.smartaccount.test.dao;

import com.smartaccount.dao.SplitDAO;
import com.smartaccount.dao.impl.SplitDAOImpl;
import com.smartaccount.model.Split;
import com.smartaccount.util.DatabaseUtil;
import org.junit.jupiter.api.*;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * SplitDAO测试类
 * 测试分录数据访问层的各项功能
 */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class SplitDAOTest {

    private SplitDAO splitDAO;
    private Connection connection;

    @BeforeAll
    void setUpAll() throws SQLException {
        connection = DatabaseUtil.getConnection();
        splitDAO = new SplitDAOImpl();
    }

    @BeforeEach
    void setUp() throws SQLException {
        // 清理测试数据
        connection.createStatement().executeUpdate("DELETE FROM splits WHERE id LIKE 'TEST%'");
    }

    @AfterEach
    void tearDown() throws SQLException {
        connection.createStatement().executeUpdate("DELETE FROM splits WHERE id LIKE 'TEST%'");
    }

    @AfterAll
    void tearDownAll() throws SQLException {
        if (connection != null && !connection.isClosed()) {
            connection.close();
        }
    }

    @Test
    @Order(1)
    void testInsertSplit() throws SQLException {
        // 准备测试数据
        Split split = new Split();
        split.setId("TEST_SPLIT_001");
        split.setTransactionId("TEST_TXN_001");
        split.setAccountId("TEST_ACC_001");
        split.setAmount(1000.0f);
        split.setPrice(1000.0f);
        split.setMemo("测试分录");
        split.setCreatedAt(new Date());

        // 执行插入
        int result = splitDAO.add(split);

        // 验证结果
        assertEquals(1, result, "插入应该返回1");

        // 验证数据是否插入成功
        Split inserted = splitDAO.getById("TEST_SPLIT_001");
        assertNotNull(inserted, "插入的分录应该能被查询到");
        assertEquals("TEST_SPLIT_001", inserted.getId());
        assertEquals("TEST_TXN_001", inserted.getTransactionId());
        assertEquals("TEST_ACC_001", inserted.getAccountId());
        assertEquals(1000.0f, inserted.getAmount(), 0.001);
        assertEquals(1000.0f, inserted.getPrice(), 0.001);
    }

    @Test
    @Order(2)
    void testInsertDuplicateSplit() throws SQLException {
        // 先插入一个分录
        Split split = new Split();
        split.setId("TEST_SPLIT_002");
        split.setTransactionId("TEST_TXN_002");
        split.setAccountId("TEST_ACC_002");
        split.setAmount(2000.0f);
        split.setPrice(2000.0f);
        split.setMemo("重复测试分录");
        split.setCreatedAt(new Date());

        splitDAO.add(split);

        // 尝试插入重复ID的分录
        Split duplicate = new Split();
        duplicate.setId("TEST_SPLIT_002");  // 重复ID
        duplicate.setTransactionId("TEST_TXN_002");
        duplicate.setAccountId("TEST_ACC_002");
        duplicate.setAmount(3000.0f);
        duplicate.setPrice(3000.0f);
        duplicate.setMemo("重复分录");
        duplicate.setCreatedAt(new Date());

        // 验证插入失败
        assertThrows(SQLException.class, () -> {
            splitDAO.add(duplicate);
        }, "插入重复ID应该抛出SQLException");
    }

    @Test
    @Order(3)
    void testUpdateSplit() throws SQLException {
        // 先插入一个分录
        Split split = new Split();
        split.setId("TEST_SPLIT_003");
        split.setTransactionId("TEST_TXN_003");
        split.setAccountId("TEST_ACC_003");
        split.setAmount(1500.0f);
        split.setPrice(1500.0f);
        split.setMemo("原始备注");
        split.setCreatedAt(new Date());

        splitDAO.add(split);

        // 修改分录信息
        split.setAmount(2500.0f);
        split.setPrice(2500.0f);
        split.setMemo("修改后的备注");

        // 执行更新
        int result = splitDAO.update(split);

        // 验证结果
        assertEquals(1, result, "更新应该返回1");

        // 验证数据是否更新成功
        Split updated = splitDAO.getById("TEST_SPLIT_003");
        assertNotNull(updated, "更新的分录应该能被查询到");
        assertEquals(2500.0f, updated.getAmount(), 0.001);
        assertEquals(2500.0f, updated.getPrice(), 0.001);
        assertEquals("修改后的备注", updated.getMemo());
    }

    @Test
    @Order(4)
    void testDeleteSplit() throws SQLException {
        // 先插入一个分录
        Split split = new Split();
        split.setId("TEST_SPLIT_004");
        split.setTransactionId("TEST_TXN_004");
        split.setAccountId("TEST_ACC_004");
        split.setAmount(0.0f);
        split.setPrice(0.0f);
        split.setMemo("待删除分录");
        split.setCreatedAt(new Date());

        splitDAO.add(split);

        // 验证分录存在
        assertNotNull(splitDAO.getById("TEST_SPLIT_004"));

        // 执行删除
        int result = splitDAO.deleteById("TEST_SPLIT_004");

        // 验证结果
        assertEquals(1, result, "删除应该返回1");

        // 验证数据是否删除成功
        Split deleted = splitDAO.getById("TEST_SPLIT_004");
        assertNull(deleted, "删除的分录应该查询不到");
    }

    @Test
    @Order(5)
    void testFindByTransactionId() throws SQLException {
        String transactionId = "TEST_TXN_005";

        // 为特定交易插入多个分录
        for (int i = 1; i <= 3; i++) {
            Split split = new Split();
            split.setId("TEST_SPLIT_TXN_" + i);
            split.setTransactionId(transactionId);
            split.setAccountId("TEST_ACC_TXN_" + i);
            split.setAmount(1000.0f * i);
            split.setPrice(1000.0f * i);
            split.setMemo("交易分录" + i);
            split.setCreatedAt(new Date());
            splitDAO.add(split);
        }

        // 插入其他交易的分录
        Split otherTxn = new Split();
        otherTxn.setId("TEST_SPLIT_OTHER");
        otherTxn.setTransactionId("OTHER_TXN");
        otherTxn.setAccountId("TEST_ACC_OTHER");
        otherTxn.setAmount(5000.0f);
        otherTxn.setPrice(5000.0f);
        otherTxn.setMemo("其他交易分录");
        otherTxn.setCreatedAt(new Date());
        splitDAO.add(otherTxn);

        // 查询特定交易的分录
        List<Split> txnSplits = splitDAO.listByTransactionId(transactionId);

        // 验证结果
        assertNotNull(txnSplits, "查询结果不应为null");
        assertEquals(3, txnSplits.size(), "应该返回3个分录");
        assertTrue(txnSplits.stream().allMatch(s -> transactionId.equals(s.getTransactionId())),
                  "所有分录都应该属于指定交易");
    }

    @Test
    @Order(6)
    void testFindByAccountId() throws SQLException {
        String accountId = "TEST_ACC_006";

        // 为特定账户插入多个分录
        for (int i = 1; i <= 3; i++) {
            Split split = new Split();
            split.setId("TEST_SPLIT_ACC_" + i);
            split.setTransactionId("TEST_TXN_ACC_" + i);
            split.setAccountId(accountId);
            split.setAmount(500.0f * i);
            split.setPrice(500.0f * i);
            split.setMemo("账户分录" + i);
            split.setCreatedAt(new Date());
            splitDAO.add(split);
        }

        // 插入其他账户的分录
        Split otherAcc = new Split();
        otherAcc.setId("TEST_SPLIT_ACC_OTHER");
        otherAcc.setTransactionId("TEST_TXN_ACC_OTHER");
        otherAcc.setAccountId("OTHER_ACC");
        otherAcc.setAmount(10000.0f);
        otherAcc.setPrice(10000.0f);
        otherAcc.setMemo("其他账户分录");
        otherAcc.setCreatedAt(new Date());
        splitDAO.add(otherAcc);

        // 查询特定账户的分录
        List<Split> accSplits = splitDAO.listByTransactionId(accountId);

        // 验证结果
        assertNotNull(accSplits, "查询结果不应为null");
        assertEquals(3, accSplits.size(), "应该返回3个分录");
        assertTrue(accSplits.stream().allMatch(s -> accountId.equals(s.getAccountId())),
                  "所有分录都应该属于指定账户");
    }

    @Test
    @Order(7)
    void testSumByAccountId() throws SQLException {
        String accountId = "TEST_ACC_SUM";

        // 插入多个正数分录
        for (int i = 1; i <= 3; i++) {
            Split positiveSplit = new Split();
            positiveSplit.setId("TEST_SPLIT_POS_" + i);
            positiveSplit.setTransactionId("TEST_TXN_POS_" + i);
            positiveSplit.setAccountId(accountId);
            positiveSplit.setAmount(1000.0f * i);
            positiveSplit.setPrice(1000.0f * i);
            positiveSplit.setMemo("正数分录" + i);
            positiveSplit.setCreatedAt(new Date());
            splitDAO.add(positiveSplit);
        }

        // 插入负数分录
        Split negativeSplit = new Split();
        negativeSplit.setId("TEST_SPLIT_NEG");
        negativeSplit.setTransactionId("TEST_TXN_NEG");
        negativeSplit.setAccountId(accountId);
        negativeSplit.setAmount(-1500.0f);
        negativeSplit.setPrice(-1500.0f);
        negativeSplit.setMemo("负数分录");
        negativeSplit.setCreatedAt(new Date());
        splitDAO.add(negativeSplit);

        // 查询账户余额总和
        double sum = splitDAO.sumAmountByAccountIdAndDirection(accountId,"debit")
                + splitDAO.sumAmountByAccountIdAndDirection(accountId, "credit");

        // 验证结果
        assertEquals(4500.0f, sum, 0.001, "账户余额应该是所有分录的总和");
    }

    @Test
    @Order(9)
    void testInsertWithDirection() throws SQLException {
        // 测试插入借方分录
        Split debitSplit = new Split();
        debitSplit.setId("TEST_SPLIT_DEBIT");
        debitSplit.setTransactionId("TEST_TXN_DIRECTION");
        debitSplit.setAccountId("TEST_ACC_DIRECTION");
        debitSplit.setAmount(500.0f);
        debitSplit.setPrice(500.0f);
        debitSplit.setDirection("debit"); // 借方
        debitSplit.setMemo("借方测试分录");
        debitSplit.setCreatedAt(new Date());

        splitDAO.add(debitSplit);

        // 测试插入贷方分录
        Split creditSplit = new Split();
        creditSplit.setId("TEST_SPLIT_CREDIT");
        creditSplit.setTransactionId("TEST_TXN_DIRECTION");
        creditSplit.setAccountId("TEST_ACC_DIRECTION");
        creditSplit.setAmount(500.0f);
        creditSplit.setPrice(500.0f);
        creditSplit.setDirection("credit"); // 贷方
        creditSplit.setMemo("贷方测试分录");
        creditSplit.setCreatedAt(new Date());

        splitDAO.add(creditSplit);

        // 验证方向是否正确存储
        Split savedDebit = splitDAO.getById("TEST_SPLIT_DEBIT");
        Split savedCredit = splitDAO.getById("TEST_SPLIT_CREDIT");

        assertEquals("debit", savedDebit.getDirection(), "借方方向存储错误");
        assertEquals("credit", savedCredit.getDirection(), "贷方方向存储错误");
    }

    @Test
    @Order(10)
    void testSumByDirection() throws SQLException {
        String accountId = "TEST_ACC_SUM_DIRECTION";

        // 插入借方分录
        Split debit1 = new Split();
        debit1.setId("TEST_DEBIT_1");
        debit1.setTransactionId("TEST_TXN_SUM");
        debit1.setAccountId(accountId);
        debit1.setAmount(1000.0f);
        debit1.setDirection("debit");
        debit1.setCreatedAt(new Date());
        splitDAO.add(debit1);

        Split debit2 = new Split();
        debit2.setId("TEST_DEBIT_2");
        debit2.setTransactionId("TEST_TXN_SUM");
        debit2.setAccountId(accountId);
        debit2.setAmount(2000.0f);
        debit2.setDirection("debit");
        debit2.setCreatedAt(new Date());
        splitDAO.add(debit2);

        // 插入贷方分录
        Split credit1 = new Split();
        credit1.setId("TEST_CREDIT_1");
        credit1.setTransactionId("TEST_TXN_SUM");
        credit1.setAccountId(accountId);
        credit1.setAmount(1500.0f);
        credit1.setDirection("credit");
        credit1.setCreatedAt(new Date());
        splitDAO.add(credit1);

        // 测试按方向汇总
        double debitSum = splitDAO.sumAmountByAccountIdAndDirection(accountId, "debit");
        double creditSum = splitDAO.sumAmountByAccountIdAndDirection(accountId, "credit");

        assertEquals(3000.0f, debitSum, 0.001, "借方汇总金额错误");
        assertEquals(1500.0f, creditSum, 0.001, "贷方汇总金额错误");
    }

    @Test
    @Order(11)
    void testUpdateDirection() throws SQLException {
        // 先插入一个分录
        Split split = new Split();
        split.setId("TEST_SPLIT_UPDATE_DIR");
        split.setTransactionId("TEST_TXN_UPDATE_DIR");
        split.setAccountId("TEST_ACC_UPDATE_DIR");
        split.setAmount(300.0f);
        split.setDirection("debit");
        split.setCreatedAt(new Date());
        splitDAO.add(split);

        // 修改方向
        split.setDirection("credit");
        splitDAO.update(split);

        // 验证修改结果
        Split updated = splitDAO.getById("TEST_SPLIT_UPDATE_DIR");
        assertEquals("credit", updated.getDirection(), "方向更新失败");
    }

    @Test
    @Order(8)
    void testCount() throws SQLException {
        // 获取初始数量
        long initialCount = splitDAO.countByTransactionId(null);

        // 插入测试数据
        Split split = new Split();
        split.setId("TEST_SPLIT_COUNT");
        split.setTransactionId("TEST_TXN_COUNT");
        split.setAccountId("TEST_ACC_COUNT");
        split.setAmount(1.0f);
        split.setPrice(1.0f);
        split.setDirection("credit");
        split.setMemo("计数测试分录");
        split.setCreatedAt(new Date());
        splitDAO.add(split);

        // 验证数量增加
        long finalCount = splitDAO.countByTransactionId(null);
        assertEquals(initialCount + 1, finalCount, "插入后分录数量应该增加1");
    }
}