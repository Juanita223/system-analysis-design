package com.smartaccount.service.impl;

import com.smartaccount.dao.AccountDAO;
import com.smartaccount.dao.BookDAO;
import com.smartaccount.dao.SplitDAO;
import com.smartaccount.dao.TransactionDAO;
import com.smartaccount.exception.ServiceException;
import com.smartaccount.model.Split;
import com.smartaccount.model.Transaction;
import com.smartaccount.service.TransactionService;
import com.smartaccount.util.DatabaseUtil;
import com.smartaccount.util.ValidationUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.*;

/**
 * 交易分录服务实现类
 * 匹配用例 UC002
 */
public class TransactionServiceImpl implements TransactionService {

    private TransactionDAO transactionDAO;
    private SplitDAO splitDAO;
    private BookDAO bookDAO;
    private AccountDAO accountDAO;
    private static final Logger logger = LoggerFactory.getLogger(TransactionServiceImpl.class);

    public void setTransactionDAO(TransactionDAO transactionDAO) {
        this.transactionDAO = transactionDAO;
    }

    public void setSplitDAO(SplitDAO splitDAO) {
        this.splitDAO = splitDAO;
    }

    public void setBookDAO(BookDAO bookDAO) {
        this.bookDAO = bookDAO;
    }

    public void setAccountDAO(AccountDAO accountDAO) {
        this.accountDAO = accountDAO;
    }

    @Override
    public boolean createTransaction(Transaction transaction, List<Split> splits) throws ServiceException {
        // 参数校验
        ValidationUtil.assertNotNull(transaction, "交易对象");
        ValidationUtil.assertNotNull(transaction.getId(), "交易ID");
        ValidationUtil.assertNotNull(transaction.getDescription(), "交易描述");
        ValidationUtil.assertNotNull(transaction.getDate(), "交易日期");
        ValidationUtil.assertNotNull(transaction.getBookId(), "账簿ID");
        ValidationUtil.assertNotNull(transaction.getStatus(), "交易状态");
        ValidationUtil.assertNotNull(splits, "分录列表");

        if (!ValidationUtil.isValidStatus(transaction.getStatus())) {
            throw new ServiceException("交易状态无效");
        }

        Connection conn = null;
        try {
            conn = DatabaseUtil.getConnection();
            DatabaseUtil.beginTransaction(conn);

            // 校验账簿存在性
            if (bookDAO.getById(transaction.getBookId()) == null) {
                throw new ServiceException("账簿不存在");
            }

            // 校验交易ID唯一性
            if (transactionDAO.existsById(transaction.getId())) {
                throw new ServiceException("交易编号已存在");
            }

            // 校验借贷平衡
            if (!validateBalance(splits)) {
                throw new ServiceException("交易借贷不平衡");
            }

            // 创建交易记录
            int transactionResult = transactionDAO.add(transaction);
            if (transactionResult <= 0) {
                throw new ServiceException("创建交易失败");
            }

            // 创建分录记录
            for (Split split : splits) {
                // 校验科目存在性
                if (accountDAO.getById(split.getAccountId()) == null) {
                    throw new ServiceException("分录中的科目不存在: " + split.getAccountId());
                }

                // 设置交易ID
                split.setTransactionId(transaction.getId());

                int splitResult = splitDAO.add(split);
                if (splitResult <= 0) {
                    throw new ServiceException("创建分录失败");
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
            throw new ServiceException("创建交易失败", e);
        } finally {
            DatabaseUtil.close(conn);
        }
    }

    @Override
    public boolean postTransaction(String transactionId) throws ServiceException {
        ValidationUtil.assertNotNull(transactionId, "交易ID");

        Connection conn = null;
        try {
            conn = DatabaseUtil.getConnection();
            DatabaseUtil.beginTransaction(conn);

            // 校验交易存在性
            Transaction transaction = transactionDAO.getById(transactionId);
            if (transaction == null) {
                throw new ServiceException("交易不存在");
            }

            if ("paid".equals(transaction.getStatus())) {
                throw new ServiceException("交易已过账，无需重复过账");
            }

            // 获取交易分录
            List<Split> splits = splitDAO.listByTransactionId(transactionId);
            if (splits == null || splits.isEmpty()) {
                throw new ServiceException("交易没有分录，无法过账");
            }

            // 更新交易状态为已支付
            Transaction updatedTransaction = new Transaction();
            updatedTransaction.setId(transactionId);
            updatedTransaction.setStatus("paid");
            updatedTransaction.setDescription(transaction.getDescription());
            updatedTransaction.setDate(transaction.getDate());
            updatedTransaction.setBookId(transaction.getBookId());

            int result = transactionDAO.update(updatedTransaction);
            if (result <= 0) {
                throw new ServiceException("更新交易状态失败");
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
            throw new ServiceException("交易过账失败", e);
        } finally {
            DatabaseUtil.close(conn);
        }
    }

    @Override
    public boolean unpostTransaction(String transactionId) throws ServiceException {
        ValidationUtil.assertNotNull(transactionId, "交易ID");

        Connection conn = null;
        try {
            conn = DatabaseUtil.getConnection();
            DatabaseUtil.beginTransaction(conn);

            // 校验交易存在性
            Transaction transaction = transactionDAO.getById(transactionId);
            if (transaction == null) {
                throw new ServiceException("交易不存在");
            }

            if ("unpaid".equals(transaction.getStatus())) {
                throw new ServiceException("交易未过账，无需取消过账");
            }

            // 更新交易状态为未支付
            Transaction updatedTransaction = new Transaction();
            updatedTransaction.setId(transactionId);
            updatedTransaction.setStatus("unpaid");
            updatedTransaction.setDescription(transaction.getDescription());
            updatedTransaction.setDate(transaction.getDate());
            updatedTransaction.setBookId(transaction.getBookId());

            int result = transactionDAO.update(updatedTransaction);
            if (result <= 0) {
                throw new ServiceException("更新交易状态失败");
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
            throw new ServiceException("取消过账失败", e);
        } finally {
            DatabaseUtil.close(conn);
        }
    }

    @Override
    public boolean updateTransaction(Transaction transaction, List<Split> splits) throws ServiceException {
        // 1. 原有参数校验（保留不动）
        ValidationUtil.assertNotNull(transaction, "交易对象");
        ValidationUtil.assertNotNull(transaction.getId(), "交易ID");
        // 新增：校验分账列表参数（非空/非空列表）
        ValidationUtil.assertNotNull(splits, "分账列表");
        if (splits.isEmpty()) {
            throw new ServiceException("分账列表不能为空");
        }

        Connection conn = null;
        try {
            // 2. 原有交易存在性校验（保留不动）
            Transaction existingTransaction = transactionDAO.getById(transaction.getId());
            if (existingTransaction == null) {
                throw new ServiceException("交易不存在");
            }

            // 3. 原有已过账交易规则校验（保留不动）
            if ("paid".equals(existingTransaction.getStatus())) {
                if (!transaction.getId().equals(existingTransaction.getId()) ||
                        !transaction.getBookId().equals(existingTransaction.getBookId())) {
                    throw new ServiceException("已过账的交易不允许修改关键信息");
                }
            }

            // ====================== 新增分账处理逻辑（核心）======================
            // 4. 获取数据库连接（如果原有代码没有，需补充；已有则复用）
            conn = DatabaseUtil.getConnection();
            conn.setAutoCommit(false); // 开启事务，保证交易+分账更新原子性

            // 5. 原有更新交易记录的逻辑（补充出来，必加）
            transactionDAO.update(transaction);

            // 6. 处理分账列表（核心新增）
            // 6.1 先删除该交易下原有分账记录
            splitDAO.deleteByTransactionId(transaction.getId());
            // 6.2 批量插入新的分账记录
            for (Split split : splits) {
                // 确保分账记录关联当前交易ID
                split.setTransactionId(transaction.getId());
                splitDAO.save(split);
            }

            // 7. 提交事务
            conn.commit();
            return true;

        } catch (SQLException e) {
            // 事务回滚
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    logger.error("事务回滚失败", ex);
                }
            }
            logger.error("更新交易及分账失败", e);
            throw new ServiceException("更新交易失败：" + e.getMessage());
        } finally {
            // 关闭连接
            if (conn != null) {
                try {
                    conn.close();
                } catch (SQLException e) {
                    logger.error("关闭数据库连接失败", e);
                }
            }
        }
    }

//    @Override
//    public boolean updateTransaction(Transaction transaction) throws ServiceException {
//        // 参数校验
//        ValidationUtil.assertNotNull(transaction, "交易对象");
//        ValidationUtil.assertNotNull(transaction.getId(), "交易ID");
//
//        Connection conn = null;
//        try {
//            // 校验交易存在性
//            Transaction existingTransaction = transactionDAO.getById(transaction.getId());
//            if (existingTransaction == null) {
//                throw new ServiceException("交易不存在");
//            }
//
//            // 已过账的交易不允许修改关键信息
//            if ("paid".equals(existingTransaction.getStatus())) {
//                if (!transaction.getId().equals(existingTransaction.getId()) ||
//                    !transaction.getBookId().equals(existingTransaction.getBookId())) {
//                    throw new ServiceException("已过账的交易不允许修改关键信息");
//                }
//            }
//
//            // 更新交易信息
//            int result = transactionDAO.update(transaction);
//            return result > 0;
//
//        } catch (Exception e) {
//            if (e instanceof ServiceException) {
//                throw e;
//            }
//            throw new ServiceException("更新交易失败", e);
//        }
//    }

    @Override
    public boolean deleteTransaction(String transactionId) throws ServiceException {
        ValidationUtil.assertNotNull(transactionId, "交易ID");

        Connection conn = null;
        try {
            conn = DatabaseUtil.getConnection();
            DatabaseUtil.beginTransaction(conn);

            // 校验交易存在性
            Transaction transaction = transactionDAO.getById(transactionId);
            if (transaction == null) {
                throw new ServiceException("交易不存在");
            }

            if ("paid".equals(transaction.getStatus())) {
                throw new ServiceException("已过账的交易不允许删除");
            }

            // 删除分录
            splitDAO.deleteByTransactionId(transactionId);

            // 删除交易
            int result = transactionDAO.deleteById(transactionId);
            if (result <= 0) {
                throw new ServiceException("删除交易失败");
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
            throw new ServiceException("删除交易失败", e);
        } finally {
            DatabaseUtil.close(conn);
        }
    }

    @Override
    public Transaction getById(String transactionId) throws ServiceException {
        ValidationUtil.assertNotNull(transactionId, "交易ID");

        try {
            Transaction transaction = transactionDAO.getById(transactionId);
            if (transaction == null) {
                throw new ServiceException("交易不存在");
            }
            return transaction;
        } catch (Exception e) {
            throw new ServiceException("查询交易失败", e);
        }
    }

    @Override
    public Map<String, Object> getTransactionWithSplits(String transactionId) throws ServiceException {
        ValidationUtil.assertNotNull(transactionId, "交易ID");

        try {
            // 查询交易
            Transaction transaction = transactionDAO.getById(transactionId);
            if (transaction == null) {
                throw new ServiceException("交易不存在");
            }

            // 查询分录
            List<Split> splits = splitDAO.listByTransactionId(transactionId);

            Map<String, Object> result = new HashMap<>();
            result.put("transaction", transaction);
            result.put("splits", splits != null ? splits : new ArrayList<>());

            // 计算借贷合计
            double debitTotal = 0.0;
            double creditTotal = 0.0;
            if (splits != null) {
                for (Split split : splits) {
                    if ("debit".equals(split.getDirection())) {
                        debitTotal += split.getAmount();
                    } else if ("credit".equals(split.getDirection())) {
                        creditTotal += split.getAmount();
                    }
                }
            }
            result.put("debitTotal", debitTotal);
            result.put("creditTotal", creditTotal);
            result.put("balance", debitTotal - creditTotal);

            return result;

        } catch (Exception e) {
            throw new ServiceException("查询交易及分录失败", e);
        }
    }

    @Override
    public List<Transaction> listByBookId(String bookId) throws ServiceException {
        ValidationUtil.assertNotNull(bookId, "账簿ID");

        try {
            return transactionDAO.listByBookId(bookId);
        } catch (Exception e) {
            throw new ServiceException("按账簿查询交易失败", e);
        }
    }

    @Override
    public List<Transaction> listByBookIdAndDate(String bookId, Date startDate, Date endDate) throws ServiceException {
        ValidationUtil.assertNotNull(bookId, "账簿ID");
        ValidationUtil.assertNotNull(startDate, "开始日期");
        ValidationUtil.assertNotNull(endDate, "结束日期");

        try {
            return transactionDAO.listByBookIdAndDate(bookId, startDate, endDate);
        } catch (Exception e) {
            throw new ServiceException("按账簿和日期查询交易失败", e);
        }
    }

    @Override
    public List<Transaction> listByStatus(String status) throws ServiceException {
        ValidationUtil.assertNotNull(status, "交易状态");

        if (!ValidationUtil.isValidStatus(status)) {
            throw new ServiceException("交易状态无效");
        }

        try {
            return transactionDAO.listByStatus(status);
        } catch (Exception e) {
            throw new ServiceException("按状态查询交易失败", e);
        }
    }

    @Override
    public List<Transaction> listAll() throws ServiceException {
        try {
            return transactionDAO.listAll();
        } catch (Exception e) {
            throw new ServiceException("查询所有交易失败", e);
        }
    }

    @Override
    public boolean validateBalance(List<Split> splits) throws ServiceException {
        if (splits == null || splits.isEmpty()) {
            throw new ServiceException("分录列表不能为空");
        }

        try {
            double debitTotal = 0.0;
            double creditTotal = 0.0;

            for (Split split : splits) {
                // 校验分录数据
                ValidationUtil.assertNotNull(split.getAccountId(), "科目ID");
                ValidationUtil.assertNotNull(split.getDirection(), "借贷方向");
                ValidationUtil.assertNotNull(split.getAmount() >= 0 ? null : "Invalid amount", "金额");

                if (!ValidationUtil.isValidDirection(split.getDirection())) {
                    throw new ServiceException("借贷方向无效");
                }

                // 累计借贷金额
                if ("debit".equals(split.getDirection())) {
                    debitTotal += split.getAmount();
                } else if ("credit".equals(split.getDirection())) {
                    creditTotal += split.getAmount();
                }
            }

            // 比较借贷合计，允许小数点精度误差
            return Math.abs(debitTotal - creditTotal) < 0.01;

        } catch (Exception e) {
            if (e instanceof ServiceException) {
                throw e;
            }
            throw new ServiceException("校验借贷平衡失败", e);
        }
    }
}