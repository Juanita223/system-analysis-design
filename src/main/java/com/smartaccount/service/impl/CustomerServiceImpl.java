package com.smartaccount.service.impl;

import com.smartaccount.dao.CustomerDAO;
import com.smartaccount.dao.InvoiceDAO;
import com.smartaccount.exception.ServiceException;
import com.smartaccount.model.Customer;
import com.smartaccount.service.CustomerService;
import com.smartaccount.util.ValidationUtil;
import com.smartaccount.util.DatabaseUtil;

import java.sql.Connection;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

/**
 * 客户管理服务实现类
 * 匹配用例 UC007
 */
public class CustomerServiceImpl implements CustomerService {

    private CustomerDAO customerDAO;
    private InvoiceDAO invoiceDAO;

    public void setCustomerDAO(CustomerDAO customerDAO) {
        this.customerDAO = customerDAO;
    }

    public void setInvoiceDAO(InvoiceDAO invoiceDAO) {
        this.invoiceDAO = invoiceDAO;
    }

    @Override
    public boolean addCustomer(Customer customer) throws ServiceException {
        // 参数校验
        ValidationUtil.assertNotNull(customer, "客户对象");
        ValidationUtil.assertNotNull(customer.getId(), "客户编号");
        ValidationUtil.assertNotNull(customer.getName(), "客户名称");
        ValidationUtil.assertNotNull(customer.getContactInfo(), "联系方式");
        ValidationUtil.assertNotNull(customer.getAddress(), "地址");

        Connection conn = null;
        try {
            // 校验客户ID唯一性
            if (customerDAO.existsById(customer.getId())) {
                throw new ServiceException("客户编号已存在");
            }

            // 校验客户名称唯一性
            if (customerDAO.existsByName(customer.getName())) {
                throw new ServiceException("客户名称已存在");
            }

            // 保存客户信息
            int result = customerDAO.add(customer);
            return result > 0;

        } catch (Exception e) {
            if (e instanceof ServiceException) {
                throw e;
            }
            throw new ServiceException("新增客户失败", e);
        }
    }

    @Override
    public boolean updateCustomer(Customer customer) throws ServiceException {
        // 参数校验
        ValidationUtil.assertNotNull(customer, "客户对象");
        ValidationUtil.assertNotNull(customer.getId(), "客户编号");
        ValidationUtil.assertNotNull(customer.getName(), "客户名称");
        ValidationUtil.assertNotNull(customer.getContactInfo(), "联系方式");
        ValidationUtil.assertNotNull(customer.getAddress(), "地址");

        Connection conn = null;
        try {
            // 校验客户存在性
            Customer existingCustomer = customerDAO.getById(customer.getId());
            if (existingCustomer == null) {
                throw new ServiceException("客户不存在");
            }

            // 校验客户名称唯一性（如果修改了名称）
            if (!customer.getName().equals(existingCustomer.getName())) {
                if (customerDAO.existsByName(customer.getName())) {
                    throw new ServiceException("客户名称已存在");
                }
            }

            // 更新客户信息
            int result = customerDAO.update(customer);
            return result > 0;

        } catch (Exception e) {
            if (e instanceof ServiceException) {
                throw e;
            }
            throw new ServiceException("修改客户失败", e);
        }
    }

    @Override
    public boolean deleteCustomer(String customerId) throws ServiceException {
        // 参数校验
        ValidationUtil.assertNotNull(customerId, "客户ID");

        Connection conn = null;
        try {
            conn = DatabaseUtil.getConnection();
            DatabaseUtil.beginTransaction(conn);

            // 校验客户存在性
            Customer customer = customerDAO.getById(customerId);
            if (customer == null) {
                throw new ServiceException("客户不存在");
            }

            // 检查是否有关联销售单
            int invoiceCount = invoiceDAO.countByCustomerId(customerId);
            if (invoiceCount > 0) {
                throw new ServiceException("客户存在关联销售单，无法删除");
            }

            // 删除客户
            int result = customerDAO.deleteById(customerId);
            if (result <= 0) {
                throw new ServiceException("删除客户失败");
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
            throw new ServiceException("删除客户失败", e);
        } finally {
            DatabaseUtil.close(conn);
        }
    }

    @Override
    public Customer getById(String customerId) throws ServiceException {
        ValidationUtil.assertNotNull(customerId, "客户ID");

        try {
            Customer customer = customerDAO.getById(customerId);
            if (customer == null) {
                throw new ServiceException("客户不存在");
            }
            return customer;
        } catch (Exception e) {
            throw new ServiceException("查询客户失败", e);
        }
    }

    @Override
    public List<Customer> listAll() throws ServiceException {
        try {
            return customerDAO.listAll();
        } catch (Exception e) {
            throw new ServiceException("查询所有客户失败", e);
        }
    }

    @Override
    public List<Customer> getByNameLike(String name) throws ServiceException {
        ValidationUtil.assertNotNull(name, "客户名称关键字");

        try {
            return customerDAO.getByNameLike(name);
        } catch (Exception e) {
            throw new ServiceException("按名称查询客户失败", e);
        }
    }

    @Override
    public List<Customer> getByContactInfoLike(String contactInfo) throws ServiceException {
        ValidationUtil.assertNotNull(contactInfo, "联系方式关键字");

        try {
            return customerDAO.getByContactInfoLike(contactInfo);
        } catch (Exception e) {
            throw new ServiceException("按联系方式查询客户失败", e);
        }
    }

    @Override
    public List<Customer> getByAddressLike(String address) throws ServiceException {
        ValidationUtil.assertNotNull(address, "地址关键字");

        try {
            return customerDAO.getByAddressLike(address);
        } catch (Exception e) {
            throw new ServiceException("按地址查询客户失败", e);
        }
    }

    @Override
    public boolean existsById(String customerId) throws ServiceException {
        ValidationUtil.assertNotNull(customerId, "客户ID");

        try {
            return customerDAO.existsById(customerId);
        } catch (Exception e) {
            throw new ServiceException("检查客户ID失败", e);
        }
    }

    @Override
    public boolean existsByName(String name) throws ServiceException {
        ValidationUtil.assertNotNull(name, "客户名称");

        try {
            return customerDAO.existsByName(name);
        } catch (Exception e) {
            throw new ServiceException("检查客户名称失败", e);
        }
    }

    @Override
    public boolean hasRelatedInvoices(String customerId) throws ServiceException {
        ValidationUtil.assertNotNull(customerId, "客户ID");

        try {
            int invoiceCount = invoiceDAO.countByCustomerId(customerId);
            return invoiceCount > 0;
        } catch (Exception e) {
            throw new ServiceException("检查关联销售单失败", e);
        }
    }

    @Override
    public List<Customer> getByDescriptionLike(String description) throws ServiceException {
        ValidationUtil.assertNotNull(description, "描述关键字");

        try {
            return customerDAO.getByDescriptionLike(description);
        } catch (Exception e) {
            throw new ServiceException("按描述查询客户失败", e);
        }
    }

    @Override
    public double getAnnualPurchaseAmount(String customerId, int year) throws ServiceException {
        ValidationUtil.assertNotNull(customerId, "客户ID");

        try {
            // 获取指定年份的开始和结束日期
            Calendar calendar = Calendar.getInstance();
            calendar.set(year, Calendar.JANUARY, 1, 0, 0, 0);
            Date startDate = calendar.getTime();

            calendar.set(year, Calendar.DECEMBER, 31, 23, 59, 59);
            Date endDate = calendar.getTime();

            // 查询该客户在指定年份的所有销售单
            // 由于当前DAO限制，这里返回0
            // 实际应该通过InvoiceDAO查询并统计金额
            return 0.0;

        } catch (Exception e) {
            throw new ServiceException("获取年度采购量失败", e);
        }
    }
}