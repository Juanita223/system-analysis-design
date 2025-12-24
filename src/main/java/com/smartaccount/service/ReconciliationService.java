package com.smartaccount.service;

import java.util.Date;
import java.util.List;
import java.util.Map;
import com.smartaccount.exception.ServiceException;


/**
 * 对账服务接口
 * 匹配用例 UC003
 */
public interface ReconciliationService {

    /**
     * 执行对账
     * @param accountId 账户ID
     * @param closingDate 结账日期
     * @param startBalance 起始余额
     * @param endBalance 期末余额
     * @param includeSubAccount 是否包含子账户
     * @param selectedTransactionIds 已勾选的交易ID列表
     * @return 对账结果
     * @throws ServiceException 业务异常
     */
    Map<String, Object> doReconciliation(String accountId, Date closingDate,
                                         Float startBalance, Float endBalance,
                                         boolean includeSubAccount,
                                         List<String> selectedTransactionIds) throws ServiceException;

    /**
     * 生成对账报告
     * @param accountId 账户ID
     * @param closingDate 结账日期
     * @return 对账报告
     * @throws ServiceException 业务异常
     */
    Map<String, Object> generateReconciliationReport(String accountId, Date closingDate) throws ServiceException;

    /**
     * 获取待对账交易列表
     * @param accountId 账户ID
     * @param closingDate 结账日期
     * @param includeSubAccount 是否包含子账户
     * @return 待对账交易列表
     * @throws ServiceException 业务异常
     */
    List<Map<String, Object>> getPendingTransactions(String accountId, Date closingDate, boolean includeSubAccount) throws ServiceException;

    /**
     * 添加调整分录
     * @param accountId 账户ID
     * @param adjustmentAmount 调整金额
     * @param description 调整说明
     * @param bookId 账簿ID
     * @return 调整结果
     * @throws ServiceException 业务异常
     */
    boolean addAdjustmentEntry(String accountId, Float adjustmentAmount,
                             String description, String bookId) throws ServiceException;

    /**
     * 检查账户是否可以对账
     * @param accountId 账户ID
     * @param closingDate 结账日期
     * @return 是否可以对账
     * @throws ServiceException 业务异常
     */
    boolean canReconcile(String accountId, Date closingDate) throws ServiceException;

    /**
     * 获取账户对账历史
     * @param accountId 账户ID
     * @return 对账历史列表
     * @throws ServiceException 业务异常
     */
    List<Map<String, Object>> getReconciliationHistory(String accountId) throws ServiceException;
}