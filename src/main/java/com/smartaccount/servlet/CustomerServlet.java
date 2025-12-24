package com.smartaccount.servlet;

import com.smartaccount.exception.DaoException;
import com.smartaccount.exception.ServiceException;
import com.smartaccount.model.Customer;
import com.smartaccount.service.CustomerService;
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
 * 客户管理Servlet
 * 匹配用例 UC007、业务序列图 7.5
 */
@WebServlet("/customer/*")
public class CustomerServlet extends HttpServlet {

    private CustomerService customerService;

    @Override
    public void init() throws ServletException {
        super.init();
        // 初始化Service实例
        customerService = new com.smartaccount.service.impl.CustomerServiceImpl();

        // 注入DAO依赖
        ((com.smartaccount.service.impl.CustomerServiceImpl) customerService).setCustomerDAO(
            new com.smartaccount.dao.impl.CustomerDAOImpl());
        ((com.smartaccount.service.impl.CustomerServiceImpl) customerService).setInvoiceDAO(
            new com.smartaccount.dao.impl.InvoiceDAOImpl());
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
                case "getByNameLike":
                    doGetByNameLike(request, response);
                    break;
                case "getByAddressLike":
                    doGetByAddressLike(request, response);
                    break;
                case "getAnnualPurchaseAmount":
                    doGetAnnualPurchaseAmount(request, response);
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
     * 根据ID获取客户
     */
    private void doGetById(HttpServletRequest request, HttpServletResponse response)
            throws Exception {
        String customerId = ResponseUtil.getParameter(request, "customerId");
        ResponseUtil.validateRequiredParameter(customerId, "客户ID");

        Customer customer = customerService.getById(customerId);
        ResponseUtil.sendSuccessResponse(response, customer);
    }

    /**
     * 获取所有客户列表
     */
    private void doListAll(HttpServletRequest request, HttpServletResponse response)
            throws Exception {
        List<Customer> customers = customerService.listAll();
        ResponseUtil.sendSuccessResponse(response, customers);
    }

    /**
     * 按名称模糊查询客户
     */
    private void doGetByNameLike(HttpServletRequest request, HttpServletResponse response)
            throws Exception {
        String name = ResponseUtil.getParameter(request, "name");
        ResponseUtil.validateRequiredParameter(name, "客户名称关键字");

        List<Customer> customers = customerService.getByNameLike(name);
        ResponseUtil.sendSuccessResponse(response, customers);
    }

    /**
     * 按地址模糊查询客户
     */
    private void doGetByAddressLike(HttpServletRequest request, HttpServletResponse response)
            throws Exception {
        String address = ResponseUtil.getParameter(request, "address");
        ResponseUtil.validateRequiredParameter(address, "地址关键字");

        List<Customer> customers = customerService.getByAddressLike(address);
        ResponseUtil.sendSuccessResponse(response, customers);
    }

    /**
     * 获取客户年度采购量
     */
    private void doGetAnnualPurchaseAmount(HttpServletRequest request, HttpServletResponse response)
            throws Exception {
        String customerId = ResponseUtil.getParameter(request,"customerId");
        int year = ResponseUtil.getIntParameter(request, "year");

        ResponseUtil.validateRequiredParameter(customerId, "客户ID");
        ValidationUtil.validateRequiredParameter(year, "年份");

        double annualPurchaseAmount = customerService.getAnnualPurchaseAmount(customerId, year);
        ResponseUtil.sendSuccessResponse(response, annualPurchaseAmount);
    }

    /**
     * 新增客户
     */
    private void doAdd(HttpServletRequest request, HttpServletResponse response)
            throws Exception {
        String id = ResponseUtil.getParameter(request, "id");
        String name = ResponseUtil.getParameter(request, "name");
        String contactInfo = ResponseUtil.getParameter(request, "contactInfo");
        String address = ResponseUtil.getParameter(request, "address");
        String description = ResponseUtil.getParameter(request, "description");

        // 参数校验
        ResponseUtil.validateRequiredParameter(id, "客户编号");
        ResponseUtil.validateRequiredParameter(name, "客户名称");
        ResponseUtil.validateRequiredParameter(contactInfo, "联系方式");
        ResponseUtil.validateRequiredParameter(address, "地址");

        // 创建Customer对象
        Customer customer = new Customer();
        customer.setId(id);
        customer.setName(name);
        customer.setContactInfo(contactInfo);
        customer.setAddress(address);
        customer.setDescription(description);

        // 调用Service新增
        boolean success = customerService.addCustomer(customer);
        if (success) {
            ResponseUtil.sendSuccessResponse(response, "客户新增成功");
        } else {
            ResponseUtil.sendErrorResponse(response, "客户新增失败");
        }
    }

    /**
     * 修改客户信息
     */
    private void doUpdate(HttpServletRequest request, HttpServletResponse response)
            throws Exception {
        String id = ResponseUtil.getParameter(request, "id");
        String name = ResponseUtil.getParameter(request, "name");
        String contactInfo = ResponseUtil.getParameter(request, "contactInfo");
        String address = ResponseUtil.getParameter(request, "address");
        String description = ResponseUtil.getParameter(request, "description");

        // 参数校验
        ResponseUtil.validateRequiredParameter(id, "客户ID");
        ResponseUtil.validateRequiredParameter(name, "客户名称");
        ResponseUtil.validateRequiredParameter(contactInfo, "联系方式");
        ResponseUtil.validateRequiredParameter(address, "地址");

        // 创建Customer对象
        Customer customer = new Customer();
        customer.setId(id);
        customer.setName(name);
        customer.setContactInfo(contactInfo);
        customer.setAddress(address);
        customer.setDescription(description);

        // 调用Service修改
        boolean success = customerService.updateCustomer(customer);
        if (success) {
            ResponseUtil.sendSuccessResponse(response, "客户修改成功");
        } else {
            ResponseUtil.sendErrorResponse(response, "客户修改失败");
        }
    }

    /**
     * 删除客户
     */
    public void doDelete(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String customerId = ResponseUtil.getParameter(request, "customerId");
        ResponseUtil.validateRequiredParameter(customerId, "客户ID");

        boolean success = customerService.deleteCustomer(customerId);
        if (success) {
            ResponseUtil.sendSuccessResponse(response, "客户删除成功");
        } else {
            ResponseUtil.sendErrorResponse(response, "客户删除失败");
        }
    }
}