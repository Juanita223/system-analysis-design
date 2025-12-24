package com.smartaccount.dao;

import com.smartaccount.model.Bill;

import java.util.Date;
import java.util.List;

/**
 * 账单数据访问接口（对应采购单功能）
 */
public interface BillDAO {

    /**
     * 新增账单
     * @param bill 账单对象
     * @return 影响的行数
     */
    int add(Bill bill);

    /**
     * 按ID删除账单
     * @param id 账单ID
     * @return 影响的行数
     */
    int deleteById(String id);

    /**
     * 更新账单信息
     * @param bill 账单对象
     * @return 影响的行数
     */
    int update(Bill bill);

    /**
     * 按ID查询账单
     * @param id 账单ID
     * @return 账单对象，不存在返回null
     */
    Bill getById(String id);

    /**
     * 查询所有账单
     * @return 账单列表
     */
    List<Bill> listAll();

    /**
     * 按供应商ID和状态查询账单
     * @param supplierId 供应商ID
     * @param status 状态
     * @return 账单列表
     */
    List<Bill> getBySupplierIdAndStatus(String supplierId, String status);

    /**
     * 按供应商ID查询账单
     * @param supplierId 供应商ID
     * @return 账单列表
     */
    List<Bill> getBySupplierId(String supplierId);

    /**
     * 按状态查询账单
     * @param status 状态
     * @return 账单列表
     */
    List<Bill> getByStatus(String status);

    /**
     * 按交易ID查询账单
     * @param transactionId 交易ID
     * @return 账单列表
     */
    List<Bill> getByTransactionId(String transactionId);

    /**
     * 按日期范围查询账单
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 账单列表
     */
    List<Bill> getByDateRange(Date startDate, Date endDate);

    /**
     * 按付款日期范围查询账单
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 账单列表
     */
    List<Bill> getByPaymentDateRange(Date startDate, Date endDate);

    /**
     * 按描述模糊查询账单
     * @param description 描述关键字
     * @return 账单列表
     */
    List<Bill> getByDescriptionLike(String description);

    /**
     * 检查账单ID是否存在
     * @param id 账单ID
     * @return 存在返回true，否则返回false
     */
    boolean existsById(String id);

    /**
     * 按供应商ID统计账单数量
     * @param supplierId 供应商ID
     * @return 账单数量
     */
    int countBySupplierId(String supplierId);

    /**
     * 按状态统计账单数量
     * @param status 状态
     * @return 账单数量
     */
    int countByStatus(String status);

    /**
     * 统计账单总数
     * @return 账单总数
     */
    int countAll();
}