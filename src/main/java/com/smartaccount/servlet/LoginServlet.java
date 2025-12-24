package com.smartaccount.servlet;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.smartaccount.exception.DaoException;
import com.smartaccount.exception.ServiceException;
import com.smartaccount.model.Employee;
import com.smartaccount.service.EmployeeService;
import com.smartaccount.util.ResponseUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.BufferedReader;
import java.io.IOException;

/**
 * 登录验证Servlet
 * 处理用户登录请求
 */
@WebServlet("/api/login")
public class LoginServlet extends HttpServlet {

    private EmployeeService employeeService;
    private ObjectMapper objectMapper;

    @Override
    public void init() throws ServletException {
        super.init();
        // 初始化Service实例
        employeeService = new com.smartaccount.service.impl.EmployeeServiceImpl();

        // 注入DAO依赖
        ((com.smartaccount.service.impl.EmployeeServiceImpl) employeeService).setEmployeeDAO(
            new com.smartaccount.dao.impl.EmployeeDAOImpl());

        objectMapper = new ObjectMapper();
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // 设置字符编码和响应格式
        request.setCharacterEncoding("UTF-8");
        response.setContentType("application/json;charset=UTF-8");

        // 允许跨域访问（如果需要）
        response.setHeader("Access-Control-Allow-Origin", "*");
        response.setHeader("Access-Control-Allow-Methods", "POST, GET, OPTIONS");
        response.setHeader("Access-Control-Allow-Headers", "Content-Type");

        try {
            // 读取JSON请求体
            StringBuilder jsonBuffer = new StringBuilder();
            String line;
            BufferedReader reader = request.getReader();
            while ((line = reader.readLine()) != null) {
                jsonBuffer.append(line);
            }

            String jsonString = jsonBuffer.toString();
            if (jsonString == null || jsonString.trim().isEmpty()) {
                ResponseUtil.sendErrorResponse(response, 400, "请求参数为空");
                return;
            }

            // 解析JSON
            LoginRequest loginRequest = objectMapper.readValue(jsonString, LoginRequest.class);

            // 参数校验
            if (loginRequest.getLoginAccount() == null || loginRequest.getLoginAccount().trim().isEmpty()) {
                ResponseUtil.sendErrorResponse(response, 400, "登录账号不能为空");
                return;
            }

            if (loginRequest.getLoginPassword() == null || loginRequest.getLoginPassword().trim().isEmpty()) {
                ResponseUtil.sendErrorResponse(response, 400, "登录密码不能为空");
                return;
            }

            // 调用Service进行登录验证
            Employee employee = employeeService.login(
                loginRequest.getLoginAccount().trim(),
                loginRequest.getLoginPassword().trim()
            );

            // 登录成功
            ResponseUtil.sendSuccessResponse(response, employee, "登录成功");

        } catch (ServiceException e) {
            // 业务异常（如用户名或密码错误）
            ResponseUtil.sendErrorResponse(response, 401, e.getMessage());
        } catch (DaoException e) {
            // 数据库异常
            ResponseUtil.sendErrorResponse(response, 500, "数据库错误：" + e.getMessage());
        } catch (Exception e) {
            // 其他异常
            ResponseUtil.sendErrorResponse(response, 500, "系统内部错误：" + e.getMessage());
        }
    }

    @Override
    protected void doOptions(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // 处理OPTIONS预检请求
        response.setHeader("Access-Control-Allow-Origin", "*");
        response.setHeader("Access-Control-Allow-Methods", "POST, GET, OPTIONS");
        response.setHeader("Access-Control-Allow-Headers", "Content-Type");
        response.setStatus(HttpServletResponse.SC_OK);
    }

    /**
     * 登录请求内部类
     */
    private static class LoginRequest {
        private String loginAccount;
        private String loginPassword;

        public String getLoginAccount() {
            return loginAccount;
        }

        public void setLoginAccount(String loginAccount) {
            this.loginAccount = loginAccount;
        }

        public String getLoginPassword() {
            return loginPassword;
        }

        public void setLoginPassword(String loginPassword) {
            this.loginPassword = loginPassword;
        }
    }
}
