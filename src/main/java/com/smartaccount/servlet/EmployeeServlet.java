package com.smartaccount.servlet;

import com.smartaccount.exception.DaoException;
import com.smartaccount.exception.ServiceException;
import com.smartaccount.model.Employee;
import com.smartaccount.service.EmployeeService;
import com.smartaccount.util.ResponseUtil;
import com.smartaccount.util.ValidationUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

/**
 * 员工管理Servlet
 */
@WebServlet("/employee/*")
public class EmployeeServlet extends HttpServlet {

    private EmployeeService employeeService;

    @Override
    public void init() throws ServletException {
        super.init();
        // 初始化Service实例
        employeeService = new com.smartaccount.service.impl.EmployeeServiceImpl();

        // 注入DAO依赖
        ((com.smartaccount.service.impl.EmployeeServiceImpl) employeeService).setEmployeeDAO(
            new com.smartaccount.dao.impl.EmployeeDAOImpl());
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // 设置字符编码和响应格式
        request.setCharacterEncoding("UTF-8");
        response.setContentType("application/json;charset=UTF-8");

        try {
            String action = request.getParameter("action");

            switch (action) {
                case "getById":
                    doGetById(request, response);
                    break;
                case "listAll":
                    doListAll(request, response);
                    break;
                case "getByRole":
                    doGetByRole(request, response);
                    break;
                case "getByPermission":
                    doGetByPermission(request, response);
                    break;
                case "getByNameLike":
                    doGetByNameLike(request, response);
                case "login":
                    doLogin(request, response);
                    break;
                default:
                    ResponseUtil.sendErrorResponse(response, "无效的操作类型");
                    break;
            }
        } catch (ServiceException | DaoException e) {
            ResponseUtil.sendErrorResponse(response, e);
        } catch (Exception e) {
            ResponseUtil.sendErrorResponse(response, "系统内部错误：" + e.getMessage());
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // 设置字符编码和响应格式
        request.setCharacterEncoding("UTF-8");
        response.setContentType("application/json;charset=UTF-8");

        try {
            String action = request.getParameter("action");

            switch (action) {
                case "add":
                    doAdd(request, response);
                    break;
                case "update":
                    doUpdate(request, response);
                    break;
                case "delete":
                    doDelete(request, response);
                    break;
                case "updatePassword":
                    doUpdatePassword(request, response);
                    break;
                case "resetPassword":
                    doResetPassword(request, response);
                    break;
                default:
                    ResponseUtil.sendErrorResponse(response, "无效的操作类型");
                    break;
            }
        } catch (ServiceException | DaoException e) {
            ResponseUtil.sendErrorResponse(response, e);
        } catch (Exception e) {
            ResponseUtil.sendErrorResponse(response, "系统内部错误：" + e.getMessage());
        }
    }

    /**
     * 根据ID获取员工
     */
    private void doGetById(HttpServletRequest request, HttpServletResponse response)
            throws Exception {
        String employeeId = ResponseUtil.getParameter(request,"employeeId");
        ResponseUtil.validateRequiredParameter(employeeId, "员工ID");

        Employee employee = employeeService.getById(employeeId);
        ResponseUtil.sendSuccessResponse(response, employee);
    }

    /**
     * 获取所有员工列表
     */
    private void doListAll(HttpServletRequest request, HttpServletResponse response)
            throws Exception {
        List<Employee> employees = employeeService.listAll();
        ResponseUtil.sendSuccessResponse(response, employees);
    }

    /**
     * 按角色查询员工
     */
    private void doGetByRole(HttpServletRequest request, HttpServletResponse response)
            throws Exception {
        String role = ResponseUtil.getParameter(request,"role");
        ResponseUtil.validateRequiredParameter(role, "角色");

        List<Employee> employees = employeeService.getByRole(role);
        ResponseUtil.sendSuccessResponse(response, employees);
    }

    /**
     * 按权限等级查询员工
     */
    private void doGetByPermission(HttpServletRequest request, HttpServletResponse response)
            throws Exception {
        String permissionStr = ResponseUtil.getParameter(request,"permission");
        ResponseUtil.validateRequiredParameter(permissionStr, "权限等级");

        int permission = Integer.parseInt(permissionStr);
        List<Employee> employees = employeeService.getByPermission(permission);
        ResponseUtil.sendSuccessResponse(response, employees);
    }

    /**
     * 按名称模糊查询员工
     */
    private void doGetByNameLike(HttpServletRequest request, HttpServletResponse response)
            throws Exception {
        String name = ResponseUtil.getParameter(request,"name");
        ResponseUtil.validateRequiredParameter(name, "员工姓名关键字");

        List<Employee> employees = employeeService.getByNameLike(name);
        ResponseUtil.sendSuccessResponse(response, employees);
    }

    /**
     * 员工登录验证
     */
    private void doLogin(HttpServletRequest request, HttpServletResponse response)
            throws Exception {
        String loginAccount = ResponseUtil.getParameter(request,"loginAccount");
        String loginPassword = ResponseUtil.getParameter(request,"loginPassword");

        ResponseUtil.validateRequiredParameter(loginAccount, "登录账号");
        ResponseUtil.validateRequiredParameter(loginPassword, "登录密码");

        Employee employee = employeeService.login(loginAccount, loginPassword);
        if (employee != null) {
            // 登录成功，返回员工信息
            ResponseUtil.sendSuccessResponse(response, employee);
        } else {
            ResponseUtil.sendErrorResponse(response, "用户名或密码错误");
        }
    }

    /**
     * 新增员工
     */
    private void doAdd(HttpServletRequest request, HttpServletResponse response)
            throws Exception {
        String id = ResponseUtil.getParameter(request,"id");
        String name = ResponseUtil.getParameter(request,"name");
        String role = ResponseUtil.getParameter(request,"role");
        String loginAccount = ResponseUtil.getParameter(request,"loginAccount");
        String loginPassword = ResponseUtil.getParameter(request,"loginPassword");
        String contactInfo = ResponseUtil.getParameter(request,"contactInfo");
        String address = ResponseUtil.getParameter(request,"address");
        String permission = ResponseUtil.getParameter(request,"permission");

        // 参数校验
        ResponseUtil.validateRequiredParameter(id, "员工ID");
        ResponseUtil.validateRequiredParameter(name, "员工姓名");
        ResponseUtil.validateRequiredParameter(role, "角色");
        ResponseUtil.validateRequiredParameter(loginAccount, "登录账号");
        ResponseUtil.validateRequiredParameter(loginPassword, "登录密码");
        ResponseUtil.validateRequiredParameter(permission, "权限等级");

        // 创建Employee对象
        Employee employee = new Employee();
        employee.setId(id);
        employee.setName(name);
        employee.setRole(role);
        employee.setLoginAccount(loginAccount);
        employee.setLoginPassword(loginPassword);
        employee.setContactInfo(contactInfo);
        employee.setPermission(Integer.parseInt(permission));

        // 调用Service新增
        boolean success = employeeService.addEmployee(employee);
        if (success) {
            ResponseUtil.sendSuccessResponse(response, "员工新增成功");
        } else {
            ResponseUtil.sendErrorResponse(response, "员工新增失败");
        }
    }

    /**
     * 修改员工信息
     */
    private void doUpdate(HttpServletRequest request, HttpServletResponse response)
            throws Exception {
        String id = ResponseUtil.getParameter(request,"id");
        String name = ResponseUtil.getParameter(request,"name");
        String role = ResponseUtil.getParameter(request,"role");
        String contactInfo = ResponseUtil.getParameter(request,"contactInfo");
        String address = ResponseUtil.getParameter(request,"address");
        String permission = ResponseUtil.getParameter(request,"permission");

        // 参数校验
        ResponseUtil.validateRequiredParameter(id, "员工ID");
        ResponseUtil.validateRequiredParameter(name, "员工姓名");
        ResponseUtil.validateRequiredParameter(role, "角色");
        ResponseUtil.validateRequiredParameter(permission, "权限等级");

        // 创建Employee对象
        Employee employee = new Employee();
        employee.setId(id);
        employee.setName(name);
        employee.setRole(role);
        employee.setContactInfo(contactInfo);
        employee.setPermission(Integer.parseInt(permission));

        // 调用Service修改
        boolean success = employeeService.updateEmployee(employee);
        if (success) {
            ResponseUtil.sendSuccessResponse(response, "员工修改成功");
        } else {
            ResponseUtil.sendErrorResponse(response, "员工修改失败");
        }
    }

    /**
     * 删除员工
     */
    public void doDelete(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String employeeId = ResponseUtil.getParameter(request,"employeeId");
        ResponseUtil.validateRequiredParameter(employeeId, "员工ID");

        boolean success = employeeService.deleteEmployee(employeeId);
        if (success) {
            ResponseUtil.sendSuccessResponse(response, "员工删除成功");
        } else {
            ResponseUtil.sendErrorResponse(response, "员工删除失败");
        }
    }

    /**
     * 修改员工密码
     */
    private void doUpdatePassword(HttpServletRequest request, HttpServletResponse response)
            throws Exception {
        String employeeId = ResponseUtil.getParameter(request,"employeeId");
        String oldPassword = ResponseUtil.getParameter(request,"oldPassword");
        String newPassword = ResponseUtil.getParameter(request,"newPassword");

        ResponseUtil.validateRequiredParameter(employeeId, "员工ID");
        ResponseUtil.validateRequiredParameter(oldPassword, "旧密码");
        ResponseUtil.validateRequiredParameter(newPassword, "新密码");

        // 校验新密码长度
        if (newPassword.length() < 6 || newPassword.length() > 20) {
            throw new Exception("新密码长度必须在6-20位之间");
        }

        // 调用Service修改密码
        boolean success = employeeService.updatePassword(employeeId, oldPassword, newPassword);
        if (success) {
            ResponseUtil.sendSuccessResponse(response, "密码修改成功");
        } else {
            ResponseUtil.sendErrorResponse(response, "密码修改失败");
        }
    }

    /**
     * 重置员工密码
     */
    private void doResetPassword(HttpServletRequest request, HttpServletResponse response)
            throws Exception {
        String employeeId = ResponseUtil.getParameter(request,"employeeId");
        String newPassword = ResponseUtil.getParameter(request,"newPassword");

        ResponseUtil.validateRequiredParameter(employeeId, "员工ID");
        ResponseUtil.validateRequiredParameter(newPassword, "新密码");

        // 校验新密码长度
        if (newPassword.length() < 6 || newPassword.length() > 20) {
            throw new Exception("新密码长度必须在6-20位之间");
        }

        // 调用Service重置密码
        boolean success = employeeService.resetPassword(employeeId, newPassword);
        if (success) {
            ResponseUtil.sendSuccessResponse(response, "密码重置成功");
        } else {
            ResponseUtil.sendErrorResponse(response, "密码重置失败");
        }
    }
}