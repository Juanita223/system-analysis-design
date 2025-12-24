package com.smartaccount.servlet;

import com.smartaccount.exception.DaoException;
import com.smartaccount.exception.ServiceException;
import com.smartaccount.service.BalanceSheetService;
import com.smartaccount.util.ResponseUtil;
import com.smartaccount.util.ValidationUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Date;
import java.util.Map;

/**
 * 资产负债表Servlet
 * 匹配用例 UC004、业务序列��� 7.4
 */
@WebServlet("/balanceSheet/*")
public class BalanceSheetServlet extends HttpServlet {

    private BalanceSheetService balanceSheetService;

    @Override
    public void init() throws ServletException {
        super.init();
        // 初始化Service实例
        balanceSheetService = new com.smartaccount.service.impl.BalanceSheetServiceImpl();

        // 注入DAO依赖
        ((com.smartaccount.service.impl.BalanceSheetServiceImpl) balanceSheetService).setAccountService(
            new com.smartaccount.service.impl.AccountServiceImpl());
        ((com.smartaccount.service.impl.BalanceSheetServiceImpl) balanceSheetService).setAccountDAO(
            new com.smartaccount.dao.impl.AccountDAOImpl());
        ((com.smartaccount.service.impl.BalanceSheetServiceImpl) balanceSheetService).setTransactionDAO(
            new com.smartaccount.dao.impl.TransactionDAOImpl());
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // 设置字符编码和响应格式
        request.setCharacterEncoding("UTF-8");
        response.setContentType("application/json;charset=UTF-8");

        try {
            String action = request.getParameter("action");

            if ("generate".equals(action)) {
                doGenerate(request, response);
            } else if ("export".equals(action)) {
                doExport(request, response);
            } else if ("checkPreconditions".equals(action)) {
                doCheckPreconditions(request, response);
            } else {
                ResponseUtil.sendErrorResponse(response, "无效的操作类型，请使用action=generate或action=export");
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
            // doPost方法仅用于支持异步生成，实际生成逻辑在doGet中处理
            ResponseUtil.sendErrorResponse(response, "请使用GET方法访问此接口");
        } catch (Exception e) {
            ResponseUtil.sendErrorResponse(response, "系统内部错误：" + e.getMessage());
        }
    }

    /**
     * 生成资产负债表
     */
    private void doGenerate(HttpServletRequest request, HttpServletResponse response)
            throws Exception {
        String reportDateStr = ResponseUtil.getParameter(request, "reportDate");

        ResponseUtil.validateRequiredParameter(reportDateStr, "报表日期");

        Date reportDate = java.sql.Date.valueOf(reportDateStr);

        Map<String, Object> balanceSheet = balanceSheetService.generateBalanceSheet(reportDate);
        ResponseUtil.sendSuccessResponse(response, balanceSheet);
    }

    /**
     * 导出资产负债表
     */
    private void doExport(HttpServletRequest request, HttpServletResponse response)
            throws Exception {
        String reportDateStr = ResponseUtil.getParameter(request, "reportDate");
        String format = ResponseUtil.getParameter(request, "format");

        ResponseUtil.validateRequiredParameter(reportDateStr, "报表日期");
        ResponseUtil.validateRequiredParameter(format, "导出格式");

        Date reportDate = java.sql.Date.valueOf(reportDateStr);

        boolean success = balanceSheetService.exportBalanceSheet(reportDate, format);
        if (success) {
            ResponseUtil.sendSuccessResponse(response, "资产负债表导出成功，格式：" + format);
        } else {
            ResponseUtil.sendErrorResponse(response, "资产负债表导出失败");
        }
    }

    /**
     * 检查生成前置条件
     */
    private void doCheckPreconditions(HttpServletRequest request, HttpServletResponse response)
            throws Exception {
        String reportDateStr = ResponseUtil.getParameter(request, "reportDate");

        ResponseUtil.validateRequiredParameter(reportDateStr, "报表日期");

        Date reportDate = java.sql.Date.valueOf(reportDateStr);

        Map<String, Object> result = balanceSheetService.checkReportPreconditions(reportDate);
        ResponseUtil.sendSuccessResponse(response, result);
    }
}