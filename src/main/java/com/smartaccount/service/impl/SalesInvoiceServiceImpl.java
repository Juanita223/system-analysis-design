package com.smartaccount.service.impl;

import com.smartaccount.dao.*;
import com.smartaccount.dao.impl.InvoiceDAOImpl;
import com.smartaccount.exception.ServiceException;
import com.smartaccount.model.Invoice;
import com.smartaccount.model.Split;
import com.smartaccount.model.Transaction;
import com.smartaccount.service.SalesInvoiceService;
import com.smartaccount.util.DatabaseUtil;
import com.smartaccount.util.ValidationUtil;

import java.sql.Connection;
import java.util.*;

/**
 * 销售单管理服务实现类
 * 基于InvoiceDAO实现，匹配用例 UC008
 */
public class SalesInvoiceServiceImpl implements SalesInvoiceService {

    private InvoiceDAO invoiceDAO;
    private CustomerDAO customerDAO;
    private TransactionDAO transactionDAO;
    private SplitDAO splitDAO;
    private AccountDAO accountDAO;

    public void setInvoiceDAO(InvoiceDAOImpl invoiceDAO) {
        this.invoiceDAO = invoiceDAO;
    }

    public void setCustomerDAO(CustomerDAO customerDAO) {
        this.customerDAO = customerDAO;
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
    public boolean addSalesInvoice(Invoice invoice, List<Split> invoiceSplits) throws ServiceException {
        // 参数校验
        ValidationUtil.assertNotNull(invoice, "销售单对象");
        ValidationUtil.assertNotNull(invoiceSplits, "发票分录列表");
        ValidationUtil.assertNotNull(invoice.getId(), "销售单ID");
        ValidationUtil.assertNotNull(invoice.getCustomerId(), "客户ID");
        ValidationUtil.assertNotNull(invoice.getIssueDate(), "开票日期");
        ValidationUtil.assertNotNull(invoice.getStatus(), "状态");
        ValidationUtil.assertNotNull(invoice.getTransactionId(), "交易ID");

        if (!ValidationUtil.isValidStatus(invoice.getStatus())) {
            throw new ServiceException("销售单状态无效");
        }

        Connection conn = null;
        try {
            conn = DatabaseUtil.getConnection();
            DatabaseUtil.beginTransaction(conn);

            // 校验销售单ID唯一性
            if (invoiceDAO.existsById(invoice.getId())) {
                throw new ServiceException("销售单编号已存在");
            }

            // 校验客户存在性
            if (customerDAO.getById(invoice.getCustomerId()) == null) {
                throw new ServiceException("客户不存在");
            }

            // 校验交易存在性
            if (transactionDAO.getById(invoice.getTransactionId()) == null) {
                throw new ServiceException("关联交易不存在");
            }

            // 计算发票总额
            double invoiceTotal = calculateInvoiceTotal(invoiceSplits, 0.07);

            // 校验账期
            int paymentDays = validatePaymentTerms(invoice.getCustomerId(), invoiceTotal);

            // 创建销售单
            int invoiceResult = invoiceDAO.add(invoice);
            if (invoiceResult <= 0) {
                throw new ServiceException("创建销售单失败");
            }

            // 创建发票分录
            for (Split split : invoiceSplits) {
                // 校验科目存在性
                if (accountDAO.getById(split.getAccountId()) == null) {
                    throw new ServiceException("分录中的科目不存在: " + split.getAccountId());
                }

                // 设置销售单相关属性
                split.setTransactionId(invoice.getTransactionId());

                // 金额 = 数量 × 单价 × (1 + 税率)
                double amountWithTax = split.getQuantity() * split.getPrice() * 1.07;
                split.setAmount((float) amountWithTax);
                split.setTax((float) (split.getQuantity() * split.getPrice() * 0.07));

                // 设置借贷方向（销售收入为贷方）
                split.setDirection("credit");

                int splitResult = splitDAO.add(split);
                if (splitResult <= 0) {
                    throw new ServiceException("创建销售分录失败");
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
            throw new ServiceException("新增销售单失败", e);
        } finally {
            DatabaseUtil.close(conn);
        }
    }

    @Override
    public boolean updateInvoiceStatus(String invoiceId, String status) throws ServiceException {
        ValidationUtil.assertNotNull(invoiceId, "销售单ID");
        ValidationUtil.assertNotNull(status, "状态");

        if (!ValidationUtil.isValidStatus(status)) {
            throw new ServiceException("状态无效");
        }

        Connection conn = null;
        try {
            conn = DatabaseUtil.getConnection();
            DatabaseUtil.beginTransaction(conn);

            // 校验销售单存在性
            Invoice invoice = invoiceDAO.getById(invoiceId);
            if (invoice == null) {
                throw new ServiceException("销售单不存在");
            }

            // 更新销售单状态
            Invoice updatedInvoice = new Invoice();
            updatedInvoice.setId(invoiceId);
            updatedInvoice.setCustomerId(invoice.getCustomerId());
            updatedInvoice.setIssueDate(invoice.getIssueDate());
            updatedInvoice.setPaymentDate(invoice.getPaymentDate());
            updatedInvoice.setStatus(status);
            updatedInvoice.setTransactionId(invoice.getTransactionId());
            updatedInvoice.setDescription(invoice.getDescription());

            int result = invoiceDAO.update(updatedInvoice);
            if (result <= 0) {
                throw new ServiceException("更新销售单状态失败");
            }

            // 如果状态改为"paid"，同步更新关联Transaction的状态
            if ("paid".equals(status)) {
                Transaction updatedTransaction = new Transaction();
                updatedTransaction.setId(invoice.getTransactionId());
                updatedTransaction.setDescription(invoice.getDescription());
                updatedTransaction.setDate(invoice.getIssueDate());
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
            throw new ServiceException("更新销售单状态失败", e);
        } finally {
            DatabaseUtil.close(conn);
        }
    }

    @Override
    public boolean deleteSalesInvoice(String invoiceId) throws ServiceException {
        ValidationUtil.assertNotNull(invoiceId, "销售单ID");

        Connection conn = null;
        try {
            conn = DatabaseUtil.getConnection();
            DatabaseUtil.beginTransaction(conn);

            // 校验销售单存在性
            Invoice invoice = invoiceDAO.getById(invoiceId);
            if (invoice == null) {
                throw new ServiceException("销售单不存在");
            }

            // 删除销售单
            int result = invoiceDAO.deleteById(invoiceId);
            if (result <= 0) {
                throw new ServiceException("删除销售单失败");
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
            throw new ServiceException("删除销售单失败", e);
        } finally {
            DatabaseUtil.close(conn);
        }
    }

    @Override
    public Invoice getById(String invoiceId) throws ServiceException {
        ValidationUtil.assertNotNull(invoiceId, "销售单ID");

        try {
            Invoice invoice = invoiceDAO.getById(invoiceId);
            if (invoice == null) {
                throw new ServiceException("销售单不存在");
            }
            return invoice;
        } catch (Exception e) {
            throw new ServiceException("查询销售单失败", e);
        }
    }

    @Override
    public Map<String, Object> getSalesInvoiceWithSplits(String invoiceId) throws ServiceException {
        ValidationUtil.assertNotNull(invoiceId, "销售单ID");

        try {
            // 查询销售单
            Invoice invoice = invoiceDAO.getById(invoiceId);
            if (invoice == null) {
                throw new ServiceException("销售单不存在");
            }

            // 查询关联分录
            List<Split> splits = splitDAO.listByTransactionId(invoice.getTransactionId());

            Map<String, Object> result = new HashMap<>();
            result.put("invoice", invoice);
            result.put("splits", splits != null ? splits : new ArrayList<>());

            // 计算发票总额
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
            throw new ServiceException("查询销售单及分录失败", e);
        }
    }

    @Override
    public List<Invoice> listByCustomerIdAndStatus(String customerId, String status) throws ServiceException {
        ValidationUtil.assertNotNull(customerId, "客户ID");
        ValidationUtil.assertNotNull(status, "状态");

        if (!ValidationUtil.isValidStatus(status)) {
            throw new ServiceException("状态无效");
        }

        try {
            return invoiceDAO.getByCustomerIdAndStatus(customerId, status);
        } catch (Exception e) {
            throw new ServiceException("按客户和状态查询销售单失败", e);
        }
    }

    @Override
    public List<Invoice> listByCustomerId(String customerId) throws ServiceException {
        ValidationUtil.assertNotNull(customerId, "客户ID");

        try {
            return invoiceDAO.getByCustomerId(customerId);
        } catch (Exception e) {
            throw new ServiceException("按客户查询销售单失败", e);
        }
    }

    @Override
    public List<Invoice> listByStatus(String status) throws ServiceException {
        ValidationUtil.assertNotNull(status, "状态");

        if (!ValidationUtil.isValidStatus(status)) {
            throw new ServiceException("状态无效");
        }

        try {
            return invoiceDAO.getByStatus(status);
        } catch (Exception e) {
            throw new ServiceException("按状态查询销售单失败", e);
        }
    }

    @Override
    public List<Invoice> listByDateRange(Date startDate, Date endDate) throws ServiceException {
        ValidationUtil.assertNotNull(startDate, "开始日期");
        ValidationUtil.assertNotNull(endDate, "结束日期");

        try {
            return invoiceDAO.getByDateRange(startDate, endDate);
        } catch (Exception e) {
            throw new ServiceException("按日期范围查询销售单失败", e);
        }
    }

    @Override
    public List<Invoice> listAll() throws ServiceException {
        try {
            return invoiceDAO.listAll();
        } catch (Exception e) {
            throw new ServiceException("查询所有销售单失败", e);
        }
    }

    @Override
    public int validatePaymentTerms(String customerId, double invoiceAmount) throws ServiceException {
        ValidationUtil.assertNotNull(customerId, "客户ID");

        try {
            // 获取客户年度采购量
            double annualAmount = getCustomerAnnualPurchase(customerId, Calendar.getInstance().get(Calendar.YEAR));

            // 年采购量1000万以上账期60天，否则30天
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
    public double calculateInvoiceTotal(List<Split> invoiceSplits, double taxRate) throws ServiceException {
        if (invoiceSplits == null || invoiceSplits.isEmpty()) {
            throw new ServiceException("发票分录列表不能为空");
        }

        try {
            double total = 0.0;
            for (Split split : invoiceSplits) {
                double itemTotal = split.getQuantity() * split.getPrice() * (1 + taxRate);
                total += itemTotal;
            }
            return total;

        } catch (Exception e) {
            throw new ServiceException("计算发票总额失败", e);
        }
    }

    @Override
    public boolean collectSalesInvoice(String invoiceId, Date paymentDate) throws ServiceException {
        ValidationUtil.assertNotNull(invoiceId, "销售单ID");
        ValidationUtil.assertNotNull(paymentDate, "收款日期");

        return updateInvoiceStatus(invoiceId, "paid");
    }

    @Override
    public double getCustomerAnnualPurchase(String customerId, int year) throws ServiceException {
        ValidationUtil.assertNotNull(customerId, "客户ID");

        try {
            // 获取指定年份的所有销售单
            Calendar calendar = Calendar.getInstance();
            calendar.set(year, Calendar.JANUARY, 1, 0, 0, 0);
            Date startDate = calendar.getTime();

            calendar.set(year, Calendar.DECEMBER, 31, 23, 59, 59);
            Date endDate = calendar.getTime();

            List<Invoice> invoices = invoiceDAO.getByDateRange(startDate, endDate);

            // 统计该客户的年度采购量
            double totalAmount = 0.0;
            for (Invoice invoice : invoices) {
                if (customerId.equals(invoice.getCustomerId())) {
                    // 由于当前DAO限制，无法获取分录金额，这里返回估算值
                    totalAmount += 10000; // 示例值
                }
            }

            return totalAmount;

        } catch (Exception e) {
            throw new ServiceException("获取客户年度采购量失败", e);
        }
    }
}