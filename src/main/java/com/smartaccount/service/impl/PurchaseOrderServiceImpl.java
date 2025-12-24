package com.smartaccount.service.impl;

import com.smartaccount.dao.BillDAO;
import com.smartaccount.dao.*;
import com.smartaccount.exception.ServiceException;
import com.smartaccount.model.Bill;
import com.smartaccount.model.Split;
import com.smartaccount.model.Transaction;
import com.smartaccount.service.PurchaseOrderService;
import com.smartaccount.util.DatabaseUtil;
import com.smartaccount.util.ValidationUtil;

import java.sql.Connection;
import java.util.*;

/**
 * 采购单管理服务实现类
 * 基于BillDAO实现，匹配用例 UC006
 */
public class PurchaseOrderServiceImpl implements PurchaseOrderService {

    private BillDAO billDAO;
    private com.smartaccount.dao.SupplierDAO supplierDAO;
    private TransactionDAO transactionDAO;
    private SplitDAO splitDAO;
    private AccountDAO accountDAO;

    public void setBillDAO(BillDAO billDAO) {
        this.billDAO = billDAO;
    }

    public void setSupplierDAO(com.smartaccount.dao.SupplierDAO supplierDAO) {
        this.supplierDAO = supplierDAO;
    }

    public void setTransactionDAO(TransactionDAO transactionDAO) {
        this.transactionDAO = transactionDAO;
    }

    public void setSplitDAO(SplitDAO splitDAO) {
        this.splitDAO = splitDAO;
    }

    public void setAccountDAO(AccountDAO accountDAO) {
        this.accountDAO = accountDAO;
    }

    @Override
    public boolean addPurchaseOrder(Bill order, List<Split> orderSplits) throws ServiceException {
        // 参数校验
        ValidationUtil.assertNotNull(order, "采购单对象");
        ValidationUtil.assertNotNull(orderSplits, "订单分录列表");
        ValidationUtil.assertNotNull(order.getId(), "采购单ID");
        ValidationUtil.assertNotNull(order.getSupplierId(), "供应商ID");
        ValidationUtil.assertNotNull(order.getIssueDate(), "账单日期");
        ValidationUtil.assertNotNull(order.getStatus(), "状态");
        ValidationUtil.assertNotNull(order.getTransactionId(), "交易ID");

        if (!ValidationUtil.isValidStatus(order.getStatus())) {
            throw new ServiceException("采购单状态无效");
        }

        Connection conn = null;
        try {
            conn = DatabaseUtil.getConnection();
            DatabaseUtil.beginTransaction(conn);

            // 校验采购单ID唯一性
            if (billDAO.existsById(order.getId())) {
                throw new ServiceException("采购单编号已存在");
            }

            // 校验供应商存在性
            if (supplierDAO.getById(order.getSupplierId()) == null) {
                throw new ServiceException("供应商不存在");
            }

            // 校验交易存在性
            if (transactionDAO.getById(order.getTransactionId()) == null) {
                throw new ServiceException("关联交易不存在");
            }

            // 计算订单总额
            double orderTotal = calculateOrderTotal(orderSplits, 0.07);

            // 校验账期
            int paymentDays = validatePaymentTerms(order.getSupplierId(), orderTotal);

            // 创建采购单
            int billResult = billDAO.add(order);
            if (billResult <= 0) {
                throw new ServiceException("创建采购单失败");
            }

            // 创建订单分录
            for (Split split : orderSplits) {
                // 校验科目存在性
                if (accountDAO.getById(split.getAccountId()) == null) {
                    throw new ServiceException("分录中的科目不存在: " + split.getAccountId());
                }

                // 设置采购单相关属性
                split.setTransactionId(order.getTransactionId());

                // 金额 = 数量 × 单价 × (1 + 税率)
                double amountWithTax = split.getQuantity() * split.getPrice() * 1.07;
                split.setAmount((float) amountWithTax);
                split.setTax((float) (split.getQuantity() * split.getPrice() * 0.07));

                // 设置借贷方向（采购支出为借方）
                split.setDirection("debit");

                int splitResult = splitDAO.add(split);
                if (splitResult <= 0) {
                    throw new ServiceException("创建采购分录失败");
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
            throw new ServiceException("新增采购单失败", e);
        } finally {
            DatabaseUtil.close(conn);
        }
    }

    @Override
    public boolean updateOrderStatus(String orderId, String status) throws ServiceException {
        ValidationUtil.assertNotNull(orderId, "采购单ID");
        ValidationUtil.assertNotNull(status, "状态");

        if (!ValidationUtil.isValidStatus(status)) {
            throw new ServiceException("状态无效");
        }

        Connection conn = null;
        try {
            conn = DatabaseUtil.getConnection();
            DatabaseUtil.beginTransaction(conn);

            // 校验采购单存在性
            Bill order = billDAO.getById(orderId);
            if (order == null) {
                throw new ServiceException("采购单不存在");
            }

            // 更新采购单状态
            Bill updatedOrder = new Bill();
            updatedOrder.setId(orderId);
            updatedOrder.setSupplierId(order.getSupplierId());
            updatedOrder.setIssueDate(order.getIssueDate());
            updatedOrder.setPaymentDate(order.getPaymentDate());
            updatedOrder.setStatus(status);
            updatedOrder.setTransactionId(order.getTransactionId());
            updatedOrder.setDescription(order.getDescription());

            int result = billDAO.update(updatedOrder);
            if (result <= 0) {
                throw new ServiceException("更新采购单状态失败");
            }

            // 如果状态改为"paid"，同步更新关联Transaction的状态
            if ("paid".equals(status)) {
                Transaction updatedTransaction = new Transaction();
                updatedTransaction.setId(order.getTransactionId());
                updatedTransaction.setDescription(order.getDescription());
                updatedTransaction.setDate(order.getIssueDate());
                updatedTransaction.setPaymentDate(new Date());
                updatedTransaction.setStatus("paid");
                updatedTransaction.setBookId("book001"); // 默认账簿

                int transactionResult = transactionDAO.update(updatedTransaction);
                if (transactionResult <= 0) {
                    throw new ServiceException("更新交易状态失败");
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
            throw new ServiceException("更新采购单状态失败", e);
        } finally {
            DatabaseUtil.close(conn);
        }
    }

    @Override
    public boolean deletePurchaseOrder(String orderId) throws ServiceException {
        ValidationUtil.assertNotNull(orderId, "采购单ID");

        Connection conn = null;
        try {
            conn = DatabaseUtil.getConnection();
            DatabaseUtil.beginTransaction(conn);

            // 校验采购单存在性
            Bill order = billDAO.getById(orderId);
            if (order == null) {
                throw new ServiceException("采购单不存在");
            }

            // 删除采购单
            int result = billDAO.deleteById(orderId);
            if (result <= 0) {
                throw new ServiceException("删除采购单失败");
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
            throw new ServiceException("删除采购单失败", e);
        } finally {
            DatabaseUtil.close(conn);
        }
    }

    @Override
    public Bill getById(String orderId) throws ServiceException {
        ValidationUtil.assertNotNull(orderId, "采购单ID");

        try {
            Bill order = billDAO.getById(orderId);
            if (order == null) {
                throw new ServiceException("采购单不存在");
            }
            return order;
        } catch (Exception e) {
            throw new ServiceException("查询采购单失败", e);
        }
    }

    @Override
    public Map<String, Object> getPurchaseOrderWithSplits(String orderId) throws ServiceException {
        ValidationUtil.assertNotNull(orderId, "采购单ID");

        try {
            // 查询采购单
            Bill order = billDAO.getById(orderId);
            if (order == null) {
                throw new ServiceException("采购单不存在");
            }

            // 查询关联分录
            List<Split> splits = splitDAO.listByTransactionId(order.getTransactionId());

            Map<String, Object> result = new HashMap<>();
            result.put("order", order);
            result.put("splits", splits != null ? splits : new ArrayList<>());

            // 计算订单总额
            double totalAmount = 0.0;
            double totalTax = 0.0;
            if (splits != null) {
                for (Split split : splits) {
                    totalAmount += split.getAmount();
                    totalTax += split.getTax();
                }
            }
            result.put("totalAmount", totalAmount);
            result.put("totalTax", totalTax);
            result.put("netAmount", totalAmount - totalTax);

            return result;

        } catch (Exception e) {
            throw new ServiceException("查询采购单及分录失败", e);
        }
    }

    @Override
    public List<Bill> listBySupplierIdAndStatus(String supplierId, String status) throws ServiceException {
        ValidationUtil.assertNotNull(supplierId, "供应商ID");
        ValidationUtil.assertNotNull(status, "状态");

        if (!ValidationUtil.isValidStatus(status)) {
            throw new ServiceException("状态无效");
        }

        try {
            return billDAO.getBySupplierIdAndStatus(supplierId, status);
        } catch (Exception e) {
            throw new ServiceException("按供应商和状态查询采购单失败", e);
        }
    }

    @Override
    public List<Bill> listBySupplierId(String supplierId) throws ServiceException {
        ValidationUtil.assertNotNull(supplierId, "供应商ID");

        try {
            return billDAO.getBySupplierId(supplierId);
        } catch (Exception e) {
            throw new ServiceException("按供应商查询采购单失败", e);
        }
    }

    @Override
    public List<Bill> listByStatus(String status) throws ServiceException {
        ValidationUtil.assertNotNull(status, "状态");

        if (!ValidationUtil.isValidStatus(status)) {
            throw new ServiceException("状态无效");
        }

        try {
            return billDAO.getByStatus(status);
        } catch (Exception e) {
            throw new ServiceException("按状态查询采购单失败", e);
        }
    }

    @Override
    public List<Bill> listByDateRange(Date startDate, Date endDate) throws ServiceException {
        ValidationUtil.assertNotNull(startDate, "开始日期");
        ValidationUtil.assertNotNull(endDate, "结束日期");

        try {
            return billDAO.getByDateRange(startDate, endDate);
        } catch (Exception e) {
            throw new ServiceException("按日期范围查询采购单失败", e);
        }
    }

    @Override
    public List<Bill> listAll() throws ServiceException {
        try {
            return billDAO.listAll();
        } catch (Exception e) {
            throw new ServiceException("查询所有采购单失败", e);
        }
    }

    @Override
    public int validatePaymentTerms(String supplierId, double orderAmount) throws ServiceException {
        ValidationUtil.assertNotNull(supplierId, "供应商ID");

        try {
            // 获取供应商历史交易总量
            // 年采购量1000万以上账期60天，否则30天
            double annualAmount = getSupplierAnnualAmount(supplierId);

            if (annualAmount >= 10000000) {
                return 60;
            } else {
                return 30;
            }

        } catch (Exception e) {
            throw new ServiceException("校验账期失败", e);
        }
    }

    @Override
    public double calculateOrderTotal(List<Split> orderSplits, double taxRate) throws ServiceException {
        if (orderSplits == null || orderSplits.isEmpty()) {
            throw new ServiceException("订单分录列表不能为空");
        }

        try {
            double total = 0.0;
            for (Split split : orderSplits) {
                double itemTotal = split.getQuantity() * split.getPrice() * (1 + taxRate);
                total += itemTotal;
            }
            return total;

        } catch (Exception e) {
            throw new ServiceException("计算订单总额失败", e);
        }
    }

    @Override
    public boolean payPurchaseOrder(String orderId, Date paymentDate) throws ServiceException {
        ValidationUtil.assertNotNull(orderId, "采购单ID");
        ValidationUtil.assertNotNull(paymentDate, "支付日期");

        return updateOrderStatus(orderId, "paid");
    }

    /**
     * 获取供应商年度交易金额
     */
    private double getSupplierAnnualAmount(String supplierId) throws ServiceException {
        // 由于当前DAO限制，返回默认值
        // 实际应该通过BillDAO统计指定供应商的年度交易总额
        return 0.0;
    }
}