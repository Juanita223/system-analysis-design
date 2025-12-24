package com.smartaccount.service;

import com.smartaccount.exception.ServiceException;
import com.smartaccount.model.Split;
import com.smartaccount.model.Bill;


import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 采购单管理服务接口
 * 基于BillDAO实现，匹配用例 UC006
 */
public interface PurchaseOrderService {

    /**
     * 新增采购订单
     * @param order 采购单对象（基于Bill）
     * @param orderSplits 订单项分录列表
     * @return 操作是否成功
     * @throws ServiceException 业务异常
     */
    boolean addPurchaseOrder(Bill order, List<Split> orderSplits) throws ServiceException;

    /**
     * 更新采购单状态
     * @param orderId 采购单ID
     * @param status 目标状态（paid/unpaid）
     * @return 操作是否成功
     * @throws ServiceException 业务异常
     */
    boolean updateOrderStatus(String orderId, String status) throws ServiceException;

    /**
     * 删除采购单
     * @param orderId 采购单ID
     * @return 操作是否成功
     * @throws ServiceException 业务异常
     */
    boolean deletePurchaseOrder(String orderId) throws ServiceException;

    /**
     * 按ID查询采购单
     * @param orderId 采购单ID
     * @return 采购单对象
     * @throws ServiceException 业务异常
     */
    Bill getById(String orderId) throws ServiceException;

    /**
     * 按ID查询采购单及关联分录
     * @param orderId 采购单ID
     * @return 采购单及分录信息
     * @throws ServiceException 业务异常
     */
    Map<String, Object> getPurchaseOrderWithSplits(String orderId) throws ServiceException;

    /**
     * 按供应商ID和状态查询采购单
     * @param supplierId 供应商ID
     * @param status 状态
     * @return 采购单列表
     * @throws ServiceException 业务异常
     */
    List<Bill> listBySupplierIdAndStatus(String supplierId, String status) throws ServiceException;

    /**
     * 按供应商ID查询采购单
     * @param supplierId 供应商ID
     * @return 采购单列表
     * @throws ServiceException 业务异常
     */
    List<Bill> listBySupplierId(String supplierId) throws ServiceException;

    /**
     * 按状态查询采购单
     * @param status 状态
     * @return 采购单列表
     * @throws ServiceException 业务异常
     */
    List<Bill> listByStatus(String status) throws ServiceException;

    /**
     * 按日期范围查询采购单
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 采购单列表
     * @throws ServiceException 业务异常
     */
    List<Bill> listByDateRange(Date startDate, Date endDate) throws ServiceException;

    /**
     * 查询所有采购单
     * @return 采购单列表
     * @throws ServiceException 业务异常
     */
    List<Bill> listAll() throws ServiceException;

    /**
     * 校验采购单账期
     * @param supplierId 供应商ID
     * @param orderAmount 订单金额
     * @return 合格账期天数
     * @throws ServiceException 业务异常
     */
    int validatePaymentTerms(String supplierId, double orderAmount) throws ServiceException;

    /**
     * 计算采购单总额（含税）
     * @param orderSplits 订单分录列表
     * @param taxRate 税率（固定7%）
     * @return 总金额
     * @throws ServiceException 业务异常
     */
    double calculateOrderTotal(List<Split> orderSplits, double taxRate) throws ServiceException;

    /**
     * 支付采购单
     * @param orderId 采购单ID
     * @param paymentDate 支付日期
     * @return 操作是否成功
     * @throws ServiceException 业务异常
     */
    boolean payPurchaseOrder(String orderId, Date paymentDate) throws ServiceException;
}