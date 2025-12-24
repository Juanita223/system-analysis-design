package com.smartaccount.servlet;

import com.smartaccount.exception.DaoException;
import com.smartaccount.exception.ServiceException;
import com.smartaccount.service.ReconciliationService;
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
 * 对账Servlet
 * 匹配用例 UC003、业务序列图 7.3
 */
@WebServlet("/reconciliation/*")
public class ReconciliationServlet extends HttpServlet {

    private ReconciliationService reconciliationService;

    @Override
    public void init() throws ServletException {
        super.init();
        // 初始化Service实例
        reconciliationService = new com.smartaccount.service.impl.ReconciliationServiceImpl();

        // 注入DAO依赖
        ((com.smartaccount.service.impl.ReconciliationServiceImpl) reconciliationService).setAccountDAO(
            new com.smartaccount.dao.impl.AccountDAOImpl());
        ((com.smartaccount.service.impl.ReconciliationServiceImpl) reconciliationService).setTransactionDAO(
            new com.smartaccount.dao.impl.TransactionDAOImpl());
        ((com.smartaccount.service.impl.ReconciliationServiceImpl) reconciliationService).setSplitDAO(
            new com.smartaccount.dao.impl.SplitDAOImpl());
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
                case "generateReport":
                    doGenerateReport(request, response);
                    break;
                case "getPendingTransactions":
                    doGetPendingTransactions(request, response);
                    break;
                case "getReconciliationHistory":
                    doGetReconciliationHistory(request, response);
                    break;
                case "canReconcile":
                    doCanReconcile(request, response);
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
                case "doReconciliation":
                    doDoReconciliation(request, response);
                    break;
                case "addAdjustmentEntry":
                    doAddAdjustmentEntry(request, response);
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
     * 生成对账报告
     */
    private void doGenerateReport(HttpServletRequest request, HttpServletResponse response)
            throws Exception {
        String accountId = ResponseUtil.getParameter(request, "accountId");
        String closingDateStr = ResponseUtil.getParameter(request, "closingDate");

        ResponseUtil.validateRequiredParameter(accountId, "账户ID");
        ResponseUtil.validateRequiredParameter(closingDateStr, "结账日期");

        Date closingDate = java.sql.Date.valueOf(closingDateStr);

        Map<String, Object> report = reconciliationService.generateReconciliationReport(accountId, closingDate);
        ResponseUtil.sendSuccessResponse(response, report);
    }

    /**
     * 获取待对账交易列表
     */
    private void doGetPendingTransactions(HttpServletRequest request, HttpServletResponse response)
            throws Exception {
        String accountId = ResponseUtil.getParameter(request, "accountId");
        String closingDateStr = ResponseUtil.getParameter(request, "closingDate");
        boolean includeSubAccount = Boolean.parseBoolean(ResponseUtil.getParameter(request, "includeSubAccount") != null
            ? ResponseUtil.getParameter(request, "includeSubAccount") : "false");

        ResponseUtil.validateRequiredParameter(accountId, "账户ID");
        ResponseUtil.validateRequiredParameter(closingDateStr, "结账日期");

        Date closingDate = java.sql.Date.valueOf(closingDateStr);

        List<Map<String, Object>> pendingTransactions = reconciliationService.getPendingTransactions(
            accountId, closingDate, includeSubAccount);
        ResponseUtil.sendSuccessResponse(response, pendingTransactions);
    }

    /**
     * 获取对账历史
     */
    private void doGetReconciliationHistory(HttpServletRequest request, HttpServletResponse response)
            throws Exception {
        String accountId = ResponseUtil.getParameter(request, "accountId");
        ResponseUtil.validateRequiredParameter(accountId, "账户ID");

        List<Map<String, Object>> history = reconciliationService.getReconciliationHistory(accountId);
        ResponseUtil.sendSuccessResponse(response, history);
    }

    /**
     * 检查是否可以对账
     */
    private void doCanReconcile(HttpServletRequest request, HttpServletResponse response)
            throws Exception {
        String accountId = ResponseUtil.getParameter(request, "accountId");
        String closingDateStr = ResponseUtil.getParameter(request, "closingDate");

        ResponseUtil.validateRequiredParameter(accountId, "账户ID");
        ResponseUtil.validateRequiredParameter(closingDateStr, "结账日期");

        Date closingDate = java.sql.Date.valueOf(closingDateStr);

        boolean canReconcile = reconciliationService.canReconcile(accountId, closingDate);
        ResponseUtil.sendSuccessResponse(response, canReconcile);
    }

    /**
     * 执行对账
     */
    private void doDoReconciliation(HttpServletRequest request, HttpServletResponse response)
            throws Exception {
        String accountId = ResponseUtil.getParameter(request, "accountId");
        String closingDateStr = ResponseUtil.getParameter(request, "closingDate");
        float startBalance = Float.parseFloat(ResponseUtil.getParameter(request, "startBalance"));
        float endBalance = Float.parseFloat(ResponseUtil.getParameter(request, "endBalance"));
        boolean includeSubAccount = Boolean.parseBoolean(ResponseUtil.getParameter(request, "includeSubAccount") != null
            ? ResponseUtil.getParameter(request, "includeSubAccount") : "false");

        // 获取已勾选的交易ID列表
        String[] selectedTransactionIds = request.getParameterValues("selectedTransactionIds");
        List<String> selectedList = new ArrayList<>();
        if (selectedTransactionIds != null) {
            for (String id : selectedTransactionIds) {
                selectedList.add(id);
            }
        }

        ResponseUtil.validateRequiredParameter(accountId, "账户ID");
        ResponseUtil.validateRequiredParameter(closingDateStr, "结账日期");

        Date closingDate = java.sql.Date.valueOf(closingDateStr);

        Map<String, Object> result = reconciliationService.doReconciliation(
            accountId, closingDate, startBalance, endBalance, includeSubAccount, selectedList);
        ResponseUtil.sendSuccessResponse(response, result);
    }

    /**
     * 添加调整分录
     */
    private void doAddAdjustmentEntry(HttpServletRequest request, HttpServletResponse response)
            throws Exception {
        String accountId = ResponseUtil.getParameter(request, "accountId");
        float adjustmentAmount = Float.parseFloat(ResponseUtil.getParameter(request, "adjustmentAmount"));
        String description = ResponseUtil.getParameter(request, "description");
        String bookId = ResponseUtil.getParameter(request, "bookId");

        ResponseUtil.validateRequiredParameter(accountId, "账户ID");
        ResponseUtil.validateRequiredParameter(description, "调整说明");
        ResponseUtil.validateRequiredParameter(bookId, "账簿ID");

        boolean success = reconciliationService.addAdjustmentEntry(accountId, adjustmentAmount, description, bookId);
        if (success) {
            ResponseUtil.sendSuccessResponse(response, "调整分录添加成功");
        } else {
            ResponseUtil.sendErrorResponse(response, "调整分录添加失败");
        }
    }
}