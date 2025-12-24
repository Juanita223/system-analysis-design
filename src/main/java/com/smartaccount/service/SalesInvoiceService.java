package com.smartaccount.service;

import com.smartaccount.exception.ServiceException;
import com.smartaccount.model.Invoice;
import com.smartaccount.model.Split;
import com.smartaccount.model.Split;
import com.smartaccount.model.Invoice;

import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 销售单管理服务接口
 * 基于InvoiceDAO实现，匹配用例 UC008
 */
public interface SalesInvoiceService {

    /**
     * 新增销售单（发票）
     * @param invoice 销售单对象（基于Invoice）
     * @param invoiceSplits 发票项分录列表
     * @return 操作是否成功
     * @throws ServiceException 业务异常
     */
    boolean addSalesInvoice(Invoice invoice, List<Split> invoiceSplits) throws ServiceException;


    /**
     * 更新销售单状态
     * @param invoiceId 销售单ID
     * @param status 目标状态（paid/unpaid）
     * @return 操作是否成功
     * @throws ServiceException 业务异常
     */
    boolean updateInvoiceStatus(String invoiceId, String status) throws ServiceException;

    /**
     * 删除销售单
     * @param invoiceId 销售单ID
     * @return 操作是否成功
     * @throws ServiceException 业务异常
     */
    boolean deleteSalesInvoice(String invoiceId) throws ServiceException;

    /**
     * 按ID查询销售单
     * @param invoiceId 销售单ID
     * @return 销售单对象
     * @throws ServiceException 业务异常
     */
    Invoice getById(String invoiceId) throws ServiceException;

    /**
     * 按ID查询销售单及关联分录
     * @param invoiceId 销售单ID
     * @return 销售单及分录信息
     * @throws ServiceException 业务异常
     */
    Map<String, Object> getSalesInvoiceWithSplits(String invoiceId) throws ServiceException;

    /**
     * 按客户ID和状态查询销售单
     * @param customerId 客户ID
     * @param status 状态
     * @return 销售单列表
     * @throws ServiceException 业务异常
     */
    List<Invoice> listByCustomerIdAndStatus(String customerId, String status) throws ServiceException;

    /**
     * 按客户ID查询销售单
     * @param customerId 客户ID
     * @return 销售单列表
     * @throws ServiceException 业务异常
     */
    List<Invoice> listByCustomerId(String customerId) throws ServiceException;

    /**
     * 按状态查询销售单
     * @param status 状态
     * @return 销售单列表
     * @throws ServiceException 业务异常
     */
    List<Invoice> listByStatus(String status) throws ServiceException;

    /**
     * 按日期范围查询销售单
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 销售单列表
     * @throws ServiceException 业务异常
     */
    List<Invoice> listByDateRange(Date startDate, Date endDate) throws ServiceException;

    /**
     * 查询所有销售单
     * @return 销售单列表
     * @throws ServiceException 业务异常
     */
    List<Invoice> listAll() throws ServiceException;

    /**
     * 校验销售单账期
     * @param customerId 客户ID
     * @param invoiceAmount 发票金额
     * @return 合格账期天数
     * @throws ServiceException 业务异常
     */
    int validatePaymentTerms(String customerId, double invoiceAmount) throws ServiceException;

    /**
     * 计算销售单总额（含税）
     * @param invoiceSplits 发票分录列表
     * @param taxRate 税率（固定7%）
     * @return 总金额
     * @throws ServiceException 业务异常
     */
    double calculateInvoiceTotal(List<Split> invoiceSplits, double taxRate) throws ServiceException;


    /**
     * 收取销售单款项
     * @param invoiceId 销售单ID
     * @param paymentDate 收款日期
     * @return 操作是否成功
     * @throws ServiceException 业务异常
     */
    boolean collectSalesInvoice(String invoiceId, Date paymentDate) throws ServiceException;

    /**
     * 获取客户年度采购量
     * @param customerId 客户ID
     * @param year 年份
     * @return 年度采购量
     * @throws ServiceException 业务异常
     */
    double getCustomerAnnualPurchase(String customerId, int year) throws ServiceException;
}