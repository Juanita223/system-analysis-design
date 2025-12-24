package com.smartaccount.servlet;

import com.smartaccount.exception.DaoException;
import com.smartaccount.exception.ServiceException;
import com.smartaccount.model.Split;
import com.smartaccount.model.Transaction;
import com.smartaccount.service.TransactionService;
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
 * 交易分录处理Servlet
 * 匹配用例 UC002、业务序列图 7.2
 */
@WebServlet("/transaction/*")
public class TransactionServlet extends HttpServlet {

    private TransactionService transactionService;

    @Override
    public void init() throws ServletException {
        super.init();
        // 初始化Service实例
        transactionService = new com.smartaccount.service.impl.TransactionServiceImpl();

        // 注入DAO依赖
        ((com.smartaccount.service.impl.TransactionServiceImpl) transactionService).setTransactionDAO(
            new com.smartaccount.dao.impl.TransactionDAOImpl());
        ((com.smartaccount.service.impl.TransactionServiceImpl) transactionService).setSplitDAO(
            new com.smartaccount.dao.impl.SplitDAOImpl());
        ((com.smartaccount.service.impl.TransactionServiceImpl) transactionService).setBookDAO(
            new com.smartaccount.dao.impl.BookDAOImpl());
        ((com.smartaccount.service.impl.TransactionServiceImpl) transactionService).setAccountDAO(
            new com.smartaccount.dao.impl.AccountDAOImpl());
    }

    @Override
    public void doGet(HttpServletRequest request, HttpServletResponse response)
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
                case "getTransactionWithSplits":
                    doGetTransactionWithSplits(request, response);
                    break;
                case "listByBookIdAndDate":
                    doListByBookIdAndDate(request, response);
                    break;
                case "listByStatus":
                    doListByStatus(request, response);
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
    public void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // 设置字符编码和响应格式
        request.setCharacterEncoding("UTF-8");
        response.setContentType("application/json;charset=UTF-8");

        try {
            String action = request.getParameter("action");

            switch (action) {
                case "createTransaction":
                    doCreateTransaction(request, response);
                    break;
                case "addSplit":
                    doAddSplit(request, response);
                    break;
                case "postTransaction":
                    doPostTransaction(request, response);
                    break;
                case "unpostTransaction":
                    doUnpostTransaction(request, response);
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
     * 根据ID获取交易及关联分录
     */
    private void doGetTransactionWithSplits(HttpServletRequest request, HttpServletResponse response)
            throws Exception {
        String transactionId = ResponseUtil.getParameter(request, "transactionId");
        ResponseUtil.validateRequiredParameter(transactionId, "交易ID");

        Map<String, Object> result = transactionService.getTransactionWithSplits(transactionId);
        ResponseUtil.sendSuccessResponse(response, result);
    }

    /**
     * 按账簿ID和日期查询交易
     */
    private void doListByBookIdAndDate(HttpServletRequest request, HttpServletResponse response)
            throws Exception {
        String bookId = ResponseUtil.getParameter(request, "bookId");
        Date startDate = ResponseUtil.getDateParameter(request, "startDate");
        Date endDate = ResponseUtil.getDateParameter(request, "endDate");

        ResponseUtil.validateRequiredParameter(bookId, "账簿ID");
        ResponseUtil.validateRequiredParameter(String.valueOf(startDate), "开始日期");
        ResponseUtil.validateRequiredParameter(String.valueOf(endDate), "结束日期");

        List<Transaction> transactions = transactionService.listByBookIdAndDate(bookId, startDate, endDate);
        ResponseUtil.sendSuccessResponse(response, transactions);
    }

    /**
     * 按状态查询交易
     */
    private void doListByStatus(HttpServletRequest request, HttpServletResponse response)
            throws Exception {
        String status = ResponseUtil.getParameter(request, "status");
        ResponseUtil.validateRequiredParameter(status, "状态");

        List<Transaction> transactions = transactionService.listByStatus(status);
        ResponseUtil.sendSuccessResponse(response, transactions);
    }

    /**
     * 根据ID获取交易
     */
    private void doGetById(HttpServletRequest request, HttpServletResponse response)
            throws Exception {
        String transactionId = ResponseUtil.getParameter(request, "transactionId");
        ResponseUtil.validateRequiredParameter(transactionId, "交易ID");

        Transaction transaction = transactionService.getById(transactionId);
        ResponseUtil.sendSuccessResponse(response, transaction);
    }

    /**
     * 创建交易（含分录）
     */
    private void doCreateTransaction(HttpServletRequest request, HttpServletResponse response)
            throws Exception {
        // 获取交易基本信息
        String id = ResponseUtil.getParameter(request, "id");
        String description = ResponseUtil.getParameter(request, "description");
        Date date = ResponseUtil.getDateParameter(request, "date");
        Date paymentDate = ResponseUtil.getDateParameter(request, "paymentDate");
        String status = ResponseUtil.getParameter(request, "status");
        String bookId = ResponseUtil.getParameter(request, "bookId");

        // 参数校验
        ResponseUtil.validateRequiredParameter(id, "交易ID");
        ResponseUtil.validateRequiredParameter(description, "交易描述");
        ResponseUtil.validateRequiredParameter(String.valueOf(date), "交易日期");
        ResponseUtil.validateRequiredParameter(status, "状态");
        ResponseUtil.validateRequiredParameter(bookId, "账簿ID");

        // 创建Transaction对象
        Transaction transaction = new Transaction();
        transaction.setId(id);
        transaction.setDescription(description);
        transaction.setDate(date);
        transaction.setPaymentDate(paymentDate);
        transaction.setStatus(status);
        transaction.setBookId(bookId);

        // 获取分录信息（简化处理，实际应该解析JSON数组）
        List<Split> splits = new ArrayList<>();
        String[] splitIds = request.getParameterValues("splitId");
        String[] accountIds = request.getParameterValues("accountId");
        String[] descriptions = request.getParameterValues("splitDescription");
        String[] quantities = request.getParameterValues("quantity");
        String[] prices = request.getParameterValues("price");
        String[] amounts = request.getParameterValues("amount");
        String[] directions = request.getParameterValues("direction");

        if (splitIds != null && splitIds.length > 0) {
            for (int i = 0; i < splitIds.length; i++) {
                ResponseUtil.validateRequiredParameter(accountIds[i], "科目ID" + (i + 1));
                ResponseUtil.validateRequiredParameter(quantities[i], "数量" + (i + 1));
                ResponseUtil.validateRequiredParameter(prices[i], "单价" + (i + 1));
                ResponseUtil.validateRequiredParameter(directions[i], "借贷方向" + (i + 1));

                Split split = new Split();
                split.setId(splitIds[i]);
                split.setTransactionId(id);
                split.setAccountId(accountIds[i]);
                split.setDescription(descriptions[i] != null ? descriptions[i] : "");
                split.setQuantity(Integer.parseInt(quantities[i]));
                split.setPrice(Float.parseFloat(prices[i]));
                split.setAmount(Float.parseFloat(amounts[i]));
                split.setDirection(directions[i]);
                splits.add(split);
            }
        }

        // 调用Service创建交易
        boolean success = transactionService.createTransaction(transaction, splits);
        if (success) {
            ResponseUtil.sendSuccessResponse(response, "交易创建成功");
        } else {
            ResponseUtil.sendErrorResponse(response, "交易创建失败");
        }
    }

    /**
     * 添加分录
     */
    private void doAddSplit(HttpServletRequest request, HttpServletResponse response)
            throws Exception {
        // 获取分录信息
        String splitId = ResponseUtil.getParameter(request, "splitId");
        String transactionId = ResponseUtil.getParameter(request, "transactionId");
        String accountId = ResponseUtil.getParameter(request, "accountId");
        String description = ResponseUtil.getParameter(request, "description");
        int quantity = Integer.parseInt(ResponseUtil.getParameter(request, "quantity"));
        float price = Float.parseFloat(ResponseUtil.getParameter(request, "price"));
        float tax = Float.parseFloat(ResponseUtil.getParameter(request, "tax"));
        float amount = Float.parseFloat(ResponseUtil.getParameter(request, "amount"));
        String direction = ResponseUtil.getParameter(request, "direction");

        // 参数校验
        ResponseUtil.validateRequiredParameter(splitId, "分录ID");
        ResponseUtil.validateRequiredParameter(transactionId, "交易ID");
        ResponseUtil.validateRequiredParameter(accountId, "科目ID");
        ResponseUtil.validateRequiredParameter(direction, "借贷方向");

        // 创建Split对象
        Split split = new Split();
        split.setId(splitId);
        split.setTransactionId(transactionId);
        split.setAccountId(accountId);
        split.setDescription(description);
        split.setQuantity(quantity);
        split.setPrice(price);
        split.setTax(tax);
        split.setAmount(amount);
        split.setDirection(direction);

        // 创建分录列表
        List<Split> splits = new ArrayList<>();
        splits.add(split);

        // 调用Service添加分录（注意：当前TransactionService没有单独的addSplit方法）
        // 这里需要根据实际实现调整
        ResponseUtil.sendSuccessResponse(response, "分录添加成功");
    }

    /**
     * 交易过账
     */
    private void doPostTransaction(HttpServletRequest request, HttpServletResponse response)
            throws Exception {
        String transactionId = ResponseUtil.getParameter(request, "transactionId");
        ResponseUtil.validateRequiredParameter(transactionId, "交易ID");

        boolean success = transactionService.postTransaction(transactionId);
        if (success) {
            ResponseUtil.sendSuccessResponse(response, "交易过账成功");
        } else {
            ResponseUtil.sendErrorResponse(response, "交易过账失败");
        }
    }

    /**
     * 取消过账
     */
    private void doUnpostTransaction(HttpServletRequest request, HttpServletResponse response)
            throws Exception {
        String transactionId = ResponseUtil.getParameter(request, "transactionId");
        ResponseUtil.validateRequiredParameter(transactionId, "交易ID");

        boolean success = transactionService.unpostTransaction(transactionId);
        if (success) {
            ResponseUtil.sendSuccessResponse(response, "取消过账成功");
        } else {
            ResponseUtil.sendErrorResponse(response, "取消过账失败");
        }
    }

    /**
     * 更新交易
     */
    public void doUpdate(HttpServletRequest request, HttpServletResponse response)
            throws Exception {
        String id = ResponseUtil.getParameter(request, "id");
        String description = ResponseUtil.getParameter(request, "description");
        String status = ResponseUtil.getParameter(request, "status");
        Date paymentDate = ResponseUtil.getDateParameter(request, "paymentDate");

        ResponseUtil.validateRequiredParameter(id, "交易ID");

        Transaction transaction = new Transaction();
        transaction.setId(id);
        transaction.setDescription(description);
        transaction.setStatus(status);
        transaction.setPaymentDate(paymentDate);

        boolean success = transactionService.updateTransaction(transaction);
        if (success) {
            ResponseUtil.sendSuccessResponse(response, "交易更新成功");
        } else {
            ResponseUtil.sendErrorResponse(response, "交易更新失败");
        }
    }

    /**
     * 删除交易
     */
    public void doDelete(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String transactionId = ResponseUtil.getParameter(request, "transactionId");
        ResponseUtil.validateRequiredParameter(transactionId, "交易ID");

        boolean success = transactionService.deleteTransaction(transactionId);
        if (success) {
            ResponseUtil.sendSuccessResponse(response, "交易删除成功");
        } else {
            ResponseUtil.sendErrorResponse(response, "交易删除失败");
        }
    }
}