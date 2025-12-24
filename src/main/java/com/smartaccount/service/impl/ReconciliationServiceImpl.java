package com.smartaccount.service.impl;

import com.smartaccount.dao.*;
import com.smartaccount.dao.AccountDAO;
import com.smartaccount.dao.SplitDAO;
import com.smartaccount.dao.TransactionDAO;
import com.smartaccount.exception.ServiceException;
import com.smartaccount.model.*;
import com.smartaccount.model.Account;
import com.smartaccount.model.Split;
import com.smartaccount.model.Transaction;
import com.smartaccount.service.ReconciliationService;
import com.smartaccount.util.DatabaseUtil;
import com.smartaccount.util.ValidationUtil;

import java.sql.Connection;
import java.util.*;

/**
 * 对账服务实现类
 * 匹配用例 UC003
 */
public class ReconciliationServiceImpl implements ReconciliationService {

    private AccountDAO accountDAO;
    private TransactionDAO transactionDAO;
    private SplitDAO splitDAO;

    public void setAccountDAO(AccountDAO accountDAO) {
        this.accountDAO = accountDAO;
    }

    public void setTransactionDAO(TransactionDAO transactionDAO) {
        this.transactionDAO = transactionDAO;
    }

    public void setSplitDAO(SplitDAO splitDAO) {
        this.splitDAO = splitDAO;
    }

    @Override
    public Map<String, Object> doReconciliation(String accountId, Date closingDate,
                                             Float startBalance, Float endBalance,
                                             boolean includeSubAccount,
                                             List<String> selectedTransactionIds) throws ServiceException {
        // 参数校验
        ValidationUtil.assertNotNull(accountId, "账户ID");
        ValidationUtil.assertNotNull(closingDate, "结账日期");
        ValidationUtil.assertNotNull(startBalance, "起始余额");
        ValidationUtil.assertNotNull(endBalance, "期末余额");
        ValidationUtil.assertNotNull(selectedTransactionIds, "已勾选交易列表");

        if (!ValidationUtil.isValidAmount(startBalance)) {
            throw new ServiceException("起始余额格式不正确");
        }

        if (!ValidationUtil.isValidAmount(endBalance)) {
            throw new ServiceException("期末余额格式不正确");
        }

        Connection conn = null;
        try {
            conn = DatabaseUtil.getConnection();
            DatabaseUtil.beginTransaction(conn);

            // 校验账户存在性
            Account account = accountDAO.getById(accountId);
            if (account == null) {
                throw new ServiceException("对账账户无效");
            }

            // 获取待对账交易
            List<Map<String, Object>> pendingTransactions = getPendingTransactions(accountId, closingDate, includeSubAccount);

            // 统计已勾选交易总金额
            double selectedTotal = 0.0;
            Map<String, Object> selectedTransactionMap = new HashMap<>();

            for (String transactionId : selectedTransactionIds) {
                boolean found = false;
                for (Map<String, Object> trans : pendingTransactions) {
                    if (transactionId.equals(trans.get("transactionId"))) {
                        Double amount = (Double) trans.get("amount");
                        selectedTotal += amount;
                        selectedTransactionMap.put(transactionId, trans);
                        found = true;
                        break;
                    }
                }
                if (!found) {
                    throw new ServiceException("选择的交易不在待对账范围内: " + transactionId);
                }
            }

            // 计算期望差额
            double expectedDifference = endBalance - startBalance;
            double actualDifference = selectedTotal;

            // 校验平衡
            if (Math.abs(expectedDifference - actualDifference) > 0.01) {
                Map<String, Object> result = new HashMap<>();
                result.put("success", false);
                result.put("message", "对账不平衡，差额为 " + (expectedDifference - actualDifference) + " 元");
                result.put("expectedDifference", expectedDifference);
                result.put("actualDifference", actualDifference);
                result.put("difference", expectedDifference - actualDifference);
                result.put("selectedTransactions", selectedTransactionMap);

                DatabaseUtil.rollbackTransaction(conn);
                return result;
            }

            // 如果平衡，标记交易为已对账
            // 注意：这里需要在交易表中添加对账状态字段，由于现有结构限制，我们简化处理
            // 实际应该更新交易的对账状态

            // 更新账户余额
            Account updatedAccount = new Account();
            updatedAccount.setId(accountId);
            updatedAccount.setName(account.getName());
            updatedAccount.setType(account.getType());
            updatedAccount.setParentId(account.getParentId());
            updatedAccount.setBalance(endBalance);

            int updateResult = accountDAO.update(updatedAccount);
            if (updateResult <= 0) {
                throw new ServiceException("更新账户余额失败");
            }

            DatabaseUtil.commitTransaction(conn);

            // 生成对账报告
            Map<String, Object> report = new HashMap<>();
            report.put("success", true);
            report.put("message", "对账成功");
            report.put("accountId", accountId);
            report.put("accountName", account.getName());
            report.put("closingDate", closingDate);
            report.put("startBalance", startBalance);
            report.put("endBalance", endBalance);
            report.put("selectedTotal", selectedTotal);
            report.put("transactionCount", selectedTransactionIds.size());
            report.put("selectedTransactions", selectedTransactionMap);

            return report;

        } catch (Exception e) {
            if (conn != null) {
                DatabaseUtil.rollbackTransaction(conn);
            }
            if (e instanceof ServiceException) {
                throw (ServiceException) e;
            }
            throw new ServiceException("执行对账失败", e);
        } finally {
            DatabaseUtil.close(conn);
        }
    }

    @Override
    public Map<String, Object> generateReconciliationReport(String accountId, Date closingDate) throws ServiceException {
        ValidationUtil.assertNotNull(accountId, "账户ID");
        ValidationUtil.assertNotNull(closingDate, "结账日期");

        try {
            Account account = accountDAO.getById(accountId);
            if (account == null) {
                throw new ServiceException("账户不存在");
            }

            Map<String, Object> report = new HashMap<>();
            report.put("accountId", accountId);
            report.put("accountName", account.getName());
            report.put("accountType", account.getType());
            report.put("closingDate", closingDate);
            report.put("currentBalance", account.getBalance());

            // 获取待对账交易
            List<Map<String, Object>> pendingTransactions = getPendingTransactions(accountId, closingDate, true);
            report.put("pendingTransactions", pendingTransactions);
            report.put("pendingCount", pendingTransactions.size());

            double pendingTotal = 0.0;
            for (Map<String, Object> trans : pendingTransactions) {
                pendingTotal += (Double) trans.get("amount");
            }
            report.put("pendingTotal", pendingTotal);

            // 对账状态
            report.put("reconciliationStatus", pendingTransactions.isEmpty() ? "completed" : "pending");

            return report;

        } catch (Exception e) {
            throw new ServiceException("生成对账报告失败", e);
        }
    }

    @Override
    public List<Map<String, Object>> getPendingTransactions(String accountId, Date closingDate, boolean includeSubAccount) throws ServiceException {
        ValidationUtil.assertNotNull(accountId, "账户ID");
        ValidationUtil.assertNotNull(closingDate, "结账日期");

        try {
            List<Map<String, Object>> pendingTransactions = new ArrayList<>();

            // 获取该账户在结账日期及之前的已过账且未对账的交易
            List<Transaction> transactions = transactionDAO.listByDateRange(
                new Date(0), closingDate);

            // 获取所有相关分录
            for (Transaction transaction : transactions) {
                if (!"paid".equals(transaction.getStatus())) {
                    continue; // 跳过未过账的交易
                }

                List<Split> splits = splitDAO.listByAccountIdAndTransactionId(accountId, transaction.getId());
                if (splits.isEmpty()) {
                    continue;
                }

                for (Split split : splits) {
                    // 检查日期是否在结账日期之前
                    if (split.getCreatedAt().after(closingDate)) {
                        continue;
                    }

                    Map<String, Object> transInfo = new HashMap<>();
                    transInfo.put("transactionId", transaction.getId());
                    transInfo.put("splitId", split.getId());
                    transInfo.put("description", transaction.getDescription());
                    transInfo.put("date", transaction.getDate());
                    transInfo.put("amount", split.getAmount());
                    transInfo.put("direction", split.getDirection());
                    transInfo.put("accountId", accountId);
                    pendingTransactions.add(transInfo);
                }
            }

            // 按日期排序
            pendingTransactions.sort((a, b) -> {
                Date dateA = (Date) a.get("date");
                Date dateB = (Date) b.get("date");
                return dateA.compareTo(dateB);
            });

            return pendingTransactions;

        } catch (Exception e) {
            throw new ServiceException("获取待对账交易失败", e);
        }
    }

    @Override
    public boolean addAdjustmentEntry(String accountId, Float adjustmentAmount,
                                    String description, String bookId) throws ServiceException {
        ValidationUtil.assertNotNull(accountId, "账户ID");
        ValidationUtil.assertNotNull(adjustmentAmount, "调整金额");
        ValidationUtil.assertNotNull(description, "调整说明");
        ValidationUtil.assertNotNull(bookId, "账簿ID");

        Connection conn = null;
        try {
            conn = DatabaseUtil.getConnection();
            DatabaseUtil.beginTransaction(conn);

            // 校验账户存在性
            Account account = accountDAO.getById(accountId);
            if (account == null) {
                throw new ServiceException("账户不存在");
            }

            // 创建调整交易
            String transactionId = "ADJ_" + System.currentTimeMillis();
            Transaction adjustmentTransaction = new Transaction();
            adjustmentTransaction.setId(transactionId);
            adjustmentTransaction.setDescription(description);
            adjustmentTransaction.setDate(new Date());
            adjustmentTransaction.setBookId(bookId);
            adjustmentTransaction.setStatus("paid");

            // 创建调整分录（一对相反方向的分录）
            List<Split> adjustmentSplits = new ArrayList<>();

            // 主调整分录
            Split mainSplit = new Split();
            mainSplit.setId("ADJ_SPLIT_1_" + System.currentTimeMillis());
            mainSplit.setTransactionId(transactionId);
            mainSplit.setAccountId(accountId);
            mainSplit.setQuantity(1);
            mainSplit.setPrice(Math.abs(adjustmentAmount));
            mainSplit.setTax(0);
            mainSplit.setAmount(Math.abs(adjustmentAmount));
            mainSplit.setDirection(adjustmentAmount >= 0 ? "debit" : "credit");
            adjustmentSplits.add(mainSplit);

            // 平衡分录（默认使用权益科目进行调整）
            String equityAccountId = "equity001"; // 假设存在权益科目
            Split balanceSplit = new Split();
            balanceSplit.setId("ADJ_SPLIT_2_" + System.currentTimeMillis());
            balanceSplit.setTransactionId(transactionId);
            balanceSplit.setAccountId(equityAccountId);
            balanceSplit.setQuantity(1);
            balanceSplit.setPrice(Math.abs(adjustmentAmount));
            balanceSplit.setTax(0);
            balanceSplit.setAmount(Math.abs(adjustmentAmount));
            balanceSplit.setDirection(adjustmentAmount >= 0 ? "credit" : "debit");
            adjustmentSplits.add(balanceSplit);

            // 保存调整交易和分录
            int transactionResult = transactionDAO.add(adjustmentTransaction);
            if (transactionResult <= 0) {
                throw new ServiceException("创建调整交易失败");
            }

            for (Split split : adjustmentSplits) {
                int splitResult = splitDAO.add(split);
                if (splitResult <= 0) {
                    throw new ServiceException("创建调整分录失败");
                }
            }

            DatabaseUtil.commitTransaction(conn);
            return true;

        } catch (Exception e) {
            if (conn != null) {
                DatabaseUtil.rollbackTransaction(conn);
            }
            if (e instanceof ServiceException) {
                throw (ServiceException) e;
            }
            throw new ServiceException("添加调整分录失败", e);
        } finally {
            DatabaseUtil.close(conn);
        }
    }

    @Override
    public boolean canReconcile(String accountId, Date closingDate) throws ServiceException {
        try {
            Account account = accountDAO.getById(accountId);
            if (account == null) {
                return false;
            }

            // 检查是否有未过账的交易
            List<Transaction> unpaidTransactions = transactionDAO.listByStatus("unpaid");
            for (Transaction transaction : unpaidTransactions) {
                if (transaction.getDate().before(closingDate) || transaction.getDate().equals(closingDate)) {
                    return false; // 存在结账日期之前未过账的交易
                }
            }

            return true;

        } catch (Exception e) {
            throw new ServiceException("检查对账条件失败", e);
        }
    }

    @Override
    public List<Map<String, Object>> getReconciliationHistory(String accountId) throws ServiceException {
        ValidationUtil.assertNotNull(accountId, "账户ID");

        try {
            // 由于现有数据库结构限制，这里返回空列表
            // 实际应该有对账记录表来存储历史对账信息
            return new ArrayList<>();

        } catch (Exception e) {
            throw new ServiceException("获取对账历史失败", e);
        }
    }
}