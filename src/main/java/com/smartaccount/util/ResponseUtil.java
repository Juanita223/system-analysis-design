package com.smartaccount.util;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.fasterxml.jackson.databind.node.ArrayNode;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * JSON响应工具类
 */
public class ResponseUtil {

    private static final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * 发送成功响应
     */
    public static void sendSuccessResponse(HttpServletResponse response, Object data) throws IOException {
        response.setContentType("application/json;charset=UTF-8");

        ObjectNode responseNode = objectMapper.createObjectNode();
        responseNode.put("code", 200);
        responseNode.put("msg", "操作成功");
        responseNode.set("data", objectMapper.valueToTree(data));

        response.getWriter().write(responseNode.toString());
    }

    /**
     * 发送成功响应（带消息）
     */
    public static void sendSuccessResponse(HttpServletResponse response, Object data, String message) throws IOException {
        response.setContentType("application/json;charset=UTF-8");

        ObjectNode responseNode = objectMapper.createObjectNode();
        responseNode.put("code", 200);
        responseNode.put("msg", message);
        responseNode.set("data", objectMapper.valueToTree(data));

        response.getWriter().write(responseNode.toString());
    }

    /**
     * 发送错误响应
     */
    public static void sendErrorResponse(HttpServletResponse response, int code, String message) throws IOException {
        response.setContentType("application/json;charset=UTF-8");

        ObjectNode responseNode = objectMapper.createObjectNode();
        responseNode.put("code", code);
        responseNode.put("msg", message);
        responseNode.set("data", objectMapper.nullNode());

        response.getWriter().write(responseNode.toString());
    }

    /**
     * 发送错误响应（默认500错误码）
     */
    public static void sendErrorResponse(HttpServletResponse response, String message) throws IOException {
        sendErrorResponse(response, 500, message);
    }

    /**
     * 发送业务异常响应
     */
    public static void sendErrorResponse(HttpServletResponse response, Exception e) throws IOException {
        String message = e.getMessage();
        if (message == null || message.trim().isEmpty()) {
            message = "系统内部错误";
        }
        sendErrorResponse(response, message);
    }

    /**
     * 将对象转换为JSON字符串
     */
    public static String toJson(Object obj) {
        try {
            return objectMapper.writeValueAsString(obj);
        } catch (Exception e) {
            return "{\"error\":\"JSON转换失败\"}";
        }
    }

    /**
     * 从请求参数获取字符串值
     */
    public static String getParameter(javax.servlet.http.HttpServletRequest request, String name) {
        String value = request.getParameter(name);
        return value != null ? value.trim() : null;
    }

    /**
     * 从请求参数获取整数值
     */
    public static Integer getIntParameter(javax.servlet.http.HttpServletRequest request, String name) {
        String value = request.getParameter(name);
        if (value != null && !value.trim().isEmpty()) {
            try {
                return Integer.parseInt(value.trim());
            } catch (NumberFormatException e) {
                return null;
            }
        }
        return null;
    }

    /**
     * 从请求参数获取浮点数值
     */
    public static Float getFloatParameter(javax.servlet.http.HttpServletRequest request, String name) {
        String value = request.getParameter(name);
        if (value != null && !value.trim().isEmpty()) {
            try {
                return Float.parseFloat(value.trim());
            } catch (NumberFormatException e) {
                return null;
            }
        }
        return null;
    }

    /**
     * 从请求参数获取双精度浮点数值
     */
    public static Double getDoubleParameter(javax.servlet.http.HttpServletRequest request, String name) {
        String value = request.getParameter(name);
        if (value != null && !value.trim().isEmpty()) {
            try {
                return Double.parseDouble(value.trim());
            } catch (NumberFormatException e) {
                return null;
            }
        }
        return null;
    }

    /**
     * 从请求参数获取布尔值
     */
    public static Boolean getBooleanParameter(javax.servlet.http.HttpServletRequest request, String name) {
        String value = request.getParameter(name);
        if (value != null && !value.trim().isEmpty()) {
            return "true".equalsIgnoreCase(value) || "1".equals(value);
        }
        return null;
    }

    /**
     * 从请求参数获取日期值
     */
    public static java.util.Date getDateParameter(javax.servlet.http.HttpServletRequest request, String name) {
        String value = request.getParameter(name);
        if (value != null && !value.trim().isEmpty()) {
            try {
                // 简单的日期解析，实际项目中应该使用更健壮的日期解析
                return java.sql.Date.valueOf(value.trim());
            } catch (IllegalArgumentException e) {
                return null;
            }
        }
        return null;
    }

    /**
     * 验证必填参数
     */
    public static void validateRequiredParameter(String value, String paramName) throws ServletException, IOException {
        if (value == null || value.trim().isEmpty()) {
            try {
                throw new ServletException(paramName + "参数不能为空（请求异常）");
            } catch (ServletException e1) {
//                try {
                throw new IOException("参数校验失败，关联流异常", e1);
//                } catch (IOException e2) {
//                    // 最终抛出包含两种异常的Exception，保留异常链
//                    throw new Exception("参数不能为空", e2);
            }
        }
    }
}

