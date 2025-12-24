package com.smartaccount.servlet;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.smartaccount.exception.ServiceException;
import com.smartaccount.util.ResponseUtil;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.HashMap;
import java.util.Map;

/**
 * Servlet基类
 * <p>
 * 提供通用的JSON响应处理、异常捕获和日志记录功能
 * 所有具体Servlet都应该继承此基类
 * </p>
 *
 * @author SmartAccount Team
 * @version 1.0
 * @since 2024-01-01
 */
public abstract class BaseServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private static final Logger logger = LogManager.getLogger(BaseServlet.class);

    /**
     * Jackson JSON映射器
     */
    protected final ObjectMapper objectMapper;

    /**
     * 默认字符编码
     */
    private static final String DEFAULT_ENCODING = "UTF-8";

    /**
     * JSON内容类型
     */
    private static final String CONTENT_TYPE_JSON = "application/json;charset=" + DEFAULT_ENCODING;

    /**
     * 构造函数
     * 初始化JSON映射器配置
     */
    public BaseServlet() {
        this.objectMapper = new ObjectMapper();
        // 配置日期格式
        this.objectMapper.setDateFormat(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss"));
        // 配置缩进输出
        this.objectMapper.enable(SerializationFeature.INDENT_OUTPUT);
    }

    /**
     * 处理GET请求
     *
     * @param httpRequest  HTTP请求对象
     * @param httpResponse HTTP响应对象
     * @throws ServletException 如果Servlet处理失败
     * @throws IOException      如果输入输出操作失败
     */
    @Override
    protected void doGet(HttpServletRequest httpRequest, HttpServletResponse httpResponse)
            throws ServletException, IOException {
        processRequest(httpRequest, httpResponse, "GET");
    }

    /**
     * 处理POST请求
     *
     * @param httpRequest  HTTP请求对象
     * @param httpResponse HTTP响应对象
     * @throws ServletException 如果Servlet处理失败
     * @throws IOException      如果输入输出操作失败
     */
    @Override
    protected void doPost(HttpServletRequest httpRequest, HttpServletResponse httpResponse)
            throws ServletException, IOException {
        processRequest(httpRequest, httpResponse, "POST");
    }

    /**
     * 处理PUT请求
     *
     * @param httpRequest  HTTP请求对象
     * @param httpResponse HTTP响应对象
     * @throws ServletException 如果Servlet处理失败
     * @throws IOException      如果输入输出操作失败
     */
    @Override
    protected void doPut(HttpServletRequest httpRequest, HttpServletResponse httpResponse)
            throws ServletException, IOException {
        processRequest(httpRequest, httpResponse, "PUT");
    }

    /**
     * 处理DELETE请求
     *
     * @param httpRequest  HTTP请求对象
     * @param httpResponse HTTP响应对象
     * @throws ServletException 如果Servlet处理失败
     * @throws IOException      如果输入输出操作失败
     */
    @Override
    protected void doDelete(HttpServletRequest httpRequest, HttpServletResponse httpResponse)
            throws ServletException, IOException {
        processRequest(httpRequest, httpResponse, "DELETE");
    }

    /**
     * 处理HTTP请求的通用方法
     * <p>
     * 统一处理异常和响应格式
     * </p>
     *
     * @param httpRequest  HTTP请求对象
     * @param httpResponse HTTP响应对象
     * @param httpMethod   HTTP方法类型
     * @throws ServletException 如果Servlet处理失败
     * @throws IOException      如果输入输出操作失败
     */
    private void processRequest(HttpServletRequest httpRequest, HttpServletResponse httpResponse,
                               String httpMethod) throws ServletException, IOException {
        // 设置响应内容类型和编码
        httpResponse.setContentType(CONTENT_TYPE_JSON);
        httpResponse.setCharacterEncoding(DEFAULT_ENCODING);

        try {
            // 记录请求日志
            logRequest(httpRequest, httpMethod);

            // 调用子类实现的具体处理方法
            handleRequest(httpRequest, httpResponse, httpMethod);

            // 记录成功响应日志
            logger.info("Request processed successfully: {} {}", httpMethod, getRequestPath(httpRequest));

        } catch (ServiceException serviceException) {
            // 处理业务异常
            handleServiceException(httpResponse, serviceException, httpMethod, getRequestPath(httpRequest));
        } catch (Exception exception) {
            // 处理系统异常
            handleSystemException(httpResponse, exception, httpMethod, getRequestPath(httpRequest));
        }
    }

    /**
     * 抽象方法：处理具体的HTTP请求
     * <p>
     * 子类必须实现此方法来处理具体的业务逻辑
     * </p>
     *
     * @param httpRequest  HTTP请求对象
     * @param httpResponse HTTP响应对象
     * @param httpMethod   HTTP方法类型
     * @throws Exception 处理过程中可能抛出的异常
     */
    protected abstract void handleRequest(HttpServletRequest httpRequest,
                                        HttpServletResponse httpResponse,
                                        String httpMethod) throws Exception;

    /**
     * 发送成功响应
     *
     * @param httpResponse HTTP响应对象
     * @param responseData 响应数据
     * @throws IOException 如果输入输出操作失败
     */
    protected void sendSuccessResponse(HttpServletResponse httpResponse, Object responseData) throws IOException {
        sendResponse(httpResponse, HttpServletResponse.SC_OK, "success", responseData);
    }

    /**
     * 发送成功响应（带自定义消息）
     *
     * @param httpResponse HTTP响应对象
     * @param message      响应消息
     * @param responseData 响应数据
     * @throws IOException 如果输入输出操作失败
     */
    protected void sendSuccessResponse(HttpServletResponse httpResponse, String message, Object responseData) throws IOException {
        sendResponse(httpResponse, HttpServletResponse.SC_OK, message, responseData);
    }

    /**
     * 发送错误响应
     *
     * @param httpResponse HTTP响应对象
     * @param statusCode   HTTP状态码
     * @param errorMessage 错误消息
     * @throws IOException 如果输入输出操作失败
     */
    protected void sendErrorResponse(HttpServletResponse httpResponse, int statusCode, String errorMessage) throws IOException {
        sendResponse(httpResponse, statusCode, errorMessage, null);
    }

    /**
     * 发送响应的通用方法
     *
     * @param httpResponse HTTP响应对象
     * @param statusCode   HTTP状态码
     * @param message      响应消息
     * @param responseData 响应数据
     * @throws IOException 如果输入输出操作失败
     */
    private void sendResponse(HttpServletResponse httpResponse, int statusCode,
                             String message, Object responseData) throws IOException {
        httpResponse.setStatus(statusCode);

        Map<String, Object> responseMap = new HashMap<>();
        responseMap.put("code", statusCode);
        responseMap.put("message", message);
        responseMap.put("data", responseData);
        responseMap.put("timestamp", System.currentTimeMillis());

        String jsonResponse = objectMapper.writeValueAsString(responseMap);
        httpResponse.getWriter().write(jsonResponse);
        httpResponse.getWriter().flush();
    }

    /**
     * 处理业务异常
     *
     * @param httpResponse   HTTP响应对象
     * @param serviceException 业务异常
     * @param httpMethod      HTTP方法类型
     * @param requestPath     请求路径
     * @throws IOException 如果输入输出操作失败
     */
    private void handleServiceException(HttpServletResponse httpResponse, ServiceException serviceException,
                                       String httpMethod, String requestPath) throws IOException {
        logger.error("Service exception occurred: {} {} - {}", httpMethod, requestPath, serviceException.getMessage());
        sendErrorResponse(httpResponse, HttpServletResponse.SC_BAD_REQUEST, serviceException.getMessage());
    }

    /**
     * 处理系统异常
     *
     * @param httpResponse HTTP响应对象
     * @param exception    系统异常
     * @param httpMethod   HTTP方法类型
     * @param requestPath  请求路径
     * @throws IOException 如果输入输出操作失败
     */
    private void handleSystemException(HttpServletResponse httpResponse, Exception exception,
                                      String httpMethod, String requestPath) throws IOException {
        logger.error("System exception occurred: {} {} - {}", httpMethod, requestPath, exception.getMessage(), exception);
        sendErrorResponse(httpResponse, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "系统内部错误");
    }

    /**
     * 记录请求日志
     *
     * @param httpRequest HTTP请求对象
     * @param httpMethod  HTTP方法类型
     */
    private void logRequest(HttpServletRequest httpRequest, String httpMethod) {
        String clientIp = getClientIpAddress(httpRequest);
        String userAgent = httpRequest.getHeader("User-Agent");
        logger.info("Incoming request: {} {} from {} with {}", httpMethod, getRequestPath(httpRequest), clientIp, userAgent);
    }

    /**
     * 获取客户端IP地址
     *
     * @param httpRequest HTTP请求对象
     * @return 客户端IP地址
     */
    private String getClientIpAddress(HttpServletRequest httpRequest) {
        String xForwardedFor = httpRequest.getHeader("X-Forwarded-For");
        if (xForwardedFor != null && !xForwardedFor.isEmpty() && !"unknown".equalsIgnoreCase(xForwardedFor)) {
            return xForwardedFor.split(",")[0].trim();
        }

        String xRealIp = httpRequest.getHeader("X-Real-IP");
        if (xRealIp != null && !xRealIp.isEmpty() && !"unknown".equalsIgnoreCase(xRealIp)) {
            return xRealIp;
        }

        return httpRequest.getRemoteAddr();
    }

    /**
     * 获取请求路径
     *
     * @param httpRequest HTTP请求对象
     * @return 请求路径
     */
    private String getRequestPath(HttpServletRequest httpRequest) {
        String requestUri = httpRequest.getRequestURI();
        String contextPath = httpRequest.getContextPath();
        return requestUri.substring(contextPath.length());
    }

    /**
     * 从请求体中读取JSON字符串
     *
     * @param httpRequest HTTP请求对象
     * @return JSON字符串
     * @throws IOException 如果读取失败
     */
    protected String readRequestBody(HttpServletRequest httpRequest) throws IOException {
        StringBuilder stringBuilder = new StringBuilder();
        String line;

        try (var bufferedReader = httpRequest.getReader()) {
            while ((line = bufferedReader.readLine()) != null) {
                stringBuilder.append(line);
            }
        }

        return stringBuilder.toString();
    }

    /**
     * 将JSON字符串转换为指定类型的对象
     *
     * @param jsonString JSON字符串
     * @param targetClass 目标类型
     * @param <T>        泛型类型
     * @return 转换后的对象
     * @throws IOException 如果解析失败
     */
    protected <T> T parseJson(String jsonString, Class<T> targetClass) throws IOException {
        if (jsonString == null || jsonString.trim().isEmpty()) {
            throw new IOException("Request body is empty");
        }
        return objectMapper.readValue(jsonString, targetClass);
    }

    /**
     * 获取路径参数
     * <p>
     * 例如：/account/1001 返回 "1001"
     * </p>
     *
     * @param httpRequest HTTP请求对象
     * @return 路径参数，如果没有则返回null
     */
    protected String getPathParameter(HttpServletRequest httpRequest) {
        String pathInfo = httpRequest.getPathInfo();
        if (pathInfo == null || pathInfo.equals("/")) {
            return null;
        }

        // 移除开头的斜杠，如果有多个路径段，返回第一个
        String[] pathSegments = pathInfo.split("/");
        return pathSegments.length > 1 ? pathSegments[1] : null;
    }

    /**
     * 获取请求参数并转换为整数
     *
     * @param httpRequest HTTP请求对象
     * @param paramName   参数名称
     * @param defaultValue 默认值
     * @return 整数参数值
     */
    protected int getIntParameter(HttpServletRequest httpRequest, String paramName, int defaultValue) {
        String paramValue = httpRequest.getParameter(paramName);
        if (paramValue == null || paramValue.trim().isEmpty()) {
            return defaultValue;
        }

        try {
            return Integer.parseInt(paramValue.trim());
        } catch (NumberFormatException numberFormatException) {
            logger.warn("Invalid integer parameter: {} = {}", paramName, paramValue);
            return defaultValue;
        }
    }

    /**
     * 获取请求参数并转换为长整数
     *
     * @param httpRequest HTTP请求对象
     * @param paramName   参数名称
     * @param defaultValue 默认值
     * @return 长整数参数值
     */
    protected long getLongParameter(HttpServletRequest httpRequest, String paramName, long defaultValue) {
        String paramValue = httpRequest.getParameter(paramName);
        if (paramValue == null || paramValue.trim().isEmpty()) {
            return defaultValue;
        }

        try {
            return Long.parseLong(paramValue.trim());
        } catch (NumberFormatException numberFormatException) {
            logger.warn("Invalid long parameter: {} = {}", paramName, paramValue);
            return defaultValue;
        }
    }
}