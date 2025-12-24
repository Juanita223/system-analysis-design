package com.smartaccount.servlet;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.smartaccount.exception.ServiceException;
import com.smartaccount.model.Account;
import com.smartaccount.service.AccountService;
import com.smartaccount.service.impl.AccountServiceImpl;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

/**
 * 账户管理Servlet（优化版）
 * <p>
 * 处理账户相关的HTTP请求，继承BaseServlet获得通用的JSON处理和异常处理能力
 * 支持账户的增删改查操作，符合RESTful API设计规范
 * </p>
 *
 * @author SmartAccount Team
 * @version 2.0
 * @since 2024-01-01
 */
public class AccountServletOptimized extends BaseServlet {

    private static final long serialVersionUID = 1L;
    private static final Logger logger = LogManager.getLogger(AccountServletOptimized.class);

    /**
     * 账户服务接口
     */
    private final AccountService accountService;

    /**
     * 构造函数
     * 初始化账户服务实例
     */
    public AccountServletOptimized() {
        this.accountService = new AccountServiceImpl();
    }

    /**
     * 处理HTTP请求的核心方法
     *
     * @param httpRequest  HTTP请求对象
     * @param httpResponse HTTP响应对象
     * @param httpMethod   HTTP方法类型
     * @throws Exception 处理过程中可能抛出的异常
     */
    @Override
    protected void handleRequest(HttpServletRequest httpRequest,
                                HttpServletResponse httpResponse,
                                String httpMethod) throws Exception {

        String pathParameter = getPathParameter(httpRequest);

        switch (httpMethod) {
            case "GET":
                handleGetRequest(httpRequest, httpResponse, pathParameter);
                break;
            case "POST":
                handlePostRequest(httpRequest, httpResponse, pathParameter);
                break;
            case "PUT":
                handlePutRequest(httpRequest, httpResponse, pathParameter);
                break;
            case "DELETE":
                handleDeleteRequest(httpRequest, httpResponse, pathParameter);
                break;
            default:
                sendErrorResponse(httpResponse, HttpServletResponse.SC_METHOD_NOT_ALLOWED,
                        "不支持的HTTP方法: " + httpMethod);
        }
    }

    /**
     * 处理GET请求
     * <p>
     * 支持以下几种GET操作：
     * - GET /account/ - 获取所有账户
     * - GET /account/{id} - 获取指定ID的账户
     * - GET /account/hierarchy - 获取账户层次��构
     * - GET /account/?type=ASSET - 按类型查询账户
     * </p>
     *
     * @param httpRequest    HTTP请求对象
     * @param httpResponse   HTTP响应对象
     * @param pathParameter 路径参数
     * @throws IOException 如果响应写入失败
     */
    private void handleGetRequest(HttpServletRequest httpRequest,
                                  HttpServletResponse httpResponse,
                                  String pathParameter) throws IOException {

        // 处理层次结构查询
        if ("hierarchy".equals(pathParameter)) {
            handleGetHierarchy(httpResponse);
            return;
        }

        // 处理按类型查询
        String accountType = httpRequest.getParameter("type");
        if (accountType != null && !accountType.trim().isEmpty()) {
            handleGetByType(httpResponse, accountType);
            return;
        }

        // 处理按ID查询或获取所有账户
        if (pathParameter != null && !pathParameter.trim().isEmpty()) {
            handleGetById(httpResponse, pathParameter);
        } else {
            handleGetAll(httpResponse);
        }
    }

    /**
     * 获取所有账户
     *
     * @param httpResponse HTTP响应对象
     * @throws IOException 如果响应写入失败
     */
    private void handleGetAll(HttpServletResponse httpResponse) throws IOException {
        try {
            List<Account> accountList = accountService.listAll();
            sendSuccessResponse(httpResponse, accountList);
        } catch (ServiceException serviceException) {
            logger.error("Failed to get all accounts", serviceException);
            sendErrorResponse(httpResponse, HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "获取账户列表失败: " + serviceException.getMessage());
        }
    }

    /**
     * 根据ID获取账户
     *
     * @param httpResponse HTTP响应对象
     * @param accountId     账户ID
     * @throws IOException 如果响应写入失败
     */
    private void handleGetById(HttpServletResponse httpResponse, String accountId) throws IOException {
        try {
            Account account = accountService.getById(accountId);
            if (account != null) {
                sendSuccessResponse(httpResponse, account);
            } else {
                sendErrorResponse(httpResponse, HttpServletResponse.SC_NOT_FOUND, "账户不存在");
            }
        } catch (ServiceException serviceException) {
            logger.error("Failed to get account by id: {}", accountId, serviceException);
            sendErrorResponse(httpResponse, HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "获取账户失败: " + serviceException.getMessage());
        }
    }

    /**
     * 根据类型获取账户
     *
     * @param httpResponse HTTP响应对象
     * @param accountType  账户类型
     * @throws IOException 如果响应写入失败
     */
    private void handleGetByType(HttpServletResponse httpResponse, String accountType) throws IOException {
        try {
            List<Account> accountList = accountService.getAccountsByType(accountType);
            sendSuccessResponse(httpResponse, accountList);
        } catch (ServiceException serviceException) {
            logger.error("Failed to get accounts by type: {}", accountType, serviceException);
            sendErrorResponse(httpResponse, HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "按类型查询账户失败: " + serviceException.getMessage());
        }
    }

    /**
     * 获取账户层次结构
     *
     * @param httpResponse HTTP响应对象
     * @throws IOException 如果响应写入失败
     */
    private void handleGetHierarchy(HttpServletResponse httpResponse) throws IOException {
        try {
            List<Account> hierarchy = accountService.getAccountHierarchy();
            sendSuccessResponse(httpResponse, hierarchy);
        } catch (ServiceException serviceException) {
            logger.error("Failed to get account hierarchy", serviceException);
            sendErrorResponse(httpResponse, HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "获取账户层次结构失败: " + serviceException.getMessage());
        }
    }

    /**
     * 处理POST请求
     * <p>
     * 创建新账户
     * </p>
     *
     * @param httpRequest    HTTP请求对象
     * @param httpResponse   HTTP响应对象
     * @param pathParameter 路径参数
     * @throws IOException 如果响应处理失败
     */
    private void handlePostRequest(HttpServletRequest httpRequest,
                                   HttpServletResponse httpResponse,
                                   String pathParameter) throws IOException {

        try {
            String requestBody = readRequestBody(httpRequest);
            Account account = parseJson(requestBody, Account.class);

            // 验证必要字段
            validateAccountForCreate(account);

            boolean success = accountService.addAccount(account);
            if (success) {
                sendSuccessResponse(httpResponse, "账户创建成功", account);
            } else {
                sendErrorResponse(httpResponse, HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                        "账户创建失败");
            }

        } catch (IOException ioException) {
            logger.error("Failed to parse account data", ioException);
            sendErrorResponse(httpResponse, HttpServletResponse.SC_BAD_REQUEST,
                    "请求体格式错误");
        } catch (IllegalArgumentException illegalArgumentException) {
            logger.error("Invalid account data", illegalArgumentException);
            sendErrorResponse(httpResponse, HttpServletResponse.SC_BAD_REQUEST,
                    illegalArgumentException.getMessage());
        }
    }

    /**
     * 处理PUT请求
     * <p>
     * 更新现有账户
     * </p>
     *
     * @param httpRequest    HTTP请求对象
     * @param httpResponse   HTTP响应对象
     * @param pathParameter 路径参数（账户ID）
     * @throws IOException 如果响应处理失败
     */
    private void handlePutRequest(HttpServletRequest httpRequest,
                                  HttpServletResponse httpResponse,
                                  String pathParameter) throws IOException {

        if (pathParameter == null || pathParameter.trim().isEmpty()) {
            sendErrorResponse(httpResponse, HttpServletResponse.SC_BAD_REQUEST,
                    "缺少账户ID");
            return;
        }

        try {
            String requestBody = readRequestBody(httpRequest);
            Account account = parseJson(requestBody, Account.class);

            // 设置账户ID
            account.setId(pathParameter);

            // 验证账户数据
            validateAccountForUpdate(account);

            boolean success = accountService.updateAccount(account);
            if (success) {
                sendSuccessResponse(httpResponse, "账户更新成功", account);
            } else {
                sendErrorResponse(httpResponse, HttpServletResponse.SC_NOT_FOUND,
                        "账户不存在");
            }

        } catch (IOException ioException) {
            logger.error("Failed to parse account data", ioException);
            sendErrorResponse(httpResponse, HttpServletResponse.SC_BAD_REQUEST,
                    "请求体格式错误");
        } catch (IllegalArgumentException illegalArgumentException) {
            logger.error("Invalid account data", illegalArgumentException);
            sendErrorResponse(httpResponse, HttpServletResponse.SC_BAD_REQUEST,
                    illegalArgumentException.getMessage());
        }
    }

    /**
     * 处理DELETE请求
     * <p>
     * 删除指定ID的账户
     * </p>
     *
     * @param httpRequest    HTTP请求对象
     * @param httpResponse   HTTP响应对象
     * @param pathParameter 路径参数（账户ID）
     * @throws IOException 如果响应处理失败
     */
    private void handleDeleteRequest(HttpServletRequest httpRequest,
                                     HttpServletResponse httpResponse,
                                     String pathParameter) throws IOException {

        if (pathParameter == null || pathParameter.trim().isEmpty()) {
            sendErrorResponse(httpResponse, HttpServletResponse.SC_BAD_REQUEST,
                    "缺少账户ID");
            return;
        }

        try {
            boolean success = accountService.deleteAccount(pathParameter);
            if (success) {
                sendSuccessResponse(httpResponse, "账户删除成功", null);
            } else {
                sendErrorResponse(httpResponse, HttpServletResponse.SC_NOT_FOUND,
                        "账户不存在");
            }

        } catch (Exception exception) {
            logger.error("Failed to delete account: {}", pathParameter, exception);
            sendErrorResponse(httpResponse, HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "删除账户失败: " + exception.getMessage());
        }
    }

    /**
     * 验证创建账户的数据
     *
     * @param account 账户对象
     * @throws IllegalArgumentException 如果验证失败
     */
    private void validateAccountForCreate(Account account) throws IllegalArgumentException {
        if (account == null) {
            throw new IllegalArgumentException("账户数据不能为空");
        }

        if (account.getId() == null || account.getId().trim().isEmpty()) {
            throw new IllegalArgumentException("账户ID不能为空");
        }

        if (account.getName() == null || account.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("账户名称不能为空");
        }

        if (account.getType() == null || account.getType().trim().isEmpty()) {
            throw new IllegalArgumentException("账户类型不能为空");
        }

        // 验证账户类型是否有效
        String accountType = account.getType().toUpperCase();
        if (!isValidAccountType(accountType)) {
            throw new IllegalArgumentException("无效的账户类型: " + accountType);
        }
    }

    /**
     * 验证更新账户的数据
     *
     * @param account 账户对象
     * @throws IllegalArgumentException 如果验证失败
     */
    private void validateAccountForUpdate(Account account) throws IllegalArgumentException {
        if (account == null) {
            throw new IllegalArgumentException("账户数据不能为空");
        }

        // 更新时名称和类型可以为空，但如果提供了就需要验证
        if (account.getName() != null && account.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("账户名称不能为空");
        }

        if (account.getType() != null && !account.getType().trim().isEmpty()) {
            String accountType = account.getType().toUpperCase();
            if (!isValidAccountType(accountType)) {
                throw new IllegalArgumentException("无效的账户类型: " + accountType);
            }
        }
    }

    /**
     * 验证账户类型是否有效
     *
     * @param accountType 账户类型
     * @return 如果有效返回true，否则返回false
     */
    private boolean isValidAccountType(String accountType) {
        return "ASSET".equals(accountType) ||
               "LIABILITY".equals(accountType) ||
               "EQUITY".equals(accountType) ||
               "REVENUE".equals(accountType) ||
               "EXPENSE".equals(accountType);
    }

    /**
     * 获取账户服务实例
     *
     * @return 账户服务实例
     */
    protected AccountService getAccountService() {
        return accountService;
    }
}