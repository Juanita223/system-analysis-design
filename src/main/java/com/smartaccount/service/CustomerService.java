package com.smartaccount.service;

import com.smartaccount.model.Customer;
import com.smartaccount.exception.ServiceException;

import java.util.List;

/**
 * 客户管理服务接口
 * 匹配用例 UC007
 */
public interface CustomerService {

    /**
     * 新增客户
     * @param customer 客户对象
     * @return 操作是否成功
     * @throws ServiceException 业务异常
     */
    boolean addCustomer(Customer customer) throws ServiceException;

    /**
     * 修改客户信息
     * @param customer 客户对象
     * @return 操作是否成功
     * @throws ServiceException 业务异常
     */
    boolean updateCustomer(Customer customer) throws ServiceException;

    /**
     * 删除客户
     * @param customerId 客户ID
     * @return 操作是否成功
     * @throws ServiceException 业务异常
     */
    boolean deleteCustomer(String customerId) throws ServiceException;

    /**
     * 按ID查询客户
     * @param customerId 客户ID
     * @return 客户对象
     * @throws ServiceException 业务异常
     */
    Customer getById(String customerId) throws ServiceException;

    /**
     * 查询所有客户
     * @return 客户列表
     * @throws ServiceException 业务异常
     */
    List<Customer> listAll() throws ServiceException;

    /**
     * 按名称模糊查询客户
     * @param name 客户名称关键字
     * @return 客户列表
     * @throws ServiceException 业务异常
     */
    List<Customer> getByNameLike(String name) throws ServiceException;

    /**
     * 按联系方式模糊查询客户
     * @param contactInfo 联系方式关键字
     * @return 客户列表
     * @throws ServiceException 业务异常
     */
    List<Customer> getByContactInfoLike(String contactInfo) throws ServiceException;

    /**
     * 按地址模糊查询客户
     * @param address 地址关键字
     * @return 客户列表
     * @throws ServiceException 业务异常
     */
    List<Customer> getByAddressLike(String address) throws ServiceException;

    /**
     * 检查客户ID是否存在
     * @param customerId 客户ID
     * @return 存在返回true，否则返回false
     * @throws ServiceException 业务异常
     */
    boolean existsById(String customerId) throws ServiceException;

    /**
     * 检查客户名称是否存在
     * @param name 客户名称
     * @return 存在返回true，否则返回false
     * @throws ServiceException 业务异常
     */
    boolean existsByName(String name) throws ServiceException;

    /**
     * 检查客户是否有关联销售单
     * @param customerId 客户ID
     * @return 有关联销售单返回true，否则返回false
     * @throws ServiceException 业务异常
     */
    boolean hasRelatedInvoices(String customerId) throws ServiceException;

    /**
     * 按描述模糊查询客户
     * @param description 描述关键字
     * @return 客户列表
     * @throws ServiceException 业务异常
     */
    List<Customer> getByDescriptionLike(String description) throws ServiceException;

    /**
     * 获取客户的年度采购量
     * @param customerId 客户ID
     * @param year 年份
     * @return 年度采购量
     * @throws ServiceException 业务异常
     */
    double getAnnualPurchaseAmount(String customerId, int year) throws ServiceException;
}