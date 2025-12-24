package com.smartaccount.dao;

import com.smartaccount.model.Invoice;
import com.smartaccount.model.Invoice;

import java.util.Date;
import java.util.List;

/**
 * 发票数据访问接口（对应销售单功能）
 */
public interface InvoiceDAO {

    /**
     * 新增发票
     * @param invoice 发票对象
     * @return 影响的行数
     */
    int add(Invoice invoice);

    /**
     * 按ID删除发票
     * @param id 发票ID
     * @return 影响的行数
     */
    int deleteById(String id);

    /**
     * 更新发票信息
     * @param invoice 发票对象
     * @return 影响的行数
     */
    int update(Invoice invoice);

    /**
     * 按ID查询发票
     * @param id 发票ID
     * @return 发票对象，不存在返回null
     */
    Invoice getById(String id);

    /**
     * 查询所有发票
     * @return 发票列表
     */
    List<Invoice> listAll();

    /**
     * 按客户ID查询发票
     * @param customerId 客户ID
     * @return 发票列表
     */
    List<Invoice> getByCustomerId(String customerId);

    /**
     * 按客户ID和状态查询发票
     * @param customerId 客户ID
     * @param status 状态
     * @return 发票列表
     */
    List<Invoice> getByCustomerIdAndStatus(String customerId, String status);

    /**
     * 按状态查询发票
     * @param status 状态
     * @return 发票列表
     */
    List<Invoice> getByStatus(String status);

    /**
     * 按交易ID查询发票
     * @param transactionId 交易ID
     * @return 发票列表
     */
    List<Invoice> getByTransactionId(String transactionId);

    /**
     * 按日期范围查询发票
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 发票列表
     */
    List<Invoice> getByDateRange(Date startDate, Date endDate);

    /**
     * 按付款日期范围查询发票
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 发票列表
     */
    List<Invoice> getByPaymentDateRange(Date startDate, Date endDate);

    /**
     * 按描述模糊查询发票
     * @param description 描述关键字
     * @return 发票列表
     */
    List<Invoice> getByDescriptionLike(String description);

    /**
     * 检查发票ID是否存在
     * @param id 发票ID
     * @return 存在返回true，否则返回false
     */
    boolean existsById(String id);

    /**
     * 按客户ID统计发票数量
     * @param customerId 客户ID
     * @return 发票数量
     */
    int countByCustomerId(String customerId);

    /**
     * 按状态统计发票数量
     * @param status 状态
     * @return 发票数量
     */
    int countByStatus(String status);

    /**
     * 统计发票总数
     * @return 发票总数
     */
    int countAll();
}