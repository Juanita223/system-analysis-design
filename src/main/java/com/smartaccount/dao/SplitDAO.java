package com.smartaccount.dao;

import com.smartaccount.model.Split;
import com.smartaccount.exception.DaoException;

import java.util.Date;
import java.util.List;

/**
 * 交易分录数据访问接口
 */
public interface SplitDAO {

    /**
     * 新增分录
     * @param split 分录对象
     * @return 影响的行数
     */
    int add(Split split);

    /**
     * 按ID删除分录
     * @param id 分录ID
     * @return 影响的行数
     */
    int deleteById(String id);

    /**
     * 更新分录信息
     * @param split 分录对象
     * @return 影响的行数
     */
    int update(Split split);

    /**
     * 按ID查询分录
     * @param id 分录ID
     * @return 分录对象，不存在返回null
     */
    Split getById(String id);

    /**
     * 查询所有分录
     * @return 分录列表
     */
    List<Split> listAll();

    /**
     * 按交易ID查询分录
     * @param transactionId 交易ID
     * @return 分录列表
     */
    List<Split> listByTransactionId(String transactionId);


    /**
     * 按账户ID查询分录
     * @param accountId 账户ID
     * @return 分录列表
     */
    List<Split> listByAccountId(String accountId);

    /**
     * 按借贷方向查询分录
     * @param direction 借贷方向（debit/credit）
     * @return 分录列表
     */
    List<Split> listByDirection(String direction);

    /**
     * 按交易ID和借贷方向查询分录
     * @param transactionId 交易ID
     * @param direction 借贷方向
     * @return 分录列表
     */
    List<Split> listByTransactionIdAndDirection(String transactionId, String direction);

    /**
     * 按账户ID和交易ID查询分录
     * @param accountId 账户ID
     * @param transactionId 交易ID
     * @return 分录列表
     */
    List<Split> listByAccountIdAndTransactionId(String accountId, String transactionId);

    /**
     * 计算指定交易的总金额（借方）
     * @param transactionId 交易ID
     * @return 总金额
     */
    double sumDebitAmountByTransactionId(String transactionId);

    /**
     * 计算指定交易的总金额（贷方）
     * @param transactionId 交易ID
     * @return 总金额
     */
    double sumCreditAmountByTransactionId(String transactionId);

    /**
     * 计算指定账户的总金额
     * @param accountId 账户ID
     * @return 总金额
     */
    double sumByAccountId(String accountId, Date date);
    default double sumByAccountId(String accountId) {
        // 默认日期可以是当前日期，或业务默认值（比如报表截止日期）
        return sumByAccountId(accountId, new Date());}

    double sumAmountByAccountIdAndDirection(String accountId, String direction);

    /**
     * 检查分录ID是否存在
     * @param id 分录ID
     * @return 存在返回true，否则返回false
     */
    boolean existsById(String id);

    /**
     * 按交易ID统计分录数量
     * @param transactionId 交易ID
     * @return 分录数量
     */
    int countByTransactionId(String transactionId);

    /**
     * 删除指定交易的所有分录
     * @param transactionId 交易ID
     * @return 影响的行数
     */
    int deleteByTransactionId(String transactionId);

    void save(Split split) throws DaoException;
}