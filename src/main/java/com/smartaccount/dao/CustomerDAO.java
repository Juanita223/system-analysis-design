package com.smartaccount.dao;

import com.smartaccount.model.Customer;

import java.util.List;

/**
 * 客户数据访问接口
 */
public interface CustomerDAO {

    /**
     * 新增客户
     * @param customer 客户对象
     * @return 影响的行数
     */
    int add(Customer customer);

    /**
     * 按ID删除客户
     * @param id 客户ID
     * @return 影响的行数
     */
    int deleteById(String id);

    /**
     * 更新客户信息
     * @param customer 客户对象
     * @return 影响的行数
     */
    int update(Customer customer);

    /**
     * 按ID查询客户
     * @param id 客户ID
     * @return 客户对象，不存在返回null
     */
    Customer getById(String id);

    /**
     * 查询所有客户
     * @return 客户列表
     */
    List<Customer> listAll();

    /**
     * 按名称模糊查询客户
     * @param name 客户名称关键字
     * @return 客户列表
     */
    List<Customer> getByNameLike(String name);

    /**
     * 按联系方式模糊查询客户
     * @param contactInfo 联系方式关键字
     * @return 客户列表
     */
    List<Customer> getByContactInfoLike(String contactInfo);

    /**
     * 按地址模糊查询客户
     * @param address 地址关键字
     * @return 客户列表
     */
    List<Customer> getByAddressLike(String address);

    /**
     * 检查客户ID是否存在
     * @param id 客户ID
     * @return 存在返回true，否则返回false
     */
    boolean existsById(String id);

    /**
     * 检查客户名称是否存在
     * @param name 客户名称
     * @return 存在返回true，否则返回false
     */
    boolean existsByName(String name);

    /**
     * 统计客户总数
     * @return 客户总数
     */
    int countAll();

    /**
     * 按描述模糊查询客户
     * @param description 描述关键字
     * @return 客户列表
     */
    List<Customer> getByDescriptionLike(String description);
}