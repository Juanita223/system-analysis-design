package com.smartaccount.test.servlet;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.smartaccount.model.Split;
import com.smartaccount.model.Transaction;
import com.smartaccount.service.TransactionService;
import com.smartaccount.servlet.TransactionServlet;
import org.junit.jupiter.api.*;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.*;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * TransactionServlet测试类
 * 测试交易Servlet的HTTP请求处理
 */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class TransactionServletTest {

    private TransactionServlet transactionServlet;
    private TransactionService mockTransactionService;
    private HttpServletRequest mockRequest;
    private HttpServletResponse mockResponse;
    private StringWriter responseWriter;
    private ObjectMapper objectMapper;

    @BeforeAll
    void setUpAll() {
        transactionServlet = new TransactionServlet();
        objectMapper = new ObjectMapper();
    }

    @BeforeEach
    void setUp() throws IOException {
        // 创建Mock对象
        mockTransactionService = mock(com.smartaccount.service.TransactionService.class);
        mockRequest = mock(HttpServletRequest.class);
        mockResponse = mock(HttpServletResponse.class);

        // 设置响应写入器
        responseWriter = new StringWriter();
        when(mockResponse.getWriter()).thenReturn(new PrintWriter(responseWriter));

        // 通过反射注入Mock服务
        try {
            java.lang.reflect.Field serviceField = transactionServlet.getClass()
                .getDeclaredField("transactionService");
            serviceField.setAccessible(true);
            serviceField.set(transactionServlet, mockTransactionService);
        } catch (Exception e) {
            fail("Failed to inject mock service: " + e.getMessage());
        }
    }

    @Test
    @Order(1)
    void testDoGetTransactionWithId() throws Exception {
        // 准备测试数据
        Transaction transaction = createTransaction("TXN001", "测试交易");
        Map<String, Object> transactionWithSplits = new HashMap<>();
        transactionWithSplits.put("transaction", transaction);
        transactionWithSplits.put("splits", Arrays.asList());

        // 模拟请求参数
        when(mockRequest.getPathInfo()).thenReturn("/TXN001");
        when(mockTransactionService.getTransactionWithSplits("TXN001")).thenReturn(transactionWithSplits);

        // 执行测试
        transactionServlet.doGet(mockRequest, mockResponse);

        // 验证响应
        String responseContent = responseWriter.toString();
        Map<String, Object> responseMap = objectMapper.readValue(responseContent, Map.class);

        assertEquals(200, responseMap.get("code"));
        assertEquals("success", responseMap.get("message"));
        assertNotNull(responseMap.get("data"));

        verify(mockRequest, times(1)).getPathInfo();
        verify(mockTransactionService, times(1)).getTransactionWithSplits("TXN001");
    }

    @Test
    @Order(2)
    void testlistAll() throws Exception {
        // 准备测试数据
        List<Transaction> transactions = Arrays.asList(
            createTransaction("TXN001", "交易1"),
            createTransaction("TXN002", "交易2")
        );

        // 模拟请求参数 - 获取所有交易
        when(mockRequest.getPathInfo()).thenReturn(null);
        when(mockTransactionService.listAll()).thenReturn(transactions);

        // 执行测试
        transactionServlet.doGet(mockRequest, mockResponse);

        // 验证响应
        String responseContent = responseWriter.toString();
        Map<String, Object> responseMap = objectMapper.readValue(responseContent, Map.class);

        assertEquals(200, responseMap.get("code"));
        assertEquals("success", responseMap.get("message"));
        assertNotNull(responseMap.get("data"));

        verify(mockTransactionService, times(1)).listAll();
    }

    @Test
    @Order(3)
    void testDoPostWithValidTransaction() throws Exception {
        // 准备请求数据
        String requestBody = "{"
            + "\"transaction\":{"
            + "\"id\":\"TXN003\","
            + "\"bookId\":\"BOOK001\","
            + "\"description\":\"新交易\","
            + "\"currency\":\"CNY\""
            + "},"
            + "\"splits\":["
            + "{\"accountId\":\"ACC001\",\"amount\":1000.0},"
            + "{\"accountId\":\"ACC002\",\"amount\":-1000.0}"
            + "]}";
        BufferedReader reader = new BufferedReader(new StringReader(requestBody));
        when(mockRequest.getReader()).thenReturn(reader);

        // 模拟服务层成功
        when(mockTransactionService.createTransaction(any(Transaction.class), any(List.class))).thenReturn(true);

        // 执行测试
        transactionServlet.doPost(mockRequest, mockResponse);

        // 验证响应
        String responseContent = responseWriter.toString();
        Map<String, Object> responseMap = objectMapper.readValue(responseContent, Map.class);

        assertEquals(200, responseMap.get("code"));
        assertEquals("交易创建成功", responseMap.get("message"));

        verify(mockTransactionService, times(1)).createTransaction(any(Transaction.class), any(List.class));
        verify(mockResponse, times(1)).setStatus(HttpServletResponse.SC_OK);
    }

    @Test
    @Order(4)
    void testDoPostWithUnbalancedSplits() throws Exception {
        // 准备不平衡的请求数据
        String requestBody = "{"
            + "\"transaction\":{"
            + "\"id\":\"TXN004\","
            + "\"bookId\":\"BOOK001\","
            + "\"description\":\"不平衡交易\","
            + "\"currency\":\"CNY\""
            + "},"
            + "\"splits\":["
            + "{\"accountId\":\"ACC001\",\"amount\":1000.0},"
            + "{\"accountId\":\"ACC002\",\"amount\":-800.0}"  // 不平衡
            + "]}";
        BufferedReader reader = new BufferedReader(new StringReader(requestBody));
        when(mockRequest.getReader()).thenReturn(reader);

        // 模拟服务层抛出异常
        when(mockTransactionService.createTransaction(any(Transaction.class), any(List.class)))
            .thenThrow(new com.smartaccount.exception.ServiceException("交易分录不平衡"));

        // 执行测试
        transactionServlet.doPost(mockRequest, mockResponse);

        // 验证响应
        String responseContent = responseWriter.toString();
        Map<String, Object> responseMap = objectMapper.readValue(responseContent, Map.class);

        assertEquals(400, responseMap.get("code"));
        assertEquals("交易分录不平衡", responseMap.get("message"));

        verify(mockTransactionService, times(1)).createTransaction(any(Transaction.class), any(List.class));
        verify(mockResponse, times(1)).setStatus(HttpServletResponse.SC_BAD_REQUEST);
    }

    @Test
    @Order(5)
    void testDoPostWithInvalidData() throws Exception {
        // 准备无效请求数据 - 缺少必要字段
        String requestBody = "{\"transaction\":{\"id\":\"TXN005\"}}"; // 缺少bookId
        BufferedReader reader = new BufferedReader(new StringReader(requestBody));
        when(mockRequest.getReader()).thenReturn(reader);

        // 执行测试
        transactionServlet.doPost(mockRequest, mockResponse);

        // 验证响应
        String responseContent = responseWriter.toString();
        Map<String, Object> responseMap = objectMapper.readValue(responseContent, Map.class);

        assertEquals(400, responseMap.get("code"));
        assertTrue(responseMap.get("message").toString().contains("必填字段"));

        verify(mockTransactionService, never()).createTransaction(any(Transaction.class), any(List.class));
    }

    @Test
    @Order(6)
    void testDoPutWithValidTransaction() throws Exception {
        // 准备请求数据
        String requestBody = "{"
            + "\"transaction\":{"
            + "\"id\":\"TXN006\","
            + "\"bookId\":\"BOOK001\","
            + "\"description\":\"更新后的交易\","
            + "\"currency\":\"CNY\""
            + "},"
            + "\"splits\":["
            + "{\"accountId\":\"ACC001\",\"amount\":2000.0},"
            + "{\"accountId\":\"ACC002\",\"amount\":-2000.0}"
            + "]}";
        BufferedReader reader = new BufferedReader(new StringReader(requestBody));
        when(mockRequest.getReader()).thenReturn(reader);
        when(mockRequest.getPathInfo()).thenReturn("/TXN006");

        // 模拟服务层成功
        when(mockTransactionService.updateTransaction(any(Transaction.class), any(List.class))).thenReturn(true);

        // 执行测试
        transactionServlet.doUpdate(mockRequest, mockResponse);

        // 验证响应
        String responseContent = responseWriter.toString();
        Map<String, Object> responseMap = objectMapper.readValue(responseContent, Map.class);

        assertEquals(200, responseMap.get("code"));
        assertEquals("交易更新成功", responseMap.get("message"));

        verify(mockTransactionService, times(1)).updateTransaction(any(Transaction.class), any(List.class));
        verify(mockResponse, times(1)).setStatus(HttpServletResponse.SC_OK);
    }

    @Test
    @Order(7)
    void testDoDeleteWithValidId() throws Exception {
        // 模拟请求参数
        when(mockRequest.getPathInfo()).thenReturn("/TXN007");
        when(mockTransactionService.deleteTransaction("TXN007")).thenReturn(true);

        // 执行测试
        transactionServlet.doDelete(mockRequest, mockResponse);

        // 验证响应
        String responseContent = responseWriter.toString();
        Map<String, Object> responseMap = objectMapper.readValue(responseContent, Map.class);

        assertEquals(200, responseMap.get("code"));
        assertEquals("交易删除成功", responseMap.get("message"));

        verify(mockTransactionService, times(1)).deleteTransaction("TXN007");
        verify(mockResponse, times(1)).setStatus(HttpServletResponse.SC_OK);
    }

    @Test
    @Order(8)
    void testDoDeleteWithNonExistentId() throws Exception {
        // 模拟请求参数
        when(mockRequest.getPathInfo()).thenReturn("/NONEXISTENT");
        when(mockTransactionService.deleteTransaction("NONEXISTENT")).thenReturn(false);

        // 执行测试
        transactionServlet.doDelete(mockRequest, mockResponse);

        // 验证响应
        String responseContent = responseWriter.toString();
        Map<String, Object> responseMap = objectMapper.readValue(responseContent, Map.class);

        assertEquals(404, responseMap.get("code"));
        assertEquals("交易不存在", responseMap.get("message"));

        verify(mockTransactionService, times(1)).deleteTransaction("NONEXISTENT");
        verify(mockResponse, times(1)).setStatus(HttpServletResponse.SC_NOT_FOUND);
    }

    @Test
    @Order(9)
    void testlistByBookId() throws Exception {
        // 准备测试数据
        List<Transaction> transactions = Arrays.asList(
            createTransaction("TXN008", "账本交易1"),
            createTransaction("TXN009", "账本交易2")
        );

        // 模拟请求参数
        when(mockRequest.getParameter("bookId")).thenReturn("BOOK001");
        when(mockTransactionService.listByBookId("BOOK001")).thenReturn(transactions);

        // 执行测试
        transactionServlet.doGet(mockRequest, mockResponse);

        // 验证响应
        String responseContent = responseWriter.toString();
        Map<String, Object> responseMap = objectMapper.readValue(responseContent, Map.class);

        assertEquals(200, responseMap.get("code"));
        assertEquals("success", responseMap.get("message"));
        assertNotNull(responseMap.get("data"));

        verify(mockTransactionService, times(1)).listByBookId("BOOK001");
        verify(mockRequest, times(1)).getParameter("bookId");
    }

    @Test
    @Order(10)
    void testDoGetTransactionsByDateRange() throws Exception {
        // 1. 准备测试数据
        List<Transaction> transactions = Arrays.asList(
                createTransaction("TXN010", "日期范围交易1"),
                createTransaction("TXN011", "日期范围交易2")
        );
        String testBookId = "BOOK001"; // 补充账簿ID测试数据


        // 2. 模拟请求参数（新增bookId的参数模拟）
        when(mockRequest.getParameter("bookId")).thenReturn(testBookId); // 模拟账簿ID参数
        when(mockRequest.getParameter("startDate")).thenReturn("2024-01-01");
        when(mockRequest.getParameter("endDate")).thenReturn("2024-01-31");


        // 3. 调整Mock方法为listByBookIdAndDate（匹配目标方法的3个参数）
        when(mockTransactionService.listByBookIdAndDate(
                eq(testBookId), // 匹配账簿ID
                any(Date.class), // 匹配开始日期
                any(Date.class)  // 匹配结束日期
        )).thenReturn(transactions);


        // 4. 执行测试
        transactionServlet.doGet(mockRequest, mockResponse);


        // 5. 验证响应
        String responseContent = responseWriter.toString();
        Map<String, Object> responseMap = objectMapper.readValue(responseContent, Map.class);

        assertEquals(200, responseMap.get("code"));
        assertEquals("success", responseMap.get("message"));
        assertNotNull(responseMap.get("data"));


        // 6. 验证方法调用（调整为listByBookIdAndDate，含3个参数）
        verify(mockTransactionService, times(1)).listByBookIdAndDate(
                eq(testBookId),
                any(Date.class),
                any(Date.class)
        );
        verify(mockRequest, times(1)).getParameter("bookId"); // 验证bookId参数获取
        verify(mockRequest, times(1)).getParameter("startDate");
        verify(mockRequest, times(1)).getParameter("endDate");
    }

//    @Test
//    @Order(10)
//    void testDoGetTransactionsByDateRange() throws Exception {
//        // 准备测试数据
//        List<Transaction> transactions = Arrays.asList(
//            createTransaction("TXN010", "日期范围交易1"),
//            createTransaction("TXN011", "日期范围交易2")
//        );
//
//        // 模拟请求参数
//        when(mockRequest.getParameter("startDate")).thenReturn("2024-01-01");
//        when(mockRequest.getParameter("endDate")).thenReturn("2024-01-31");
//        when(mockTransactionService.getTransactionsByDateRange(any(Date.class), any(Date.class)))
//            .thenReturn(transactions);
//
//        // 执行测试
//        transactionServlet.doGet(mockRequest, mockResponse);
//
//        // 验证响应
//        String responseContent = responseWriter.toString();
//        Map<String, Object> responseMap = objectMapper.readValue(responseContent, Map.class);
//
//        assertEquals(200, responseMap.get("code"));
//        assertEquals("success", responseMap.get("message"));
//        assertNotNull(responseMap.get("data"));
//
//        verify(mockTransactionService, times(1)).getTransactionsByDateRange(any(Date.class), any(Date.class));
//        verify(mockRequest, times(1)).getParameter("startDate");
//        verify(mockRequest, times(1)).getParameter("endDate");
//    }

    @Test
    @Order(11)
    void testValidateTransactionStructure() throws Exception {
        // 测试有效交易结构
        String validJson = "{"
            + "\"transaction\":{\"id\":\"TXN012\",\"bookId\":\"BOOK001\"},"
            + "\"splits\":[{\"accountId\":\"ACC001\",\"amount\":1000.0}]"
            + "}";

        // 通过反射调用验证方法
        try {
            java.lang.reflect.Method method = transactionServlet.getClass()
                .getDeclaredMethod("validateTransactionStructure", String.class);
            method.setAccessible(true);

            // 应该不抛出异常
            method.invoke(transactionServlet, validJson);

        } catch (Exception e) {
            // 检查是否是InvocationTargetException，如果是，检查其cause
            if (e.getCause() instanceof com.smartaccount.exception.ServiceException) {
                fail("Valid transaction structure should not throw exception");
            }
        }
    }

    @Test
    @Order(12)
    void testHandleInvalidDateParameter() throws Exception {
        // 模拟无效日期参数
        when(mockRequest.getParameter("startDate")).thenReturn("invalid-date");
        when(mockRequest.getParameter("endDate")).thenReturn("2024-01-31");

        // 执行测试
        transactionServlet.doGet(mockRequest, mockResponse);

        // 验证响应
        String responseContent = responseWriter.toString();
        Map<String, Object> responseMap = objectMapper.readValue(responseContent, Map.class);

        assertEquals(400, responseMap.get("code"));
        assertTrue(responseMap.get("message").toString().contains("日期格式错误"));

        verify(mockResponse, times(1)).setStatus(HttpServletResponse.SC_BAD_REQUEST);
    }

    // 辅助方法：创建Transaction对象
    private Transaction createTransaction(String id, String description) {
        Transaction transaction = new Transaction();
        transaction.setId(id);
        transaction.setBookId("BOOK001");
        transaction.setDescription(description);
        transaction.setDate(new Date());
        return transaction;
    }
}