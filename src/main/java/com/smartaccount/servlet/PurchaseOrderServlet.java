package com.smartaccount.servlet;

import com.smartaccount.exception.DaoException;
import com.smartaccount.exception.ServiceException;
import com.smartaccount.model.Bill;
import com.smartaccount.model.Split;
import com.smartaccount.service.PurchaseOrderService;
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
 * 采购单管理Servlet（基于BillDAO实现）
 * 匹配用例 UC006、业务序列图 7.6
 */
@WebServlet("/purchaseOrder/*")
public class PurchaseOrderServlet extends HttpServlet {

    private PurchaseOrderService purchaseOrderService;

    @Override
    public void init() throws ServletException {
        super.init();
        // 初始化Service实例
        purchaseOrderService = new com.smartaccount.service.impl.PurchaseOrderServiceImpl();

        // 注入DAO依赖
        ((com.smartaccount.service.impl.PurchaseOrderServiceImpl) purchaseOrderService).setBillDAO(
            new com.smartaccount.dao.impl.BillDAOImpl());
        ((com.smartaccount.service.impl.PurchaseOrderServiceImpl) purchaseOrderService).setSupplierDAO(
            new com.smartaccount.dao.impl.SupplierDAOImpl());
        ((com.smartaccount.service.impl.PurchaseOrderServiceImpl) purchaseOrderService).setTransactionDAO(
            new com.smartaccount.dao.impl.TransactionDAOImpl());
        ((com.smartaccount.service.impl.PurchaseOrderServiceImpl) purchaseOrderService).setSplitDAO(
            new com.smartaccount.dao.impl.SplitDAOImpl());
        ((com.smartaccount.service.impl.PurchaseOrderServiceImpl) purchaseOrderService).setAccountDAO(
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
                case "getPurchaseOrderWithSplits":
                    doGetPurchaseOrderWithSplits(request, response);
                    break;
                case "listBySupplierIdAndStatus":
                    doListBySupplierIdAndStatus(request, response);
                    break;
                case "listBySupplierId":
                    doListBySupplierId(request, response);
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
                case "pay":
                    doPay(request, response);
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
     * 根据ID获取采购单
     */
    private void doGetById(HttpServletRequest request, HttpServletResponse response)
            throws Exception {
        String purchaseOrderId = ResponseUtil.getParameter(request,"purchaseOrderId");
        ResponseUtil.validateRequiredParameter(purchaseOrderId, "采购单ID");

        Bill purchaseOrder = purchaseOrderService.getById(purchaseOrderId);
        ResponseUtil.sendSuccessResponse(response, purchaseOrder);
    }

    /**
     * 获取采购单及关联分录
     */
    private void doGetPurchaseOrderWithSplits(HttpServletRequest request, HttpServletResponse response)
            throws Exception {
        String purchaseOrderId = ResponseUtil.getParameter(request,"purchaseOrderId");
        ResponseUtil.validateRequiredParameter(purchaseOrderId, "采购单ID");

        Map<String, Object> result = purchaseOrderService.getPurchaseOrderWithSplits(purchaseOrderId);
        ResponseUtil.sendSuccessResponse(response, result);
    }

    /**
     * 按供应商ID和状态查询采购单
     */
    private void doListBySupplierIdAndStatus(HttpServletRequest request, HttpServletResponse response)
            throws Exception {
        String supplierId = ResponseUtil.getParameter(request,"supplierId");
        String status = ResponseUtil.getParameter(request,"status");

        ResponseUtil.validateRequiredParameter(supplierId, "供应商ID");
        ResponseUtil.validateRequiredParameter(status, "状态");

        List<Bill> purchaseOrders = purchaseOrderService.listBySupplierIdAndStatus(supplierId, status);
        ResponseUtil.sendSuccessResponse(response, purchaseOrders);
    }

    /**
     * 按供应商ID查询采购单
     */
    private void doListBySupplierId(HttpServletRequest request, HttpServletResponse response)
            throws Exception {
        String supplierId = ResponseUtil.getParameter(request,"supplierId");
        ResponseUtil.validateRequiredParameter(supplierId, "供应商ID");

        List<Bill> purchaseOrders = purchaseOrderService.listBySupplierId(supplierId);
        ResponseUtil.sendSuccessResponse(response, purchaseOrders);
    }

    /**
     * 按状态查询采购单
     */
    private void doListByStatus(HttpServletRequest request, HttpServletResponse response)
            throws Exception {
        String status = ResponseUtil.getParameter(request,"status");
        ResponseUtil.validateRequiredParameter(status, "状态");

        List<Bill> purchaseOrders = purchaseOrderService.listByStatus(status);
        ResponseUtil.sendSuccessResponse(response, purchaseOrders);
    }

    /**
     * 按日期范围查询采购单
     */
    private void doListByDateRange(HttpServletRequest request, HttpServletResponse response)
            throws Exception {
        String startDateStr = ResponseUtil.getParameter(request,"startDate");
        String endDateStr = ResponseUtil.getParameter(request,"endDate");

        ResponseUtil.validateRequiredParameter(startDateStr, "开始日期");
        ResponseUtil.validateRequiredParameter(endDateStr, "结束日期");

        Date startDate = java.sql.Date.valueOf(startDateStr);
        Date endDate = java.sql.Date.valueOf(endDateStr);

        List<Bill> purchaseOrders = purchaseOrderService.listByDateRange(startDate, endDate);
        ResponseUtil.sendSuccessResponse(response, purchaseOrders);
    }

    /**
     * 查询所有采购单
     */
    private void doListAll(HttpServletRequest request, HttpServletResponse response)
            throws Exception {
        List<Bill> purchaseOrders = purchaseOrderService.listAll();
        ResponseUtil.sendSuccessResponse(response, purchaseOrders);
    }

    /**
     * 新增采购单（含分录）
     */
    private void doAdd(HttpServletRequest request, HttpServletResponse response)
            throws Exception {
        // 获取采购单基本信息
        String id = ResponseUtil.getParameter(request,"id");
        String supplierId = ResponseUtil.getParameter(request,"supplierId");
        String issueDateStr = ResponseUtil.getParameter(request,"issueDate");
        String paymentDateStr = ResponseUtil.getParameter(request,"paymentDate");
        String status = ResponseUtil.getParameter(request,"status");
        String transactionId = ResponseUtil.getParameter(request,"transactionId");
        String description = ResponseUtil.getParameter(request,"description");

        // 参数校验
        ResponseUtil.validateRequiredParameter(id, "采购单ID");
        ResponseUtil.validateRequiredParameter(supplierId, "供应商ID");
        ResponseUtil.validateRequiredParameter(issueDateStr, "账单日期");
        ResponseUtil.validateRequiredParameter(status, "状态");
        ResponseUtil.validateRequiredParameter(transactionId, "交易ID");

        Date issueDate = java.sql.Date.valueOf(issueDateStr);
        Date paymentDate = (paymentDateStr != null && !paymentDateStr.isEmpty()) ?
                java.sql.Date.valueOf(paymentDateStr) : null;

        // 创建Bill对象（基于Bill）
        Bill bill = new Bill();
        bill.setId(id);
        bill.setSupplierId(supplierId);
        bill.setIssueDate(issueDate);
        bill.setPaymentDate(paymentDate);
        bill.setStatus(status);
        bill.setTransactionId(transactionId);
        bill.setDescription(description);

        // 获取分录信息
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
                split.setId("PO_SPLIT_" + System.currentTimeMillis() + "_" + i);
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

        // 调用Service创建采购单
        boolean success = purchaseOrderService.addPurchaseOrder(bill, splits);
        if (success) {
            ResponseUtil.sendSuccessResponse(response, "采购单创建成功");
        } else {
            ResponseUtil.sendErrorResponse(response, "采购单创建失败");
        }
    }

    /**
     * 更新采购单状态
     */
    private void doUpdateStatus(HttpServletRequest request, HttpServletResponse response)
            throws Exception {
        String orderId = ResponseUtil.getParameter(request,"orderId");
        String status = ResponseUtil.getParameter(request,"status");

        ResponseUtil.validateRequiredParameter(orderId, "采购单ID");
        ResponseUtil.validateRequiredParameter(status, "状态");

        boolean success = purchaseOrderService.updateOrderStatus(orderId, status);
        if (success) {
            ResponseUtil.sendSuccessResponse(response, "采购单状态更新成功");
        } else {
            ResponseUtil.sendErrorResponse(response, "采购单状态更新失败");
        }
    }

    /**
     * 删除采购单
     */
    protected void doDelete(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String orderId = ResponseUtil.getParameter(request,"orderId");
        ResponseUtil.validateRequiredParameter(orderId, "采购单ID");

        boolean success = purchaseOrderService.deletePurchaseOrder(orderId);
        if (success) {
            ResponseUtil.sendSuccessResponse(response, "采购单删除成功");
        } else {
            ResponseUtil.sendErrorResponse(response, "采购单删除失败");
        }
    }

    /**
     * 支付采购单
     */
    private void doPay(HttpServletRequest request, HttpServletResponse response)
            throws Exception {
        String orderId = ResponseUtil.getParameter(request,"orderId");
        String paymentDateStr = ResponseUtil.getParameter(request,"paymentDate");

        ResponseUtil.validateRequiredParameter(orderId, "采购单ID");
        ResponseUtil.validateRequiredParameter(paymentDateStr, "支付日期");

        Date paymentDate = java.sql.Date.valueOf(paymentDateStr);

        boolean success = purchaseOrderService.payPurchaseOrder(orderId, paymentDate);
        if (success) {
            ResponseUtil.sendSuccessResponse(response, "采购单支付成功");
        } else {
            ResponseUtil.sendErrorResponse(response, "采购单支付失败");
        }
    }
}