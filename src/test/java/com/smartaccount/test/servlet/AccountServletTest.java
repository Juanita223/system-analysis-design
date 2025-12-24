package com.smartaccount.test.servlet;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.smartaccount.model.Account;
import com.smartaccount.service.AccountService;
import com.smartaccount.servlet.AccountServlet;
import org.junit.jupiter.api.*;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.*;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * AccountServlet测试类
 * 测试账户Servlet的HTTP请求处理
 */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class AccountServletTest {

    private AccountServlet accountServlet;
    private AccountService mockAccountService;
    private HttpServletRequest mockRequest;
    private HttpServletResponse mockResponse;
    private StringWriter responseWriter;
    private ObjectMapper objectMapper;

    @BeforeAll
    void setUpAll() {
        accountServlet = new AccountServlet();
        objectMapper = new ObjectMapper();
    }

    @BeforeEach
    void setUp() throws IOException {
        // 创建Mock对象
        mockAccountService = mock(com.smartaccount.service.AccountService.class);
        mockRequest = mock(HttpServletRequest.class);
        mockResponse = mock(HttpServletResponse.class);

        // 设置响应写入器
        responseWriter = new StringWriter();
        when(mockResponse.getWriter()).thenReturn(new PrintWriter(responseWriter));

        // 通过反射注入Mock服务
        try {
            java.lang.reflect.Field serviceField = accountServlet.getClass()
                .getDeclaredField("accountService");
            serviceField.setAccessible(true);
            serviceField.set(accountServlet, mockAccountService);
        } catch (Exception e) {
            fail("Failed to inject mock service: " + e.getMessage());
        }
    }

    @Test
    @Order(1)
    void testDoGetWithValidId() throws Exception {
        // 准备测试数据
        Account account = new Account();
        account.setId("1001");
        account.setName("现金");
        account.setType("ASSET");
        account.setBalance(10000.0f);

        // 模拟请求参数
        when(mockRequest.getPathInfo()).thenReturn("/1001");
        when(mockAccountService.getById("1001")).thenReturn(account);

        // 执行测试
        accountServlet.doGet(mockRequest, mockResponse);

        // 验证响应
        String responseContent = responseWriter.toString();
        Map<String, Object> responseMap = objectMapper.readValue(responseContent, Map.class);

        assertEquals(200, responseMap.get("code"));
        assertEquals("success", responseMap.get("message"));
        assertNotNull(responseMap.get("data"));

        verify(mockRequest, times(1)).getPathInfo();
        verify(mockAccountService, times(1)).getById("1001");
        verify(mockResponse, times(1)).setContentType("application/json;charset=UTF-8");
    }

    @Test
    @Order(2)
    void testDoGetWithInvalidId() throws Exception {
        // 模拟请求参数
        when(mockRequest.getPathInfo()).thenReturn("/9999");
        when(mockAccountService.getById("9999")).thenReturn(null);

        // 执行测试
        accountServlet.doGet(mockRequest, mockResponse);

        // 验证响应
        String responseContent = responseWriter.toString();
        Map<String, Object> responseMap = objectMapper.readValue(responseContent, Map.class);

        assertEquals(404, responseMap.get("code"));
        assertEquals("账户不存在", responseMap.get("message"));

        verify(mockAccountService, times(1)).getById("9999");
    }

    @Test
    @Order(3)
    void testDoGetWithoutId() throws Exception {
        // 准备测试数据
        List<Account> accounts = Arrays.asList(
            createAccount("1001", "现金", "ASSET", 10000.0f),
            createAccount("1002", "银行存款", "ASSET", 20000.0f)
        );

        // 模拟请求参数 - 获取所有账户
        when(mockRequest.getPathInfo()).thenReturn(null);
        when(mockAccountService.listAll()).thenReturn(accounts);

        // 执行测试
        accountServlet.doGet(mockRequest, mockResponse);

        // 验证响应
        String responseContent = responseWriter.toString();
        Map<String, Object> responseMap = objectMapper.readValue(responseContent, Map.class);

        assertEquals(200, responseMap.get("code"));
        assertEquals("success", responseMap.get("message"));
        assertNotNull(responseMap.get("data"));

        verify(mockAccountService, times(1)).listAll();
    }

    @Test
    @Order(4)
    void testDoPostWithValidAccount() throws Exception {
        // 准备请求数据
        String requestBody = "{\"id\":\"1003\",\"name\":\"测试账户\",\"type\":\"ASSET\",\"parentId\":null,\"balance\":5000.0}";
        BufferedReader reader = new BufferedReader(new StringReader(requestBody));
        when(mockRequest.getReader()).thenReturn(reader);

        // 模拟服务层成功
        when(mockAccountService.addAccount(any(Account.class))).thenReturn(true);

        // 执行测试
        accountServlet.doPost(mockRequest, mockResponse);

        // 验证响应
        String responseContent = responseWriter.toString();
        Map<String, Object> responseMap = objectMapper.readValue(responseContent, Map.class);

        assertEquals(200, responseMap.get("code"));
        assertEquals("账户创建成功", responseMap.get("message"));

        verify(mockAccountService, times(1)).addAccount(any(Account.class));
        verify(mockResponse, times(1)).setStatus(HttpServletResponse.SC_OK);
    }

    @Test
    @Order(5)
    void testDoPostWithInvalidData() throws Exception {
        // 准备无效请求数据 - 缺少必要字段
        String requestBody = "{\"name\":\"测试账户\"}"; // 缺少id和type
        BufferedReader reader = new BufferedReader(new StringReader(requestBody));
        when(mockRequest.getReader()).thenReturn(reader);

        // 执行测试
        accountServlet.doPost(mockRequest, mockResponse);

        // 验证响应
        String responseContent = responseWriter.toString();
        Map<String, Object> responseMap = objectMapper.readValue(responseContent, Map.class);

        assertEquals(400, responseMap.get("code"));
        assertTrue(responseMap.get("message").toString().contains("必填字段"));

        verify(mockAccountService, never()).addAccount(any(Account.class));
        verify(mockResponse, times(1)).setStatus(HttpServletResponse.SC_BAD_REQUEST);
    }

    @Test
    @Order(6)
    void testDoPostWithDuplicateAccount() throws Exception {
        // 准备请求数据
        String requestBody = "{\"id\":\"1001\",\"name\":\"重复账户\",\"type\":\"ASSET\",\"parentId\":null,\"balance\":0.0}";
        BufferedReader reader = new BufferedReader(new StringReader(requestBody));
        when(mockRequest.getReader()).thenReturn(reader);

        // 模拟服务层抛出异常（重复账户）
        when(mockAccountService.addAccount(any(Account.class)))
            .thenThrow(new com.smartaccount.exception.ServiceException("账户ID已存在"));

        // 执行测试
        accountServlet.doPost(mockRequest, mockResponse);

        // 验证响应
        String responseContent = responseWriter.toString();
        Map<String, Object> responseMap = objectMapper.readValue(responseContent, Map.class);

        assertEquals(400, responseMap.get("code"));
        assertEquals("账户ID已存在", responseMap.get("message"));

        verify(mockAccountService, times(1)).addAccount(any(Account.class));
        verify(mockResponse, times(1)).setStatus(HttpServletResponse.SC_BAD_REQUEST);
    }

    @Test
    @Order(7)
    void testDoPutWithValidAccount() throws Exception {
        // 准备请求数据
        String requestBody = "{\"id\":\"1001\",\"name\":\"更新后的现金\",\"type\":\"ASSET\",\"parentId\":null,\"balance\":15000.0}";
        BufferedReader reader = new BufferedReader(new StringReader(requestBody));
        when(mockRequest.getReader()).thenReturn(reader);
        when(mockRequest.getPathInfo()).thenReturn("/1001");

        // 模拟服务层成功
        when(mockAccountService.updateAccount(any(Account.class))).thenReturn(true);

        // 执行测试
        accountServlet.doUpdate(mockRequest, mockResponse);

        // 验证响应
        String responseContent = responseWriter.toString();
        Map<String, Object> responseMap = objectMapper.readValue(responseContent, Map.class);

        assertEquals(200, responseMap.get("code"));
        assertEquals("账户更新成功", responseMap.get("message"));

        verify(mockAccountService, times(1)).updateAccount(any(Account.class));
        verify(mockResponse, times(1)).setStatus(HttpServletResponse.SC_OK);
    }

    @Test
    @Order(8)
    void testDoPutWithoutId() throws Exception {
        // 模拟请求 - 缺少账户ID
        when(mockRequest.getPathInfo()).thenReturn(null);

        // 执行测试
        accountServlet.doUpdate(mockRequest, mockResponse);

        // 验证响应
        String responseContent = responseWriter.toString();
        Map<String, Object> responseMap = objectMapper.readValue(responseContent, Map.class);

        assertEquals(400, responseMap.get("code"));
        assertEquals("缺少账户ID", responseMap.get("message"));

        verify(mockAccountService, never()).updateAccount(any(Account.class));
        verify(mockResponse, times(1)).setStatus(HttpServletResponse.SC_BAD_REQUEST);
    }

    @Test
    @Order(9)
    void testDoDeleteWithValidId() throws Exception {
        // 模拟请求参数
        when(mockRequest.getPathInfo()).thenReturn("/1001");
        when(mockAccountService.deleteAccount("1001")).thenReturn(true);

        // 执行测试
        accountServlet.doDelete(mockRequest, mockResponse);

        // 验证响应
        String responseContent = responseWriter.toString();
        Map<String, Object> responseMap = objectMapper.readValue(responseContent, Map.class);

        assertEquals(200, responseMap.get("code"));
        assertEquals("账户删除成功", responseMap.get("message"));

        verify(mockAccountService, times(1)).deleteAccount("1001");
        verify(mockResponse, times(1)).setStatus(HttpServletResponse.SC_OK);
    }

    @Test
    @Order(10)
    void testDoDeleteWithNonExistentId() throws Exception {
        // 模拟请求参数
        when(mockRequest.getPathInfo()).thenReturn("/9999");
        when(mockAccountService.deleteAccount("9999")).thenReturn(false);

        // 执行测试
        accountServlet.doDelete(mockRequest, mockResponse);

        // 验证响应
        String responseContent = responseWriter.toString();
        Map<String, Object> responseMap = objectMapper.readValue(responseContent, Map.class);

        assertEquals(404, responseMap.get("code"));
        assertEquals("账户不存在", responseMap.get("message"));

        verify(mockAccountService, times(1)).deleteAccount("9999");
        verify(mockResponse, times(1)).setStatus(HttpServletResponse.SC_NOT_FOUND);
    }

    @Test
    @Order(11)
    void testDoDeleteWithoutId() throws Exception {
        // 模拟请求 - 缺少账户ID
        when(mockRequest.getPathInfo()).thenReturn(null);

        // 执行测试
        accountServlet.doDelete(mockRequest, mockResponse);

        // 验证响应
        String responseContent = responseWriter.toString();
        Map<String, Object> responseMap = objectMapper.readValue(responseContent, Map.class);

        assertEquals(400, responseMap.get("code"));
        assertEquals("缺少账户ID", responseMap.get("message"));

        verify(mockAccountService, never()).deleteAccount(anyString());
        verify(mockResponse, times(1)).setStatus(HttpServletResponse.SC_BAD_REQUEST);
    }

    @Test
    @Order(12)
    void testDoGetAccountHierarchy() throws Exception {
        // 准备测试数据
        List<Account> hierarchy = Arrays.asList(
            createAccount("1", "资产", "ASSET", 0.0f),
            createAccount("11", "流动资产", "ASSET", 10000.0f),
            createAccount("111", "现金", "ASSET", 5000.0f)
        );

        // 模拟请求 - 获取账户层次结构
        when(mockRequest.getPathInfo()).thenReturn("/hierarchy");
        when(mockAccountService.getAccountHierarchy()).thenReturn(hierarchy);

        // 执行测试
        accountServlet.doGet(mockRequest, mockResponse);

        // 验证响应
        String responseContent = responseWriter.toString();
        Map<String, Object> responseMap = objectMapper.readValue(responseContent, Map.class);

        assertEquals(200, responseMap.get("code"));
        assertEquals("success", responseMap.get("message"));
        assertNotNull(responseMap.get("data"));

        verify(mockAccountService, times(1)).getAccountHierarchy();
    }

    @Test
    @Order(13)
    void testDoGetAccountsByType() throws Exception {
        // 准备测试数据
        List<Account> assetAccounts = Arrays.asList(
            createAccount("1001", "现金", "ASSET", 5000.0f),
            createAccount("1002", "银行存款", "ASSET", 15000.0f)
        );

        // 模拟请求参数
        when(mockRequest.getParameter("type")).thenReturn("ASSET");
        when(mockAccountService.getAccountsByType("ASSET")).thenReturn(assetAccounts);

        // 执行测试
        accountServlet.doGet(mockRequest, mockResponse);

        // 验证响应
        String responseContent = responseWriter.toString();
        Map<String, Object> responseMap = objectMapper.readValue(responseContent, Map.class);

        assertEquals(200, responseMap.get("code"));
        assertEquals("success", responseMap.get("message"));
        assertNotNull(responseMap.get("data"));

        verify(mockAccountService, times(1)).getAccountsByType("ASSET");
        verify(mockRequest, times(1)).getParameter("type");
    }

    @Test
    @Order(14)
    void testHandleJsonParseException() throws Exception {
        // 准备无效JSON数据
        String requestBody = "{\"id\":\"1001\",\"name\":\"test\" invalid json}";
        BufferedReader reader = new BufferedReader(new StringReader(requestBody));
        when(mockRequest.getReader()).thenReturn(reader);

        // 执行测试
        accountServlet.doPost(mockRequest, mockResponse);

        // 验证响应
        String responseContent = responseWriter.toString();
        Map<String, Object> responseMap = objectMapper.readValue(responseContent, Map.class);

        assertEquals(400, responseMap.get("code"));
        assertTrue(responseMap.get("message").toString().contains("JSON解析错误"));

        verify(mockAccountService, never()).addAccount(any(Account.class));
        verify(mockResponse, times(1)).setStatus(HttpServletResponse.SC_BAD_REQUEST);
    }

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