package com.smartaccount.service;

import com.smartaccount.exception.ServiceException;
import com.smartaccount.model.Split;
import com.smartaccount.model.Transaction;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 交易分录服务接口
 * 匹配用例 UC002
 */
public interface TransactionService {

    /**
     * 创建交易（含分录）
     * @param transaction 交易对象
     * @param splits 分录列表
     * @return 操作是否成功
     * @throws ServiceException 业务异常
     */
    boolean createTransaction(Transaction transaction, List<Split> splits) throws ServiceException;


    /**
     * 交易过账
     * @param transactionId 交易ID
     * @return 操作是否成功
     * @throws ServiceException 业务异常
     */
    boolean postTransaction(String transactionId) throws ServiceException;

    /**
     * 取消过账
     * @param transactionId 交易ID
     * @return 操作是否成功
     * @throws ServiceException 业务异常
     */
    boolean unpostTransaction(String transactionId) throws ServiceException;

    /**
     * 更新交易
     * @param transaction 交易对象
     * @return 操作是否成功
     * @throws ServiceException 业务异常
     */
    boolean updateTransaction(Transaction transaction, List<Split> splits) throws ServiceException;
    default boolean updateTransaction(Transaction transaction) throws ServiceException {
        // 默认日期可以是当前日期，或业务默认值（比如报表截止日期）
        return updateTransaction(transaction, new ArrayList<>());
    }

    /**
     * 删除交易
     * @param transactionId 交易ID
     * @return 操作是否成功
     * @throws ServiceException 业务异常
     */
    boolean deleteTransaction(String transactionId) throws ServiceException;

    /**
     * 按ID查询交易
     * @param transactionId 交易ID
     * @return 交易对象
     * @throws ServiceException 业务异常
     */
    Transaction getById(String transactionId) throws ServiceException;

    /**
     * 查询交易及关联分录
     *
     * @param transactionId 交易ID
     * @return 交易及分录信息
     * @throws ServiceException 业务异常
     */
    Map<String, Object> getTransactionWithSplits(String transactionId) throws ServiceException;

    /**
     * 按账簿ID查询交易
     * @param bookId 账簿ID
     * @return 交易列表
     * @throws ServiceException 业务异常
     */
    List<Transaction> listByBookId(String bookId) throws ServiceException;

    /**
     * 按账簿ID和日期范围查询交易
     * @param bookId 账簿ID
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 交易列表
     * @throws ServiceException 业务异常
     */
    List<Transaction> listByBookIdAndDate(String bookId, Date startDate, Date endDate)
            throws ServiceException;

    /**
     * 按状态查询交易
     * @param status 状态
     * @return 交易列表
     * @throws ServiceException 业务异常
     */
    List<Transaction> listByStatus(String status) throws ServiceException;

    /**
     * 查询所有交易
     * @return 交易列表
     * @throws ServiceException 业务异常
     */
    List<Transaction> listAll() throws ServiceException;

    /**
     * 校验交易借贷平衡
     * @param splits 分录列表
     * @return 平衡返回true，否则返回false
     * @throws ServiceException 业务异常
     */
    boolean validateBalance(List<Split> splits) throws ServiceException;


}