package com.smartaccount.test.service;

import com.smartaccount.dao.AccountDAO;
import com.smartaccount.dao.SplitDAO;
import com.smartaccount.dao.impl.AccountDAOImpl;
import com.smartaccount.dao.impl.SplitDAOImpl;
import com.smartaccount.exception.ServiceException;
import com.smartaccount.model.Account;
import com.smartaccount.model.BalanceSheetItem;
import com.smartaccount.service.BalanceSheetService;
import com.smartaccount.service.impl.BalanceSheetServiceImpl;
import org.junit.jupiter.api.*;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * BalanceSheetService测试类
 * 测试资产负债表服务层的业务逻辑
 */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class BalanceSheetServiceTest {

    private BalanceSheetService balanceSheetService;
    private AccountDAO mockAccountDAO;
    private SplitDAO mockSplitDAO;

    @BeforeAll
    void setUpAll() {
        // 使用Mock对象进行单元测试
        mockAccountDAO = mock(AccountDAOImpl.class);
        mockSplitDAO = mock(SplitDAOImpl.class);

        balanceSheetService = new BalanceSheetServiceImpl();
        // 通过反射设置私有字段
        try {
            java.lang.reflect.Field accField = balanceSheetService.getClass().getDeclaredField("accountDAO");
            accField.setAccessible(true);
            accField.set(balanceSheetService, mockAccountDAO);

            java.lang.reflect.Field splitField = balanceSheetService.getClass().getDeclaredField("splitDAO");
            splitField.setAccessible(true);
            splitField.set(balanceSheetService, mockSplitDAO);
        } catch (Exception e) {
            fail("Failed to inject mock dependencies: " + e.getMessage());
        }
    }

    @BeforeEach
    void setUp() {
        // 重置Mock对象
        reset(mockAccountDAO, mockSplitDAO);
    }

    @Test
    @Order(1)
    void testGenerateBalanceSheetWithBalancedData() throws Exception {
        // 准备资产账户数据
        List<Account> assetAccounts = Arrays.asList(
            createAccount("ACC001", "现金", "ASSET", 5000.0f),
            createAccount("ACC002", "银行存款", "ASSET", 15000.0f),
            createAccount("ACC003", "应收账款", "ASSET", 8000.0f)
        );

        // 准备负债账户数据
        List<Account> liabilityAccounts = Arrays.asList(
            createAccount("ACC004", "应付账款", "LIABILITY", -7000.0f),
            createAccount("ACC005", "短期借款", "LIABILITY", -10000.0f)
        );

        // 准备权益账户数据
        List<Account> equityAccounts = Arrays.asList(
            createAccount("ACC006", "实收资本", "EQUITY", -10000.0f),
            createAccount("ACC007", "未分配利润", "EQUITY", -1000.0f)
        );

        // 模拟DAO行为
        when(mockAccountDAO.getByType("ASSET")).thenReturn(assetAccounts);
        when(mockAccountDAO.getByType("LIABILITY")).thenReturn(liabilityAccounts);
        when(mockAccountDAO.getByType("EQUITY")).thenReturn(equityAccounts);
        when(mockSplitDAO.sumByAccountId("ACC001")).thenReturn(5000.0);
        when(mockSplitDAO.sumByAccountId("ACC002")).thenReturn(15000.0);
        when(mockSplitDAO.sumByAccountId("ACC003")).thenReturn(8000.0);
        when(mockSplitDAO.sumByAccountId("ACC004")).thenReturn(-7000.0);
        when(mockSplitDAO.sumByAccountId("ACC005")).thenReturn(-10000.0);
        when(mockSplitDAO.sumByAccountId("ACC006")).thenReturn(-10000.0);
        when(mockSplitDAO.sumByAccountId("ACC007")).thenReturn(-1000.0);

        Date reportDate = new Date();

        // 执行测试
        Map<String, Object> balanceSheet = balanceSheetService.generateBalanceSheet(reportDate);

        // 验证结果
        assertNotNull(balanceSheet, "资产负债表不应为null");

        // 验证资产
        List<BalanceSheetItem> assets = (List<BalanceSheetItem>) balanceSheet.get("assets");
        assertEquals(3, assets.size(), "应该有3个资产项");
        float totalAssets = (Float) balanceSheet.get("totalAssets");
        assertEquals(28000.0f, totalAssets, 0.001, "总资产应该等于28000");

        // 验证负债
        List<BalanceSheetItem> liabilities = (List<BalanceSheetItem>) balanceSheet.get("liabilities");
        assertEquals(2, liabilities.size(), "应该有2个负债项");
        float totalLiabilities = (Float) balanceSheet.get("totalLiabilities");
        assertEquals(17000.0f, totalLiabilities, 0.001, "总负债应该等于17000");

        // 验证权益
        List<BalanceSheetItem> equities = (List<BalanceSheetItem>) balanceSheet.get("equities");
        assertEquals(2, equities.size(), "应该有2个权益项");
        float totalEquities = (Float) balanceSheet.get("totalEquities");
        assertEquals(11000.0f, totalEquities, 0.001, "总权益应该等于11000");

        // 验证资产负债表平衡
        assertTrue(Math.abs(totalAssets - (totalLiabilities + totalEquities)) < 0.001,
                  "资产负债表应该平衡：资产 = 负债 + 权益");
    }

    @Test
    @Order(2)
    void testGenerateBalanceSheetWithUnbalancedData() throws Exception {
        // 准备不平衡的数据
        List<Account> assetAccounts = Arrays.asList(
            createAccount("ACC001", "现金", "ASSET", 20000.0f)
        );

        List<Account> liabilityAccounts = Arrays.asList(
            createAccount("ACC002", "应付账款", "LIABILITY", -8000.0f)
        );

        List<Account> equityAccounts = Arrays.asList(
            createAccount("ACC003", "实收资本", "EQUITY", -10000.0f)
        );

        // 模拟DAO行为 - 总资产20000，总负债+权益18000（不平衡）
        when(mockAccountDAO.getByType("ASSET")).thenReturn(assetAccounts);
        when(mockAccountDAO.getByType("LIABILITY")).thenReturn(liabilityAccounts);
        when(mockAccountDAO.getByType("EQUITY")).thenReturn(equityAccounts);
        when(mockSplitDAO.sumByAccountId("ACC001")).thenReturn(Double.valueOf(20000.0f));
        when(mockSplitDAO.sumByAccountId("ACC002")).thenReturn(Double.valueOf(-8000.0f));
        when(mockSplitDAO.sumByAccountId("ACC003")).thenReturn(Double.valueOf(-10000.0f));

        Date reportDate = new Date();

        // 执行测试
        ServiceException exception = assertThrows(ServiceException.class, () -> {
            balanceSheetService.generateBalanceSheet(reportDate);
        }, "不平衡的资产负债表应该抛出ServiceException");

        assertTrue(exception.getMessage().contains("资产负债表不平衡"));
    }

    @Test
    @Order(3)
    void testGenerateBalanceSheetWithEmptyData() throws Exception {
        // 准备空数据
        when(mockAccountDAO.getByType("ASSET")).thenReturn(Collections.emptyList());
        when(mockAccountDAO.getByType("LIABILITY")).thenReturn(Collections.emptyList());
        when(mockAccountDAO.getByType("EQUITY")).thenReturn(Collections.emptyList());

        Date reportDate = new Date();

        // 执行测试
        Map<String, Object> balanceSheet = balanceSheetService.generateBalanceSheet(reportDate);

        // 验证结果
        assertNotNull(balanceSheet, "资产负债表不应为null");

        List<BalanceSheetItem> assets = (List<BalanceSheetItem>) balanceSheet.get("assets");
        List<BalanceSheetItem> liabilities = (List<BalanceSheetItem>) balanceSheet.get("liabilities");
        List<BalanceSheetItem> equities = (List<BalanceSheetItem>) balanceSheet.get("equities");

        assertTrue(assets.isEmpty(), "资产列表应该为空");
        assertTrue(liabilities.isEmpty(), "负债列表应该为空");
        assertTrue(equities.isEmpty(), "权益列表应该为空");

        float totalAssets = (Float) balanceSheet.get("totalAssets");
        float totalLiabilities = (Float) balanceSheet.get("totalLiabilities");
        float totalEquities = (Float) balanceSheet.get("totalEquities");

        assertEquals(0.0f, totalAssets, 0.001, "总资产应该为0");
        assertEquals(0.0f, totalLiabilities, 0.001, "总负债应该为0");
        assertEquals(0.0f, totalEquities, 0.001, "总权益应该为0");
    }

    @Test
    @Order(4)
    void testGenerateBalanceSheetWithNegativeAssets() throws Exception {
        // 准备有负余额的资产账户
        List<Account> assetAccounts = Arrays.asList(
            createAccount("ACC001", "现金", "ASSET", -5000.0f),  // 负现金余额异常
            createAccount("ACC002", "银行存款", "ASSET", 15000.0f)
        );

        List<Account> liabilityAccounts = Arrays.asList(
            createAccount("ACC003", "应付账款", "LIABILITY", -10000.0f)
        );

        // 模拟DAO行为
        when(mockAccountDAO.getByType("ASSET")).thenReturn(assetAccounts);
        when(mockAccountDAO.getByType("LIABILITY")).thenReturn(liabilityAccounts);
        when(mockAccountDAO.getByType("EQUITY")).thenReturn(Collections.emptyList());
        when(mockSplitDAO.sumByAccountId("ACC001")).thenReturn(Double.valueOf(-5000.0f));
        when(mockSplitDAO.sumByAccountId("ACC002")).thenReturn(Double.valueOf(15000.0f));
        when(mockSplitDAO.sumByAccountId("ACC003")).thenReturn(Double.valueOf(-10000.0f));

        Date reportDate = new Date();

        // 执行测试
        Map<String, Object> balanceSheet = balanceSheetService.generateBalanceSheet(reportDate);

        // 验证结果 - 负余额资产应该显示为0或特殊标记
        List<BalanceSheetItem> assets = (List<BalanceSheetItem>) balanceSheet.get("assets");
        BalanceSheetItem negativeAsset = assets.stream()
            .filter(item -> "ACC001".equals(item.getAccountId()))
            .findFirst()
            .orElse(null);

        assertNotNull(negativeAsset, "应该包含负余额资产");
        // 根据业务规则，负余额可能被调整为0或特殊处理
        // 这里假设负余额资产会被调整
    }

    @Test
    @Order(5)
    void testCalculateAccountBalances() throws Exception {
        // 准备测试数据
        List<Account> accounts = Arrays.asList(
            createAccount("ACC001", "现金", "ASSET", 0.0f),
            createAccount("ACC002", "应付账款", "LIABILITY", 0.0f)
        );

        // 模拟分录余额
        when(mockSplitDAO.sumByAccountId("ACC001")).thenReturn(Double.valueOf(10000.0f));
        when(mockSplitDAO.sumByAccountId("ACC002")).thenReturn(Double.valueOf(-5000.0f));

        // 通过反射调用私有方法
        try {
            java.lang.reflect.Method method = balanceSheetService.getClass()
                .getDeclaredMethod("calculateAccountBalances", List.class);
            method.setAccessible(true);

            @SuppressWarnings("unchecked")
            List<BalanceSheetItem> result = (List<BalanceSheetItem>) method.invoke(
                balanceSheetService, accounts);

            // 验证结果
            assertEquals(2, result.size(), "应该返回2个计算结果");

            BalanceSheetItem assetItem = result.stream()
                .filter(item -> "ACC001".equals(item.getAccountId()))
                .findFirst()
                .orElse(null);
            assertNotNull(assetItem);
            assertEquals(10000.0f, assetItem.getBalance(), 0.001, "资产余额应该为正");

            BalanceSheetItem liabilityItem = result.stream()
                .filter(item -> "ACC002".equals(item.getAccountId()))
                .findFirst()
                .orElse(null);
            assertNotNull(liabilityItem);
            assertEquals(5000.0f, liabilityItem.getBalance(), 0.001, "负债余额应该显示为绝对值");

        } catch (Exception e) {
            fail("Failed to test calculateAccountBalances: " + e.getMessage());
        }
    }

    void testgetAccountBalanceSummary() throws Exception {
        // 准备测试数据
        List<Account> assetAccounts = Arrays.asList(
                createAccount("ACC001", "流动资产", "ASSET", 10000.0f), // 去掉Kotlin命名参数
                createAccount("ACC002", "非流动资产", "ASSET", 20000.0f)
        );

        // 准备报表日期
        Date reportDate = new Date(); // 或指定具体日期，比如new SimpleDateFormat("yyyy-MM-dd").parse("2025-12-23")

        // 模拟DAO行为（同步日期参数）
        when(mockAccountDAO.getByType("ASSET")).thenReturn(assetAccounts);
        // 若sumByAccountId支持日期，则补充日期参数
        when(mockSplitDAO.sumByAccountId("ACC001", reportDate)).thenReturn(10000.0);
        when(mockSplitDAO.sumByAccountId("ACC002", reportDate)).thenReturn(20000.0);

        // 执行测试（传Date类型参数，统一返回值类型）
        Map<String, Object> summary = balanceSheetService.getAccountSummary(reportDate);

        // 验证结果（注意从Object转Float）
        assertNotNull(summary, "余额汇总不应为null");
        assertEquals(2, summary.size(), "应该包含2个账户");
        // 从Object强转为Float（或Double）
        assertEquals(10000.0f, (Float) summary.get("ACC001"), 0.001, "ACC001余额应该正确");
        assertEquals(20000.0f, (Float) summary.get("ACC002"), 0.001, "ACC002余额应该正确");

        // 验证DAO调用次数
        verify(mockAccountDAO, times(1)).getByType("ASSET");
        verify(mockSplitDAO, times(2)).sumByAccountId(anyString(), eq(reportDate)); // 补充日期参数的验证
    }

//    @Test
//    @Order(6)
//    void testGetAccountBalanceSummary() throws Exception {
//        // 准备测试数据
//        List<Account> assetAccounts = Arrays.asList(
//            createAccount("ACC001", "流动资产", "ASSET", 10000.0f),
//            createAccount("ACC002", "非流动资产", "ASSET", 20000.0f)
//        );
//
//        // 模拟DAO行为
//        when(mockAccountDAO.getByType("ASSET")).thenReturn(assetAccounts);
//        when(mockSplitDAO.sumByAccountId("ACC001")).thenReturn(Double.valueOf(10000.0f));
//        when(mockSplitDAO.sumByAccountId("ACC002")).thenReturn(Double.valueOf(20000.0f));
//
//        Date reportDate = new Date();
//
//        // 执行测试
//        Map<String, Float> summary = balanceSheetService.getAccountSummary("ASSET");
//
//        // 验证结果
//        assertNotNull(summary, "余额汇总不应为null");
//        assertEquals(2, summary.size(), "应该包含2个账户");
//        assertEquals(10000.0f, summary.get("ACC001"), 0.001, "ACC001余额应该正确");
//        assertEquals(20000.0f, summary.get("ACC002"), 0.001, "ACC002余额应该正确");
//
//        verify(mockAccountDAO, times(1)).getByType("ASSET");
//        verify(mockSplitDAO, times(2)).sumByAccountId(anyString());
//    }

    @Test
    @Order(7)
    void testValidateBalanceSheetIntegrity() throws Exception {
        // 测试平衡数据：封装资产、负债、权益到Map
        Map<String, Object> balancedData = new HashMap<>();
        balancedData.put("asset", 30000.0f); // 资产
        balancedData.put("liability", 20000.0f); // 负债
        balancedData.put("equity", 10000.0f); // 所有者权益
        assertTrue(balanceSheetService.validateBalance(balancedData),
                "平衡的资产负债表应该通过验证");

        // 测试不平衡数据：封装到Map
        Map<String, Object> unbalancedData = new HashMap<>();
        unbalancedData.put("asset", 30000.0f);
        unbalancedData.put("liability", 20000.0f);
        unbalancedData.put("equity", 9000.0f);
        assertFalse(balanceSheetService.validateBalance(unbalancedData),
                "不平衡的资产负债表应该验证失败");

        // 测试边界情况：全零数据封装到Map
        Map<String, Object> zeroData = new HashMap<>();
        zeroData.put("asset", 0.0f);
        zeroData.put("liability", 0.0f);
        zeroData.put("equity", 0.0f);
        assertTrue(balanceSheetService.validateBalance(zeroData),
                "全零资产负债表应该通过验证");
    }
//    void testValidateBalanceSheetIntegrity() throws Exception {
//        // 测试平衡数据
//        assertTrue(balanceSheetService.validateBalance(30000.0f, 20000.0f, 10000.0f),
//                  "平衡的资产负债表应该通过验证");
//
//        // 测试不平衡数据
//        assertFalse(balanceSheetService.validateBalance(30000.0f, 20000.0f, 9000.0f),
//                   "不平衡的资产负债表应该验证失败");
//
//        // 测试边界情况
//        assertTrue(balanceSheetService.validateBalance(0.0f, 0.0f, 0.0f),
//                  "全零资产负债表应该通过验证");
//    }

    // 辅助方法：创建Account对象
    private Account createAccount(String id, String name, String type, float balance) {
        Account account = new Account();
        account.setId(id);
        account.setName(name);
        account.setType(type);
        account.setBalance(balance);
        return account;
    }
}