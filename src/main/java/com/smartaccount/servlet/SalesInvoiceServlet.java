package com.smartaccount.servlet;

import com.smartaccount.exception.DaoException;
import com.smartaccount.exception.ServiceException;
import com.smartaccount.model.Invoice;
import com.smartaccount.model.Split;
import com.smartaccount.service.SalesInvoiceService;
import com.smartaccount.util.ResponseUtil;
import com.smartaccount.util.ValidationUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 销售单管理Servlet（基于InvoiceDAO实现）
 * 匹配用例 UC008、业务序列图 7.7
 */
@WebServlet("/salesInvoice/*")
public class SalesInvoiceServlet extends HttpServlet {

    private SalesInvoiceService salesInvoiceService;

    @Override
    public void init() throws ServletException {
        super.init();
        // 初始化Service实例
        salesInvoiceService = new com.smartaccount.service.impl.SalesInvoiceServiceImpl();

        // 注入DAO依赖
        ((com.smartaccount.service.impl.SalesInvoiceServiceImpl) salesInvoiceService).setInvoiceDAO(
            new com.smartaccount.dao.impl.InvoiceDAOImpl());
        ((com.smartaccount.service.impl.SalesInvoiceServiceImpl) salesInvoiceService).setCustomerDAO(
            new com.smartaccount.dao.impl.CustomerDAOImpl());
        ((com.smartaccount.service.impl.SalesInvoiceServiceImpl) salesInvoiceService).setTransactionDAO(
            new com.smartaccount.dao.impl.TransactionDAOImpl());
        ((com.smartaccount.service.impl.SalesInvoiceServiceImpl) salesInvoiceService).setSplitDAO(
            new com.smartaccount.dao.impl.SplitDAOImpl());
        ((com.smartaccount.service.impl.SalesInvoiceServiceImpl) salesInvoiceService).setAccountDAO(
            new com.smartaccount.dao.impl.AccountDAOImpl());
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
                case "getSalesInvoiceWithSplits":
                    doGetSalesInvoiceWithSplits(request, response);
                    break;
                case "listByCustomerIdAndStatus":
                    doListByCustomerIdAndStatus(request, response);
                    break;
                case "listByCustomerId":
                    doListByCustomerId(request, response);
                    break;
                case "listByStatus":
                    doListByStatus(request, response);
                    break;
                case "listByDateRange":
                    doListByDateRange(request, response);
                    break;
                case "listAll":
                    doListAll(request, response);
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
                case "updateStatus":
                    doUpdateStatus(request, response);
                    break;
                case "delete":
                    doDelete(request, response);
                    break;
                case "collect":
                    doCollect(request, response);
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
     * 根据ID获取销售单
     */
    private void doGetById(HttpServletRequest request, HttpServletResponse response)
            throws Exception {
        String invoiceId = ResponseUtil.getParameter(request,"invoiceId");
        ResponseUtil.validateRequiredParameter(invoiceId, "销售单ID");

        Invoice invoice = salesInvoiceService.getById(invoiceId);
        ResponseUtil.sendSuccessResponse(response, invoice);
    }

    /**
     * 获取销售单及关联分录
     */
    private void doGetSalesInvoiceWithSplits(HttpServletRequest request, HttpServletResponse response)
            throws Exception {
        String invoiceId = ResponseUtil.getParameter(request,"invoiceId");
        ResponseUtil.validateRequiredParameter(invoiceId, "销售单ID");

        Map<String, Object> result = salesInvoiceService.getSalesInvoiceWithSplits(invoiceId);
        ResponseUtil.sendSuccessResponse(response, result);
    }

    /**
     * 按客户ID和状态查询销售单
     */
    private void doListByCustomerIdAndStatus(HttpServletRequest request, HttpServletResponse response)
            throws Exception {
        String customerId = ResponseUtil.getParameter(request,"customerId");
        String status = ResponseUtil.getParameter(request,"status");

        ResponseUtil.validateRequiredParameter(customerId, "客户ID");
        ResponseUtil.validateRequiredParameter(status, "状态");

        List<Invoice> invoices = salesInvoiceService.listByCustomerIdAndStatus(customerId, status);
        ResponseUtil.sendSuccessResponse(response, invoices);
    }

    /**
     * 按客户ID查询销售单
     */
    private void doListByCustomerId(HttpServletRequest request, HttpServletResponse response)
            throws Exception {
        String customerId = ResponseUtil.getParameter(request,"customerId");
        ResponseUtil.validateRequiredParameter(customerId, "客户ID");

        List<Invoice> invoices = salesInvoiceService.listByCustomerId(customerId);
        ResponseUtil.sendSuccessResponse(response, invoices);
    }

    /**
     * 按状态查询销售单
     */
    private void doListByStatus(HttpServletRequest request, HttpServletResponse response)
            throws Exception {
        String status = ResponseUtil.getParameter(request,"status");
        ResponseUtil.validateRequiredParameter(status, "状态");

        List<Invoice> invoices = salesInvoiceService.listByStatus(status);
        ResponseUtil.sendSuccessResponse(response, invoices);
    }

    /**
     * 按日期范围查询销售单
     */
    private void doListByDateRange(HttpServletRequest request, HttpServletResponse response)
            throws Exception {
        String startDateStr = ResponseUtil.getParameter(request,"startDate");
        String endDateStr = ResponseUtil.getParameter(request,"endDate");

        ResponseUtil.validateRequiredParameter(startDateStr, "开始日期");
        ResponseUtil.validateRequiredParameter(endDateStr, "结束日期");

        Date startDate = java.sql.Date.valueOf(startDateStr);
        Date endDate = java.sql.Date.valueOf(endDateStr);

        List<Invoice> invoices = salesInvoiceService.listByDateRange(startDate, endDate);
        ResponseUtil.sendSuccessResponse(response, invoices);
    }

    /**
     * 查询所有销售单
     */
    private void doListAll(HttpServletRequest request, HttpServletResponse response)
            throws Exception {
        List<Invoice> invoices = salesInvoiceService.listAll();
        ResponseUtil.sendSuccessResponse(response, invoices);
    }

    /**
     * 新增销售单（含分录）
     */
    private void doAdd(HttpServletRequest request, HttpServletResponse response)
            throws Exception {
        // 获取销售单基本信息
        String id = ResponseUtil.getParameter(request,"id");
        String customerId = ResponseUtil.getParameter(request,"customerId");
        String issueDateStr = ResponseUtil.getParameter(request,"issueDate");
        String paymentDateStr = ResponseUtil.getParameter(request,"paymentDate");
        String status = ResponseUtil.getParameter(request,"status");
        String transactionId = ResponseUtil.getParameter(request,"transactionId");
        String description = ResponseUtil.getParameter(request,"description");

        // 参数校验
        ResponseUtil.validateRequiredParameter(id, "销售单ID");
        ResponseUtil.validateRequiredParameter(customerId, "客户ID");
        ResponseUtil.validateRequiredParameter(issueDateStr, "开票日期");
        ResponseUtil.validateRequiredParameter(status, "状态");
        ResponseUtil.validateRequiredParameter(transactionId, "交易ID");

        Date issueDate = java.sql.Date.valueOf(issueDateStr);
        Date paymentDate = (paymentDateStr != null && !paymentDateStr.isEmpty()) ?
                java.sql.Date.valueOf(paymentDateStr) : null;

        // 创建Invoice对象（基于Invoice）
        Invoice invoice = new Invoice();
        invoice.setId(id);
        invoice.setCustomerId(customerId);
        invoice.setIssueDate(issueDate);
        invoice.setPaymentDate(paymentDate);
        invoice.setStatus(status);
        invoice.setTransactionId(transactionId);
        invoice.setDescription(description);

        // 获取发票分录信息
        List<Split> splits = new ArrayList<>();
        String[] accountIds = request.getParameterValues("accountId");
        String[] descriptions = request.getParameterValues("description");
        String[] quantities = request.getParameterValues("quantity");
        String[] prices = request.getParameterValues("price");
        String[] amounts = request.getParameterValues("amount");
        String[] directions = request.getParameterValues("direction");

        if (accountIds != null && accountIds.length > 0) {
            for (int i = 0; i < accountIds.length; i++) {
                ResponseUtil.validateRequiredParameter(accountIds[i], "科目ID" + (i + 1));
                ResponseUtil.validateRequiredParameter(quantities[i], "数量" + (i + 1));
                ResponseUtil.validateRequiredParameter(prices[i], "单价" + (i + 1));
                ResponseUtil.validateRequiredParameter(directions[i], "借贷方向" + (i + 1));

                Split split = new Split();
                split.setId("SI_SPLIT_" + System.currentTimeMillis() + "_" + i);
                split.setTransactionId(transactionId);
                split.setAccountId(accountIds[i]);
                split.setDescription(descriptions[i] != null ? descriptions[i] : "");
                split.setQuantity(Integer.parseInt(quantities[i]));
                split.setPrice(Float.parseFloat(prices[i]));
                split.setAmount(Float.parseFloat(amounts[i]));
                split.setDirection(directions[i]);

                // 设置固定7%税率
                split.setTax(split.getQuantity() * split.getPrice() * 0.07f);

                splits.add(split);
            }
        }

        // 调用Service创建销售单
        boolean success = salesInvoiceService.addSalesInvoice(invoice, splits);
        if (success) {
            ResponseUtil.sendSuccessResponse(response, "销售单创建成功");
        } else {
            ResponseUtil.sendErrorResponse(response, "销售单创建失败");
        }
    }

    /**
     * 更新销售单状态
     */
    private void doUpdateStatus(HttpServletRequest request, HttpServletResponse response)
            throws Exception {
        String invoiceId = ResponseUtil.getParameter(request,"invoiceId");
        String status = ResponseUtil.getParameter(request,"status");

        ResponseUtil.validateRequiredParameter(invoiceId, "销售单ID");
        ResponseUtil.validateRequiredParameter(status, "状态");

        boolean success = salesInvoiceService.updateInvoiceStatus(invoiceId, status);
        if (success) {
            ResponseUtil.sendSuccessResponse(response, "销售单状态更新成功");
        } else {
            ResponseUtil.sendErrorResponse(response, "销售单状态更新失败");
        }
    }

    /**
     * 删除销售单
     */
    protected void doDelete(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String invoiceId = ResponseUtil.getParameter(request,"invoiceId");
        ResponseUtil.validateRequiredParameter(invoiceId, "销售单ID");

        boolean success = salesInvoiceService.deleteSalesInvoice(invoiceId);
        if (success) {
            ResponseUtil.sendSuccessResponse(response, "销售单删除成功");
        } else {
            ResponseUtil.sendErrorResponse(response, "销售单删除失败");
        }
    }

    /**
     * 收取销售单款项
     */
    private void doCollect(HttpServletRequest request, HttpServletResponse response)
            throws Exception {
        String invoiceId = ResponseUtil.getParameter(request,"invoiceId");
        String paymentDateStr = ResponseUtil.getParameter(request,"paymentDate");

        ResponseUtil.validateRequiredParameter(invoiceId, "销售单ID");
        ResponseUtil.validateRequiredParameter(paymentDateStr, "收款日期");

        Date paymentDate = java.sql.Date.valueOf(paymentDateStr);

        boolean success = salesInvoiceService.collectSalesInvoice(invoiceId, paymentDate);
        if (success) {
            ResponseUtil.sendSuccessResponse(response, "销售单收款成功");
        } else {
            ResponseUtil.sendErrorResponse(response, "销售单收款失败");
        }
    }
}