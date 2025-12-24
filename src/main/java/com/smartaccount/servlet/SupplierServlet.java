package com.smartaccount.servlet;

import com.smartaccount.exception.DaoException;
import com.smartaccount.exception.ServiceException;
import com.smartaccount.model.Supplier;
import com.smartaccount.service.SupplierService;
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
 * 供应商管理Servlet
 * 匹配用例 UC005、业务序列图 7.5
 */
@WebServlet("/supplier/*")
public class SupplierServlet extends HttpServlet {

    private SupplierService supplierService;

    @Override
    public void init() throws ServletException {
        super.init();
        // 初始化Service实例
        supplierService = new com.smartaccount.service.impl.SupplierServiceImpl();

        // 注入DAO依赖
        ((com.smartaccount.service.impl.SupplierServiceImpl) supplierService).setSupplierDAO(
            new com.smartaccount.dao.impl.SupplierDAOImpl());
        ((com.smartaccount.service.impl.SupplierServiceImpl) supplierService).setBillDAO(
            new com.smartaccount.dao.impl.BillDAOImpl());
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
                case "getByContactPerson":
                    doGetByContactPerson(request, response);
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
     * 根据ID获取供应商
     */
    private void doGetById(HttpServletRequest request, HttpServletResponse response)
            throws Exception {
        String supplierId = ResponseUtil.getParameter(request, "supplierId");
        ResponseUtil.validateRequiredParameter(supplierId, "供应商ID");

        Supplier supplier = supplierService.getById(supplierId);
        ResponseUtil.sendSuccessResponse(response, supplier);
    }

    /**
     * 获取所有供应商列表
     */
    private void doListAll(HttpServletRequest request, HttpServletResponse response)
            throws Exception {
        List<Supplier> suppliers = supplierService.listAll();
        ResponseUtil.sendSuccessResponse(response, suppliers);
    }

    /**
     * 按名称模糊查询供应商
     */
    private void doGetByNameLike(HttpServletRequest request, HttpServletResponse response)
            throws Exception {
        String name = ResponseUtil.getParameter(request, "name");
        ResponseUtil.validateRequiredParameter(name, "供应商名称");

        List<Supplier> suppliers = supplierService.getByNameLike(name);
        ResponseUtil.sendSuccessResponse(response, suppliers);
    }

    /**
     * 按联系人查询供应商
     */
    private void doGetByContactPerson(HttpServletRequest request, HttpServletResponse response)
            throws Exception {
        String contactPerson = ResponseUtil.getParameter(request, "contactPerson");
        ResponseUtil.validateRequiredParameter(contactPerson, "联系人");

        List<Supplier> suppliers = supplierService.getByContactPerson(contactPerson);
        ResponseUtil.sendSuccessResponse(response, suppliers);
    }

    /**
     * 新增供应商
     */
    private void doAdd(HttpServletRequest request, HttpServletResponse response)
            throws Exception {
        String id = ResponseUtil.getParameter(request, "id");
        String name = ResponseUtil.getParameter(request, "name");
        String contactInfo = ResponseUtil.getParameter(request, "contactInfo");
        String address = ResponseUtil.getParameter(request, "address");
        String description = ResponseUtil.getParameter(request, "description");
        String bankAccount = ResponseUtil.getParameter(request, "bankAccount");
        String contactPerson = ResponseUtil.getParameter(request, "contactPerson");
        String email = ResponseUtil.getParameter(request, "email");

        // 参数校验
        ResponseUtil.validateRequiredParameter(id, "供应商编号");
        ResponseUtil.validateRequiredParameter(name, "供应商名称");
        ResponseUtil.validateRequiredParameter(contactInfo, "联系方式");
        ResponseUtil.validateRequiredParameter(address, "地址");

        // 创建Supplier对象
        Supplier supplier = new Supplier();
        supplier.setId(id);
        supplier.setName(name);
        supplier.setContactInfo(contactInfo);
        supplier.setAddress(address);
        supplier.setDescription(description);
        supplier.setBankAccount(bankAccount);
        supplier.setContactPerson(contactPerson);
        supplier.setEmail(email);

        // 调用Service新增
        boolean success = supplierService.addSupplier(supplier);
        if (success) {
            ResponseUtil.sendSuccessResponse(response, "供应商新增成功");
        } else {
            ResponseUtil.sendErrorResponse(response, "供应商新增失败");
        }
    }

    /**
     * 修改供应商信息
     */
    private void doUpdate(HttpServletRequest request, HttpServletResponse response)
            throws Exception {
        String id = ResponseUtil.getParameter(request, "id");
        String name = ResponseUtil.getParameter(request, "name");
        String contactInfo = ResponseUtil.getParameter(request, "contactInfo");
        String address = ResponseUtil.getParameter(request, "address");
        String description = ResponseUtil.getParameter(request, "description");
        String bankAccount = ResponseUtil.getParameter(request, "bankAccount");
        String contactPerson = ResponseUtil.getParameter(request, "contactPerson");
        String email = ResponseUtil.getParameter(request, "email");

        // 参数校验
        ResponseUtil.validateRequiredParameter(id, "供应商ID");
        ResponseUtil.validateRequiredParameter(name, "供应商名称");
        ResponseUtil.validateRequiredParameter(contactInfo, "联系方式");
        ResponseUtil.validateRequiredParameter(address, "地址");

        // 创建Supplier对象
        Supplier supplier = new Supplier();
        supplier.setId(id);
        supplier.setName(name);
        supplier.setContactInfo(contactInfo);
        supplier.setAddress(address);
        supplier.setDescription(description);
        supplier.setBankAccount(bankAccount);
        supplier.setContactPerson(contactPerson);
        supplier.setEmail(email);

        // 调用Service修改
        boolean success = supplierService.updateSupplier(supplier);
        if (success) {
            ResponseUtil.sendSuccessResponse(response, "供应商修改成功");
        } else {
            ResponseUtil.sendErrorResponse(response, "供应商修改失败");
        }
    }

    /**
     * 删除供应商
     */
    protected void doDelete(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String supplierId = ResponseUtil.getParameter(request, "supplierId");
        ResponseUtil.validateRequiredParameter(supplierId, "供应商ID");

        boolean success = supplierService.deleteSupplier(supplierId);
        if (success) {
            ResponseUtil.sendSuccessResponse(response, "供应商删除成功");
        } else {
            ResponseUtil.sendErrorResponse(response, "供应商删除失败");
        }
    }
}